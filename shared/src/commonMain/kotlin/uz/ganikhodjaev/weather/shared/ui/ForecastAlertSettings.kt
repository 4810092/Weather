package uz.ganikhodjaev.weather.shared.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uz.ganikhodjaev.weather.shared.PlatformContext
import uz.ganikhodjaev.weather.shared.alerts.ForecastAlert
import uz.ganikhodjaev.weather.shared.alerts.alertDelivery
import uz.ganikhodjaev.weather.shared.alerts.label
import uz.ganikhodjaev.weather.shared.alerts.rememberAlertPermission
import uz.ganikhodjaev.weather.shared.resources.*

@Composable
internal fun ForecastAlertSettings(context: PlatformContext, onChange: () -> Unit) {
    val store = remember(context) { alertDelivery(context) }
    var active by remember(store) { mutableStateOf(ForecastAlert.entries.filter(store::enabled)) }
    var pending by remember { mutableStateOf<ForecastAlert?>(null) }
    var denied by remember { mutableStateOf(false) }
    fun toggle(kind: ForecastAlert, enable: Boolean) {
        store.enable(kind, enable)
        if (!enable) store.replace(kind, null)
        active = ForecastAlert.entries.filter(store::enabled)
        onChange()
    }
    val requestPermission = rememberAlertPermission(context) { granted ->
        denied = !granted
        if (granted) pending?.let { toggle(it, true) }
        pending = null
    }
    Column(
        Modifier.fillMaxWidth()
            .nimboGlass(shape = RoundedCornerShape(NimboLayout.CardRadius))
            .padding(18.dp)
    ) {
        Text(stringResource(Res.string.alerts_title), fontWeight = FontWeight.SemiBold)
        Text(
            stringResource(Res.string.alerts_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        ForecastAlert.entries.forEach { kind ->
            val checked = kind in active
            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("alert-${kind.name}")
                    .toggleable(checked, enabled = pending == null, role = Role.Switch) { enable ->
                        if (enable) {
                            pending = kind
                            requestPermission()
                        } else {
                            toggle(kind, false)
                        }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(kind.label),
                    modifier = Modifier.weight(1f).padding(end = 12.dp)
                )
                Switch(checked = checked, onCheckedChange = null, enabled = pending == null)
            }
        }
        if (denied) {
            Text(
                stringResource(Res.string.alerts_denied),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
