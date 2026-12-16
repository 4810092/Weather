#!/usr/bin/env python3
"""Fail CI when release identity, legal files, or secret hygiene regress."""

from __future__ import annotations

import pathlib
import plistlib
import re
import hashlib
import json
import ssl
import subprocess
import sys
import xml.etree.ElementTree as ET
from urllib.parse import unquote

try:
    from scripts.check_featuring_candidate_freshness import (
        validate_featuring_candidate,
    )
    from scripts.hosted_rank_workflow_security import (
        validate_hosted_rank_workflow,
    )
    from scripts.google_play_vitals_workflow_security import (
        validate_google_play_vitals_workflow,
    )
    from scripts.growth.check_aso_experiment import validate_aso_experiment
    from scripts.release_materialization_workflow_security import (
        validate_release_materialization_workflow,
    )
    from scripts.signed_candidate_workflow_security import (
        REVIEWED_VERIFIER_SHA256,
        validate_signed_candidate_workflow,
    )
    from scripts.trusted_release_workflow_security import (
        validate_pages_workflow,
        validate_trusted_release_workflow,
    )
except ModuleNotFoundError:
    from check_featuring_candidate_freshness import (  # type: ignore[no-redef]
        validate_featuring_candidate,
    )
    from hosted_rank_workflow_security import (  # type: ignore[no-redef]
        validate_hosted_rank_workflow,
    )
    from google_play_vitals_workflow_security import (  # type: ignore[no-redef]
        validate_google_play_vitals_workflow,
    )
    from growth.check_aso_experiment import (  # type: ignore[no-redef]
        validate_aso_experiment,
    )
    from release_materialization_workflow_security import (  # type: ignore[no-redef]
        validate_release_materialization_workflow,
    )
    from signed_candidate_workflow_security import (  # type: ignore[no-redef]
        REVIEWED_VERIFIER_SHA256,
        validate_signed_candidate_workflow,
    )
    from trusted_release_workflow_security import (  # type: ignore[no-redef]
        validate_pages_workflow,
        validate_trusted_release_workflow,
    )


ROOT = pathlib.Path(__file__).resolve().parents[1]
REQUIRED = (
    "README.md",
    "LICENSE",
    "CONTRIBUTING.md",
    "SECURITY.md",
    "CODE_OF_CONDUCT.md",
    "SUPPORT.md",
    "CHANGELOG.md",
    ".github/ISSUE_TEMPLATE/bug_report.yml",
    ".github/ISSUE_TEMPLATE/feature_request.yml",
    ".github/PULL_REQUEST_TEMPLATE.md",
    ".github/workflows/ci.yml",
    ".github/workflows/pages.yml",
    ".github/workflows/google-play-vitals-readonly.yml",
    ".github/workflows/release-materialization.yml",
    ".github/workflows/signed-candidate.yml",
    ".github/workflows/trusted-release-verification.yml",
    ".github/workflows/uz-rank-monitor.yml",
    "docs/ARCHITECTURE.md",
    "docs/DEVELOPMENT.md",
    "docs/TESTING.md",
    "docs/QA_MATRIX.md",
    "docs/LOCALIZATION.md",
    "docs/PRIVACY.md",
    "docs/PROVIDERS.md",
    "docs/CODEX_FOR_OSS_APPLICATION.md",
    "growth/reviews/README.md",
    "growth/reviews/review-inbox.csv",
    "scripts/growth/hosted_rank_state.py",
    "scripts/growth/check_aso_experiment.py",
    "scripts/growth/tests/test_aso_experiment.py",
    "scripts/check_featuring_candidate_freshness.py",
    "scripts/growth/tests/test_trusted_release_workflow_security.py",
    "scripts/local-ci.sh",
    "scripts/run_local_android_ui_matrix.sh",
    "scripts/run_with_timeout.py",
    "scripts/GenerateAndroidLegacyIcons.java",
    "scripts/hosted_rank_workflow_security.py",
    "scripts/google_play_vitals_workflow_security.py",
    "scripts/release_materialization_workflow_security.py",
    "scripts/release_artifact_verifier.py",
    "scripts/signed_candidate_workflow_security.py",
    "scripts/trusted_release_workflow_security.py",
    "scripts/verify_signed_candidate.py",
    "gradle/verification-metadata.xml",
)
FORBIDDEN_SUFFIXES = (
    ".aab",
    ".apk",
    ".ipa",
    ".jks",
    ".keystore",
    ".p12",
    ".p8",
    ".pem",
    ".key",
    ".mobileprovision",
)
SECRET_MARKERS = (
    re.compile(rb"BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY"),
    re.compile(rb"(?i)(?:api[_-]?key|client[_-]?secret)\s*[:=]\s*[\"'][^\"']{12,}"),
)
OPEN_METEO_ANDROID_DOMAINS = {
    "api.open-meteo.com",
    "air-quality-api.open-meteo.com",
    "geocoding-api.open-meteo.com",
}
ANDROID_TRUST_ANCHOR_FINGERPRINTS = {
    "app/src/main/res/raw/isrg_root_x1.crt": (
        "96bcec06264976f37460779acf28c5a7cfe8a3c0aae11a8ffcee05c0bddf08c6"
    ),
    "app/src/main/res/raw/isrg_root_x2.crt": (
        "69729b8e15a86efc177a57afb7171dfc64add28c2fca8cf1507e34453ccb1470"
    ),
}


