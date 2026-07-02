import re

def rewrite_quote_overlay():
    path = "app/src/main/java/com/example/ui/QuoteDetailOverlay.kt"
    with open(path, 'r') as f:
        content = f.read()

    # Find the import
    content = content.replace("import com.example.sacredGlass", "import com.example.ui.LiquidGlassBox")
    
    # Replace the Card
    old_card = """            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(16.dp)
                    .clickable(enabled = false) {}
                    .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.12f, blurIntensity = 20.dp, shape = RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isGlassModeEnabled) Color.Transparent else if (isDarkMode) Color(0xFF1C1C1E) else Color.White
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, goldColor.copy(alpha = 0.3f))
            ) {"""
    
    new_card = """            LiquidGlassBox(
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
                ) {"""
    
    if old_card in content:
        content = content.replace(old_card, new_card)
        
        # We need to add one more closing brace for LiquidGlassBox
        # The Card's closing brace is `            }` followed by `        }` for AnimatedVisibility
        # Let's replace:
        old_close = """                )
            }
        }
    }
}"""
        new_close = """                )
            }
            }
        }
    }
}"""
        content = content.replace(old_close, new_close)
        
        with open(path, 'w') as f:
            f.write(content)
        print("Updated QuoteDetailOverlay")
    else:
        print("Could not find old_card in QuoteDetailOverlay")

rewrite_quote_overlay()
