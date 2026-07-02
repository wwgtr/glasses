import os

def fix_fonts(filepath):
    with open(filepath, 'r') as f:
        content = f.read()

    # Find the amiriFontFamily init block and replace it
    import re
    
    # Let's replace the whole amiriFontFamily = remember { ... } with just val amiriFontFamily = FontFamily(androidx.compose.ui.text.font.Font(R.font.amiri_regular))
    # Or maybe it's better to keep it in remember so it doesn't recreate, but Font() is cheap.
    
    pattern1 = r"val amiriFontFamily = remember \{[\s\S]*?catch \(e: Throwable\) \{[\s\S]*?\}[\s\S]*?\}"
    
    replacement1 = """val amiriFontFamily = remember { androidx.compose.ui.text.font.FontFamily(androidx.compose.ui.text.font.Font(R.font.amiri_regular)) }"""
    
    if re.search(pattern1, content):
        content = re.sub(pattern1, replacement1, content)
        with open(filepath, 'w') as f:
            f.write(content)
        print(f"Fixed fonts in {filepath}")
    else:
        print(f"Could not find amiriFontFamily in {filepath}")

fix_fonts("app/src/main/java/com/example/MainActivity.kt")
fix_fonts("app/src/main/java/com/example/ui/SanctuaryTabContent.kt")
