package com.example

import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale

fun String.toArabicNumbers(): String {
    val arabicChars = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    val result = StringBuilder()
    for (ch in this) {
        if (ch in '0'..'9') {
            result.append(arabicChars[ch - '0'])
        } else {
            result.append(ch)
        }
    }
    return result.toString()
}

private val emojiRegex = Regex("[\uD83C\uDF00-\uD83D\uDFFF\uD83E\uDD00-\uD83E\uDFFF\u2000-\u32FF]")

fun String.cleanEmojis(isMuharram: Boolean = false): String {
    if (this.isEmpty()) return ""
    return this.replace(emojiRegex, "")
}

fun String.translateEnglishMonthsToArabic(): String {
    if (this.isEmpty()) return ""
    val months = mapOf(
        "January" to "يناير", "February" to "فبراير", "March" to "مارس",
        "April" to "أبريل", "May" to "مايو", "June" to "يونيو",
        "July" to "يوليو", "August" to "أغسطس", "September" to "سبتمبر",
        "October" to "أكتوبر", "November" to "نوفمبر", "December" to "ديسمبر"
    )
    var result = this
    months.forEach { (en, ar) ->
        if (result.contains(en, ignoreCase = true)) {
            result = result.replace(en, ar, ignoreCase = true)
        }
    }
    return result
}

fun formatGregorianToYMD(dateStr: String): String {
    return dateStr
}

fun Modifier.sacredGlass(
    enabled: Boolean = true,
    blurIntensity: Dp = 12.dp, 
    alpha: Float = 0.06f,
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    shape: Shape = RoundedCornerShape(16.dp)
): Modifier = composed {
    if (!enabled || Build.VERSION.SDK_INT < 33) {
        return@composed this
            .background(Color.White.copy(alpha = alpha), shape)
            .border(0.5.dp, borderColor, shape)
    }

    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current

    val shaderString = remember {
        try {
            val inputStream = context.resources.openRawResource(com.example.R.raw.liquidglass_effect)
            inputStream.bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            ""
        }
    }

    if (shaderString.isEmpty()) {
        return@composed this
            .background(Color.White.copy(alpha = alpha), shape)
            .border(0.5.dp, borderColor, shape)
    }

    val runtimeShader = remember(shaderString) { RuntimeShader(shaderString) }
    val renderNode = remember { RenderNode("LiquidGlassCompose") }
    var positionInWindow by remember { mutableStateOf(Offset.Zero) }
    var sizePx by remember { mutableStateOf(Size.Zero) }

    val cornerRadiusPx = remember(shape, density) {
        16f * density.density
    }
    
    val refractionHeight = remember(density) { 20f * density.density }
    val refractionAmount = remember(density) { -70f * density.density }
    val blurRadius = remember(blurIntensity, density) { blurIntensity.value * density.density }

    var isRecording by remember { mutableStateOf(false) }

    DisposableEffect(view) {
        val observer = view.viewTreeObserver
        val listener = ViewTreeObserver.OnPreDrawListener {
            if (positionInWindow != Offset.Zero && sizePx != Size.Zero && !isRecording) {
                val rootView = view.rootView
                val w = rootView.width
                val h = rootView.height
                if (w > 0 && h > 0) {
                    try {
                        isRecording = true
                        renderNode.setPosition(0, 0, sizePx.width.toInt(), sizePx.height.toInt())
                        val canvas = renderNode.beginRecording(w, h)
                        val rootLocation = IntArray(2)
                        rootView.getLocationInWindow(rootLocation)
                        canvas.translate(
                            -(positionInWindow.x - rootLocation[0]), 
                            -(positionInWindow.y - rootLocation[1])
                        )
                        rootView.draw(canvas)
                        renderNode.endRecording()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        isRecording = false
                    }
                }
            }
            true
        }
        observer.addOnPreDrawListener(listener)
        onDispose {
            if (observer.isAlive) {
                observer.removeOnPreDrawListener(listener)
            } else {
                view.viewTreeObserver.removeOnPreDrawListener(listener)
            }
        }
    }

    this
        .onGloballyPositioned { coords ->
            positionInWindow = coords.positionInWindow()
            sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
        }
        .drawBehind {
            if (positionInWindow == Offset.Zero || sizePx == Size.Zero || isRecording || renderNode.hasDisplayList() == false) return@drawBehind

            // Update Shader Uniforms
            runtimeShader.setFloatUniform("size", sizePx.width, sizePx.height)
            runtimeShader.setFloatUniform("offset", 0f, 0f)
            runtimeShader.setFloatUniform("cornerRadii", cornerRadiusPx, cornerRadiusPx, cornerRadiusPx, cornerRadiusPx)
            runtimeShader.setFloatUniform("refractionHeight", refractionHeight)
            runtimeShader.setFloatUniform("refractionAmount", refractionAmount)
            runtimeShader.setFloatUniform("depthEffect", 0.3f)
            runtimeShader.setFloatUniform("chromaticAberration", 0.5f)
            runtimeShader.setFloatUniform("contrast", 0f)
            runtimeShader.setFloatUniform("whitePoint", 0f)
            runtimeShader.setFloatUniform("chromaMultiplier", 1f)
            runtimeShader.setFloatUniform("tintColor", 1f, 1f, 1f)
            runtimeShader.setFloatUniform("tintAlpha", alpha)

            val shaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader, "content")
            val finalEffect = if (blurRadius > 0.01f) {
                val blurEffect = RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP)
                RenderEffect.createChainEffect(shaderEffect, blurEffect)
            } else {
                shaderEffect
            }
            
            renderNode.setRenderEffect(finalEffect)

            drawContext.canvas.nativeCanvas.drawRenderNode(renderNode)
        }
        .border(0.5.dp, borderColor, shape) // We still want the border
}