def fail(message: str) -> None:
    print(f"repository check failed: {message}", file=sys.stderr)
    raise SystemExit(1)


for relative in REQUIRED:
    if not (ROOT / relative).is_file():
        fail(f"missing {relative}")

for filename, expected_digest in REVIEWED_VERIFIER_SHA256.items():
    verifier = ROOT / "scripts" / filename
    if not verifier.is_file():
        fail(f"missing reviewed verifier scripts/{filename}")
    actual_digest = hashlib.sha256(verifier.read_bytes()).hexdigest()
    if actual_digest != expected_digest:
        fail(
            f"reviewed verifier digest differs for scripts/{filename}: "
            f"expected {expected_digest}, got {actual_digest}"
        )

repository_paths = list(
    filter(
        None,
        subprocess.check_output(
            ["git", "ls-files", "--cached", "--others", "--exclude-standard", "-z"],
            cwd=ROOT,
        ).decode().split("\0"),
    )
)
for relative in repository_paths:
    path = ROOT / relative
    lowered = relative.lower()
    if lowered.endswith(FORBIDDEN_SUFFIXES):
        fail(f"forbidden release/signing artifact is tracked: {relative}")
    if not path.is_file() or path.stat().st_size > 2_000_000:
        continue
    payload = path.read_bytes()
    if any(pattern.search(payload) for pattern in SECRET_MARKERS):
        fail(f"possible embedded secret in {relative}")

featuring_manifest = json.loads(
    (ROOT / "growth/featuring/manifest.json").read_text(encoding="utf-8")
)
upload_manifest = json.loads(
    (ROOT / "store/upload-manifest-1.2.0.json").read_text(encoding="utf-8")
)
quality_gates = json.loads(
    (ROOT / "growth/quality/gates.json").read_text(encoding="utf-8")
)
aso_experiment = json.loads(
    (ROOT / "growth/experiments/growth-2026-09-uz-query-headline.json").read_text(
        encoding="utf-8"
    )
)
store_metadata = json.loads(
    (ROOT / "store/metadata.json").read_text(encoding="utf-8")
)
for aso_failure in validate_aso_experiment(
    aso_experiment, store_metadata, quality_gates, ROOT
):
    fail(f"ASO experiment: {aso_failure}")
for featuring_failure in validate_featuring_candidate(
    featuring_manifest,
    upload_manifest,
    quality_gates,
    (ROOT / "growth/featuring/apple-2026-09.md").read_text(encoding="utf-8"),
    (ROOT / "growth/featuring/google-2026-09.md").read_text(encoding="utf-8"),
):
    fail(f"featuring candidate: {featuring_failure}")

markdown_link = re.compile(r"!?\[[^\]]*\]\(([^)]+)\)")
for relative in repository_paths:
    path = ROOT / relative
    if path.suffix.lower() != ".md" or not path.is_file():
        continue
    for raw_target in markdown_link.findall(path.read_text(encoding="utf-8")):
        target = raw_target.strip().strip("<>").split(maxsplit=1)[0]
        if (
            not target
            or target.startswith(("#", "/"))
            or re.match(r"^[a-z][a-z0-9+.-]*:", target, re.IGNORECASE)
        ):
            continue
        local_target = unquote(target.split("#", 1)[0].split("?", 1)[0])
        if local_target and not (path.parent / local_target).exists():
            fail(f"broken local Markdown link in {relative}: {raw_target}")

application_notes = (ROOT / "docs/CODEX_FOR_OSS_APPLICATION.md").read_text()
answer_pattern = re.compile(
    r"^### .+ — (?P<reported>\d+) characters\n\n(?P<answer>[^\n]+)$",
    re.MULTILINE,
)
answers = list(answer_pattern.finditer(application_notes))
if len(answers) != 4:
    fail("expected four counted Codex for OSS application answers")
for answer in answers:
    reported = int(answer.group("reported"))
    actual = len(answer.group("answer"))
    if reported != actual:
        fail(f"application answer count is {actual}, documented as {reported}")
    if actual > 500:
        fail(f"application answer exceeds 500 characters: {actual}")

android = (ROOT / "app/build.gradle.kts").read_text()
wear = (ROOT / "wearApp/build.gradle.kts").read_text()
ios = (ROOT / "iosApp/project.yml").read_text()
identity = "uz.ganikhodjaev.weather"
if f'applicationId = "{identity}"' not in android:
    fail("Android production applicationId changed")
if f'applicationId = "{identity}"' not in wear:
    fail("Wear production applicationId must match the phone for Data Layer")
for label, source in (("Android phone", android), ("Wear", wear)):
    debug_block = re.search(r"debug\s*\{([^}]+)\}", source)
    if debug_block is None or 'applicationIdSuffix = ".debug"' not in debug_block.group(1):
        fail(f"{label} debug applicationId must use the shared .debug Data Layer identity")
if "minSdk = 24" not in android:
    fail("Android phone/tablet minimum API must remain 24")
