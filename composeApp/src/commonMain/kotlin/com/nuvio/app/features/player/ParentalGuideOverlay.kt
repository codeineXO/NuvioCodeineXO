package com.nuvio.app.features.player

import com.nuvio.app.core.ui.frostedGlassSecondaryContentColor

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val ParentalGuideRowHeight = 27.dp
private val ParentalGuideRowGap = 3.dp

private fun ParentalSeverityLevel.barColor(): Color = when (this) {
    ParentalSeverityLevel.Severe -> Color(0xFFFF6B5E)
    ParentalSeverityLevel.Moderate -> Color(0xFFFACC15)
    ParentalSeverityLevel.Mild -> Color(0xFF4ADE80)
    ParentalSeverityLevel.Unknown -> Color.White.copy(alpha = 0.5f)
}

@Composable
internal fun ParentalGuideOverlay(
    warnings: List<ParentalWarning>,
    isVisible: Boolean,
    onAnimationComplete: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(start = 32.dp, top = 24.dp),
) {
    if (warnings.isEmpty()) return

    val count = warnings.size
    val totalLineHeight = (ParentalGuideRowHeight.value * count) +
        (ParentalGuideRowGap.value * (count - 1))

    val containerAlpha = remember { Animatable(0f) }
    val lineHeightFraction = remember { Animatable(0f) }
    val itemAlphas = remember(count) { List(count) { Animatable(0f) } }
    var animating by remember { mutableStateOf(false) }

    LaunchedEffect(isVisible) {
        if (isVisible && !animating) {
            animating = true

            containerAlpha.animateTo(1f, tween(300))
            lineHeightFraction.animateTo(1f, tween(400, easing = FastOutSlowInEasing))

            for (i in 0 until count) {
                delay(80)
                itemAlphas[i].animateTo(1f, tween(200))
            }

            delay(5000)

            for (i in (count - 1) downTo 0) {
                delay(60)
                itemAlphas[i].animateTo(0f, tween(150))
            }

            delay(100)
            lineHeightFraction.animateTo(0f, tween(300, easing = FastOutSlowInEasing))

            delay(200)
            containerAlpha.animateTo(0f, tween(200))

            animating = false
            onAnimationComplete()
        } else if (!isVisible && animating) {
            for (i in (count - 1) downTo 0) {
                itemAlphas[i].snapTo(0f)
            }
            lineHeightFraction.snapTo(0f)
            containerAlpha.snapTo(0f)
            animating = false
            onAnimationComplete()
        }
    }

    if (containerAlpha.value <= 0f) return

    Row(
        modifier = modifier
            .alpha(containerAlpha.value)
            .padding(contentPadding),
        verticalAlignment = Alignment.Top,
    ) {
        val revealedHeight = totalLineHeight * lineHeightFraction.value
        Column(verticalArrangement = Arrangement.spacedBy(ParentalGuideRowGap)) {
            warnings.forEachIndexed { index, warning ->
                val segmentTop = index * (ParentalGuideRowHeight.value + ParentalGuideRowGap.value)
                val segmentHeight = (revealedHeight - segmentTop)
                    .coerceIn(0f, ParentalGuideRowHeight.value)
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(segmentHeight.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(warning.level.barColor()),
                )
            }
        }

        Column(
            modifier = Modifier.padding(start = 15.dp),
            verticalArrangement = Arrangement.spacedBy(ParentalGuideRowGap),
        ) {
            warnings.forEachIndexed { index, warning ->
                Row(
                    modifier = Modifier
                        .height(ParentalGuideRowHeight)
                        .alpha(itemAlphas.getOrNull(index)?.value ?: 0f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = warning.label,
                        fontSize = 16.5.sp,
                        color = frostedGlassSecondaryContentColor(Color.White.copy(alpha = 0.85f)),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = " · ",
                        fontSize = 16.5.sp,
                        color = Color.White.copy(alpha = 0.4f),
                    )
                    Text(
                        text = warning.severity,
                        fontSize = 16.5.sp,
                        color = frostedGlassSecondaryContentColor(Color.White.copy(alpha = 0.5f)),
                    )
                }
            }
        }
    }
}
