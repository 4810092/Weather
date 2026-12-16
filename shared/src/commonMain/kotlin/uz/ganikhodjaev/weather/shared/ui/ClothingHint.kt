package uz.ganikhodjaev.weather.shared.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uz.ganikhodjaev.weather.shared.domain.ClothingAdvice
import uz.ganikhodjaev.weather.shared.domain.Outfit
import uz.ganikhodjaev.weather.shared.resources.*

@Composable
internal fun ClothingHint(advice: ClothingAdvice) {
    val title = stringResource(Res.string.clothing_title)
    val outfit = stringResource(
        when (advice.outfit) {
            Outfit.WinterCoat -> Res.string.clothing_winter_coat
            Outfit.WarmJacket -> Res.string.clothing_warm_jacket
            Outfit.LightJacket -> Res.string.clothing_light_jacket
            Outfit.LightLayers -> Res.string.clothing_light_layers
            Outfit.BreathableClothes -> Res.string.clothing_breathable
        }
    )
    val shoes = if (advice.waterproofShoes) stringResource(Res.string.clothing_wet) else null
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(title) }
            append(" ")
            append(outfit)
            if (shoes != null) {
                append(" ")
                append(shoes)
            }
        },
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(top = 12.dp).testTag("clothing-advice")
    )
}