if "isCoreLibraryDesugaringEnabled = true" not in android:
    fail("Android API 24 support requires core library desugaring")
if "coreLibraryDesugaring(libs.desugar.jdk.libs)" not in android:
    fail("Android API 24 support requires the desugar_jdk_libs dependency")
if f"PRODUCT_BUNDLE_IDENTIFIER: {identity}" not in ios:
    fail("iOS production bundle identifier changed")

widget_deployment_target = re.search(
    r'(?ms)^  NimboWidget:\n.*?^    deploymentTarget: "([^"]+)"', ios
)
if (
    widget_deployment_target is None
    or widget_deployment_target.group(1) != "15.0"
):
    fail("WidgetKit extension must support the iOS 15 application floor")

widget_source = (ROOT / "iosApp/NimboWidget/NimboWidget.swift").read_text()
for required_widget_contract in (
    "if #available(iOS 16.0, *)",
    "if #available(iOS 17.0, *)",
    "containerBackground(for: .widget)",
    "background(color)",
    ".supportedFamilies(supportedWidgetFamilies)",
):
    if required_widget_contract not in widget_source:
        fail(f"WidgetKit compatibility contract missing: {required_widget_contract}")

generated_xcode_project = (
    ROOT / "iosApp/Nimbo.xcodeproj/project.pbxproj"
).read_text()
if generated_xcode_project.count("IPHONEOS_DEPLOYMENT_TARGET = 15.0;") != 6:
    fail("generated Xcode project must keep app, widget, and surface tests at iOS 15")
if "IPHONEOS_DEPLOYMENT_TARGET = 17.0;" in generated_xcode_project:
    fail("generated Xcode project still contains the obsolete iOS 17 widget floor")

apple_release_profiles = {
    identity: f"iOS Team Store Provisioning Profile: {identity}",
    f"{identity}.widget": f"iOS Team Store Provisioning Profile: {identity}.widget",
    f"{identity}.watchkitapp": (
        f"iOS Team Store Provisioning Profile: {identity}.watchkitapp"
    ),
}
for bundle_id, profile_name in apple_release_profiles.items():
    project_profile = f'PROVISIONING_PROFILE_SPECIFIER: "{profile_name}"'
    generated_profile = f'PROVISIONING_PROFILE_SPECIFIER = "{profile_name}";'
    if ios.count(project_profile) != 1:
        fail(f"XcodeGen release signing must map {bundle_id} to its own profile")
    if generated_xcode_project.count(generated_profile) != 1:
        fail(f"generated Xcode release signing must map {bundle_id} to its own profile")

export_options = plistlib.loads((ROOT / "iosApp/ExportOptions.plist").read_bytes())
if export_options.get("method") != "app-store-connect":
    fail("Apple export must target App Store Connect")
if export_options.get("signingStyle") != "manual":
    fail("Apple export must use deterministic manual signing")
if export_options.get("signingCertificate") != "Apple Distribution":
    fail("Apple export must use the Apple Distribution identity")
if export_options.get("teamID") != "5SWEZ7HTYP":
    fail("Apple export team changed")
if export_options.get("provisioningProfiles") != apple_release_profiles:
    fail("Apple export profile map must exactly cover app, widget, and watch")

signed_candidate_workflow = (
    ROOT / ".github/workflows/signed-candidate.yml"
).read_text(encoding="utf-8")
for workflow_failure in validate_signed_candidate_workflow(signed_candidate_workflow):
    fail(f"signed-candidate workflow: {workflow_failure}")

ordinary_ci_workflow = (ROOT / ".github/workflows/ci.yml").read_text(
    encoding="utf-8"
)
if not ordinary_ci_workflow.startswith(
    "name: Manual hosted CI fallback\n\non:\n  workflow_dispatch:\n"
):
    fail("ordinary hosted CI must be manual-only")
if re.search(r"(?m)^  (?:pull_request|push|schedule):", ordinary_ci_workflow):
    fail("ordinary hosted CI must not run automatically")
for local_gate in (
    "bash scripts/local-ci.sh core",
    "bash scripts/local-ci.sh apple",
):
    if local_gate not in ordinary_ci_workflow:
        fail(f"ordinary hosted fallback must delegate to {local_gate}")

for workflow_path in sorted((ROOT / ".github/workflows").glob("*.yml")):
    workflow_text = workflow_path.read_text(encoding="utf-8")
    if re.search(r"(?m)^  (?:pull_request|push):", workflow_text):
        fail(f"hosted push/pull CI is forbidden: {workflow_path.name}")
    if workflow_text.startswith("name: CI\n"):
        fail(f"retired CI workflow name would reactivate the hosted chain: {workflow_path.name}")

release_materialization_workflow = (
    ROOT / ".github/workflows/release-materialization.yml"
).read_text(encoding="utf-8")
for workflow_failure in validate_release_materialization_workflow(
    release_materialization_workflow
):
    fail(f"release-materialization workflow: {workflow_failure}")

trusted_release_workflow = (
    ROOT / ".github/workflows/trusted-release-verification.yml"
).read_text(encoding="utf-8")
for workflow_failure in validate_trusted_release_workflow(trusted_release_workflow):
    fail(f"trusted-release workflow: {workflow_failure}")

