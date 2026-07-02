import os
import re

def revert_fonts(filepath):
    with open(filepath, 'r') as f:
        content = f.read()

    pattern1 = r"val amiriFontFamily = remember \{ androidx\.compose\.ui\.text\.font\.FontFamily\(androidx\.compose\.ui\.text\.font\.Font\(R\.font\.amiri_regular\)\) \}"
    
    replacement1 = """val amiriFontFamily = remember {
        try {
            val tf = androidx.core.content.res.ResourcesCompat.getFont(context, R.font.amiri_regular)
            if (tf != null) {
                androidx.compose.ui.text.font.FontFamily(tf)
            } else {
                androidx.compose.ui.text.font.FontFamily.Serif
            }
        } catch (e: Throwable) {
            androidx.compose.ui.text.font.FontFamily.Serif
        }
    }"""
    
    if re.search(pattern1, content):
        content = re.sub(pattern1, replacement1, content)
        with open(filepath, 'w') as f:
            f.write(content)
        print(f"Reverted fonts in {filepath}")
    else:
        print(f"Could not find amiriFontFamily in {filepath}")

revert_fonts("app/src/main/java/com/example/MainActivity.kt")
revert_fonts("app/src/main/java/com/example/ui/SanctuaryTabContent.kt")
