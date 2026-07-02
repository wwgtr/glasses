package com.example

import android.content.Context
import android.net.Uri
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun ImageExportSection(
    context: Context,
    quoteTextVal: String,
    selectedFontFamily: FontFamily,
    goldColor: Color,
    selectedExportBgIndex: Int,
    onSelectedExportBgIndexChange: (Int) -> Unit,
    selectedExportSizeIndex: Int,
    onSelectedExportSizeIndexChange: (Int) -> Unit,
    customExportBgUri: String?,
    onPickImage: () -> Unit,
    selectedImageFilterIndex: Int,
    onSelectedImageFilterIndexChange: (Int) -> Unit,
    selectedImageEffectIndex: Int,
    onSelectedImageEffectIndexChange: (Int) -> Unit,
    exportTextFontSizeFactor: Float,
    onExportTextFontSizeFactorChange: (Float) -> Unit,
    exportTextColorIndex: Int,
    onExportTextColorIndexChange: (Int) -> Unit,
    exportTextShadowEnabled: Boolean,
    onExportTextShadowEnabledChange: (Boolean) -> Unit,
    exportWatermarkEnabled: Boolean,
    onExportWatermarkEnabledChange: (Boolean) -> Unit,
    exportFrameStyleIndex: Int,
    onExportFrameStyleIndexChange: (Int) -> Unit,
    selectedResolutionIndex: Int,
    onDismiss: () -> Unit,
    hijriDateStr: String = "",
    gregorianDateStr: String = ""
) {
    var exportBlurEnabled by remember { mutableStateOf(false) }
    var exportBlurIntensity by remember { mutableStateOf(10f) }
    var exportHijriDateEnabled by remember { mutableStateOf(false) }
    var exportGregorianDateEnabled by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        //  REALTIME PREVIEW WIDGET 
        val previewBitmap = remember(
            quoteTextVal,
            selectedImageFilterIndex,
            selectedExportSizeIndex,
            customExportBgUri,
            selectedImageEffectIndex,
            exportTextFontSizeFactor,
            exportTextColorIndex,
            exportTextShadowEnabled,
            exportWatermarkEnabled,
            exportFrameStyleIndex,
            selectedResolutionIndex,
            exportHijriDateEnabled,
            exportGregorianDateEnabled
        ) {
            try {
                renderQuoteBitmap(
                    context = context,
                    quoteText = quoteTextVal,
                    bgIndex = selectedImageFilterIndex,
                    highRes4k = false,
                    customBgUriString = customExportBgUri,
                    manualSizeIndex = selectedExportSizeIndex,
                    isBlurEnabled = false,
                    effectStyleIndex = selectedImageEffectIndex,
                    fontSizeFactor = exportTextFontSizeFactor,
                    textColorIndex = exportTextColorIndex,
                    shadowEnabled = exportTextShadowEnabled,
                    watermarkEnabled = exportWatermarkEnabled,
                    frameStyleIndex = exportFrameStyleIndex,
                    resolutionIndex = 0, // Low resolution for ultra-fast rendering!
                    showExportHijriDate = exportHijriDateEnabled,
                    showExportGregorianDate = exportGregorianDateEnabled,
                    hijriDateStr = hijriDateStr,
                    gregorianDateStr = gregorianDateStr
                )
            } catch (e: Exception) {
                null
            }
        }

        if (previewBitmap != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = "معاينة حية للمنشور:",
                    fontFamily = selectedFontFamily,
                    fontSize = 11.sp,
                    color = goldColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                
                Box(
                    modifier = Modifier
                        .height(200.dp)
                        .aspectRatio(
                            when (selectedExportSizeIndex) {
                                0 -> 1f          // 1:1
                                1 -> 9f / 16f    // 9:16
                                2 -> 16f / 9f    // 16:9
                                else -> 1f       // 4k
                            }
                        )
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, goldColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .background(Color.Black)
                ) {
                    androidx.compose.foundation.Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "معاينة الصورة",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Manual dimensions selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "قياس وأبعاد الصورة المصدرة:",
                fontFamily = selectedFontFamily,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val sizesPresets = listOf("مربع (1:1)", "ستوري (9:16)", "محور (16:9)", "فائق الجودة (4K)")
                sizesPresets.forEachIndexed { idx, name ->
                    val isSelectedPreset = selectedExportSizeIndex == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelectedPreset) goldColor else Color(0xFF22222B))
                            .clickable { onSelectedExportSizeIndexChange(idx) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = name,
                            fontFamily = selectedFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelectedPreset) Color.Black else Color.White
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

        Text(
            text = "اختر الخلفية (تدرجات مدمجة أو صورة مخصصة):",
            fontFamily = selectedFontFamily,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Right,
            lineHeight = 16.sp,
            modifier = Modifier.fillMaxWidth()
        )

        // Gradients circles & Local background select button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val gradients = listOf(
                listOf(0xFF0F1012, 0xFF1C1C20),
                listOf(0xFF031C0E, 0xFF0B4225),
                listOf(0xFF0C0516, 0xFF210D3D),
                listOf(0xFF1B0205, 0xFF3F0A15),
                listOf(0xFF050A12, 0xFF122336)
            )

            // Solid/gradients circles
            gradients.forEachIndexed { index, gradColors ->
                val isSelected = selectedExportBgIndex == index
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(gradColors[0]), Color(gradColors[1]))
                            )
                        )
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) goldColor else Color.White.copy(alpha = 0.15f),
                            shape = CircleShape
                        )
                        .clickable { onSelectedExportBgIndexChange(index) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = goldColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Local custom background choosing launcher capsule
            val isCustomBgSelected = selectedExportBgIndex == -2
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isCustomBgSelected) goldColor else Color(0xFF22222B))
                    .border(
                        width = 1.dp,
                        color = if (isCustomBgSelected) Color.Transparent else Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50)
                    )
                    .clickable {
                        onSelectedExportBgIndexChange(-2)
                        onPickImage()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add image background",
                        tint = if (isCustomBgSelected) Color.Black else goldColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (customExportBgUri != null) "صورة محملة" else "صورة بالهاتف",
                        fontFamily = selectedFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCustomBgSelected) Color.Black else Color.White
                    )
                }
            }
        }

        // Display loaded image options & blur controllers
        if (selectedExportBgIndex == -2) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF22222B))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onPickImage() },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, goldColor.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = goldColor),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("تغيير الصورة", fontFamily = selectedFontFamily, fontSize = 9.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "تفعيل تأثير الطمس:",
                            fontFamily = selectedFontFamily,
                            fontSize = 11.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(
                            checked = exportBlurEnabled,
                            onCheckedChange = { exportBlurEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = goldColor
                            ),
                            modifier = Modifier.scale(0.8f)
                        )
                    }
                }

                if (exportBlurEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "قوة الطمس (التمويه):",
                                fontFamily = selectedFontFamily,
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "${exportBlurIntensity.toInt()}",
                                fontFamily = selectedFontFamily,
                                fontSize = 9.sp,
                                color = goldColor
                            )
                        }
                        Slider(
                            value = exportBlurIntensity,
                            onValueChange = { exportBlurIntensity = it },
                            valueRange = 1f..25f,
                            colors = SliderDefaults.colors(
                                thumbColor = goldColor,
                                activeTrackColor = goldColor,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            )
                        )
                    }
                }
            }
        }

        // Transparent PNG choice
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (selectedExportBgIndex == -1) goldColor.copy(alpha = 0.15f) else Color(0xFF22222B))
                .border(
                    width = 1.dp,
                    color = if (selectedExportBgIndex == -1) goldColor else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable { onSelectedExportBgIndexChange(-1) }
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = "Transparent Mode",
                    tint = goldColor,
                    modifier = Modifier.size(16.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "وضع مخطوطة PNG شفافة (دقة عالية)",
                        fontFamily = selectedFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "تصدير الحكمة كملف شفاف مدمج للمصممين",
                        fontFamily = selectedFontFamily,
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
                if (selectedExportBgIndex == -1) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = goldColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

        // --- 15 IMAGE EFFECTS / FILTERS BAR ---
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "تأثير وفلتر الصورة المصدرة (١٥ تأثيراً روحانياً متكاملاً):",
                fontFamily = selectedFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = goldColor,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right
            )
            
            val imageEffectsList = listOf(
                "بدون تأثير", "الصبغة الكلاسيكية", "الغروب الدافئ", "الليل الملكي", "ضباب الصحراء",
                "الأحادي الكوفي", "شروق الفجر", "المحراب الأخضر", "نقش الأرابيسك", "النجوم الثمانية",
                "الظلال المذهبة", "الوهج الروحاني", "التحفة القديمة", "البريق الفيروزي", "الهالة النورانية",
                "النقش الدمشقي"
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                imageEffectsList.forEachIndexed { idx, filterName ->
                    val isSelectedFilter = selectedImageEffectIndex == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelectedFilter) goldColor else Color(0xFF22222B))
                            .border(1.dp, goldColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .clickable { onSelectedImageEffectIndexChange(idx) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${idx}. $filterName",
                            fontFamily = selectedFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelectedFilter) Color.Black else Color.White
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

        // --- PERSONALIZATION / TEXT & WATERMARK OPTIONS ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF22222B))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "تخصيص نصوص وألوان الاقتباس المعرّف:",
                fontFamily = selectedFontFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = goldColor
            )

            // 1. Size Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "حجم خط النص:",
                    fontFamily = selectedFontFamily,
                    fontSize = 9.5.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = "%${(exportTextFontSizeFactor * 100).toInt()}",
                    fontFamily = selectedFontFamily,
                    fontSize = 10.sp,
                    color = goldColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = exportTextFontSizeFactor,
                onValueChange = { onExportTextFontSizeFactorChange(it) },
                valueRange = 0.8f..1.5f,
                colors = SliderDefaults.colors(
                    thumbColor = goldColor,
                    activeTrackColor = goldColor,
                    inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                ),
                modifier = Modifier.height(24.dp)
            )

            // 2. Color Choice Row
            Text(
                text = "لون خط النص المصدر:",
                fontFamily = selectedFontFamily,
                fontSize = 9.5.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val textColorsName = listOf("كريمي", "أبيض ناصع", "ذهبي برّاق", "فيروزي دافئ", "وردي ناعم")
                textColorsName.forEachIndexed { idx, colName ->
                    val isSelectedCol = exportTextColorIndex == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelectedCol) goldColor else Color(0xFF14141A))
                            .clickable { onExportTextColorIndexChange(idx) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = colName,
                            fontFamily = selectedFontFamily,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelectedCol) Color.Black else Color.White
                        )
                    }
                }
            }

            // 3. Shadow & Rights Switch Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ظل وتوهج النص:",
                        fontFamily = selectedFontFamily,
                        fontSize = 9.5.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = exportTextShadowEnabled,
                        onCheckedChange = { onExportTextShadowEnabledChange(it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = goldColor, checkedThumbColor = Color.Black),
                        modifier = Modifier.scale(0.7f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "شعار حقوق المطور:",
                        fontFamily = selectedFontFamily,
                        fontSize = 9.5.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = exportWatermarkEnabled,
                        onCheckedChange = { onExportWatermarkEnabledChange(it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = goldColor, checkedThumbColor = Color.Black),
                        modifier = Modifier.scale(0.7f)
                    )
                }
            }

            // 3.5. Dates Switches Row (Custom Islamic & English Dates on Exported Images/Videos)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "إدراج التاريخ الهجري:",
                        fontFamily = selectedFontFamily,
                        fontSize = 9.5.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = exportHijriDateEnabled,
                        onCheckedChange = { exportHijriDateEnabled = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = goldColor, checkedThumbColor = Color.Black),
                        modifier = Modifier.scale(0.7f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "إدراج التاريخ الميلادي:",
                        fontFamily = selectedFontFamily,
                        fontSize = 9.5.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = exportGregorianDateEnabled,
                        onCheckedChange = { exportGregorianDateEnabled = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = goldColor, checkedThumbColor = Color.Black),
                        modifier = Modifier.scale(0.7f)
                    )
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

        // --- FRAME STYLE CHOICE ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF22222B))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "سياق وإطار الصورة (مؤطرة للمصممين المحترفين):",
                fontFamily = selectedFontFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = goldColor
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val framesName = listOf("إطار مزدوج", "إطار أنيق", "قوس إسلامي", "بدون إطار")
                framesName.forEachIndexed { idx, frameName ->
                    val isSelectedFrame = exportFrameStyleIndex == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelectedFrame) goldColor else Color(0xFF14141A))
                            .clickable { onExportFrameStyleIndexChange(idx) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = frameName,
                            fontFamily = selectedFontFamily,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelectedFrame) Color.Black else Color.White
                        )
                    }
                }
            }
        }

        // Add 50 Image filters list (Image Tab)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "فلاتر الصور الدقيقة (اختر من بين ٥٠ فلتراً ملوناً):",
                fontFamily = selectedFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = goldColor,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filterPresets = listOf(
                    "طبيعي الأصلي", "شفق الكوفة", "نور الهداية", "سحر الفجر", "وهج النيون",
                    "عقيق أحمر", "درع الفولاذ", "زمرد ريحاني", "رمادي دافئ", "أصفر عتيق",
                    "سينمائي كلاسيك", "أزرق البحار", "شمس برتقالية", "نفس البنفسج", "وردي ناعم",
                    "روحانية السحر", "تدرج الكوثر", "خضرة الفردوس", "سواد هيب بوي", "زهر زيتي",
                    "تراث قديم", "صيفي ناصع", "شتاء فلكي", "محراب النور", "شمعة دافئة",
                    "ضباب حالم", "رمل الصحراء", "ضوء سماوي", "سحاب داكن", "ذهب نقي",
                    "روبي قرمزي", "عسلي ساحر", "فحم ملكي", "بحر غامض", "ياقوت وردي",
                    "أورورا باردة", "شفق حزين", "وهج النجوم", "شمس الغروب", "صخور جبلية",
                    "كوفي عتيق", "مرمر ذهبي", "قبر هادئ", "مصباح منير", "خريف حالم",
                    "نسيم الشمال", "رطوبة البحر", "بلور ساطع", "جواهر خضراء", "وهج الروح"
                )
                filterPresets.forEachIndexed { index, name ->
                    val isSelected = selectedImageFilterIndex == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) goldColor else Color(0xFF22222B))
                            .clickable { onSelectedImageFilterIndexChange(index) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${index + 1}. $name",
                            fontFamily = selectedFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.Black else Color.White
                        )
                    }
                }
            }
        }

        // SAVE/SHARE IMAGE ACTION BUTTONS (Exclusively inside Image Tab!)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val is4k = selectedExportSizeIndex == 3 || selectedExportBgIndex == -1
                    exportQuoteImage(
                        context = context,
                        quoteText = quoteTextVal,
                        bgIndex = selectedExportBgIndex,
                        highRes4k = is4k,
                        actionType = "SAVE",
                        customBgUriString = customExportBgUri,
                        manualSizeIndex = selectedExportSizeIndex,
                        isBlurEnabled = exportBlurEnabled,
                        blurIntensity = exportBlurIntensity,
                        effectStyleIndex = selectedImageEffectIndex,
                        fontSizeFactor = exportTextFontSizeFactor,
                        textColorIndex = exportTextColorIndex,
                        shadowEnabled = exportTextShadowEnabled,
                        watermarkEnabled = exportWatermarkEnabled,
                        frameStyleIndex = exportFrameStyleIndex,
                        resolutionIndex = selectedResolutionIndex,
                        imageFilterIndex = selectedImageFilterIndex,
                        showExportHijriDate = exportHijriDateEnabled,
                        showExportGregorianDate = exportGregorianDateEnabled,
                        hijriDateStr = hijriDateStr,
                        gregorianDateStr = gregorianDateStr
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF30D158),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Save Icon", modifier = Modifier.size(14.dp))
                    Text(
                        text = "حفظ بالاستوديو",
                        fontFamily = selectedFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Button(
                onClick = {
                    val is4k = selectedExportSizeIndex == 3 || selectedExportBgIndex == -1
                    exportQuoteImage(
                        context = context,
                        quoteText = quoteTextVal,
                        bgIndex = selectedExportBgIndex,
                        highRes4k = is4k,
                        actionType = "SHARE",
                        customBgUriString = customExportBgUri,
                        manualSizeIndex = selectedExportSizeIndex,
                        isBlurEnabled = exportBlurEnabled,
                        blurIntensity = exportBlurIntensity,
                        effectStyleIndex = selectedImageEffectIndex,
                        fontSizeFactor = exportTextFontSizeFactor,
                        textColorIndex = exportTextColorIndex,
                        shadowEnabled = exportTextShadowEnabled,
                        watermarkEnabled = exportWatermarkEnabled,
                        frameStyleIndex = exportFrameStyleIndex,
                        resolutionIndex = selectedResolutionIndex,
                        imageFilterIndex = selectedImageFilterIndex,
                        showExportHijriDate = exportHijriDateEnabled,
                        showExportGregorianDate = exportGregorianDateEnabled,
                        hijriDateStr = hijriDateStr,
                        gregorianDateStr = gregorianDateStr
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = goldColor,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share Icon", modifier = Modifier.size(14.dp))
                    Text(
                        text = "مشاركة الصورة",
                        fontFamily = selectedFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun VideoExportSection(
    context: Context,
    quoteTextVal: String,
    selectedFontFamily: FontFamily,
    goldColor: Color,
    selectedVideoFilterIndex: Int,
    onSelectedVideoFilterIndexChange: (Int) -> Unit,
    customExportBgUri: String?,
    selectedImageEffectIndex: Int,
    exportTextFontSizeFactor: Float,
    exportTextColorIndex: Int,
    exportTextShadowEnabled: Boolean,
    exportWatermarkEnabled: Boolean,
    exportFrameStyleIndex: Int,
    selectedResolutionIndex: Int,
    onSelectedResolutionIndexChange: (Int) -> Unit,
    selectedStyleIndex: Int,
    onSelectedStyleIndexChange: (Int) -> Unit,
    customAudioUri: Uri?,
    onPickAudio: () -> Unit,
    coroutineScope: CoroutineScope,
    onDismiss: () -> Unit,
    hijriDateStr: String = "",
    gregorianDateStr: String = ""
) {
    var isVideoExporting by remember { mutableStateOf(false) }
    var videoExportProgress by remember { mutableStateOf(0f) }
    var videoExportStatus by remember { mutableStateOf("") }
    var exportHijriDateEnabled by remember { mutableStateOf(false) }
    var exportGregorianDateEnabled by remember { mutableStateOf(false) }

    // Custom Cinematic Studio States
    var isStudioConfigExpanded by remember { mutableStateOf(false) }
    var customHeaderTitle by remember { mutableStateOf("قَالَ الإمَامُ عَلِيٌّ ﴿؏﴾") }
    var customFooterChannel by remember { mutableStateOf("@TechCsl | @wwgtr") }
    var starRotationSpeedMultiplier by remember { mutableStateOf(1.0f) }
    var cinematicCameraZoomEnabled by remember { mutableStateOf(true) }
    var liveParticlesEnabled by remember { mutableStateOf(true) }
    var cinematicTextColorIndex by remember { mutableStateOf(0) }
    var cinematicTextLayoutAlignment by remember { mutableStateOf(0) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Real-time first-frame preview for Video!
        val previewBitmap = remember(
            quoteTextVal,
            selectedVideoFilterIndex,
            customExportBgUri,
            selectedImageEffectIndex,
            exportTextFontSizeFactor,
            exportTextColorIndex,
            exportTextShadowEnabled,
            exportWatermarkEnabled,
            exportFrameStyleIndex,
            exportHijriDateEnabled,
            exportGregorianDateEnabled
        ) {
            try {
                renderQuoteBitmap(
                    context = context,
                    quoteText = quoteTextVal,
                    bgIndex = selectedVideoFilterIndex,
                    highRes4k = false,
                    customBgUriString = customExportBgUri,
                    manualSizeIndex = 1, // Videos are always 9:16 portrait format
                    isBlurEnabled = false,
                    effectStyleIndex = selectedImageEffectIndex,
                    fontSizeFactor = exportTextFontSizeFactor,
                    textColorIndex = exportTextColorIndex,
                    shadowEnabled = exportTextShadowEnabled,
                    watermarkEnabled = exportWatermarkEnabled,
                    frameStyleIndex = exportFrameStyleIndex,
                    resolutionIndex = 0, // Low resolution for preview
                    showExportHijriDate = exportHijriDateEnabled,
                    showExportGregorianDate = exportGregorianDateEnabled,
                    hijriDateStr = hijriDateStr,
                    gregorianDateStr = gregorianDateStr
                )
            } catch (e: Exception) {
                null
            }
        }

        if (previewBitmap != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = "معاينة أول إطار للفيديو المتحرك:",
                    fontFamily = selectedFontFamily,
                    fontSize = 11.sp,
                    color = goldColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                
                Box(
                    modifier = Modifier
                        .height(200.dp)
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, goldColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .background(Color.Black)
                ) {
                    androidx.compose.foundation.Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "معاينة الفيديو",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // --- ISLAMIC VIDEO EXPORT OPTION BLOCK ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1F1F26))
                .border(1.dp, goldColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "تصدير حكمة اليوم كفيديو إسلامي متحرك",
                fontFamily = selectedFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = goldColor
            )

            Text(
                text = "تدرج ملكي محفوف بإطارات مذهبة ونجوم إسلامية دوارة مدموج صوتاً وفلترةً.",
                fontFamily = selectedFontFamily,
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.6f),
                lineHeight = 14.sp
            )

            // Quality and resolution options ONLY under video section
            Text(
                text = "اختر دقة وجودة تصدير الفيديو:",
                fontFamily = selectedFontFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = goldColor
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val videoResolutions = listOf("أدنى دقة (Low)", "دقة متوسطة (HD)", "دقة عالية (2K)", "أعلى جودة فائقة (4K)")
                videoResolutions.forEachIndexed { index, name ->
                    val isSelected = selectedResolutionIndex == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) goldColor else Color(0xFF14141A))
                            .border(1.dp, goldColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .clickable { onSelectedResolutionIndexChange(index) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = name,
                            fontFamily = selectedFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.Black else Color.White
                        )
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            // 50 filters for video
            Text(
                text = "اختر فلتر الفيديو الملون (٥٠ فلتراً ملوناً):",
                fontFamily = selectedFontFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = goldColor
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filterPresets = listOf(
                    "طبيعي الأصلي", "شفق الكوفة", "نور الهداية", "سحر الفجر", "وهج النيون",
                    "عقيق أحمر", "درع الفولاذ", "زمرد ريحاني", "رمادي دافئ", "أصفر عتيق",
                    "سينمائي كلاسيك", "أزرق البحار", "شمس برتقالية", "نفس البنفسج", "وردي ناعم",
                    "روحانية السحر", "تدرج الكوثر", "خضرة الفردوس", "سواد هيب بوي", "زهر زيتي",
                    "تراث قديم", "صيفي ناصع", "شتاء فلكي", "محراب النور", "شمعة دافئة",
                    "ضباب حالم", "رمل الصحراء", "ضوء سماوي", "سحاب داكن", "ذهب نقي",
                    "روبي قرمزي", "عسلي ساحر", "فحم ملكي", "بحر غامض", "ياقوت وردي",
                    "أورورا باردة", "شفق حزين", "وهج النجوم", "شمس الغروب", "صخور جبلية",
                    "كوفي عتيق", "مرمر ذهبي", "قبر هادئ", "مصباح منير", "خريف حالم",
                    "نسيم الشمال", "رطوبة البحر", "بلور ساطع", "جواهر خضراء", "وهج الروح"
                )
                filterPresets.forEachIndexed { index, name ->
                    val isSelected = selectedVideoFilterIndex == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) goldColor else Color(0xFF14141A))
                            .clickable { onSelectedVideoFilterIndexChange(index) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${index + 1}. $name",
                            fontFamily = selectedFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.Black else Color.White
                        )
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            Text(
                text = "اختر تأثير وشكل الفيديو المتحرك (٣٠ تأثيراً روحانياً متكاملاً):",
                fontFamily = selectedFontFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = goldColor
            )

            val effectsList = listOf(
                "الياقوت القرمزي", "الزمرد الرباني", "اللازورد الفلكي", "الهالة الذهبية", "الأسود الملكي",
                "الجمشت الساحر", "الفيروز العتيق", "شفق الغروب", "الذهب الوردي", "واحة السكينة",
                "البحر العميق", "ضباب المساء", "الكرز الدمشقي", "العسق السماوي", "صحراء نجد",
                "المحراب السيان", "المرمر الأخضر", "العقيق اليماني", "الكوع الذهبي", "سديم الهالة",
                "الأمواج الزرقاء", "الفحم العتيق", "سديم الفضاء", "طرس الزمرد", "لؤلؤة الفجر",
                "الياقوت التيل", "النعناع الهادئ", "الكوفي العتيق", "درع الفولاذ", "جنان الفردوس"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                effectsList.forEachIndexed { index, effectName ->
                    val isSelectedEffect = selectedStyleIndex == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelectedEffect) goldColor else Color(0xFF14141A))
                            .border(1.dp, goldColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .clickable { onSelectedStyleIndexChange(index) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${index + 1}. $effectName",
                            fontFamily = selectedFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelectedEffect) Color.Black else Color.White
                        )
                    }
                }
            }

            // Sound track chooser row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (customAudioUri != null) "حالة الصوت: تم تحميل ملف OGG" else "الحالة: بدون دمج صوتي مسبق",
                    fontFamily = selectedFontFamily,
                    fontSize = 9.sp,
                    color = if (customAudioUri != null) Color(0xFF30D158) else Color.White.copy(alpha = 0.5f)
                )

                OutlinedButton(
                    onClick = { onPickAudio() },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, goldColor.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = goldColor),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(26.dp)
                ) {
                    Text(
                        text = if (customAudioUri != null) "تغيير الملف الصوتي" else "تحميل ملف الصوت المرفق",
                        fontFamily = selectedFontFamily,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // --- Premium Canvas Studio Card ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF141416))
                    .border(1.dp, goldColor.copy(alpha = if (isStudioConfigExpanded) 0.8f else 0.2f), RoundedCornerShape(12.dp))
                    .clickable { isStudioConfigExpanded = !isStudioConfigExpanded }
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Studio",
                            tint = goldColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = " استوديو التخصيص السينمائي للستوري",
                                fontFamily = selectedFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = goldColor
                            )
                            Text(
                                text = "Premium Canvas Studio المتقدم",
                                fontFamily = selectedFontFamily,
                                fontSize = 8.sp,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }
                    Icon(
                        imageVector = if (isStudioConfigExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand",
                        tint = goldColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (isStudioConfigExpanded) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    // 1. Text alignment and Custom Title header text
                    Text(
                        text = "نص ترويسة الفيديو (العنوان العلوي):",
                        fontFamily = selectedFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    OutlinedTextField(
                        value = customHeaderTitle,
                        onValueChange = { customHeaderTitle = it },
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontFamily = selectedFontFamily,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Right
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = goldColor,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedContainerColor = Color(0xFF1F1F24),
                            unfocusedContainerColor = Color(0xFF18181C)
                        )
                    )

                    // 2. Custom Watermark/Footer Text
                    Text(
                        text = "توقيع القناة أو الحساب (Watermark):",
                        fontFamily = selectedFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    OutlinedTextField(
                        value = customFooterChannel,
                        onValueChange = { customFooterChannel = it },
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontFamily = selectedFontFamily,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Right
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = goldColor,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedContainerColor = Color(0xFF1F1F24),
                            unfocusedContainerColor = Color(0xFF18181C)
                        )
                    )

                    // 3. Text Layout alignment choices
                    Text(
                        text = "محاذاة نص الحكمة أو الشعر:",
                        fontFamily = selectedFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = goldColor
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val alignmentsList = listOf("وسطي متناسق", "يميني للقوافي", "يساري فني")
                        alignmentsList.forEachIndexed { index, name ->
                            val isSel = cinematicTextLayoutAlignment == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) goldColor else Color(0xFF1F1F24))
                                    .border(1.dp, goldColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .clickable { cinematicTextLayoutAlignment = index }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = name,
                                    fontFamily = selectedFontFamily,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.Black else Color.White
                                )
                            }
                        }
                    }

                    // 4. Accent Color Choices
                    Text(
                        text = "اختر تلوين النص السينمائي المتقدم:",
                        fontFamily = selectedFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = goldColor
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val textColorsList = listOf("كريمي عتيق", "أبيض ناصع", "ذهبي متوهج", "نعناعي روحاني", "وردي شاحب", "سماوي فلكي")
                        textColorsList.forEachIndexed { index, name ->
                            val isSel = cinematicTextColorIndex == index
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) goldColor else Color(0xFF1F1F24))
                                    .border(1.dp, goldColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .clickable { cinematicTextColorIndex = index }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = name,
                                    fontFamily = selectedFontFamily,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.Black else Color.White
                                )
                            }
                        }
                    }

                    // 5. Switches for Cinematic Zoom and Particle effects
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "تقريب سينمائي (Zoom):",
                                fontFamily = selectedFontFamily,
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Switch(
                                checked = cinematicCameraZoomEnabled,
                                onCheckedChange = { cinematicCameraZoomEnabled = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = goldColor, checkedThumbColor = Color.Black),
                                modifier = Modifier.scale(0.7f)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "غبار وجزيئات ذهبية متطايرة:",
                                fontFamily = selectedFontFamily,
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Switch(
                                checked = liveParticlesEnabled,
                                onCheckedChange = { liveParticlesEnabled = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = goldColor, checkedThumbColor = Color.Black),
                                modifier = Modifier.scale(0.7f)
                            )
                        }
                    }

                    // 6. Slider for mandala speed
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "سرعة دوران الزخارف الإسلامية والنجوم:",
                                fontFamily = selectedFontFamily,
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = when {
                                    starRotationSpeedMultiplier == 0f -> "ثابت وقور (0X)"
                                    starRotationSpeedMultiplier < 0.6f -> "بطيء هادئ (0.5X)"
                                    starRotationSpeedMultiplier < 1.3f -> "معتدل وسطي (1.0X)"
                                    else -> "سريع روحاني (2.0X)"
                                },
                                fontFamily = selectedFontFamily,
                                fontSize = 8.5.sp,
                                color = goldColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = starRotationSpeedMultiplier,
                            onValueChange = {
                                starRotationSpeedMultiplier = when {
                                    it < 0.2f -> 0f
                                    it < 0.7f -> 0.5f
                                    it < 1.5f -> 1.0f
                                    else -> 2.0f
                                }
                            },
                            valueRange = 0f..2f,
                            colors = SliderDefaults.colors(
                                thumbColor = goldColor,
                                activeTrackColor = goldColor,
                                inactiveTrackColor = Color.White.copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }

            // Selection panel for Dates in Video Export
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF22222B))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "دمج تواريخ وأعلام مع تصدير الفيديو:",
                    fontFamily = selectedFontFamily,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = goldColor
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "إدراج التاريخ الهجري:",
                            fontFamily = selectedFontFamily,
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(
                            checked = exportHijriDateEnabled,
                            onCheckedChange = { exportHijriDateEnabled = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = goldColor, checkedThumbColor = Color.Black),
                            modifier = Modifier.scale(0.7f)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "إدراج التاريخ الميلادي:",
                            fontFamily = selectedFontFamily,
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(
                            checked = exportGregorianDateEnabled,
                            onCheckedChange = { exportGregorianDateEnabled = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = goldColor, checkedThumbColor = Color.Black),
                            modifier = Modifier.scale(0.7f)
                        )
                    }
                }
            }

            if (isVideoExporting) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = videoExportProgress,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = goldColor,
                        trackColor = Color.White.copy(alpha = 0.1f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = videoExportStatus,
                            fontFamily = selectedFontFamily,
                            fontSize = 8.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "${(videoExportProgress * 100).toInt()}%",
                            fontFamily = selectedFontFamily,
                            fontSize = 8.sp,
                            color = goldColor
                        )
                    }
                }
            } else {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            isVideoExporting = true
                            videoExportProgress = 0f
                            videoExportStatus = "جاري البدء وتجهيز المسارات..."
                            try {
                                val audioFile = if (customAudioUri != null) {
                                    getExportFileFromUri(context, customAudioUri)
                                } else {
                                    null
                                }
                                
                                // Call exporter
                                val videoUri = VideoExporter.generateIslamicVideo(
                                    context = context,
                                    quoteText = quoteTextVal,
                                    audioFile = audioFile,
                                    effectStyleIndex = selectedStyleIndex,
                                    resolutionIndex = selectedResolutionIndex,
                                    filterIndex = selectedVideoFilterIndex,
                                    onProgress = { p -> videoExportProgress = p },
                                    onStatus = { s -> videoExportStatus = s },
                                    showExportHijriDate = exportHijriDateEnabled,
                                    showExportGregorianDate = exportGregorianDateEnabled,
                                    hijriDateStr = hijriDateStr,
                                    gregorianDateStr = gregorianDateStr,
                                    customHeaderTitle = customHeaderTitle,
                                    customFooterChannel = customFooterChannel,
                                    starRotationSpeedMultiplier = starRotationSpeedMultiplier,
                                    cinematicCameraZoomEnabled = cinematicCameraZoomEnabled,
                                    liveParticlesEnabled = liveParticlesEnabled,
                                    cinematicTextColorIndex = cinematicTextColorIndex,
                                    cinematicTextLayoutAlignment = cinematicTextLayoutAlignment
                                )
                                
                                if (videoUri != null) {
                                    Toast.makeText(context, "تم حفظ الفيديو بنجاح في ألبوم الصور!", Toast.LENGTH_LONG).show()
                                    
                                    // Share the video Intent
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "video/mp4"
                                        putExtra(Intent.EXTRA_STREAM, videoUri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "مشاركة الفيديو المبارك"))
                                    onDismiss()
                                } else {
                                    Toast.makeText(context, "فشل تصدير الفيديو. يرجى تجربة ملف صوتي آخر.", Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                                Toast.makeText(context, "حدث خطأ غير متوقع أثناء معالجة إطارات الفيديو.", Toast.LENGTH_SHORT).show()
                            } finally {
                                isVideoExporting = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1A73E8), // Sane button color
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Video Export Icon",
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "توليد وتصدير الفيديو عالي الدقة (MP4)",
                            fontFamily = selectedFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// Simple copy of context helper to stay independent
private fun getExportFileFromUri(context: Context, uri: Uri): File {
    val tempFile = File(context.cacheDir, "temp_video_audio_${System.currentTimeMillis()}.ogg")
    context.contentResolver.openInputStream(uri)?.use { input ->
        tempFile.outputStream().use { output ->
            input.copyTo(output)
        }
    }
    return tempFile
}