pages_workflow = (ROOT / ".github/workflows/pages.yml").read_text(encoding="utf-8")
for workflow_failure in validate_pages_workflow(pages_workflow):
    fail(f"Pages workflow: {workflow_failure}")

hosted_rank_workflow = (
    ROOT / ".github/workflows/uz-rank-monitor.yml"
).read_text(encoding="utf-8")
for workflow_failure in validate_hosted_rank_workflow(hosted_rank_workflow):
    fail(f"hosted-rank workflow: {workflow_failure}")

google_play_vitals_workflow = (
    ROOT / ".github/workflows/google-play-vitals-readonly.yml"
).read_text(encoding="utf-8")
for workflow_failure in validate_google_play_vitals_workflow(
    google_play_vitals_workflow
):
    fail(f"Google Play vitals workflow: {workflow_failure}")

# The OIDC status job is manual, has no operator-supplied inputs and uses
# separate short-lived tokens for production state and daily tester metrics.
play_status_workflow = ROOT / ".github/workflows/google-play-release-status.yml"
if hashlib.sha256(play_status_workflow.read_bytes()).hexdigest() != (
    "fc368dcfc987f3d0e83d64a07cb8a20e5d9f3e4a1e6ae78678352dfa13085e4e"
):
    fail("Review the Google Play release status workflow before updating its digest")

gradle_wrapper_properties = (
    ROOT / "gradle/wrapper/gradle-wrapper.properties"
).read_text(encoding="utf-8")
if (
    "distributionUrl=https\\://services.gradle.org/distributions/gradle-9.8.2-bin.zip\n"
    not in gradle_wrapper_properties
):
    fail("Gradle wrapper distribution must remain pinned to 9.8.2 bin")
if (
    "distributionSha256Sum="
    "21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607\n"
    not in gradle_wrapper_properties
):
    fail("Gradle wrapper distribution must retain the official SHA-256 pin")

dependency_verification_path = ROOT / "gradle/verification-metadata.xml"
dependency_verification = ET.parse(dependency_verification_path).getroot()
verification_namespace = "{https://schema.gradle.org/dependency-verification}"
if dependency_verification.tag != f"{verification_namespace}verification-metadata":
    fail("Gradle dependency verification metadata uses an unexpected schema")
verify_metadata = dependency_verification.find(
    f"./{verification_namespace}configuration/"
    f"{verification_namespace}verify-metadata"
)
if verify_metadata is None or verify_metadata.text != "true":
    fail("Gradle dependency metadata verification must remain enabled")
dependency_artifacts = dependency_verification.findall(
    f".//{verification_namespace}artifact"
)
if len(dependency_artifacts) < 1000:
    fail("Gradle dependency verification inventory is unexpectedly incomplete")
for dependency_artifact in dependency_artifacts:
    checksums = dependency_artifact.findall(f"{verification_namespace}sha256")
    if len(checksums) != 1 or re.fullmatch(
        r"[0-9a-f]{64}", checksums[0].get("value", "")
    ) is None:
        fail("every Gradle dependency artifact must have one SHA-256 checksum")

android_version = re.search(r"versionCode\s*=\s*([\d_]+)", android)
wear_version = re.search(r"versionCode\s*=\s*([\d_]+)", wear)
android_version_name = re.search(r'versionName\s*=\s*"([^"]+)"', android)
wear_version_name = re.search(r'versionName\s*=\s*"([^"]+)"', wear)
ios_marketing_version = re.search(r"MARKETING_VERSION:\s*([^\s]+)", ios)
ios_build_version = re.search(r"CURRENT_PROJECT_VERSION:\s*([\d_]+)", ios)
if android_version is None or int(android_version.group(1).replace("_", "")) <= 6:
    fail("Android release versionCode must be greater than published version 6")
if wear_version is None:
    fail("Wear OS versionCode is missing")
if int(wear_version.group(1).replace("_", "")) <= 1_000_007:
    fail("Wear OS versionCode must be greater than published version 1000007")
if android_version.group(1).replace("_", "") == wear_version.group(1).replace("_", ""):
    fail("Wear OS versionCode must be unique across Play form factors")
growth_release_versions = {
    match.group(1) if match is not None else None
    for match in (android_version_name, wear_version_name, ios_marketing_version)
}
if growth_release_versions != {"1.2.0"}:
    fail("phone, Wear OS, and Apple targets must use coordinated growth version 1.2.0")
if "implementation(libs.androidx.core.splashscreen)" not in wear:
    fail("Wear OS must use the AndroidX splash screen compatibility library")

version_catalog = (ROOT / "gradle/libs.versions.toml").read_text()
shared_gradle = (ROOT / "shared/build.gradle.kts").read_text()
if "minSdk = 24" not in shared_gradle:
    fail("shared Android minimum API must remain 24")
if "com.android.tools:desugar_jdk_libs" not in version_catalog:
    fail("desugar_jdk_libs is missing from the version catalog")
if "androidx.core:core-splashscreen" not in version_catalog:
    fail("AndroidX core splash screen dependency is missing from the version catalog")
