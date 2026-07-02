package com.example

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.util.Calendar

@Composable
fun SettingsTabContent(
    context: Context,
    prefs: SharedPreferences?,
    isDarkMode: Boolean,
    onDarkModeToggle: () -> Unit,
    selectedFontFamily: FontFamily,
    textColor: Color,
    secondaryTextColor: Color,
    goldColor: Color,
    cardColor: Color,
    backgroundColor: Color,
    selectedThemeIndex: Int,
    onThemeIndexChange: (Int) -> Unit,
    quoteFontSize: Float,
    onFontSizeChange: (Float) -> Unit,
    customFontPath: String?,
    onCustomFontPathChange: (String?) -> Unit,
    showNavLabels: Boolean,
    onShowNavLabelsChange: (Boolean) -> Unit,
    showOrnamentalCrest: Boolean,
    onShowOrnamentalCrestChange: (Boolean) -> Unit,
    showWatermark: Boolean,
    onShowWatermarkChange: (Boolean) -> Unit,
    elementsScaleFactor: Float,
    onElementsScaleFactorChange: (Float) -> Unit,
    customThemePrimaryInt: Int,
    onCustomThemePrimaryChange: (Int) -> Unit,
    customThemeBackgroundInt: Int,
    onCustomThemeBackgroundChange: (Int) -> Unit,
    customHarakatColorInt: Int,
    onCustomHarakatColorChange: (Int) -> Unit,
    customWordsColorInt: Int,
    onCustomWordsColorChange: (Int) -> Unit,
    showAddFab: Boolean,
    onShowAddFabChange: (Boolean) -> Unit,
    fabShapeIndex: Int,
    onFabShapeChange: (Int) -> Unit,
    fabOpacity: Float,
    onFabOpacityChange: (Float) -> Unit,
    fabPositionIndex: Int,
    onFabPositionChange: (Int) -> Unit,
    onShowLogsClick: () -> Unit,
    notificationHistoryList: List<String>,
    isNotificationsEnabled: Boolean,
    onNotificationsEnabledChange: (Boolean) -> Unit,
    notificationHour: Int,
    onNotificationHourChange: (Int) -> Unit,
    selectedInternalIconIndex: Int,
    onSelectedInternalIconIndexChange: (Int) -> Unit,
    selectedFontIndex: Int,
    onFontIndexChange: (Int) -> Unit,
    elementsShapeIndex: Int,
    onElementsShapeIndexChange: (Int) -> Unit,
    showQuoteExplanations: Boolean,
    onShowQuoteExplanationsChange: (Boolean) -> Unit,
    showCategoriesBar: Boolean,
    onShowCategoriesBarChange: (Boolean) -> Unit,
    showNotificationHistory: Boolean,
    onShowNotificationHistoryChange: (Boolean) -> Unit,
    showHelpSection: Boolean,
    onShowHelpSectionChange: (Boolean) -> Unit,
    showAudioQuickBar: Boolean,
    onShowAudioQuickBarChange: (Boolean) -> Unit,
    showVideoInstructions: Boolean,
    onShowVideoInstructionsChange: (Boolean) -> Unit,
    showContributorsBox: Boolean,
    onShowContributorsBoxChange: (Boolean) -> Unit,
    isGlassModeEnabled: Boolean,
    onGlassModeToggle: (Boolean) -> Unit,
    onPermanentLockTriggered: () -> Unit,
    permissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    fontPickerLauncher: ManagedActivityResultLauncher<Array<String>, Uri?>,
    favoritesList: List<String> = emptyList(),
    onToggleFavorite: (String) -> Unit = {},
    onExplainWithAi: (String) -> Unit = {},
    onExportStory: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Permanent TTF Script Font Status Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.04f, blurIntensity = 10.dp, shape = RoundedCornerShape(12.dp))
                .background(if (isGlassModeEnabled) Color.Transparent else goldColor.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Active Font",
                    tint = goldColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "اللهم صل على محمد وآل محمد",
                    fontFamily = selectedFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Night Mode Switch (Reading Mode in Settings)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.06f, blurIntensity = 12.dp, shape = RoundedCornerShape(12.dp))
                .background(if (isGlassModeEnabled) Color.Transparent else cardColor, RoundedCornerShape(12.dp))
                .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Night Mode Icon",
                    tint = goldColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "نمط القراءة الليلي (الوضع المظلم):",
                    fontFamily = selectedFontFamily,
                    fontSize = 13.sp,
                    color = textColor
                )
            }
            Switch(
                checked = isDarkMode,
                onCheckedChange = { onDarkModeToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Black,
                    checkedTrackColor = goldColor,
                    uncheckedThumbColor = textColor,
                    uncheckedTrackColor = goldColor.copy(alpha = 0.1f)
                )
            )
        }

        // --- FAVORITES SECTION IN SETTINGS ---
        var isFavoritesExpanded by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.06f, blurIntensity = 12.dp, shape = RoundedCornerShape(12.dp))
                .background(if (isGlassModeEnabled) Color.Transparent else cardColor, RoundedCornerShape(12.dp))
                .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = if (isFavoritesExpanded) 0.8f else 0.15f), RoundedCornerShape(12.dp))
                .clickable { isFavoritesExpanded = !isFavoritesExpanded }
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Favorites",
                        tint = goldColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "الحكم والمقولات المفضلة لديك",
                            fontFamily = selectedFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                        Text(
                            text = "${favoritesList.size} مقولات محفوظة",
                            fontFamily = selectedFontFamily,
                            fontSize = 10.sp,
                            color = secondaryTextColor
                        )
                    }
                }
                Icon(
                    imageVector = if (isFavoritesExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint = goldColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (isFavoritesExpanded) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                if (favoritesList.isEmpty()) {
                    Text(
                        text = "المفضلة فارغة حاليا. تصفح المقولات واضغط على أيقونة الإعجاب لحفظها هنا للعودة والتدبر فيها لاحقا.",
                        fontFamily = selectedFontFamily,
                        color = secondaryTextColor,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        favoritesList.forEach { favQuote ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, goldColor.copy(alpha = 0.15f)),
                                colors = CardDefaults.cardColors(containerColor = backgroundColor.copy(alpha = 0.3f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = favQuote,
                                        fontFamily = selectedFontFamily,
                                        fontSize = 12.sp,
                                        color = textColor,
                                        lineHeight = 18.sp,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { onToggleFavorite(favQuote) },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Favorite,
                                                contentDescription = "Remove from favorites",
                                                tint = Color.Red,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = { onExplainWithAi(favQuote) },
                                                colors = ButtonDefaults.buttonColors(containerColor = goldColor.copy(alpha = 0.1f)),
                                                shape = RoundedCornerShape(6.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Text(
                                                    text = "شرح بالذكاء",
                                                    fontFamily = selectedFontFamily,
                                                    fontSize = 9.sp,
                                                    color = goldColor
                                                )
                                            }

                                            Button(
                                                onClick = { onExportStory(favQuote) },
                                                colors = ButtonDefaults.buttonColors(containerColor = goldColor.copy(alpha = 0.15f)),
                                                shape = RoundedCornerShape(6.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Text(
                                                    text = "تصدير ستوري",
                                                    fontFamily = selectedFontFamily,
                                                    fontSize = 9.sp,
                                                    color = goldColor
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        IraqPrayerTimesCard(
            context = context,
            prefs = prefs,
            selectedFontFamily = selectedFontFamily,
            textColor = textColor,
            secondaryTextColor = secondaryTextColor,
            goldColor = goldColor,
            cardColor = cardColor,
            isGlassModeEnabled = isGlassModeEnabled
        )

        // AI ENGINE & CUSTOM GPT COOKIE SETTINGS CARD
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "إعدادات محرك الذكاء الاصطناعي (AI)",
                fontFamily = selectedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = goldColor
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .border(1.dp, goldColor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    var aiEngine by remember {
                        mutableStateOf(prefs?.getString("ai_engine", "gpt") ?: "gpt")
                    }
                    
                    Text(
                        text = "اختر محرك الذكاء الاصطناعي الافتراضي:",
                        fontFamily = selectedFontFamily,
                        fontSize = 12.sp,
                        color = secondaryTextColor
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("gpt", "ChatGPT (مجاني)", "توليد فوري ومجاني بدون مفتاح خارجي"),
                            Triple("gemini", "Gemini (مستقر)", "يتطلب ضبط مفتاح API في لوحة التحكم")
                        ).forEach { (id, title, desc) ->
                            val isSelected = aiEngine == id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) goldColor.copy(alpha = 0.15f) else Color.Transparent)
                                    .border(1.dp, if (isSelected) goldColor else goldColor.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        aiEngine = id
                                        prefs?.edit()?.putString("ai_engine", id)?.apply()
                                        Toast.makeText(context, "تم تحويل المحرك الافتراضي إلى $title", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = title,
                                        fontFamily = selectedFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isSelected) textColor else secondaryTextColor
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = desc,
                                        fontFamily = selectedFontFamily,
                                        fontSize = 9.sp,
                                        color = secondaryTextColor.copy(alpha = 0.8f),
                                        textAlign = TextAlign.Center,
                                        lineHeight = 11.sp
                                    )
                                }
                            }
                        }
                    }
                    
                    if (aiEngine == "gpt") {
                        HorizontalDivider(color = goldColor.copy(alpha = 0.08f))
                        
                        var chatgptCookie by remember {
                            mutableStateOf(prefs?.getString("chatgpt_cookie", "") ?: "")
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "مُعرف الجلسة والكوكي (Cookie) المطور:",
                                fontFamily = selectedFontFamily,
                                fontSize = 12.sp,
                                color = textColor
                            )
                            Text(
                                text = "اختياري",
                                fontFamily = selectedFontFamily,
                                fontSize = 10.sp,
                                color = goldColor
                            )
                        }
                        
                        OutlinedTextField(
                            value = chatgptCookie,
                            onValueChange = {
                                chatgptCookie = it
                                prefs?.edit()?.putString("chatgpt_cookie", it)?.apply()
                            },
                            modifier = Modifier.fillMaxWidth().height(80.dp),
                            placeholder = {
                                Text(
                                    text = "الصق الكوكي المطور لتجاوز الصلاحية المنتهية...",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 11.sp,
                                    color = secondaryTextColor.copy(alpha = 0.5f)
                                )
                            },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = textColor
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = goldColor,
                                unfocusedBorderColor = goldColor.copy(alpha = 0.2f),
                                focusedLabelColor = goldColor
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    prefs?.edit()?.putString("chatgpt_cookie", chatgptCookie)?.apply()
                                    Toast.makeText(context, "تم حفظ الكوكي المخصص بنجاح وجاري تطبيقه.", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = goldColor.copy(alpha = 0.15f),
                                    contentColor = goldColor
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text("حفظ التغييرات", fontFamily = selectedFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            
                            Button(
                                onClick = {
                                    chatgptCookie = ""
                                    prefs?.edit()?.remove("chatgpt_cookie")?.apply()
                                    Toast.makeText(context, "تمت إعادة تعيين الكوكي إلى القيمة الافتراضية المدمجة في النظام.", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Red.copy(alpha = 0.08f),
                                    contentColor = Color.Red
                                ),
                                border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.15f)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text("استعادة الافتراضي", fontFamily = selectedFontFamily, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // CUSTOM NOTIFICATIONS HOURS & CONTROLS SETTINGS CARD
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "إعدادات الإشعارات والمنبه اليومي",
                fontFamily = selectedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = goldColor
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .border(1.dp, goldColor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تفعيل الإشعارات اليومية:",
                            fontFamily = selectedFontFamily,
                            fontSize = 13.sp,
                            color = textColor
                        )
                        Switch(
                            checked = isNotificationsEnabled,
                            onCheckedChange = { checked ->
                                onNotificationsEnabledChange(checked)
                                if (checked && android.os.Build.VERSION.SDK_INT >= 33) {
                                    if (androidx.core.content.ContextCompat.checkSelfPermission(
                                            context,
                                            "android.permission.POST_NOTIFICATIONS"
                                        ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                                     ) {
                                         try {
                                             permissionLauncher.launch("android.permission.POST_NOTIFICATIONS")
                                         } catch (e: Throwable) {
                                             e.printStackTrace()
                                         }
                                     }
                                }
                                DailyNotificationReceiver.rescheduleNotification(context, notificationHour, checked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = goldColor
                            )
                        )
                    }

                    if (isNotificationsEnabled) {
                        HorizontalDivider(color = goldColor.copy(alpha = 0.08f))
                        Text(
                            text = "وقت إرسال الحكمة اليومية:",
                            fontFamily = selectedFontFamily,
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Hourly list configuration
                            val hoursList = listOf(6, 8, 10, 12, 14, 16, 18, 20, 22)
                            hoursList.forEach { hr ->
                                val isSelected = notificationHour == hr
                                val displayName = when {
                                    hr == 12 -> "12 م"
                                    hr > 12 -> "${hr - 12} م"
                                    else -> "$hr ص"
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) goldColor else goldColor.copy(alpha = 0.05f))
                                        .border(1.dp, if (isSelected) Color.Transparent else goldColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .clickable {
                                            onNotificationHourChange(hr)
                                            DailyNotificationReceiver.rescheduleNotification(context, hr, true)
                                            Toast.makeText(context, "تم تحديد وقت الإشعار اليومي في تمام الساعة $displayName", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = displayName,
                                        fontFamily = selectedFontFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 11.sp,
                                        color = if (isSelected) Color.Black else textColor
                                    )
                                }
                            }
                        }
                        
                        var notificationCountPerDay by remember {
                            mutableStateOf(prefs?.getInt("notification_count_per_day", 1) ?: 1)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = goldColor.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = "عدد الإشعارات اليومية المطلوبة:",
                            fontFamily = selectedFontFamily,
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (1..5).forEach { num ->
                                val isSelected = notificationCountPerDay == num
                                val label = when (num) {
                                    1 -> "١"
                                    2 -> "٢"
                                    3 -> "٣"
                                    4 -> "٤"
                                    5 -> "٥"
                                    else -> num.toString()
                                }
                                val textDesc = when (num) {
                                    1 -> "إشعار واحد"
                                    2 -> "إشعاران اثنين"
                                    3 -> "ثلاثة إشعارات"
                                    4 -> "أربعة إشعارات"
                                    5 -> "خمسة إشعارات"
                                    else -> "$num إشعارات"
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) goldColor else goldColor.copy(alpha = 0.05f))
                                        .border(1.dp, if (isSelected) Color.Transparent else goldColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .clickable {
                                            notificationCountPerDay = num
                                            prefs?.edit()?.putInt("notification_count_per_day", num)?.apply()
                                            DailyNotificationReceiver.rescheduleNotification(context, notificationHour, true)
                                            Toast.makeText(context, "تم ضبط تلقي $textDesc يومياً بشكل منظم.", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = selectedFontFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp,
                                        color = if (isSelected) Color.Black else textColor
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Countdown Timer & Hour Difference card widget
                        var remainingTimeStr by remember { mutableStateOf("") }
                        var hourDiffStr by remember { mutableStateOf("") }
                        
                        LaunchedEffect(notificationHour) {
                            while (true) {
                                val now = Calendar.getInstance()
                                val target = Calendar.getInstance().apply {
                                    set(Calendar.HOUR_OF_DAY, notificationHour)
                                    set(Calendar.MINUTE, 0)
                                    set(Calendar.SECOND, 0)
                                    if (before(now)) {
                                        add(Calendar.DAY_OF_YEAR, 1)
                                    }
                                }
                                val diffMs = target.timeInMillis - now.timeInMillis
                                val diffSecs = diffMs / 1000
                                val hours = diffSecs / 3600
                                val minutes = (diffSecs % 3600) / 60
                                val seconds = diffSecs % 60
                                
                                remainingTimeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                                hourDiffStr = "الفرق الزمني: $hours ${if (hours == 1L) "ساعة" else if (hours == 2L) "ساعتان" else if (hours in 3..10) "ساعات" else "ساعة"} و $minutes دقيقة تمثل الفرق بين وقتك الحالي وساعة الإشعار المعينة."
                                kotlinx.coroutines.delay(1000L)
                            }
                        }
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(goldColor.copy(alpha = 0.05f))
                                .border(1.dp, goldColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = "Timer icon",
                                        tint = goldColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "مؤقت وقت الإرسال القادم (فرق التوقيت الساعي)",
                                        fontFamily = selectedFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = goldColor
                                    )
                                }
                                
                                Text(
                                    text = remainingTimeStr,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = goldColor
                                )
                                
                                Text(
                                     text = hourDiffStr,
                                     fontFamily = selectedFontFamily,
                                     fontSize = 11.sp,
                                     color = textColor.copy(alpha = 0.7f),
                                     textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                DailyNotificationReceiver.showTestNotification(context)
                                Toast.makeText(context, "تم إرسال إشعار تجريبي فوري بحكمة الإمام علي ﴿؏﴾!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = goldColor.copy(alpha = 0.12f),
                                contentColor = goldColor
                            ),
                            border = BorderStroke(1.dp, goldColor.copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Test Notification",
                                    modifier = Modifier.size(16.dp),
                                    tint = goldColor
                                )
                                Text(
                                    text = "إرسال إشعار تجريبي فوري (لتجربة الخدمة)",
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

        // CUSTOM COLOR THEME SCULPTOR (تخصيص الوان مفاصل التطبيق بالدائرة)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "تخصيص ثيمك اللوني المخصص",
                fontFamily = selectedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = goldColor
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .border(1.dp, goldColor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "اختر لونك الأساسي المفضل:",
                        fontFamily = selectedFontFamily,
                        fontSize = 12.sp,
                        color = secondaryTextColor
                    )

                    // Color circles palette for Primary Color
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val primaryPaletteColors = listOf(
                            0xFFE2C391, // Standard Amber
                            0xFFFFD700, // True Gold
                            0xFFD4AF37, // Brass Gold
                            0xFF30D158, // Islamic Green
                            0xFF007AFF, // Sky Blue
                            0xFFFF3B30, // Ruby Crimson
                            0xFFAF52DE, // Royal Violet
                            0xFFCD7F32, // Classic Bronze
                            0xFFFFFFFF  // Silver White
                        )

                        primaryPaletteColors.forEach { colorVal ->
                            val isSelected = customThemePrimaryInt == colorVal.toInt()
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorVal))
                                    .border(2.dp, if (isSelected) textColor else Color.Transparent, CircleShape)
                                    .clickable {
                                        onCustomThemePrimaryChange(colorVal.toInt())
                                        onFontIndexChange(99) // Force switch to Custom Theme slot!
                                        onThemeIndexChange(99)
                                        prefs?.edit()?.putInt("selected_theme_index", 99)?.apply()
                                        Toast.makeText(context, "تم تطبيق لونك المخصص كوهج أساسي للتطبيق!", Toast.LENGTH_SHORT).show()
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "اختر لون الخلفية المفضل:",
                        fontFamily = selectedFontFamily,
                        fontSize = 12.sp,
                        color = secondaryTextColor
                    )

                    // Color circles palette for Background Color
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val bgPaletteColors = listOf(
                            0xFF0A0A0A, // Carbon Black
                            0xFF09140B, // Deep Forest Green
                            0xFF0B111E, // Midnight Velvet Blue
                            0xFF1A120B, // Roasted Najd Coffee
                            0xFF190606, // Damascene Cherry Black
                            0xFF0A120D, // Sea Olive Green
                            0xFFF2F2F7, // Silver Pearl Screen
                            0xFFF7EED6  // Sand Papyrus
                        )

                        bgPaletteColors.forEach { colorVal ->
                            val isSelected = customThemeBackgroundInt == colorVal.toInt()
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorVal))
                                    .border(2.dp, if (isSelected) textColor else Color.Transparent, CircleShape)
                                    .clickable {
                                        onCustomThemeBackgroundChange(colorVal.toInt())
                                        val isBgColorLight = colorVal == 0xFFF2F2F7.toLong() || colorVal == 0xFFF7EED6.toLong()
                                        val finalCardColor = if (isBgColorLight) 0xFFFFFFFF.toInt() else 0xFF1C1C1E.toInt()
                                        val finalTextColor = if (isBgColorLight) 0xFF1C1C1E.toInt() else 0xFFF5F5F0.toInt()
                                        
                                        prefs?.edit()?.putInt("custom_theme_card", finalCardColor)?.apply()
                                        prefs?.edit()?.putInt("custom_theme_text", finalTextColor)?.apply()
                                        
                                        onFontIndexChange(99) // Force switch to Custom Theme slot!
                                        onThemeIndexChange(99)
                                        prefs?.edit()?.putInt("selected_theme_index", 99)?.apply()
                                        Toast.makeText(context, "تم تطبيق لون الخلفية المخصص بنجاح!", Toast.LENGTH_SHORT).show()
                                    }
                            )
                        }
                    }
                }
            }
        }

        // 15 Themes Gallery Choice
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "تغيير ثيم التطبيق",
                fontFamily = selectedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = goldColor
            )
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(AppThemes.size) { idx ->
                    val theme = AppThemes[idx]
                    val isSelected = selectedFontIndex == idx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(105.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) theme.primaryColor.copy(alpha = 0.15f) else cardColor)
                            .border(
                                2.dp,
                                if (isSelected) theme.primaryColor else goldColor.copy(alpha = 0.05f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { 
                                onFontIndexChange(idx)
                                onThemeIndexChange(idx)
                                prefs?.edit()?.putInt("selected_theme_index", idx)?.apply()
                            }
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(theme.backgroundColor)
                                .border(1.dp, theme.primaryColor, CircleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.Center)
                                    .clip(CircleShape)
                                    .background(theme.primaryColor)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = theme.name,
                            fontFamily = selectedFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) theme.primaryColor else textColor,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }

        // Font size control slider
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "تكبير أو تصغير حجم النصوص: " + quoteFontSize.toInt().toString() + "sp",
                fontFamily = selectedFontFamily,
                fontSize = 13.sp,
                color = textColor
            )
            Slider(
                value = quoteFontSize,
                onValueChange = {
                    onFontSizeChange(it)
                    prefs?.edit()?.putFloat("quote_font_size_factor", it)?.apply()
                },
                valueRange = 14f..26f,
                colors = SliderDefaults.colors(
                    thumbColor = goldColor,
                    activeTrackColor = goldColor,
                    inactiveTrackColor = goldColor.copy(alpha = 0.2f)
                )
            )
        }

        // ADVANCED COMPREHENSIVE CONTROLS PANEL (لوحة التحكم الشاملة بمفاصل وتصميم التطبيق)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "لوحة التحكم الشاملة بمظهر وعناصر التطبيق",
                fontFamily = selectedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = goldColor
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .border(1.dp, goldColor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // 1. App Element Scales Section
                    Text(
                        text = "أولاً: حجم وشكل العناصر الأساسية",
                        fontFamily = selectedFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = goldColor
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "مقياس وحجم عناصر التطبيق: " + (elementsScaleFactor * 100).toInt().toString() + "%",
                            fontFamily = selectedFontFamily,
                            fontSize = 11.sp,
                            color = textColor
                        )
                        Slider(
                            value = elementsScaleFactor,
                            onValueChange = {
                                onElementsScaleFactorChange(it)
                                prefs?.edit()?.putFloat("elements_scale_factor", it)?.apply()
                            },
                            valueRange = 0.8f..1.3f,
                            colors = SliderDefaults.colors(
                                thumbColor = goldColor,
                                activeTrackColor = goldColor,
                                inactiveTrackColor = goldColor.copy(alpha = 0.2f)
                            )
                        )
                    }
                    
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "نمط حدة زوايا وحواف العناصر والبطاقات في التطبيق:",
                            fontFamily = selectedFontFamily,
                            fontSize = 11.sp,
                            color = textColor
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val shapesList = listOf("حاد (Sharp)", "نصف دائري", "دائري ناعم", "دائري بالكامل")
                            shapesList.forEachIndexed { idx, name ->
                                val isSelected = elementsShapeIndex == idx
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) goldColor else goldColor.copy(alpha = 0.05f))
                                        .border(1.dp, if (isSelected) Color.Transparent else goldColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                        .clickable {
                                            onElementsShapeIndexChange(idx)
                                            prefs?.edit()?.putInt("elements_shape_index", idx)?.apply()
                                            Toast.makeText(context, "تم تغيير نمط زوايا البطاقات بنجاح!", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = name,
                                        fontFamily = selectedFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.Black else textColor
                                    )
                                }
                            }
                        }
                    }
                    
                    HorizontalDivider(color = goldColor.copy(alpha = 0.08f))
                    
                    // 2. Element Visibility Toggles
                    Text(
                        text = "ثانياً: إخفاء وإظهار أجزاء وأدوات التطبيق",
                        fontFamily = selectedFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = goldColor
                    )
                    
                    var showGlassModeConfirmDialog by remember { mutableStateOf(false) }

                    if (showGlassModeConfirmDialog) {
                        AlertDialog(
                            onDismissRequest = { showGlassModeConfirmDialog = false },
                            shape = RoundedCornerShape(24.dp),
                            containerColor = cardColor,
                            title = {
                                Text(
                                    text = "تأكيد تفعيل الوضع الزجاجي",
                                    fontFamily = selectedFontFamily,
                                    color = goldColor,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            text = {
                                Text(
                                    text = "هل أنت متأكد من تفعيل الوضع الزجاجي (Glassmorphism)؟ هذا الوضع يضيف تأثيرات جمالية شفافة ولكن قد يؤثر على أداء التطبيق في بعض الأجهزة القديمة.",
                                    fontFamily = selectedFontFamily,
                                    color = textColor,
                                    fontSize = 14.sp
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showGlassModeConfirmDialog = false
                                        onGlassModeToggle(true)
                                        prefs?.edit()?.putBoolean("is_glass_mode_enabled", true)?.apply()
                                    }
                                ) {
                                    Text("تأكيد", fontFamily = selectedFontFamily, color = goldColor, fontWeight = FontWeight.Bold)
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { showGlassModeConfirmDialog = false }
                                ) {
                                    Text("إلغاء", fontFamily = selectedFontFamily, color = textColor)
                                }
                            }
                        )
                    }
                    
                    val visibilityItems = mutableListOf(
                        Triple("الزخارف والشراشيب العلوية", showOrnamentalCrest) { v: Boolean ->
                            onShowOrnamentalCrestChange(v)
                            prefs?.edit()?.putBoolean("show_ornamental_crest", v)?.apply()
                        },
                        Triple("تسميات شريط التنقل السفلي", showNavLabels) { v: Boolean ->
                            onShowNavLabelsChange(v)
                            prefs?.edit()?.putBoolean("show_nav_labels", v)?.apply()
                        },
                        Triple("زر الإضافة العائم للتطبيق", showAddFab) { v: Boolean ->
                            onShowAddFabChange(v)
                            prefs?.edit()?.putBoolean("show_add_fab", v)?.apply()
                        },
                        Triple("تفسير وشرح الحِكم والمقولات", showQuoteExplanations) { v: Boolean ->
                            onShowQuoteExplanationsChange(v)
                            prefs?.edit()?.putBoolean("show_quote_explanations", v)?.apply()
                        },
                        Triple("شريط الفئات والتصنيفات العلوية", showCategoriesBar) { v: Boolean ->
                            onShowCategoriesBarChange(v)
                            prefs?.edit()?.putBoolean("show_categories_bar", v)?.apply()
                        },
                        Triple("سجل وتاريخ الإشعارات اليومية المعروضة", showNotificationHistory) { v: Boolean ->
                            onShowNotificationHistoryChange(v)
                            prefs?.edit()?.putBoolean("show_notification_history", v)?.apply()
                        },
                        Triple("مساحة المساعد والدروس التوضيحية", showHelpSection) { v: Boolean ->
                            onShowHelpSectionChange(v)
                            prefs?.edit()?.putBoolean("show_help_section", v)?.apply()
                        },
                        Triple("لوحة تشغيل الصوتيات المباركة السريعة", showAudioQuickBar) { v: Boolean ->
                            onShowAudioQuickBarChange(v)
                            prefs?.edit()?.putBoolean("show_audio_quick_bar", v)?.apply()
                        },
                        Triple("تعليمات تلوين وتصدير الفيديوهات", showVideoInstructions) { v: Boolean ->
                            onShowVideoInstructionsChange(v)
                            prefs?.edit()?.putBoolean("show_video_instructions", v)?.apply()
                        },
                        Triple("صندوق الزملاء للمشروع المبارك", showContributorsBox) { v: Boolean ->
                            onShowContributorsBoxChange(v)
                            prefs?.edit()?.putBoolean("show_contributors_box", v)?.apply()
                        }
                    )
                    
                    if (android.os.Build.VERSION.SDK_INT >= 33) {
                        visibilityItems.add(
                            Triple("التأثير الزجاجي (Glassmorphism)", isGlassModeEnabled) { v: Boolean ->
                                if (v) {
                                    showGlassModeConfirmDialog = true
                                } else {
                                    onGlassModeToggle(false)
                                    prefs?.edit()?.putBoolean("is_glass_mode_enabled", false)?.apply()
                                }
                            }
                        )
                    }
                    
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        visibilityItems.forEach { item ->
                            val (label, state, onToggle) = item
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = selectedFontFamily,
                                    fontSize = 11.sp,
                                    color = textColor
                                )
                                Switch(
                                    checked = state,
                                    onCheckedChange = { onToggle(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.Black,
                                        checkedTrackColor = goldColor
                                    )
                                )
                            }
                        }
                    }
                    
                    HorizontalDivider(color = goldColor.copy(alpha = 0.08f))

                    // 3. Floating Action Button Customization Options
                    Text(
                        text = "ثالثاً: تخصيص زر الإضافة العائم تكيُّفياً",
                        fontFamily = selectedFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = goldColor
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // A. Shape Options
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "شكل وهيكل الزر العائم:",
                                fontFamily = selectedFontFamily,
                                fontSize = 10.5.sp,
                                color = secondaryTextColor
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val shapesList = listOf("افتراضي", "دائري", "مربع ناعم", "مستدير", "مستطيل حاد")
                                shapesList.forEachIndexed { idx, name ->
                                    val isSelected = fabShapeIndex == idx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) goldColor else Color(0xFF22222B))
                                            .clickable {
                                                onFabShapeChange(idx)
                                                prefs?.edit()?.putInt("fab_shape_index", idx)?.apply()
                                            }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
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
                        }

                        // B. Position Options
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "مقع تموضع زر الإضافة:",
                                fontFamily = selectedFontFamily,
                                fontSize = 10.5.sp,
                                color = secondaryTextColor
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val positionsList = listOf("يمين (أساسي)", "يسار (تكيُّفي)", "وسط الهيكل")
                                positionsList.forEachIndexed { idx, name ->
                                    val isSelected = fabPositionIndex == idx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) goldColor else Color(0xFF22222B))
                                            .clickable {
                                                onFabPositionChange(idx)
                                                prefs?.edit()?.putInt("fab_position_index", idx)?.apply()
                                            }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = name,
                                            fontFamily = selectedFontFamily,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.Black else Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // C. Opacity Options
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "مستوى شفافية زر الإضافة:",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 10.5.sp,
                                    color = secondaryTextColor
                                )
                                Text(
                                    text = "${(fabOpacity * 100).toInt()}%",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 11.sp,
                                    color = goldColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = fabOpacity,
                                onValueChange = {
                                    onFabOpacityChange(it)
                                    prefs?.edit()?.putFloat("fab_opacity", it)?.apply()
                                },
                                valueRange = 0.15f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = goldColor,
                                    activeTrackColor = goldColor,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.1f)
                                ),
                                modifier = Modifier.height(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // FEATURE 1: Choice of Font from phone files (خيار اختيار خط ملفات الهاتف)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "تغيير خط التطبيق",
                fontFamily = selectedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = goldColor
            )
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .border(1.dp, goldColor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Font Info",
                            tint = goldColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (customFontPath != null) "الحالة: خط مخصص محمل ومفعل حالياً!" else "الحالة: خط الأميري (الخط المدمج الافتراضي)",
                            fontFamily = selectedFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                try {
                                    fontPickerLauncher.launch(
                                        arrayOf("font/*", "application/x-font-ttf", "application/x-font-otf", "application/octet-stream", "*/*")
                                    )
                                } catch (e: Exception) {
                                    ErrorLogger.logError(context, "FONT_LAUNCHER_FAIL", "Failed launcher.launch", e)
                                    Toast.makeText(context, "لم نتمكن من فتح مدير ملفات الهاتف.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, goldColor),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = goldColor),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "اخـتـيـار خط (.ttf/.otf)",
                                fontFamily = selectedFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        if (customFontPath != null) {
                            Button(
                                onClick = {
                                    prefs?.edit()?.remove("custom_font_path")?.apply()
                                    onCustomFontPathChange(null)
                                    Toast.makeText(context, "تمت إعادة الخط الأصلي للتطبيق!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF453A), contentColor = Color.White),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "إعادة التعيين",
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

        // Customizable Harakat and Words text colors pickers
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "تخصيص ألوان الحركات والكلمات",
                fontFamily = selectedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = goldColor
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .border(1.dp, goldColor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 1. Harakat (Diacritics) Color picker
                    Text(
                        text = "لون حركات التشكيل والعلامات (الضم، الفتح، الكسر):",
                        fontFamily = selectedFontFamily,
                        fontSize = 12.sp,
                        color = textColor
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Reset/Auto choice (-1)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(goldColor.copy(alpha = 0.2f))
                                .border(2.dp, if (customHarakatColorInt == -1) textColor else Color.Transparent, CircleShape)
                                .clickable {
                                    onCustomHarakatColorChange(-1)
                                    prefs?.edit()?.putInt("custom_harakat_color", -1)?.apply()
                                    Toast.makeText(context, "تم إرجاع لون الحركات للوضع التلقائي!", Toast.LENGTH_SHORT).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("تلقائي", fontSize = 9.sp, color = textColor, fontFamily = selectedFontFamily, fontWeight = FontWeight.Bold)
                        }

                        val harakatColors = listOf(
                            0xFFFF3B30, // Red
                            0xFF30D158, // Green
                            0xFF007AFF, // Blue
                            0xFFFFD700, // Gold
                            0xFFFF9500, // Orange
                            0xFFAF52DE, // Purple
                            0xFFFFFFFF  // White
                        )
                        harakatColors.forEach { colorVal ->
                            val isSelected = customHarakatColorInt == colorVal.toInt()
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorVal))
                                    .border(2.dp, if (isSelected) textColor else Color.Transparent, CircleShape)
                                    .clickable {
                                        onCustomHarakatColorChange(colorVal.toInt())
                                        prefs?.edit()?.putInt("custom_harakat_color", colorVal.toInt())?.apply()
                                        Toast.makeText(context, "تم تغيير لون حركات التشكيل بنجاح!", Toast.LENGTH_SHORT).show()
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider(color = goldColor.copy(alpha = 0.08f))

                    // 2. Letters/Words Color picker
                    Text(
                        text = "لون الحروف ونصوص الكلمات الأساسية الباقية:",
                        fontFamily = selectedFontFamily,
                        fontSize = 12.sp,
                        color = textColor
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Reset/Auto choice (-1)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(textColor.copy(alpha = 0.2f))
                                .border(2.dp, if (customWordsColorInt == -1) textColor else Color.Transparent, CircleShape)
                                .clickable {
                                    onCustomWordsColorChange(-1)
                                    prefs?.edit()?.putInt("custom_words_color", -1)?.apply()
                                    Toast.makeText(context, "تم إرجاع لون الحروف للوضع التلقائي!", Toast.LENGTH_SHORT).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("تلقائي", fontSize = 9.sp, color = textColor, fontFamily = selectedFontFamily, fontWeight = FontWeight.Bold)
                        }

                        val wordsColors = listOf(
                            0xFFFFFFFF, // Pure White
                            0xFFF5F5F0, // Cream
                            0xFFE2C391, // Amber
                            0xFFD4AF37, // Brass Gold
                            0xFFC7ECEE, // Turquoise Shell
                            0xFFE0E0E0, // Light Silver
                            0xFF0A0A0A  // Deep Dark
                        )
                        wordsColors.forEach { colorVal ->
                            val isSelected = customWordsColorInt == colorVal.toInt()
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorVal))
                                    .border(2.dp, if (isSelected) textColor else Color.Transparent, CircleShape)
                                    .clickable {
                                        onCustomWordsColorChange(colorVal.toInt())
                                        prefs?.edit()?.putInt("custom_words_color", colorVal.toInt())?.apply()
                                        Toast.makeText(context, "تم تغيير لون نصوص وحروف الكلمات بنجاح!", Toast.LENGTH_SHORT).show()
                                    }
                            )
                        }
                    }
                }
            }
        }

        // FEATURE 2: Error Logs Manager in text files (سجل الأخطاء بملف txt)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "سجل الاخطاء",
                fontFamily = selectedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = goldColor
            )
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .border(1.dp, goldColor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "يتم تسجيل جميع الأخطاء والاستثناءات في التطبيق تلقائياً في ملف نصي (error_logs.txt) لضمان أعلى مستويات الاستقرار.",
                        fontFamily = selectedFontFamily,
                        fontSize = 11.sp,
                        color = secondaryTextColor,
                        lineHeight = 16.sp
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                onShowLogsClick()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, goldColor.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "عرض السجل",
                                fontFamily = selectedFontFamily,
                                fontSize = 11.sp
                            )
                        }
                        
                        Button(
                            onClick = {
                                try {
                                    val logFile = File(context.filesDir, "error_logs.txt")
                                    if (!logFile.exists() || logFile.length() == 0L) {
                                        Toast.makeText(context, "سجل الأخطاء نظيف ومستقر حالياً.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        var toastMsg = ""
                                        try {
                                             val downloadResult = ErrorLogger.saveLogToDownloads(context)
                                             if (downloadResult != null) {
                                                 toastMsg = "\n\n(تم حفظ نسخة أيضاً في التنزيلات)"
                                             }
                                        } catch (de: java.lang.Exception) {
                                             de.printStackTrace()
                                        }
                                        Toast.makeText(context, "تصدير وحفظ التقرير...$toastMsg", Toast.LENGTH_LONG).show()

                                        val fileUri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            logFile
                                        )
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_STREAM, fileUri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "تصدير الملف النصي"))
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "تحذير: فشل تصدير الملف: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = goldColor, contentColor = Color.Black),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = Color.Black,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "تصدير السجل",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        
                        IconButton(
                            onClick = {
                                ErrorLogger.clearLogs(context)
                                Toast.makeText(context, "تم مسح سجل الأخطاء بالكامل!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .background(Color.Red.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .border(1.dp, Color.Red.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Clear Logs",
                                tint = Color.Red,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Button to clear download directory once
                    Button(
                        onClick = {
                            val count = ErrorLogger.clearDownloadsLogFolder(context)
                            Toast.makeText(context, "تم تنظيف مجلد التنزيلات المخصص (DroorLogs) وحذف $count ملف/ملفات بنجاح!", Toast.LENGTH_LONG).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f), contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Clear Downloads",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "تنظيف مجلد سجلات التنزيلات (DroorLogs)",
                                fontFamily = selectedFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // FEATURE 3: Developer Info Card with crisp Canvas SVGs
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "حساب مطور التطبيق",
                fontFamily = selectedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = goldColor
            )
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .border(1.dp, goldColor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "<\\> تواصل مع سيف <\\>",
                                fontFamily = selectedFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = textColor
                            )
                            Text(
                                text = "ارسل اقتراحاتك للمطور عبر انستجرام او تلجرام",
                                fontFamily = selectedFontFamily,
                                fontSize = 11.sp,
                                color = secondaryTextColor,
                                lineHeight = 16.sp
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(goldColor.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            PersonaIconSvg(
                                tint = goldColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    
                    HorizontalDivider(color = goldColor.copy(alpha = 0.08f))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Telegram Button
                        Button(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/WWGTR"))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "فشل فتح تيليجرام. يرجى محاولة فتح الرابط لاحقاً.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF24A1DE),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TelegramIconSvg(tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "تيليجرام",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        
                        // Instagram Button
                        Button(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/ne_7u"))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "فشل فتح إنستغرام. يرجى محاولة فتح الرابط لاحقاً.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE1306C),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                InstagramIconSvg(tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "إنستغرام",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showContributorsBox) {
            ContributorsCard(
                goldColor = goldColor,
                selectedFontFamily = selectedFontFamily,
                textColor = textColor
            )
        }

        SecureSubscriptionPrompt(
            selectedFontFamily = selectedFontFamily,
            textColor = textColor,
            secondaryTextColor = secondaryTextColor
        )

        SugarCubeGratitudeCard(
            selectedFontFamily = selectedFontFamily,
            goldColor = goldColor,
            textColor = textColor,
            secondaryTextColor = secondaryTextColor
        )

        // App Version footer
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "درر وحكم الإمام علي ﴿؏﴾",
                fontFamily = selectedFontFamily,
                fontSize = 11.sp,
                color = secondaryTextColor
            )
        }
    }
}

@Composable
fun SugarCubeGratitudeCard(
    selectedFontFamily: androidx.compose.ui.text.font.FontFamily,
    goldColor: Color,
    textColor: Color,
    secondaryTextColor: Color
) {
    androidx.compose.material3.Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFF16161F))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = " بطاقة شكر وامتنان وعرفان",
                fontFamily = selectedFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = goldColor
            )
            Text(
                text = "كل الشكر والامتنان والتقدير لجميع القلوب الطيبة والمساهمين الكرام الذين رافقونا في إنجاز هذا العمل المبارك لنشر حِكَم وأشعار ومكارم الإمام علي (؏). نسأل الله تعالى أن يتقبل هذا السعي المبارك كصدقة جارية باقية.",
                fontFamily = selectedFontFamily,
                fontSize = 11.sp,
                color = textColor.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun ContributorsCard(
    goldColor: Color,
    selectedFontFamily: androidx.compose.ui.text.font.FontFamily,
    textColor: Color
) {
    var selectedPerson by remember { mutableStateOf<String?>(null) }
    
    androidx.compose.material3.Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFF16161F)),
        border = BorderStroke(1.dp, goldColor.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Love Heart",
                    tint = goldColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "المساهمون للمشروع",
                    fontFamily = selectedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = goldColor
                )
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Love Heart",
                    tint = goldColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            
            Text(
                text = "اختر أحد المساهمين المعتمدين لعرض لمسة شكر مخصصة تليق بجمال جهودهم وعطائهم المبارك والمستمر:",
                fontFamily = selectedFontFamily,
                fontSize = 11.sp,
                color = textColor.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
            
            // Selector row
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val peopleList = listOf("سيف", "رامز", "زين العابدين", "رضا", "علي رافد", "فاطمة")
                peopleList.forEach { person ->
                    val isSelected = selectedPerson == person
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isSelected) goldColor.copy(alpha = 0.15f) else Color(0xFF0C0C0F))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) goldColor else Color.White.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(50)
                             )
                            .clickable {
                                selectedPerson = if (isSelected) null else person
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = person,
                            fontFamily = selectedFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isSelected) goldColor else textColor
                        )
                    }
                }
            }
            
            // Animated visibility of details
            androidx.compose.animation.AnimatedVisibility(
                visible = selectedPerson != null,
                enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.expandVertically(),
                exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.shrinkVertically()
            ) {
                selectedPerson?.let { person ->
                    val phrase = when (person) {
                        "سيف" -> "المطور سيف البشير\nرائد المشاريع البرمجية والقائم على رعاية وتحديث التطوير وتصميم بنية البيانات وإصلاح وإعداد خوارزميات درر وحكم أمير المؤمنين (؏) لتصل بأعلى مستويات الجودة البرمجية للمستخدمين."
                        "رامز" -> "صدقة جارية لي ولأحبّتي، نسأل الله أن يتقبّلها منا، وأن يجعل فيها النفع والخير لنا ولكم، وأن يكتب أجرها في موازين حسنات الجميع. "
                        "زين العابدين" -> "الأخ زين العابدين\nالمساهم المعطاء في تصميم وتطوير قواعد البيانات الأدبية، منسق الاقتباسات والأبيات والنهج المبارك، صاحب البصمة الفعالة في إخراج ديوان ومقاطع قصائد الإمام علي (؏) بأكمل وأدق صورة."
                        "رضا" -> "الأخ رضا المحترم\nالمطور الإبداعي والمسؤول المخلص عن تحسين أداء معالجة الصور والتصدير الديناميكي، حارس سلامة الكود، منسق المحاذاة واللوحات الزينية الرائعة والجماليات الزخرفية للواجهات."
                        "علي رافد" -> "المستشار علي رافد\nمصمم الهوية البصرية وإخراج الجمال في بطاقات المقولات وتأثيرات الفيديو الطيفية، منسق الأذواق والمطابق الفني الساهر على بهاء ألوان التطبيق وفخامتها."
                        "فاطمة" -> "الأخت فاطمة الغالية\nمستشارة المحتوى والتدقيق، والمساعد العملي في تقديم الاقتراحات وإثراء تجربة المستخدم، والمساهمة الفعّالة في مراجعة وتدقيق حِكم وأشعار سيرة أمير المؤمنين (؏)، صانعة الحلول والاقتراحات المتميزة لتحسين جودة وأداء وسلاسة واجهات التطبيق."
                        else -> ""
                    }
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(goldColor.copy(alpha = 0.05f))
                            .border(1.dp, goldColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "لمسة تقدير وشكر مخصصة",
                                fontFamily = selectedFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = goldColor
                            )
                            Text(
                                text = phrase,
                                fontFamily = selectedFontFamily,
                                fontSize = 11.5.sp,
                                color = textColor,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun IraqPrayerTimesCard(
    context: Context,
    prefs: SharedPreferences?,
    selectedFontFamily: FontFamily,
    textColor: Color,
    secondaryTextColor: Color,
    goldColor: Color,
    cardColor: Color,
    isGlassModeEnabled: Boolean
) {
    var selectedCityId by remember {
        mutableStateOf(prefs?.getString("iraq_selected_city_id", "94824") ?: "94824")
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            val granted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
                          permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true
            if (granted) {
                detectLocationAndSetCity(context) { closest ->
                    selectedCityId = closest.id
                    prefs?.edit()?.putString("iraq_selected_city_id", closest.id)?.apply()
                    Toast.makeText(context, "تم تحديد موقعك بنجاح كـ: ${closest.name}", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "يرجى منح صلاحية الوصول للموقع الجغرافي لتحديد المحافظة تلقائياً.", Toast.LENGTH_LONG).show()
            }
        }
    )

    var prayerTimes by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isLoadingTimes by remember { mutableStateOf(true) }
    var refreshTrigger by remember { mutableStateOf(0) }

    var countdownText by remember { mutableStateOf("") }
    var nextPrayerName by remember { mutableStateOf("") }

    LaunchedEffect(prayerTimes) {
        while (true) {
            val nowMs = System.currentTimeMillis()
            val targets = mutableListOf<Pair<String, Long>>()
            for (name in listOf("صلاة الفجر", "الشروق", "صلاة الظهر", "صلاة المغرب")) {
                val timeStr = prayerTimes[name] ?: continue
                if (timeStr == "--:--" || timeStr.isEmpty()) continue
                val parts = timeStr.split(":")
                if (parts.size == 2) {
                    val hour = parts[0].trim().toIntOrNull() ?: continue
                    val min = parts[1].trim().toIntOrNull() ?: continue
                    val cal = Calendar.getInstance().apply {
                        timeInMillis = System.currentTimeMillis()
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, min)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    var targetMs = cal.timeInMillis
                    if (targetMs < nowMs) {
                        cal.add(Calendar.DAY_OF_YEAR, 1)
                        targetMs = cal.timeInMillis
                    }
                    targets.add(Pair(name, targetMs))
                }
            }
            val upcoming = targets.minByOrNull { it.second }
            if (upcoming != null) {
                val diffMs = upcoming.second - nowMs
                val diffSec = diffMs / 1000
                val hours = diffSec / 3600
                val minutes = (diffSec % 3600) / 60
                val seconds = diffSec % 60
                countdownText = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                nextPrayerName = upcoming.first
            } else {
                countdownText = ""
                nextPrayerName = ""
            }
            kotlinx.coroutines.delay(1000)
        }
    }

    LaunchedEffect(selectedCityId, refreshTrigger) {
        isLoadingTimes = true
        val times = IraqPrayerTimesFetcher.getOrUpdatePrayerTimes(context, selectedCityId, forceRefresh = (refreshTrigger > 0))
        prayerTimes = times
        
        // Save computed timings to iraq prefs for receiver to access
        val iraqPrefs = context.getSharedPreferences("iraq_prayer_times_prefs", Context.MODE_PRIVATE)
        val fajr = times["صلاة الفجر"]
        val dhuhr = times["صلاة الظهر"]
        val maghrib = times["صلاة المغرب"]
        
        val editor = iraqPrefs.edit()
        if (fajr != null) editor.putString("fajr_$selectedCityId", fajr)
        if (dhuhr != null) editor.putString("dhuhr_$selectedCityId", dhuhr)
        if (maghrib != null) editor.putString("maghrib_$selectedCityId", maghrib)
        editor.apply()
        
        // Also reschedule alerts to match new times
        if (prefs?.getBoolean("prayer_notifications_enabled", false) == true) {
            try {
                PrayerNotificationReceiver.rescheduleAllPrayers(context)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        isLoadingTimes = false
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "مواقيت الصلاة في العراق ",
                fontFamily = selectedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = goldColor
            )
            
            if (isLoadingTimes) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = goldColor,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "تحديث بالتزامن",
                    tint = goldColor.copy(alpha = 0.8f),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable {
                            refreshTrigger++
                        }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.08f, blurIntensity = 16.dp, shape = RoundedCornerShape(16.dp))
                .background(if (isGlassModeEnabled) Color.Transparent else cardColor, RoundedCornerShape(16.dp))
                .drawBehind {
                    if (!isGlassModeEnabled) {
                        val strokeWidth = 1.dp.toPx()
                        val step = 20.dp.toPx()
                        val col = goldColor.copy(alpha = 0.04f)
                        for (i in -size.height.toInt() until size.width.toInt() step step.toInt()) {
                            drawLine(
                                color = col,
                                start = androidx.compose.ui.geometry.Offset(i.toFloat(), 0f),
                                end = androidx.compose.ui.geometry.Offset(i.toFloat() + size.height, size.height),
                                strokeWidth = strokeWidth
                            )
                        }
                    }
                }
                .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val currentCityName = IraqPrayerTimesFetcher.getCityInfoById(selectedCityId).name

                Text(
                    text = "مواقيت محافظة $currentCityName المحدثة من قناة كربلاء الفضائية:",
                    fontFamily = selectedFontFamily,
                    fontSize = 11.5.sp,
                    color = secondaryTextColor,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IraqPrayerTimesFetcher.IraqCities.forEach { city ->
                        val isSelected = selectedCityId == city.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) goldColor else goldColor.copy(alpha = 0.05f))
                                .border(
                                    1.dp,
                                    if (isSelected) Color.Transparent else goldColor.copy(alpha = 0.15f),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    if (selectedCityId != city.id) {
                                        selectedCityId = city.id
                                        prefs?.edit()?.putString("iraq_selected_city_id", city.id)?.apply()
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = city.name,
                                fontFamily = selectedFontFamily,
                                color = if (isSelected) Color.Black else textColor,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                // Auto Location detection button
                Button(
                    onClick = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_COARSE_LOCATION,
                                android.Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = goldColor.copy(alpha = 0.12f), contentColor = goldColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "تحديد المحافظة تلقائياً حسب موقعك الحالي ",
                            fontFamily = selectedFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HorizontalDivider(color = goldColor.copy(alpha = 0.08f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مواقيت $currentCityName المباركة:",
                        fontFamily = selectedFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )

                    val isFallback = prayerTimes["is_fallback"] == "true"
                    val statusText = if (isFallback) "مواقيت تقريبية (أوفلاين)" else "مواقيت مؤكدة "
                    val statusColor = if (isFallback) goldColor.copy(alpha = 0.6f) else Color(0xFF30D158)
                    
                    Text(
                        text = statusText,
                        fontFamily = selectedFontFamily,
                        fontSize = 10.sp,
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (countdownText.isNotEmpty() && nextPrayerName.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.04f, blurIntensity = 8.dp, shape = RoundedCornerShape(10.dp))
                            .background(if (isGlassModeEnabled) Color.Transparent else goldColor.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                            .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = goldColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                val cleanName = nextPrayerName.replace("صلاة ", "")
                                Text(
                                    text = "الوقت المتبقي لـ $cleanName:",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }
                            Text(
                                text = countdownText,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = goldColor
                            )
                        }
                    }
                }

                val timesList = listOf(
                    Triple("صلاة الفجر", "الفجر", prayerTimes["صلاة الفجر"] ?: "--:--"),
                    Triple("الشروق", "الشروق", prayerTimes["الشروق"] ?: "--:--"),
                    Triple("صلاة الظهر", "الظهر", prayerTimes["صلاة الظهر"] ?: "--:--"),
                    Triple("صلاة المغرب", "المغرب", prayerTimes["صلاة المغرب"] ?: "--:--")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    timesList.forEach { (timeKey, timeLabel, timeVal) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (isGlassModeEnabled) Color.Transparent else goldColor.copy(alpha = 0.04f), RoundedCornerShape(10.dp))
                                .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = timeLabel,
                                fontFamily = selectedFontFamily,
                                fontSize = 11.sp,
                                color = secondaryTextColor,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = timeVal,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = goldColor
                            )
                        }
                    }
                }

                var prayerAlertsEnabled by remember {
                    mutableStateOf(prefs?.getBoolean("prayer_notifications_enabled", false) == true)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.03f, blurIntensity = 10.dp, shape = RoundedCornerShape(12.dp))
                        .background(if (isGlassModeEnabled) Color.Transparent else goldColor.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .clickable {
                            val newVal = !prayerAlertsEnabled
                            prayerAlertsEnabled = newVal
                            prefs?.edit()?.putBoolean("prayer_notifications_enabled", newVal)?.apply()
                            if (newVal) {
                                try {
                                    PrayerNotificationReceiver.rescheduleAllPrayers(context)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                                Toast.makeText(context, "تم تفعيل تنبيهات الأذان لكل صلاة في وقتها", Toast.LENGTH_SHORT).show()
                            } else {
                                try {
                                    PrayerNotificationReceiver.cancelAllPrayers(context)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                                Toast.makeText(context, "تم إلغاء وتصفير تنبيهات أوقات الصلاة", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = if (prayerAlertsEnabled) goldColor else textColor.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "تنبيهات أوقات الصلاة دقيقة بدقة ",
                                fontFamily = selectedFontFamily,
                                color = textColor,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (prayerAlertsEnabled) "سيقوم التطبيق بتنبيهك بمجرد حلول موعد الفجر والظهر والمغرب" else "منبه الأذان والصلوات معطل حالياً",
                                fontFamily = selectedFontFamily,
                                color = secondaryTextColor,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                    Switch(
                        checked = prayerAlertsEnabled,
                        onCheckedChange = { checked ->
                            prayerAlertsEnabled = checked
                            prefs?.edit()?.putBoolean("prayer_notifications_enabled", checked)?.apply()
                            if (checked) {
                                try {
                                    PrayerNotificationReceiver.rescheduleAllPrayers(context)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                                Toast.makeText(context, "تم تفعيل تنبيهات الأذان لكل صلاة في وقتها", Toast.LENGTH_SHORT).show()
                            } else {
                                try {
                                    PrayerNotificationReceiver.cancelAllPrayers(context)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                                Toast.makeText(context, "تم إلغاء وتصفير تنبيهات أوقات الصلاة", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = goldColor,
                            uncheckedThumbColor = goldColor.copy(alpha = 0.5f),
                            uncheckedTrackColor = Color.Transparent
                        )
                    )
                }

                if (prayerTimes["is_fallback"] == "true") {
                    Text(
                        text = " ملاحظة: لم يتمكن التطبيق من الاتصال بموقع قناة كربلاء، فتم عرض مواقيت تقريبية لليوم. انقر على علامة التحديث عند اتصالك بالإنترنت.",
                        fontFamily = selectedFontFamily,
                        fontSize = 9.5.sp,
                        color = secondaryTextColor.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

fun detectLocationAndSetCity(context: Context, onCityDetected: (CityInfo) -> Unit) {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    try {
        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        
        if (!isGpsEnabled && !isNetworkEnabled) {
            Toast.makeText(context, "الرجاء تفعيل ميزة الموقع GPS في جهازك أولاً", Toast.LENGTH_SHORT).show()
            return
        }
        
        val provider = if (isNetworkEnabled) LocationManager.NETWORK_PROVIDER else LocationManager.GPS_PROVIDER
        
        val location = locationManager.getLastKnownLocation(provider)
        if (location != null) {
            val closestCity = IraqPrayerTimesFetcher.findClosestCity(location.latitude, location.longitude)
            onCityDetected(closestCity)
        } else {
            locationManager.requestSingleUpdate(provider, object : LocationListener {
                override fun onLocationChanged(loc: Location) {
                    val closestCity = IraqPrayerTimesFetcher.findClosestCity(loc.latitude, loc.longitude)
                    onCityDetected(closestCity)
                }
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
            }, null)
            Toast.makeText(context, "جاري تحديد موقعك الجغرافي...", Toast.LENGTH_SHORT).show()
        }
    } catch (e: SecurityException) {
        Toast.makeText(context, "صلاحية الموقع الجغرافي مطلوبة لتحديد محافظتك.", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "فشل تحديد الموقع تلقائياً: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
    }
}
