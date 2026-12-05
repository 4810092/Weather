package uz.ganikhodjaev.weather.shared

import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIModalPresentationPopover
import platform.UIKit.UIUserInterfaceIdiom
import platform.UIKit.UIUserInterfaceIdiomPad
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController

internal actual fun shareText(platformContext: PlatformContext, text: String) {
    val controller = UIActivityViewController(
        activityItems = listOf(text),
        applicationActivities = null
    )
    val presenter = activeIosWindow()?.rootViewController ?: return
    configureSharePresentation(controller, presenter)
    presenter.presentViewController(controller, animated = true, completion = null)
}

@OptIn(ExperimentalForeignApi::class)
internal fun configureSharePresentation(
    controller: UIViewController,
    presenter: UIViewController,
    idiom: UIUserInterfaceIdiom = presenter.traitCollection.userInterfaceIdiom
) {
    if (idiom != UIUserInterfaceIdiomPad) return
    controller.modalPresentationStyle = UIModalPresentationPopover
    val sourceView = presenter.view
    controller.popoverPresentationController?.apply {
        this.sourceView = sourceView
        sourceRect = sourceView.bounds
    }
}