if 'coreSplashscreen = "1.2.0"' not in version_catalog:
    fail("Wear OS must use the reviewed AndroidX Core SplashScreen 1.2.0 release")
if "androidx.fragment:fragment" not in version_catalog:
    fail("AndroidX Fragment override is missing from the version catalog")
if 'fragment = "1.9.1"' not in version_catalog:
    fail("release graphs must use the reviewed AndroidX Fragment 1.9.1 override")
for module_name, module_gradle in (
    ("phone", android),
    ("shared Android", shared_gradle),
    ("Wear OS", wear),
):
    if "implementation(libs.androidx.fragment)" not in module_gradle:
        fail(f"{module_name} must override the deprecated transitive Fragment SDK")

if ios_build_version is None or int(ios_build_version.group(1).replace("_", "")) <= 4:
    fail("Apple release build must be greater than published build 4")
for relative in (
    "iosApp/Nimbo/Info.plist",
    "iosApp/NimboSimulator/Info.plist",
    "iosApp/NimboWidget/Info.plist",
    "iosApp/NimboWatch/Info.plist",
):
    content = (ROOT / relative).read_text()
    if "$(MARKETING_VERSION)" not in content or "$(CURRENT_PROJECT_VERSION)" not in content:
        fail(f"{relative} must inherit the Xcode release version")

for relative in (
    "iosApp/Nimbo/Info.plist",
    "iosApp/NimboSimulator/Info.plist",
):
    info = plistlib.loads((ROOT / relative).read_bytes())
    manifest = info.get("UIApplicationSceneManifest", {})
    configurations = manifest.get("UISceneConfigurations", {}).get(
        "UIWindowSceneSessionRoleApplication",
        [],
    )
    if manifest.get("UIApplicationSupportsMultipleScenes") is not False:
        fail(f"{relative} must declare a single scene-based UIKit lifecycle")
    if not any(
        configuration.get("UISceneDelegateClassName")
        == "$(PRODUCT_MODULE_NAME).SceneDelegate"
        for configuration in configurations
    ):
        fail(f"{relative} must configure the Nimbo SceneDelegate")

app_delegate = (ROOT / "iosApp/Nimbo/AppDelegate.swift").read_text()
if "final class SceneDelegate: UIResponder, UIWindowSceneDelegate" not in app_delegate:
    fail("iOS UI lifecycle must be owned by a UIWindowSceneDelegate")
if "UIWindow(frame: UIScreen.main.bounds)" in app_delegate:
    fail("iOS must not recreate the legacy application-owned window lifecycle")
app_delegate_main_index = app_delegate.find("@main")
if app_delegate_main_index < 0:
    fail("iOS AppDelegate must retain its @main entry point")
if not re.search(
    r"BGTaskScheduler\.shared\.register\(\s*"
    r"forTaskWithIdentifier:\s*weatherRefreshTaskIdentifier,\s*"
    r"using:\s*\.main\s*\)",
    app_delegate,
):
    fail("the @MainActor iOS background-refresh handler must run on the main queue")
completion_factory = re.search(
    r"private func makeBackgroundRefreshCompletion\([^}]*"
    r"\)\s*->\s*@Sendable\s*\(KotlinBoolean\)\s*->\s*Void\s*\{[^}]*"
    r"Task\s*\{\s*@MainActor\s+in[^}]*"
    r"state\.finish",
    app_delegate,
    re.DOTALL,
)
if completion_factory is None or completion_factory.start() > app_delegate_main_index:
    fail("iOS background-refresh completion must use a nonisolated callback factory")
if not re.search(
    r"backgroundUpdater\.startRefresh\(\s*"
    r"onComplete:\s*makeBackgroundRefreshCompletion",
    app_delegate,
    re.DOTALL,
):
    fail("iOS must not create the Kotlin completion inside @MainActor AppDelegate")
expiration_factory = re.search(
    r"private func makeBackgroundRefreshExpirationHandler\([^}]*"
    r"\)\s*->\s*@Sendable\s*\(\)\s*->\s*Void\s*\{[^}]*"
    r"Task\s*\{\s*@MainActor\s+in[^}]*"
    r"state\.expire",
    app_delegate,
    re.DOTALL,
)
if expiration_factory is None or expiration_factory.start() > app_delegate_main_index:
    fail("iOS background-refresh expiration must use a nonisolated callback factory")
if "backgroundUpdater.startRefresh {" in app_delegate:
    fail("iOS Kotlin completion must not inherit AppDelegate MainActor isolation")

for bundle_id in (f"{identity}.widget", f"{identity}.watchkitapp"):
    if f"PRODUCT_BUNDLE_IDENTIFIER: {bundle_id}" not in ios:
        fail(f"missing Apple surface bundle identifier {bundle_id}")

manifest = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot()
android_name = "{http://schemas.android.com/apk/res/android}name"
android_required = "{http://schemas.android.com/apk/res/android}required"
android_network_security_config = (
    "{http://schemas.android.com/apk/res/android}networkSecurityConfig"
)
android_uses_cleartext_traffic = (
    "{http://schemas.android.com/apk/res/android}usesCleartextTraffic"
)
application = manifest.find("application")
if application is None:
    fail("Android application manifest entry is missing")
