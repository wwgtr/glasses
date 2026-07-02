package com.example.ui

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.qmdeve.liquidglass.widget.LiquidGlassView

@Composable
fun LiquidGlassBox(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    blurIntensity: Dp = 12.dp,
    alpha: Float = 0.06f,
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    shape: Shape = RoundedCornerShape(16.dp),
    cornerRadius: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        if (enabled && android.os.Build.VERSION.SDK_INT >= 33) {
            val rootView = LocalView.current.rootView as ViewGroup
            val density = LocalDensity.current
            
            AndroidView(
                modifier = Modifier.matchParentSize(),
                factory = { context ->
                    LiquidGlassView(context).apply {
                        bind(rootView)
                        setDraggableEnabled(false)
                        setElasticEnabled(false)
                        setTouchEffectEnabled(false)
                        
                        setCornerRadius(with(density) { cornerRadius.toPx() })
                        setRefractionHeight(with(density) { 20.dp.toPx() })
                        setRefractionOffset(with(density) { -70.dp.toPx() })
                        setBlurRadius(with(density) { blurIntensity.toPx() })
                        setDispersion(0.5f)
                        setTintAlpha(alpha)
                        setTintColorRed(1f)
                        setTintColorGreen(1f)
                        setTintColorBlue(1f)
                    }
                },
                update = { view ->
                    view.setBlurRadius(with(density) { blurIntensity.toPx() })
                    view.setTintAlpha(alpha)
                    view.setCornerRadius(with(density) { cornerRadius.toPx() })
                }
            )
            // Add border on top
            Box(modifier = Modifier.matchParentSize().border(0.5.dp, borderColor, shape))
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.White.copy(alpha = alpha), shape)
                    .border(0.5.dp, borderColor, shape)
            )
        }
        
        // Render content over the glass
        content()
    }
}
