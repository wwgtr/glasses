package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.LiquidGlassBox
import androidx.compose.ui.unit.sp

@Composable
fun QuoteDetailOverlay(
    quote: String,
    isOpen: Boolean,
    onDismiss: () -> Unit,
    fontFamily: FontFamily,
    goldColor: Color,
    isDarkMode: Boolean,
    isGlassModeEnabled: Boolean = false
) {
    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassBox(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(16.dp),
                enabled = isGlassModeEnabled,
                alpha = 0.12f,
                blurIntensity = 20.dp,
                cornerRadius = 24.dp,
                shape = RoundedCornerShape(24.dp),
                borderColor = goldColor.copy(alpha = 0.3f)
            ) {
                Card(
                    modifier = Modifier.clickable(enabled = false) {},
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isGlassModeEnabled) Color.Transparent else if (isDarkMode) Color(0xFF1C1C1E) else Color.White
                    ),
                    border = null
                ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = goldColor)
                        }
                    }

                    Text(
                        text = "﴿ حكمة الإمام علي ؏ ﴾",
                        fontFamily = fontFamily,
                        fontSize = 18.sp,
                        color = goldColor,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = quote,
                        fontFamily = fontFamily,
                        fontSize = 20.sp,
                        color = if (isDarkMode) Color.White else Color.Black,
                        textAlign = TextAlign.Center,
                        lineHeight = 32.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}
}