if application.get(android_network_security_config) != "@xml/network_security_config":
    fail("Android API 24 provider trust policy is not attached to the application")
if application.get(android_uses_cleartext_traffic) != "false":
    fail("Android application must reject cleartext traffic")

phone_theme_paths = (
    ROOT / "app/src/main/res/values/themes.xml",
    ROOT / "app/src/main/res/values-night/themes.xml",
)
deprecated_system_bar_items = {
    "android:statusBarColor",
    "android:navigationBarColor",
    "android:windowLightStatusBar",
}
for path in phone_theme_paths:
    theme_items = {
        item.get("name")
        for item in ET.parse(path).getroot().findall("./style/item")
    }
    configured_deprecated_items = theme_items & deprecated_system_bar_items
    if configured_deprecated_items:
        fail(
            "phone theme must delegate system bars to enableEdgeToEdge: "
            f"{path.relative_to(ROOT)} configures "
            f"{', '.join(sorted(configured_deprecated_items))}"
        )

main_activity_source = (
    ROOT / "app/src/main/java/uz/ganikhodjaev/weather/MainActivity.kt"
).read_text()
if "enableEdgeToEdge(" not in main_activity_source:
    fail("phone activity must enable edge-to-edge on pre-Android 15 devices")
if "window.isNavigationBarContrastEnforced = false" not in main_activity_source:
    fail("phone activity must disable the legacy three-button navigation scrim")
if "LEGACY_LIGHT_NAVIGATION_BAR_SCRIM" not in main_activity_source:
    fail("phone activity must protect light navigation icons on Android API 24-25")
if re.search(
    r"navigationBarStyle\s*=\s*SystemBarStyle\.light\(\s*"
    r"Color\.TRANSPARENT,\s*Color\.TRANSPARENT\s*\)",
    main_activity_source,
):
    fail("light navigation style must not be transparent on legacy Android")

weather_screen_source = (
    ROOT
    / "shared/src/commonMain/kotlin/uz/ganikhodjaev/weather/shared/ui/WeatherScreen.kt"
).read_text()
if ".windowInsetsPadding(WindowInsets.safeDrawing)" not in weather_screen_source:
    fail("weather content must apply safe-drawing insets on all four sides")
if "WindowInsets.safeDrawing.only" in weather_screen_source:
    fail("weather content must not discard horizontal cutout or waterfall insets")

weather_content_source = weather_screen_source.split(
    "private fun WeatherContent(", maxsplit=1
)[-1].split("private fun FirstForecastTip(", maxsplit=1)[0]
primary_section_markers = [
    "CurrentSummary(state, condition, insights, now)",
    "Timeline(",
    "SelectedHour(",
    "OutsideCard(",
    "FirstForecastTip(",
    "WeatherDetails(",
]
primary_section_positions = [
    weather_content_source.find(marker) for marker in primary_section_markers
]
if any(position < 0 for position in primary_section_positions):
    fail("weather primary section markers are incomplete")
if primary_section_positions != sorted(primary_section_positions):
    fail(
        "Weather sections must render current summary, hourly timeline, selected hour, "
        "walk guidance, first-forecast tip and remaining details in that order"
    )

first_forecast_tip_contract = (
    "onAddLocationFromFirstForecastTip: () -> Unit",
    "FirstForecastTip(\n                                    onAddLocationFromFirstForecastTip,\n                                    onDismissFirstForecastTip",
    "private fun FirstForecastTip(onAddLocation: () -> Unit, onDismiss: () -> Unit)",
    "onClick = onAddLocation",
    "Res.string.first_forecast_tip_add_city",
    "onClick = onDismiss",
    "Res.string.got_it",
)
missing_tip_contract = [
    marker for marker in first_forecast_tip_contract if marker not in weather_screen_source
]
if missing_tip_contract:
    fail(
        "first-forecast tip action wiring is incomplete: "
        + ", ".join(missing_tip_contract)
    )

nimbo_app_source = (
    ROOT / "shared/src/commonMain/kotlin/uz/ganikhodjaev/weather/shared/NimboApp.kt"
).read_text()
for marker in (
    "stateHolder.addLocationFromFirstForecastTip()",
    "onDismissFirstForecastTip = stateHolder::dismissFirstForecastTip",
):
    if marker not in nimbo_app_source:
        fail(f"NimboApp first-forecast tip binding is missing: {marker}")

network_security = ET.parse(
    ROOT / "app/src/main/res/xml/network_security_config.xml"
).getroot()
domain_configs = network_security.findall("domain-config")
if len(domain_configs) != 1:
    fail("Android provider trust policy must contain exactly one scoped domain config")
provider_config = domain_configs[0]
configured_domains = {
    (domain.text or "").strip()
    for domain in provider_config.findall("domain")
}
if configured_domains != OPEN_METEO_ANDROID_DOMAINS:
    fail("Android provider trust policy domains changed")
if any(domain.get("includeSubdomains") != "false" for domain in provider_config.findall("domain")):
    fail("Android provider trust policy must not include arbitrary subdomains")
