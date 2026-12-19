package com.mansibit.hafezi.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import kotlin.math.hypot
import kotlin.math.max

/** A theme change that spreads outward from [origin] (window coordinates). Unspecified means screen centre. */
class ThemeRevealState(val origin: Offset, val toDark: Boolean)

/**
 * Theme switch effect. The app already shows the new theme; the picture of the old screen is kept
 * and shown only outside a circle that grows from [state].origin. So the new theme spreads outward
 * while every text and item stays visible during the change.
 */
@Composable
fun Modifier.themeReveal(state: ThemeRevealState?, onFinished: () -> Unit): Modifier {
    val layer = rememberGraphicsLayer()
    val progress = remember { Animatable(0f) }

    LaunchedEffect(state) {
        if (state != null) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 700, easing = FastOutSlowInEasing))
            onFinished()
        }
    }

    return this.drawWithContent {
        if (state == null) {
            // Normal drawing: keep a picture of the current screen for the next switch.
            layer.record { this@drawWithContent.drawContent() }
            drawContent()
        } else {
            drawContent()
            val origin = if (state.origin == Offset.Unspecified) size.center else state.origin
            val farX = max(origin.x, size.width - origin.x)
            val farY = max(origin.y, size.height - origin.y)
            val radius = progress.value * hypot(farX, farY)
            // Old picture outside the growing circle; the circle shows the new theme.
            clipPath(Path().apply { addOval(Rect(origin, radius)) }, clipOp = ClipOp.Difference) {
                drawLayer(layer)
            }
        }
    }
}