if any(
    element.get("cleartextTrafficPermitted") != "false"
    for element in [network_security.find("base-config"), provider_config]
    if element is not None
):
    fail("Android network security policy must reject cleartext traffic")
anchor_sources = {
    certificate.get("src")
    for certificate in provider_config.findall("./trust-anchors/certificates")
}
if anchor_sources != {"system", "@raw/isrg_root_x1", "@raw/isrg_root_x2"}:
    fail("Android provider trust anchors changed")
if network_security.findall(".//certificates[@src='user']"):
    fail("Android production trust policy must not trust user-installed certificates")
for relative, expected_fingerprint in ANDROID_TRUST_ANCHOR_FINGERPRINTS.items():
    pem = (ROOT / relative).read_text(encoding="ascii")
    try:
        der = ssl.PEM_cert_to_DER_cert(pem)
    except ValueError as error:
        fail(f"invalid public trust anchor {relative}: {error}")
    actual_fingerprint = hashlib.sha256(der).hexdigest()
    if actual_fingerprint != expected_fingerprint:
        fail(f"public trust anchor fingerprint changed: {relative}")

location_feature = next(
    (
        feature
        for feature in manifest.findall("uses-feature")
        if feature.get(android_name) == "android.hardware.location"
    ),
    None,
)
if location_feature is None or location_feature.get(android_required) != "false":
    fail("optional city-search flow requires android.hardware.location to be optional")

widget_info = ET.parse(ROOT / "app/src/main/res/xml/weather_widget_info.xml").getroot()
android_update_period = "{http://schemas.android.com/apk/res/android}updatePeriodMillis"
if widget_info.get(android_update_period) != "1800000":
    fail("Android widget must re-render local freshness at the 30-minute system interval")
widget_provider = (
    ROOT
    / "app/src/main/java/uz/ganikhodjaev/weather/WeatherWidgetProvider.kt"
).read_text()
if "Wearable." in widget_provider or "OpenMeteo" in widget_provider:
    fail("Android widget periodic re-render must remain local-only")

wear_manifest = ET.parse(ROOT / "wearApp/src/main/AndroidManifest.xml").getroot()
wear_application = wear_manifest.find("application")
if wear_application is None:
    fail("Wear OS application manifest entry is missing")
watch_feature = next(
    (
        feature
        for feature in wear_manifest.findall("uses-feature")
        if feature.get(android_name) == "android.hardware.type.watch"
    ),
    None,
)
if watch_feature is None or watch_feature.get(android_required) == "false":
    fail("Wear OS package must require android.hardware.type.watch")
standalone = next(
    (
        item
        for item in wear_application.findall("meta-data")
        if item.get(android_name) == "com.google.android.wearable.standalone"
    ),
    None,
)
android_value = "{http://schemas.android.com/apk/res/android}value"
if standalone is None or standalone.get(android_value) != "false":
    fail("phone-dependent Wear OS package must declare standalone=false")

android_theme = "{http://schemas.android.com/apk/res/android}theme"
android_icon = "{http://schemas.android.com/apk/res/android}icon"
if wear_application.get(android_icon) != "@drawable/ic_watch":
    fail("Wear OS launcher icon must remain @drawable/ic_watch")
launcher_activity = next(
    (
        activity
        for activity in wear_application.findall("activity")
        if activity.get(android_name) == ".WearWeatherActivity"
    ),
    None,
)
if launcher_activity is None or launcher_activity.get(android_theme) != (
    "@style/Theme.Nimbo.Wear.Starting"
):
    fail("Wear OS launcher activity must use the branded starting theme")

wear_resource_root = ROOT / "wearApp/src/main/res"
wear_color_paths = sorted(wear_resource_root.glob("values*/colors.xml"))
for path in wear_color_paths:
    colors = ET.parse(path).getroot()
    background = next(
        (color for color in colors.findall("color") if color.get("name") == "weather_background"),
        None,
    )
    if background is None or (background.text or "").strip().upper() != "#000000":
        fail(f"Wear OS background must be pure black in {path.relative_to(ROOT)}")

wear_style_paths = sorted(wear_resource_root.glob("values*/styles.xml"))
for path in wear_style_paths:
    styles = ET.parse(path).getroot()
    app_theme = next(
        (style for style in styles.findall("style") if style.get("name") == "Theme.Nimbo.Wear"),
        None,
    )
    theme_items = {
        item.get("name"): (item.text or "").strip()
        for item in app_theme.findall("item")
    } if app_theme is not None else {}
    if theme_items.get("android:windowBackground") != "@color/weather_background":
        fail(f"Wear OS window background is not policy-backed in {path.relative_to(ROOT)}")
    if theme_items.get("android:windowLightStatusBar") != "false":
        fail(f"Wear OS must use light status-bar content in {path.relative_to(ROOT)}")

android_background = "{http://schemas.android.com/apk/res/android}background"
wear_layout = ET.parse(
    ROOT / "wearApp/src/main/res/layout/activity_weather.xml"
).getroot()
if wear_layout.get(android_background) != "@color/weather_background":
    fail("Wear OS root layout must use the policy-backed black background")

starting_styles = ET.parse(
    ROOT / "wearApp/src/main/res/values/styles.xml"
).getroot()
starting_theme = next(
    (
        style
        for style in starting_styles.findall("style")
        if style.get("name") == "Theme.Nimbo.Wear.Starting"
    ),
    None,
)
starting_items = {
    item.get("name"): (item.text or "").strip()
    for item in starting_theme.findall("item")
} if starting_theme is not None else {}
if starting_theme is None or starting_theme.get("parent") != "Theme.SplashScreen":
    fail("Wear OS starting theme must inherit Theme.SplashScreen")
if starting_items.get("windowSplashScreenBackground") != "@android:color/black":
    fail("Wear OS splash screen background must be black")
if starting_items.get("windowSplashScreenAnimatedIcon") != "@drawable/splash_screen":
    fail("Wear OS splash screen must use the policy-sized icon drawable")
if starting_items.get("postSplashScreenTheme") != "@style/Theme.Nimbo.Wear":
    fail("Wear OS splash screen must transition to Theme.Nimbo.Wear")

android_width = "{http://schemas.android.com/apk/res/android}width"
android_height = "{http://schemas.android.com/apk/res/android}height"
android_drawable = "{http://schemas.android.com/apk/res/android}drawable"
android_gravity = "{http://schemas.android.com/apk/res/android}gravity"
splash = ET.parse(ROOT / "wearApp/src/main/res/drawable/splash_screen.xml").getroot()
splash_item = splash.find("item")
if splash_item is None or (
    splash_item.get(android_width) != "@dimen/splash_screen_icon_size"
    or splash_item.get(android_height) != "@dimen/splash_screen_icon_size"
    or splash_item.get(android_drawable) != "@drawable/ic_watch"
    or splash_item.get(android_gravity) != "center"
):
    fail("Wear OS splash drawable must center the launcher icon at the policy size")

dimensions = ET.parse(ROOT / "wearApp/src/main/res/values/dimens.xml").getroot()
splash_size = next(
    (item for item in dimensions.findall("dimen") if item.get("name") == "splash_screen_icon_size"),
    None,
)
if splash_size is None or (splash_size.text or "").strip() != "48dp":
    fail("Wear OS splash screen icon must be exactly 48dp")

wear_activity = (
    ROOT
    / "wearApp/src/main/java/uz/ganikhodjaev/weather/wear/WearWeatherActivity.kt"
).read_text()
install_position = wear_activity.find("installSplashScreen()")
super_position = wear_activity.find("super.onCreate(savedInstanceState)")
if install_position < 0 or super_position < 0 or install_position > super_position:
    fail("Wear OS activity must install the splash screen before super.onCreate")

license_text = (ROOT / "LICENSE").read_text()
if "Apache License" not in license_text or "Version 2.0, January 2004" not in license_text:
    fail("LICENSE is not Apache-2.0")

canonical = (ROOT / "shared/src/commonMain/composeResources/values/strings.xml").read_text()
if "Open-Meteo" not in canonical or "GeoNames" not in canonical:
    fail("in-app provider attribution is missing")

try:
    review_inbox_check = subprocess.run(
        [sys.executable, str(ROOT / "scripts/check_review_inbox.py")],
        cwd=ROOT,
        capture_output=True,
        check=False,
        text=True,
        timeout=15,
    )
except (OSError, subprocess.TimeoutExpired) as error:
    fail(f"cannot run review inbox validator: {error}")
if review_inbox_check.returncode != 0:
    detail = review_inbox_check.stderr.strip() or review_inbox_check.stdout.strip()
    fail(f"review inbox validation failed: {detail or 'unknown error'}")

try:
    public_claims_check = subprocess.run(
        [sys.executable, str(ROOT / "scripts/check_google_play_public_claims.py")],
        cwd=ROOT,
        capture_output=True,
        check=False,
        text=True,
        timeout=15,
    )
except (OSError, subprocess.TimeoutExpired) as error:
    fail(f"cannot run Google Play public-claims validator: {error}")
if public_claims_check.returncode != 0:
    detail = public_claims_check.stderr.strip() or public_claims_check.stdout.strip()
    fail(f"Google Play public-claims validation failed: {detail or 'unknown error'}")

legacy_icon_webp = sorted(
    ROOT.glob("app/src/main/res/mipmap-*/ic_launcher*.webp")
)
if legacy_icon_webp:
    fail(
        "legacy launcher template WebP resources must be removed: "
        + ", ".join(path.relative_to(ROOT).as_posix() for path in legacy_icon_webp)
    )
try:
    legacy_icon_check = subprocess.run(
        ["java", str(ROOT / "scripts/GenerateAndroidLegacyIcons.java"), "--check"],
        cwd=ROOT,
        capture_output=True,
        check=False,
        text=True,
        timeout=30,
    )
except (OSError, subprocess.TimeoutExpired) as error:
    fail(f"cannot validate Android legacy launcher resources: {error}")
if legacy_icon_check.returncode != 0:
    detail = legacy_icon_check.stderr.strip() or legacy_icon_check.stdout.strip()
    fail(f"Android legacy launcher resource validation failed: {detail or 'unknown error'}")

print(f"Repository checks passed for {len(repository_paths)} source paths.")
