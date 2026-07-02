package com.example

import com.example.Utils
import android.content.Context
import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.content.Intent
import android.net.Uri
import android.content.ContentValues
import android.provider.MediaStore
import android.os.Build
import android.os.Environment
import androidx.compose.foundation.horizontalScroll
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.core.content.FileProvider
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.database.AppDatabase
import com.example.database.FavoriteQuote
import com.example.ui.QuoteDetailOverlay
import androidx.compose.ui.util.lerp
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Calendar

data class CustomTheme(
    val id: Int,
    val name: String,
    val isDark: Boolean,
    val primaryColor: Color,
    val backgroundColor: Color,
    val cardColor: Color,
    val textColor: Color,
    val secondaryTextColor: Color
)

val AppThemes = listOf(
    CustomTheme(0, "الأباصير الذهبي", true, Color(0xFFE2C391), Color(0xFF0A0A0A), Color(0xFF1C1C1E), Color(0xFFF5F5F0), Color(0xFF8E8E93)),
    CustomTheme(1, "الزمرد الإسلامي", true, Color(0xFFD4AF37), Color(0xFF042010), Color(0xFF08331A), Color(0xFFFFFEE6), Color(0xFF8FA896)),
    CustomTheme(2, "القهوة النجدية", false, Color(0xFF8C6239), Color(0xFFFBF9F6), Color(0xFFFFFFFF), Color(0xFF3E2723), Color(0xFF8D6E63)),
    CustomTheme(3, "البرنز العتيق", true, Color(0xFFCD7F32), Color(0xFF1C1410), Color(0xFF2E201B), Color(0xFFFDFBF7), Color(0xFFB59A7A)),
    CustomTheme(4, "الياقوت الشرقي", true, Color(0xFFD4AF37), Color(0xFF051126), Color(0xFF0B2144), Color(0xFFFFFDD0), Color(0xFF8BA2C4)),
    CustomTheme(5, "ورق البردي المذهب", false, Color(0xFF996515), Color(0xFFF7EED6), Color(0xFFFCFDF9), Color(0xFF4A3B32), Color(0xFF7A6C65)),
    CustomTheme(6, "النقاء الفضي", false, Color(0xFF1C1C1E), Color(0xFFF2F2F7), Color(0xFFFFFFFF), Color(0xFF1C1C1E), Color(0xFF727278)),
    CustomTheme(7, "الكرز الدمشقي", false, Color(0xFF962D2D), Color(0xFFFCF6F6), Color(0xFFFFFFFF), Color(0xFF4A1212), Color(0xFF8E6A6A)),
    CustomTheme(8, "الفيروز العتيق", false, Color(0xFFC5A028), Color(0xFFE0F2F1), Color(0xFFFFFFFF), Color(0xFF004D40), Color(0xFF00796B)),
    CustomTheme(9, "الأرجواني الملكي", true, Color(0xFFD6C8FF), Color(0xFF120C1F), Color(0xFF1F1633), Color(0xFFF0EBFF), Color(0xFFA094BF)),
    CustomTheme(10, "النخيل البري", true, Color(0xFFCDE2B1), Color(0xFF131A12), Color(0xFF1E281C), Color(0xFFEBF5E0), Color(0xFF8FA387)),
    CustomTheme(11, "شمس الذهب", false, Color(0xFFDAA520), Color(0xFFFFFDF0), Color(0xFFFFFFFF), Color(0xFF5C4033), Color(0xFFD2B48C)),
    CustomTheme(12, "غابات الزيتون", true, Color(0xFFC5B358), Color(0xFF1B1F1C), Color(0xFF262C27), Color(0xFFE6EAE7), Color(0xFF8F9A92)),
    CustomTheme(13, "مساء الكثبان", true, Color(0xFFD27D2D), Color(0xFF201612), Color(0xFF2D201A), Color(0xFFFFE4C4), Color(0xFFA08F87)),
    CustomTheme(14, "كحلي دمشقي", true, Color(0xFFE2C391), Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFFF8FAFC), Color(0xFF94A3B8)),
    // 40 Extra Premium Themes
    CustomTheme(15, "الكوثر السماوي", true, Color(0xFFE3C492), Color(0xFF02162E), Color(0xFF05234A), Color(0xFFEDF5FE), Color(0xFF8BB5EA)),
    CustomTheme(16, "المحراب الأخضر", true, Color(0xFFF0D680), Color(0xFF021B10), Color(0xFF042D1B), Color(0xFFF2FFF5), Color(0xFF8BB99F)),
    CustomTheme(17, "الورد الطائفي", true, Color(0xFFE9967A), Color(0xFF22030B), Color(0xFF380816), Color(0xFFFFF0F3), Color(0xFFCD9CA9)),
    CustomTheme(18, "السور العتيق", true, Color(0xFFDE9966), Color(0xFF1D1510), Color(0xFF2D2018), Color(0xFFFFECE0), Color(0xFFA99388)),
    CustomTheme(19, "الليل القرطبي", true, Color(0xFFFAC962), Color(0xFF06091B), Color(0xFF0E1332), Color(0xFFEEF1FF), Color(0xFF818CB5)),
    CustomTheme(20, "العقيق اليماني", true, Color(0xFFEAA66E), Color(0xFF2A0808), Color(0xFF3F1111), Color(0xFFFAEEEE), Color(0xFFCDA0A0)),
    CustomTheme(21, "البافاري العباسي", true, Color(0xFFFABF5C), Color(0xFF0B0B0B), Color(0xFF1B1B1B), Color(0xFFFFFFFF), Color(0xFF909090)),
    CustomTheme(22, "الهلال الفضي", true, Color(0xFFDCDCDC), Color(0xFF121319), Color(0xFF1E212A), Color(0xFFF8F8FC), Color(0xFF9B9EA5)),
    CustomTheme(23, "المرجان البحري", false, Color(0xFFEE5253), Color(0xFFFFF5F5), Color(0xFFFFFFFF), Color(0xFF1D0303), Color(0xFF9C7171)),
    CustomTheme(24, "الزعفران الفارسي", true, Color(0xFFFFB300), Color(0xFF1C1311), Color(0xFF2C201C), Color(0xFFFFFCF5), Color(0xFFBCAAA4)),
    CustomTheme(25, "البحيرة التركية", true, Color(0xFFFFD54F), Color(0xFF00363A), Color(0xFF005962), Color(0xFFE0F7FA), Color(0xFF80DEEA)),
    CustomTheme(26, "رمل النفوذ", false, Color(0xFFBCAAA4), Color(0xFFFAF6F0), Color(0xFFFFFFFF), Color(0xFF4E342E), Color(0xFF8D6E63)),
    CustomTheme(27, "طين المدينة", true, Color(0xFFFABE63), Color(0xFF1C1B1A), Color(0xFF2A2928), Color(0xFFF7F5F2), Color(0xFF9E9A95)),
    CustomTheme(28, "الغسق النجفي", true, Color(0xFFFAC364), Color(0xFF20132B), Color(0xFF301D40), Color(0xFFF9F5FC), Color(0xFFB19CBF)),
    CustomTheme(29, "طراز بغدادي", true, Color(0xFFF5B041), Color(0xFF17202A), Color(0xFF212F3D), Color(0xFFFBFCFC), Color(0xFF85929E)),
    CustomTheme(30, "زهر البساتين", false, Color(0xFF2ECC71), Color(0xFFF4FDF7), Color(0xFFFFFFFF), Color(0xFF114F29), Color(0xFF63BA84)),
    CustomTheme(31, "شمس المغارب", true, Color(0xFFFF9F43), Color(0xFF1B1424), Color(0xFF2F1B3E), Color(0xFFFDFCFF), Color(0xFF9A8AAC)),
    CustomTheme(32, "الرخام الأندلسي", false, Color(0xFFD4AF37), Color(0xFFFFFCF9), Color(0xFFFFFFFF), Color(0xFF302D26), Color(0xFF8C8A81)),
    CustomTheme(33, "عرش بلقيس", true, Color(0xFFFFD700), Color(0xFF09291D), Color(0xFF0F402D), Color(0xFFEBFFF6), Color(0xFF9EBFB3)),
    CustomTheme(34, "نحاس دمشقي", true, Color(0xFFE28743), Color(0xFF1E1E1E), Color(0xFF2D2D2D), Color(0xFFFFFFFF), Color(0xFFAAAAAA)),
    CustomTheme(35, "سماء الكوفة", true, Color(0xFFF4D03F), Color(0xFF1B4F72), Color(0xFF21618C), Color(0xFFEBF5FB), Color(0xFF85C1E9)),
    CustomTheme(36, "نخيل دجلة", true, Color(0xFFFFC048), Color(0xFF0A1F0C), Color(0xFF163E19), Color(0xFFEEFFEE), Color(0xFF98BA9B)),
    CustomTheme(37, "الحبر العباسي", true, Color(0xFFFAC962), Color(0xFF05111B), Color(0xFF0B2135), Color(0xFFEDF6FE), Color(0xFF7E97AE)),
    CustomTheme(38, "مسك الغزال", true, Color(0xFFFFB85C), Color(0xFF030303), Color(0xFF121212), Color(0xFFE1E1E1), Color(0xFF8D8D8D)),
    CustomTheme(39, "الفجر الصادق", true, Color(0xFFFFC0D9), Color(0xFF181528), Color(0xFF24203D), Color(0xFFF9F5FC), Color(0xFFB2A9D6)),
    CustomTheme(40, "جوهر البحرين", true, Color(0xFFC7ECEE), Color(0xFF130F40), Color(0xFF1B145E), Color(0xFFF3F2FA), Color(0xFF958FC5)),
    CustomTheme(41, "تراب كربلاء", true, Color(0xFFFFBD69), Color(0xFF251105), Color(0xFF3B1F0D), Color(0xFFFFF6F0), Color(0xFFC1B0A6)),
    CustomTheme(42, "عشب الروضة", true, Color(0xFFFFEAA7), Color(0xFF004D40), Color(0xFF00796B), Color(0xFFFFFCF0), Color(0xFF80CBC4)),
    CustomTheme(43, "درّ البحرين", false, Color(0xFF00D2D3), Color(0xFFFAFDFC), Color(0xFFFFFFFF), Color(0xFF1D2F2E), Color(0xFF7AA5A4)),
    CustomTheme(44, "ليالي الحجاز", true, Color(0xFFFAC575), Color(0xFF1A1A24), Color(0xFF292938), Color(0xFFF8F5FF), Color(0xFFABA1C9)),
    CustomTheme(45, "أستار الكعبة", true, Color(0xFFFFD700), Color(0xFF000000), Color(0xFF151515), Color(0xFFF5F5F5), Color(0xFF999999)),
    CustomTheme(46, "شجر الأرز", true, Color(0xFFE2C391), Color(0xFF0F2615), Color(0xFF183D21), Color(0xFFEDFFF2), Color(0xFF8EAB93)),
    CustomTheme(47, "حجر الفيروز", true, Color(0xFFE2C391), Color(0xFF00272B), Color(0xFF003E44), Color(0xFFE0F7FA), Color(0xFF85B1B5)),
    CustomTheme(48, "ريحان الجنتين", true, Color(0xFFC3E6CB), Color(0xFF152A18), Color(0xFF224227), Color(0xFFEFFDF2), Color(0xFF9FC5A6)),
    CustomTheme(49, "فضة فاطمية", true, Color(0xFFE0E0E0), Color(0xFF0D1B2A), Color(0xFF1B263B), Color(0xFFE0E1DD), Color(0xFF778DA9)),
    CustomTheme(50, "الخزامى النجدية", true, Color(0xFFEDD2FE), Color(0xFF130E20), Color(0xFF211933), Color(0xFFF9F1FD), Color(0xFFAFA2C2)),
    CustomTheme(51, "جمر الغضا", true, Color(0xFFFF4D4D), Color(0xFF110101), Color(0xFF240303), Color(0xFFFFF0F0), Color(0xFFCD9A9A)),
    CustomTheme(52, "قرنفل الشام", true, Color(0xFFFF8B8B), Color(0xFF1A080A), Color(0xFF2B1014), Color(0xFFFFF2F3), Color(0xFFC79E9E)),
    CustomTheme(53, "جبال الأطلس", false, Color(0xFFE74C3C), Color(0xFFFDEDEC), Color(0xFFFFFFFF), Color(0xFF4A1009), Color(0xFFA0726E)),
    CustomTheme(54, "الذهب الصافي", true, Color(0xFFD4AF37), Color(0xFF0E0E0E), Color(0xFF1E1E1E), Color(0xFFFFFFFF), Color(0xFF909090)),
    CustomTheme(55, "عاشوراء ومحرم", true, Color(0xFFC01F1F), Color(0xFF070708), Color(0xFF141416), Color(0xFFE2E2E2), Color(0xFF90909A))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Utils.transparentStatusBar(window)
        Utils.transparentNavigationBar(window)
        enableEdgeToEdge()

        // Initialize global crash handler to save error logs in text file
        try {
            ErrorLogger.initCrashHandler(applicationContext)
            // Auto save existing crash logs to Downloads directly on launch
            val logFile = ErrorLogger.getLogFile(applicationContext)
            if (logFile.exists() && logFile.length() > 0) {
                ErrorLogger.saveLogToDownloads(applicationContext)
            }
        } catch (t: Throwable) {
            t.printStackTrace()
        }

        // Increment launch counter for secure 5-launcher popup
        val currentLaunchCount = try {
            SecurityUtils.incrementLaunchCount(this)
        } catch (t: Throwable) {
            1
        }

        setContent {
            val context = LocalContext.current
            val prefs = remember { SecurePrefs.getSecurePrefs(context, "app_settings") }
            val sanctuaryViewModel: SanctuaryViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
            val sanctuaryState by sanctuaryViewModel.uiState.collectAsState()

            var forceMuharramTheme = false
            var allowMuharramTheme = false
            var isMuharramActive = false
            val isHijriDateMuharram = false

            val scope = rememberCoroutineScope()

            // Automatically clear any permanent lock flag to guarantee the app remains fully accessible
            LaunchedEffect(Unit) {
                try {
                    if (prefs.getBoolean("is_permanently_locked_for_abuse", false)) {
                        prefs.edit().putBoolean("is_permanently_locked_for_abuse", false).apply()
                    }
                } catch (e: Throwable) {
                    if (e is kotlin.coroutines.cancellation.CancellationException) throw e
                }
            }

            var isPermanentlyLocked by remember { mutableStateOf(false) }
            var isTemporaryLockTriggered by remember { mutableStateOf(false) }

            var showSplashScreen by remember { mutableStateOf(true) }
            var selectedThemeIndex by remember {
                mutableStateOf(
                    try { prefs.getInt("selected_theme_index", 0) } catch (e: Throwable) { 0 }
                )
            }
            var quoteFontSize by remember {
                mutableStateOf(
                    try { prefs.getFloat("quote_font_size", 18f) } catch (e: Throwable) { 18f }
                )
            }
            var customFontPath: String? by remember { mutableStateOf(null) }

            var customHarakatColorInt by remember {
                mutableStateOf(
                    try { prefs.getInt("custom_harakat_color", -1) } catch (e: Throwable) { -1 }
                )
            }
            var customWordsColorInt by remember {
                mutableStateOf(
                    try { prefs.getInt("custom_words_color", -1) } catch (e: Throwable) { -1 }
                )
            }
            
            var isGlassModeEnabled by remember { mutableStateOf(false) }

            val customThemePrimary = try {
                Color(prefs.getInt("custom_theme_primary", 0xFFE2C391.toInt()))
            } catch (e: Throwable) {
                Color(0xFFE2C391)
            }
            val customThemeBackground = try {
                Color(prefs.getInt("custom_theme_background", 0xFF0A0A0A.toInt()))
            } catch (e: Throwable) {
                Color(0xFF0A0A0A)
            }
            val customThemeCard = try {
                Color(prefs.getInt("custom_theme_card", 0xFF1C1C1E.toInt()))
            } catch (e: Throwable) {
                Color(0xFF1C1C1E)
            }
            val customThemeText = try {
                Color(prefs.getInt("custom_theme_text", 0xFFF5F5F0.toInt()))
            } catch (e: Throwable) {
                Color(0xFFF5F5F0)
            }
            
            val activeThemesList = AppThemes + CustomTheme(99, "ثيمك الخاص", true, customThemePrimary, customThemeBackground, customThemeCard, customThemeText, customThemeText.copy(alpha = 0.6f))
            
            val safeThemeIndex = if (selectedThemeIndex == 99) activeThemesList.size - 1 else (if (selectedThemeIndex in 0 until AppThemes.size) selectedThemeIndex else 0)
            val currentTheme = activeThemesList[safeThemeIndex]

            val isDarkMode = if (isMuharramActive) true else currentTheme.isDark
            val goldColor = if (isMuharramActive) Color(0xFFC01F1F) else currentTheme.primaryColor
            val backgroundColor = if (isMuharramActive) Color(0xFF070708) else currentTheme.backgroundColor
            val cardColor = if (isMuharramActive) Color(0xFF141416) else currentTheme.cardColor
            val textColor = if (isMuharramActive) Color(0xFFE2E2E2) else currentTheme.textColor
            val secondaryTextColor = if (isMuharramActive) Color(0xFF90909A) else currentTheme.secondaryTextColor

            val activeHarakatColor = if (customHarakatColorInt == -1) goldColor else Color(customHarakatColorInt)
            val activeWordsColor = if (customWordsColorInt == -1) textColor else Color(customWordsColorInt)

            val lightGold = Color(0xFFF5F5F0)
            val borderGold = goldColor.copy(alpha = 0.15f)
            val darkGreen = cardColor
            val tabSelectedColor = goldColor

            // Amiri custom font loaded from ttf resource safely
            val amiriFontFamily = remember {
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
    }
            
            // Choose between Amiri and user selected custom font
            val selectedFontFamily = remember(customFontPath, amiriFontFamily) {
                if (customFontPath != null) {
                    try {
                        val file = File(customFontPath!!)
                        if (file.exists()) {
                            FontFamily(Typeface.createFromFile(file))
                        } else {
                            amiriFontFamily
                        }
                    } catch (e: Throwable) {
                        try {
                            ErrorLogger.logError(context, "FONT_LOAD", "Failed to load custom system font from path $customFontPath", e)
                        } catch (t: Throwable) {}
                        amiriFontFamily
                    }
                } else {
                    amiriFontFamily
                }
            }

            val appThemeStyle = if (isDarkMode) {
                darkColorScheme(
                    primary = goldColor,
                    secondary = goldColor,
                    background = backgroundColor,
                    surface = cardColor,
                    onBackground = textColor,
                    onSurface = textColor
                )
            } else {
                lightColorScheme(
                    primary = textColor,
                    secondary = goldColor,
                    background = backgroundColor,
                    surface = cardColor,
                    onBackground = textColor,
                    onSurface = textColor
                )
            }

                    MaterialTheme(colorScheme = appThemeStyle) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isGlassModeEnabled) {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF0F2027),
                                        Color(0xFF203A43),
                                        Color(0xFF2C5364)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(colors = listOf(backgroundColor, backgroundColor))
                            }
                        )
                ) {
                    AppMainLayout(
                        isDarkMode = isDarkMode,
                        onDarkModeToggle = {
                            val newIdx = if (isDarkMode) 6 else 0
                            selectedThemeIndex = newIdx
                            prefs?.edit()?.putInt("selected_theme_index", newIdx)?.apply()
                        },
                        selectedFontIndex = selectedThemeIndex, // Repurposed index to select 15 themes
                        onFontIndexChange = {
                            selectedThemeIndex = it
                            prefs?.edit()?.putInt("selected_theme_index", it)?.apply()
                        },
                        quoteFontSize = quoteFontSize,
                        onFontSizeChange = {
                            quoteFontSize = it
                            prefs?.edit()?.putFloat("quote_font_size", it)?.apply()
                        },
                        selectedFontFamily = selectedFontFamily,
                        textColor = textColor,
                        secondaryTextColor = secondaryTextColor,
                        goldColor = goldColor,
                        lightGold = lightGold,
                        borderGold = borderGold,
                        darkGreen = darkGreen,
                        backgroundColor = backgroundColor,
                        cardColor = cardColor,
                        tabSelectedColor = tabSelectedColor,
                        launchCount = currentLaunchCount,
                        onExitActivity = { finish() },
                        customFontPath = customFontPath,
                        onCustomFontPathChange = {
                            customFontPath = it
                            prefs?.edit()?.putString("custom_font_path", it)?.apply()
                        },
                        onPermanentLockTriggered = { isPermanentlyLocked = true },
                        activeHarakatColor = activeHarakatColor,
                        activeWordsColor = activeWordsColor,
                        customHarakatColorInt = customHarakatColorInt,
                        onCustomHarakatColorChange = { customHarakatColorInt = it },
                        customWordsColorInt = customWordsColorInt,
                        onCustomWordsColorChange = { customWordsColorInt = it },
                        isMuharramActive = isMuharramActive,
                        forceMuharramTheme = forceMuharramTheme,
                        onMuharramActiveChange = { flag ->
                            if (flag) {
                                allowMuharramTheme = true
                                prefs?.edit()?.putBoolean("allow_muharram_theme", true)?.apply()
                                if (!isHijriDateMuharram) {
                                    forceMuharramTheme = true
                                    prefs?.edit()?.putBoolean("force_muharram_theme", true)?.apply()
                                }
                            } else {
                                allowMuharramTheme = false
                                forceMuharramTheme = false
                                prefs?.edit()?.putBoolean("allow_muharram_theme", false)?.apply()
                                prefs?.edit()?.putBoolean("force_muharram_theme", false)?.apply()
                            }
                        },
                        sanctuaryState = sanctuaryState,
                        sanctuaryViewModel = sanctuaryViewModel,
                        isGlassModeEnabled = isGlassModeEnabled,
                        onGlassModeToggle = { isGlassModeEnabled = it }
                    )

                    // Elegant Islamic gold & slate Splash Screen overlay
                    AnimatedVisibility(
                        visible = showSplashScreen,
                        enter = fadeIn(animationSpec = tween(400)),
                        exit = fadeOut(animationSpec = tween(600))
                    ) {
                        // Launch a delay timer to auto-dismiss splash screen nicely after 2.2 seconds
                        LaunchedEffect(Unit) {
                            kotlinx.coroutines.delay(2200)
                            showSplashScreen = false
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF0F1012), Color(0xFF1C1C20), Color(0xFF050506))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            // Beautiful golden Islamic geometric border corner elements
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp)
                                    .border(1.dp, Color(0x33E2C391), RoundedCornerShape(16.dp))
                            ) {
                                // Rub el Hizb ornament centered representation
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    // Golden decorative crest icon
                                    Text(
                                        text = "﴿ ۞ ﴾",
                                        fontFamily = selectedFontFamily,
                                        fontSize = 52.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE2C391),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Text(
                                        text = "رَوَافِدُ الْحِكْمَةِ",
                                        fontFamily = selectedFontFamily,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE2C391),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "درر وحكم أمير المؤمنين علي بن أبي طالب ﴿؏﴾",
                                        fontFamily = selectedFontFamily,
                                        fontSize = 14.sp,
                                        color = Color(0xFFFFFDD0).copy(alpha = 0.85f),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(48.dp))
                                }

                                // Bottom publisher branding
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "روافد الحكمة - قلعة التقنيات",
                                        fontFamily = selectedFontFamily,
                                        fontSize = 12.sp,
                                        color = Color(0xFFE2C391).copy(alpha = 0.7f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "المنصة الرسمية المعتمدة | TechCsl@",
                                        fontFamily = selectedFontFamily,
                                        fontSize = 10.sp,
                                        color = Color(0xFF8E8E93)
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

@Composable
fun AppMainLayout(
    isDarkMode: Boolean,
    onDarkModeToggle: () -> Unit,
    selectedFontIndex: Int,
    onFontIndexChange: (Int) -> Unit,
    quoteFontSize: Float,
    onFontSizeChange: (Float) -> Unit,
    selectedFontFamily: FontFamily,
    textColor: Color,
    secondaryTextColor: Color,
    goldColor: Color,
    lightGold: Color,
    borderGold: Color,
    darkGreen: Color,
    backgroundColor: Color,
    cardColor: Color,
    tabSelectedColor: Color,
    launchCount: Int,
    onExitActivity: () -> Unit,
    customFontPath: String?,
    onCustomFontPathChange: (String?) -> Unit,
    onPermanentLockTriggered: () -> Unit,
    activeHarakatColor: Color,
    activeWordsColor: Color,
    customHarakatColorInt: Int,
    onCustomHarakatColorChange: (Int) -> Unit,
    customWordsColorInt: Int,
    onCustomWordsColorChange: (Int) -> Unit,
    isMuharramActive: Boolean,
    forceMuharramTheme: Boolean,
    onMuharramActiveChange: (Boolean) -> Unit,
    sanctuaryState: SanctuaryUiState,
    sanctuaryViewModel: SanctuaryViewModel,
    isGlassModeEnabled: Boolean,
    onGlassModeToggle: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val db = remember {
        try {
            AppDatabase.getDatabase(context)
        } catch (t: Throwable) {
            try {
                ErrorLogger.logError(context, "DATABASE_INIT_FAILED", "Failed to build database", t)
            } catch (ex: Throwable) {}
            null
        }
    }
    val dao = remember {
        try {
            db?.favoriteQuoteDao()
        } catch (t: Throwable) {
            try {
                ErrorLogger.logError(context, "DAO_INIT_FAILED", "Failed to get DAO", t)
            } catch (ex: Throwable) {}
            null
        }
    }

    var currentTab by remember { mutableStateOf(0) } // 0: Feed, 1: Favorites, 2: Daily, 3: Settings
    var isTopBarVisible by remember { mutableStateOf(true) }
    
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val delta = available.y
                if (delta < -12f) {
                    if (isTopBarVisible) {
                        isTopBarVisible = false
                    }
                } else if (delta > 20f) {
                    if (!isTopBarVisible) {
                        isTopBarVisible = true
                    }
                }
                return Offset.Zero
            }
        }
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("الكل") }
    var favoritesList by remember { mutableStateOf<List<String>>(emptyList()) }

    // SharedPreferences to read and edit the custom font configuration
    val prefs = remember { SecurePrefs.getSecurePrefs(context, "app_settings") }

    // Launcher for selecting font files from the phone storage
    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let {
                try {
                    val inputStream = context.contentResolver.openInputStream(it)
                    if (inputStream != null) {
                        val destinationFile = File(context.filesDir, "user_custom_font.ttf")
                        val outputStream = FileOutputStream(destinationFile)
                        inputStream.copyTo(outputStream)
                        inputStream.close()
                        outputStream.close()
                        
                        val fontPath = destinationFile.absolutePath
                        prefs.edit().putString("custom_font_path", fontPath).apply()
                        onCustomFontPathChange(fontPath)
                        Toast.makeText(context, "تم تطبيق وتفعيل خطك المخصص بنجاح!", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    ErrorLogger.logError(context, "FONT_PICKER_HANDLER", "Failed copying chosen font uri: $it", e)
                    Toast.makeText(context, "فشل تحميل ملف الخط المحدد. يرجى اختيار ملف خط صالح ttf أو otf.", Toast.LENGTH_LONG).show()
                }
            }
        }
    )

    // Log viewing states
    var showLogsDialog by remember { mutableStateOf(false) }
    var logsContent by remember { mutableStateOf("") }

    // Double-back exit prompt state
    var showExitDialog by remember { mutableStateOf(false) }

    // Secure Telegram sub dialog state
    var showTelegramDialog by remember { mutableStateOf(false) }

    // Custom Export States (many background options, 4K transparent mode, save/share)
    var activeQuoteToExport by remember { mutableStateOf<String?>(null) }
    var selectedExportBgIndex by remember { mutableIntStateOf(0) }

    // AI Explanation States
    var textToExplainByAi by remember { mutableStateOf("") }
    var typeToExplainByAi by remember { mutableStateOf("") }
    var showAiExplanationDialog by remember { mutableStateOf(false) }
    var showAiBioQuoteDialog by remember { mutableStateOf(false) }
    var bioEventsFullText by remember { mutableStateOf("") }

    // New customized export states
    var customExportBgUri by remember { mutableStateOf<String?>(null) }
    var selectedExportSizeIndex by remember { mutableStateOf(0) } // 0: 1:1, 1: 9:16, 2: 16:9, 3: 4K
    var exportBlurIntensity by remember { mutableStateOf(10f) }
    var exportBlurEnabled by remember { mutableStateOf(true) }

    // Video export states
    var isVideoExporting by remember { mutableStateOf(false) }
    var videoExportProgress by remember { mutableStateOf(0f) }
    var videoExportStatus by remember { mutableStateOf("") }

    var customAudioUri by remember { mutableStateOf<Uri?>(null) }
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let {
                customAudioUri = it
                Toast.makeText(context, "تم تحميل ملف المناجاة المرفق بنجاح!", Toast.LENGTH_SHORT).show()
            }
        }
    )

    // Custom image background picker launcher
    val bgImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let {
                customExportBgUri = it.toString()
                Toast.makeText(context, "تم تحميل خلفية مخصصة بنجاح!", Toast.LENGTH_SHORT).show()
            }
        }
    )

    // User customized theme colors custom builder
    var customThemePrimaryInt by remember { mutableStateOf(try { prefs?.getInt("custom_theme_primary", 0xFFE2C391.toInt()) ?: 0xFFE2C391.toInt() } catch (e: Throwable) { 0xFFE2C391.toInt() }) }
    var customThemeBackgroundInt by remember { mutableStateOf(try { prefs?.getInt("custom_theme_background", 0xFF0A0A0A.toInt()) ?: 0xFF0A0A0A.toInt() } catch (e: Throwable) { 0xFF0A0A0A.toInt() }) }

    // Custom client-side added quotes persisted locally
    var showAddQuoteDialog by remember { mutableStateOf(false) }
    var showAiQuoteGenDialog by remember { mutableStateOf(false) }
    var aiQuoteGenTitle by remember { mutableStateOf("") }
    
    var showAiPoemGenDialog by remember { mutableStateOf(false) }
    var showAiClassificationDialog by remember { mutableStateOf(false) }
    
    var userCustomPoemsList by remember {
        mutableStateOf(
            try {
                val json = prefs?.getString("user_custom_poems_v3", "[]") ?: "[]"
                val arr = org.json.JSONArray(json)
                val list = mutableListOf<Poem>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val t = obj.getString("title")
                    val linesArr = obj.getJSONArray("lines")
                    val lines = mutableListOf<String>()
                    for (j in 0 until linesArr.length()) {
                        lines.add(linesArr.getString(j))
                    }
                    list.add(Poem(t, lines))
                }
                list.toList()
            } catch (e: Throwable) {
                emptyList<Poem>()
            }
        )
    }

    val saveCustomPoems = remember(prefs) {
        { list: List<Poem> ->
            try {
                val arr = org.json.JSONArray()
                list.forEach { p ->
                    val obj = org.json.JSONObject()
                    obj.put("title", p.title)
                    val linesArr = org.json.JSONArray()
                    p.lines.forEach { linesArr.put(it) }
                    obj.put("lines", linesArr)
                    arr.put(obj)
                }
                prefs?.edit()?.putString("user_custom_poems_v3", arr.toString())?.apply()
                Unit
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }
    var userCustomQuotesList by remember {
        mutableStateOf(
            try {
                prefs?.getString("user_custom_quotes", "")?.split("###")?.filter { it.isNotBlank() } ?: emptyList()
            } catch (e: Throwable) {
                emptyList()
            }
        )
    }

    // Interactive audio recitations state
    var isAudioPlaying by remember { mutableStateOf(false) }
    var currentAudioName by remember { mutableStateOf("توقف مبارك") }
    val mediaPlayer = remember {
        try {
            android.media.MediaPlayer()
        } catch (e: Throwable) {
            null
        }
    }

    // Cleanup players on exit
    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            } catch (e: Exception) {}
        }
    }

    // Comprehensive Element Controls (Size, Shape, Visibility)
    var elementsScaleFactor by remember { mutableStateOf(try { prefs?.getFloat("app_elements_size_scale", 1.0f) ?: 1.0f } catch (e: Throwable) { 1.0f }) }
    var elementsShapeIndex by remember { mutableStateOf(try { prefs?.getInt("app_elements_shape_index", 2) ?: 2 } catch (e: Throwable) { 2 }) } // 0: Sharp, 1: Semi-Rounded, 2: Rounded, 3: Circular
    
    val appCustomShape = remember(elementsShapeIndex) {
        when (elementsShapeIndex) {
            0 -> RoundedCornerShape(0.dp)
            1 -> RoundedCornerShape(8.dp)
            2 -> RoundedCornerShape(16.dp)
            3 -> RoundedCornerShape(28.dp)
            else -> RoundedCornerShape(16.dp)
        }
    }

    var showOrnamentalCrest by remember { mutableStateOf(try { prefs?.getBoolean("show_ornamental_crest", true) ?: true } catch (e: Throwable) { true }) }
    var showNavLabels by remember { mutableStateOf(try { prefs?.getBoolean("show_nav_labels", true) ?: true } catch (e: Throwable) { true }) }
    var showAddFab by remember { mutableStateOf(try { prefs?.getBoolean("show_add_fab", true) ?: true } catch (e: Throwable) { true }) }
    var fabShapeIndex by remember { mutableStateOf(try { prefs?.getInt("fab_shape_index", 0) ?: 0 } catch (e: Throwable) { 0 }) }
    var fabOpacity by remember { mutableStateOf(try { prefs?.getFloat("fab_opacity", 1.0f) ?: 1.0f } catch (e: Throwable) { 1.0f }) }
    var fabPositionIndex by remember { mutableStateOf(try { prefs?.getInt("fab_position_index", 0) ?: 0 } catch (e: Throwable) { 0 }) }
    var showNotificationHistory by remember { mutableStateOf(try { prefs?.getBoolean("show_notification_history", true) ?: true } catch (e: Throwable) { true }) }
    var showAudioQuickBar by remember { mutableStateOf(try { prefs?.getBoolean("show_audio_quick_bar", true) ?: true } catch (e: Throwable) { true }) }
    var showHelpSection by remember { mutableStateOf(try { prefs?.getBoolean("show_help_section", true) ?: true } catch (e: Throwable) { true }) }
    var showContributorsBox by remember { mutableStateOf(try { prefs?.getBoolean("show_contributors_box", true) ?: true } catch (e: Throwable) { true }) }
    var showVideoInstructions by remember { mutableStateOf(try { prefs?.getBoolean("show_video_instructions", true) ?: true } catch (e: Throwable) { true }) }

    var selectedQuoteForDetail by remember { mutableStateOf<String?>(null) }
    var showCategoriesBar by remember { mutableStateOf(try { prefs?.getBoolean("show_categories_bar", true) ?: true } catch (e: Throwable) { true }) }
    var showQuoteExplanations by remember { mutableStateOf(try { prefs?.getBoolean("show_quote_explanations", true) ?: true } catch (e: Throwable) { true }) }
    
    // Grid of 20 Internal App Icons system
    var selectedInternalIconIndex by remember { mutableStateOf(try { prefs?.getInt("selected_internal_app_icon_index", 0) ?: 0 } catch (e: Throwable) { 0 }) }
    
    val internalIconsList = remember {
        listOf(
            Icons.Default.Info,
            Icons.Default.Favorite,
            Icons.Default.Info,
            Icons.Default.Home,
            Icons.Default.PlayArrow,
            Icons.Default.Lock,
            Icons.Default.Face,
            Icons.Default.DateRange,
            Icons.Default.List,
            Icons.Default.Notifications,
            Icons.Default.Person,
            Icons.Default.Search,
            Icons.Default.Settings,
            Icons.Default.ThumbUp,
            Icons.Default.Build,
            Icons.Default.Share,
            Icons.Default.Edit,
            Icons.Default.Menu,
            Icons.Default.Refresh,
            Icons.Default.Check
        )
    }
    val chosenAppIcon = internalIconsList.getOrElse(selectedInternalIconIndex) { Icons.Default.Info }

    // Startup interactive wisdom overlay
    var showStartupOverlay by remember { mutableStateOf(true) }
    val startupQuote = remember { QuotesData.quotes.random() }

    // Notification hour and enablement configurations
    var notificationHour by remember { mutableStateOf(try { prefs?.getInt("notification_hour", 9) ?: 9 } catch (e: Throwable) { 9 }) }
    var isNotificationsEnabled by remember { mutableStateOf(try { prefs?.getBoolean("notifications_enabled", true) ?: true } catch (e: Throwable) { true }) }

    var notificationHistoryList by remember { mutableStateOf<List<String>>(emptyList()) }

    var isTemporaryLockTriggered by remember { mutableStateOf(false) }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                DailyNotificationReceiver.rescheduleNotification(context, notificationHour, true)
            } catch (t: Throwable) {
                t.printStackTrace()
            }
        }
    }

    // Trigger exact notification alarm config once on start
    LaunchedEffect(Unit) {
        try {
            DailyNotificationReceiver.rescheduleNotification(context, notificationHour, isNotificationsEnabled)
        } catch (t: Throwable) {
            if (t is kotlin.coroutines.cancellation.CancellationException) throw t
            try {
                ErrorLogger.logError(context, "LAUNCH_ALARM_FAILED", "Failed rescheduling notification on start", t)
            } catch (ex: Throwable) {}
        }
        
        try {
            // Load initial favorites from database safely
            dao?.getAllFavorites()?.collect { entityList ->
                favoritesList = entityList.map { it.quoteText }
            }
        } catch (t: Throwable) {
            if (t is kotlin.coroutines.cancellation.CancellationException) throw t
            try {
                ErrorLogger.logError(context, "DATABASE_LOAD_FAILED", "Failed loading initial favorites", t)
            } catch (ex: Throwable) {}
            favoritesList = emptyList()
        }
    }

    LaunchedEffect(Unit) {
        try {
            // Load, cache and initialize the notification history panel
            notificationHistoryList = DailyNotificationReceiver.getNotificationHistory(context)
            if (notificationHistoryList.isEmpty()) {
                val initial = listOf(
                    "سِيرَةُ الْمَرْءِ تُنْبِئُ عَنْ سَرِيرَتِهِ.",
                    "مَنْ كَسَاهُ الْحَيَاءُ ثَوْبَهُ لَمْ يَرَ النَّاسُ عَيْبَهُ.",
                    "عُمِلَ بِالْحَقِّ لأَنَّ الْعَامِلَ بِهِ يُسْعَدْ."
                )
                initial.forEach {
                    try {
                        DailyNotificationReceiver.addNotificationToHistory(context, it)
                    } catch (e: Throwable) {
                        if (e is kotlin.coroutines.cancellation.CancellationException) throw e
                    }
                }
                notificationHistoryList = DailyNotificationReceiver.getNotificationHistory(context)
            }
        } catch (t: Throwable) {
            if (t is kotlin.coroutines.cancellation.CancellationException) throw t
            try {
                ErrorLogger.logError(context, "NOTIF_HISTORY_FAILED", "Failed loading notification history on start", t)
            } catch (ex: Throwable) {}
        }
    }

    // Launch Counter 5-Times Logic
    LaunchedEffect(launchCount) {
        if (launchCount >= 5 && !SecurityUtils.isUserSubscribed(context)) {
            showTelegramDialog = true
        }
    }

    // Back button override
    BackHandler {
        showExitDialog = true
    }

    // Modularized Dialogs called cleanly to keep memory and method bytecode footprint small
    TelegramSubscriptionDialog(
        show = showTelegramDialog,
        cardColor = cardColor,
        goldColor = goldColor,
        textColor = textColor,
        secondaryTextColor = secondaryTextColor,
        selectedFontFamily = selectedFontFamily,
        onDismiss = { showTelegramDialog = false },
        onSubscribe = {
            SecurityUtils.markUserAsSubscribed(context)
            showTelegramDialog = false
            SecurityUtils.openTelegramSecurely(context)
        }
    )

    ExitConfirmDialog(
        show = showExitDialog,
        cardColor = cardColor,
        goldColor = goldColor,
        textColor = textColor,
        selectedFontFamily = selectedFontFamily,
        onDismiss = { showExitDialog = false },
        onExit = {
            showExitDialog = false
            onExitActivity()
        }
    )

    AddQuoteDialog(
        show = showAddQuoteDialog,
        cardColor = cardColor,
        goldColor = goldColor,
        textColor = textColor,
        selectedFontFamily = selectedFontFamily,
        onDismiss = { showAddQuoteDialog = false },
        onSaveQuote = { text ->
            val updatedList = userCustomQuotesList + text.trim()
            userCustomQuotesList = updatedList
            prefs?.edit()?.putString("user_custom_quotes", updatedList.joinToString("###"))?.apply()
            showAddQuoteDialog = false
            Toast.makeText(context, "تمت إضافة الدرة الجديدة بنجاح!", Toast.LENGTH_SHORT).show()
        }
    )

    SystemDiagnosticsDialog(
        show = showLogsDialog,
        cardColor = cardColor,
        goldColor = goldColor,
        backgroundColor = backgroundColor,
        textColor = textColor,
        selectedFontFamily = selectedFontFamily,
        logsContent = logsContent,
        onDismiss = { showLogsDialog = false }
    )

    val calendarPartsOuter = if (sanctuaryState.hijri != "غير متوفر" && sanctuaryState.hijri.isNotEmpty()) {
        sanctuaryState.hijri.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    } else {
        emptyList()
    }
    val hDateStrOuter = if (calendarPartsOuter.isNotEmpty()) calendarPartsOuter[0] else ""
    val gDateStrOuter = if (calendarPartsOuter.size >= 2) calendarPartsOuter[1] else ""

    QuoteExportDialog(
        activeQuote = activeQuoteToExport,
        selectedFontFamily = selectedFontFamily,
        goldColor = goldColor,
        context = context,
        customExportBgUri = customExportBgUri,
        customAudioUri = customAudioUri,
        coroutineScope = coroutineScope,
        onPickImage = { bgImagePickerLauncher.launch("image/*") },
        onPickAudio = { audioPickerLauncher.launch("audio/*") },
        onDismiss = { activeQuoteToExport = null },
        hijriDateStr = hDateStrOuter,
        gregorianDateStr = gDateStrOuter
    )

    AiExplanationDialog(
        isOpen = showAiExplanationDialog,
        textToExplain = textToExplainByAi,
        explanationType = typeToExplainByAi,
        goldColor = goldColor,
        textColor = textColor,
        secondaryTextColor = secondaryTextColor,
        cardColor = cardColor,
        backgroundColor = backgroundColor,
        selectedFontFamily = selectedFontFamily,
        onDismiss = { showAiExplanationDialog = false }
    )

    AiBioQuoteDialog(
        isOpen = showAiBioQuoteDialog,
        onDismiss = { showAiBioQuoteDialog = false },
        bioEventsText = bioEventsFullText,
        goldColor = goldColor,
        textColor = textColor,
        secondaryTextColor = secondaryTextColor,
        cardColor = cardColor,
        selectedFontFamily = selectedFontFamily
    )

    AiQuoteGenDialog(
        isOpen = showAiQuoteGenDialog,
        onDismiss = { showAiQuoteGenDialog = false },
        onSuccess = { generatedQuoteText ->
            val fullQuote = if (aiQuoteGenTitle.isNotBlank()) "($aiQuoteGenTitle)\n$generatedQuoteText" else generatedQuoteText
            val updatedList = userCustomQuotesList + fullQuote
            userCustomQuotesList = updatedList
            prefs?.edit()?.putString("user_custom_quotes", updatedList.joinToString("###"))?.apply()
        },
        goldColor = goldColor,
        textColor = textColor,
        secondaryTextColor = secondaryTextColor,
        cardColor = cardColor,
        selectedFontFamily = selectedFontFamily
    )

    AiPoemGenDialog(
        isOpen = showAiPoemGenDialog,
        onDismiss = { showAiPoemGenDialog = false },
        onSuccess = { generatedPoem ->
            val updatedList = userCustomPoemsList + generatedPoem
            userCustomPoemsList = updatedList
            saveCustomPoems(updatedList)
        },
        goldColor = goldColor,
        textColor = textColor,
        secondaryTextColor = secondaryTextColor,
        cardColor = cardColor,
        selectedFontFamily = selectedFontFamily
    )

    QuoteDetailOverlay(
        quote = selectedQuoteForDetail ?: "",
        isOpen = selectedQuoteForDetail != null,
        onDismiss = { selectedQuoteForDetail = null },
        fontFamily = selectedFontFamily,
        goldColor = goldColor,
        isDarkMode = isDarkMode,
        isGlassModeEnabled = isGlassModeEnabled
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isGlassModeEnabled) {
                    Brush.verticalGradient(
                        colors = if (isDarkMode) {
                            listOf(Color(0xFF0F0F12), Color(0xFF1C1C22))
                        } else {
                            listOf(Color(0xFFF0F0F5), Color(0xFFE5E5EA))
                        }
                    )
                } else {
                    androidx.compose.ui.graphics.SolidColor(backgroundColor)
                }
            )
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isGlassModeEnabled) Color.Transparent else backgroundColor,
        floatingActionButtonPosition = when (fabPositionIndex) {
            1 -> androidx.compose.material3.FabPosition.Start
            2 -> androidx.compose.material3.FabPosition.Center
            else -> androidx.compose.material3.FabPosition.End
        },
        floatingActionButton = {
            if (showAddFab && currentTab == 0) {
                FloatingActionButton(
                    onClick = { showAddQuoteDialog = true },
                    containerColor = goldColor,
                    contentColor = Color.Black,
                    shape = when (fabShapeIndex) {
                        1 -> CircleShape
                        2 -> RoundedCornerShape(8.dp)
                        3 -> RoundedCornerShape(16.dp)
                        4 -> RoundedCornerShape(50)
                        5 -> RoundedCornerShape(0.dp)
                        else -> appCustomShape
                    },
                    modifier = Modifier
                        .padding(bottom = 80.dp)
                        .alpha(fabOpacity)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "إضافة حكمة جديدة"
                    )
                }
            }
        },
        topBar = {
            AnimatedVisibility(
                visible = isTopBarVisible,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    // Smooth horizontally moving Islamic news ticker bar
                    val formattedCalendarForTicker = if (sanctuaryState.hijri != "غير متوفر" && sanctuaryState.hijri.isNotEmpty()) {
                        val parts = sanctuaryState.hijri.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                        if (parts.size >= 2) {
                            parts[0] + " ❖ " + formatGregorianToYMD(parts[1])
                        } else {
                            val rawGreg = java.text.SimpleDateFormat("yyyy / MM / dd", java.util.Locale.US).format(java.util.Date()) + " م"
                            parts[0] + " ❖ " + rawGreg
                        }
                    } else {
                        ""
                    }
                    val rawTickerText = if (formattedCalendarForTicker.isNotEmpty()) {
                        " التَّقْوِيمُ الْهِجْرِيُّ الْمُبَارَكُ: ﴿ $formattedCalendarForTicker ﴾  •  اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَآلِ مُحَمَّدٍ".cleanEmojis(isMuharramActive)
                    } else {
                        "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَآلِ مُحَمَّدٍ".cleanEmojis(isMuharramActive)
                    }
                    val tickerText = rawTickerText.translateEnglishMonthsToArabic().toArabicNumbers()
                    NewsTickerBar(
                        text = tickerText,
                        fontFamily = selectedFontFamily,
                        color = goldColor,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Hide old notch layout components gracefully
                    if (false) Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Notch",
                                tint = goldColor.copy(alpha = 0.5f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "TechCsl", 
                                fontSize = 11.sp, 
                                fontWeight = FontWeight.Bold, 
                                color = goldColor
                            )
                        }
                        // Notch Mockup representing visual weight of iPhone header
                        Box(
                            modifier = Modifier
                                .size(width = 90.dp, height = 18.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isDarkMode) Color.Black else Color(0xFFE5E5EA))
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Menu, contentDescription = "WiFi", tint = textColor, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.CheckCircle, contentDescription = "Battery", tint = goldColor, modifier = Modifier.size(12.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        },
        bottomBar = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                // Elegant iOS styled floating dock bottom navigation in Clean Minimalism Style
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.15f, blurIntensity = 20.dp, shape = RoundedCornerShape(24.dp))
                        .background(if (isGlassModeEnabled) Color.Transparent else if (isDarkMode) Color(0xFF1C1C1E).copy(alpha = 0.95f) else Color(0xFFFFFFFF).copy(alpha = 0.95f), RoundedCornerShape(24.dp))
                        .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
                        .padding(vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavItem(
                            icon = Icons.Default.List,
                            label = "المقولات",
                            isSelected = currentTab == 0,
                            onClick = { currentTab = 0 },
                            selectedFontFamily = selectedFontFamily,
                            showLabel = showNavLabels,
                            isGlassModeEnabled = isGlassModeEnabled
                        )
                        BottomNavItem(
                            icon = Icons.Default.Info,
                            label = "حكمة اليوم",
                            isSelected = currentTab == 2,
                            onClick = { currentTab = 2 },
                            selectedFontFamily = selectedFontFamily,
                            showLabel = showNavLabels,
                            isGlassModeEnabled = isGlassModeEnabled
                        )
                        BottomNavItem(
                            icon = Icons.Default.DateRange,
                            label = "التقويم والحدث",
                            isSelected = currentTab == 6,
                            onClick = { currentTab = 6 },
                            selectedFontFamily = selectedFontFamily,
                            showLabel = showNavLabels,
                            isGlassModeEnabled = isGlassModeEnabled
                        )
                        BottomNavItem(
                            icon = Icons.Default.List,
                            label = "الأشعار",
                            isSelected = currentTab == 4,
                            onClick = { currentTab = 4 },
                            selectedFontFamily = selectedFontFamily,
                            showLabel = showNavLabels,
                            isGlassModeEnabled = isGlassModeEnabled
                        )
                        BottomNavItem(
                            icon = Icons.Default.Info,
                            label = "سيرة وحياة الإمام",
                            isSelected = currentTab == 5,
                            onClick = { currentTab = 5 },
                            selectedFontFamily = selectedFontFamily,
                            showLabel = showNavLabels,
                            isGlassModeEnabled = isGlassModeEnabled
                        )
                        BottomNavItem(
                            icon = Icons.Default.Settings,
                            label = "الإعدادات",
                            isSelected = currentTab == 3,
                            onClick = { currentTab = 3 },
                            selectedFontFamily = selectedFontFamily,
                            showLabel = showNavLabels,
                            isGlassModeEnabled = isGlassModeEnabled
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(nestedScrollConnection)
                    .padding(innerPadding)
            ) {
            // Tab Contents with animations
            when (currentTab) {
                0 -> {
                    // Quotes Listing & Search Screen
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        // iOS Style Search Field
                        TextField(
                            value = searchQuery,
                            onValueChange = { query ->
                                searchQuery = query
                                val badWords = listOf("كس", "طيز", "شرموط", "قحبة", "منتاك", "منيوك", "عرص", "خول", "سكس", "ابن الكلب", "تفو عليك")
                                // Clean check by splitting into actual words to avoid matching normal substrings like 'انعكس' or 'تكسير'
                                val queryWords = query.split("\\s+".toRegex())
                                val hasBadWord = queryWords.any { word -> badWords.any { bad -> word == bad } }
                                if (hasBadWord) {
                                    // Gentle toast alert instead of permanent lock, and clear inappropriate input
                                    Toast.makeText(context, "الرجاء استخدام عبارات بحث ملائمة ولائقة بالدرر الشريفة.", Toast.LENGTH_LONG).show()
                                    searchQuery = ""
                                }
                            },
                            placeholder = {
                                Text(
                                    "ابحث في درر وحكم أمير المؤمنين...",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 14.sp
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search icon",
                                    tint = goldColor
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = if (isGlassModeEnabled) Color.Transparent else cardColor,
                                unfocusedContainerColor = if (isGlassModeEnabled) Color.Transparent else cardColor,
                                focusedIndicatorColor = goldColor,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = textColor,
                                unfocusedTextColor = textColor
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.1f, blurIntensity = 12.dp, shape = RoundedCornerShape(12.dp))
                                .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val categories = remember { listOf("الكل", "الحكمة", "الصبر", "العدل", "الأخلاق") }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            categories.forEach { cat ->
                                val isChosen = selectedCategory == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isChosen) goldColor else if (isGlassModeEnabled) Color.Transparent else cardColor)
                                        .border(1.dp, if (isGlassModeEnabled && !isChosen) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                        .clickable { selectedCategory = cat }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        fontFamily = selectedFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isChosen) Color.Black else textColor
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        // Beautiful AI Quote Generation Trigger Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.35f)),
                            colors = CardDefaults.cardColors(containerColor = if (isGlassModeEnabled) Color.Transparent else cardColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showAiQuoteGenDialog = true }
                                    .background(
                                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                                            colors = listOf(goldColor.copy(alpha = 0.08f), Color.Transparent)
                                        )
                                    )
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "AI Spark",
                                        tint = goldColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "توليد اقتباس ولائي بالذكاء الاصطناعي ❖",
                                            fontFamily = selectedFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = goldColor
                                        )
                                        Text(
                                            text = "صغ درراً إيمانية جديدة مخصصة مستوحاة من نهج البلاغة",
                                            fontFamily = selectedFontFamily,
                                            fontSize = 10.sp,
                                            color = secondaryTextColor.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowLeft,
                                    contentDescription = "Arrow Left",
                                    tint = goldColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }


                        // Pure cached fuzzy typo-tolerant Arabic search suggestions + Category Filter
                        val filteredQuotes = remember(searchQuery, selectedCategory, userCustomQuotesList) {
                            val combinedList = userCustomQuotesList + QuotesData.quotes
                            val baseList = getFuzzySuggestions(searchQuery, combinedList)
                            val list = if (selectedCategory == "الكل") {
                                baseList
                            } else {
                                baseList.filter { getQuoteCategory(it) == selectedCategory }
                            }
                            list.sorted()
                        }

                        if (filteredQuotes.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Empty Search",
                                        tint = goldColor,
                                        modifier = Modifier.size(60.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "عذراً، لا توجد مقولة مطابقة لبحثك.",
                                        fontFamily = selectedFontFamily,
                                        color = textColor,
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filteredQuotes) { quote ->
                                    val isFav = favoritesList.contains(quote)
                                    val isCustom = userCustomQuotesList.contains(quote)
                                    QuoteCard(
                                        quoteText = quote,
                                        isFavorite = isFav,
                                        selectedFontFamily = selectedFontFamily,
                                        fontSize = quoteFontSize,
                                        cardColor = cardColor,
                                        textColor = textColor,
                                        secondaryTextColor = secondaryTextColor,
                                        goldColor = goldColor,
                                        harakatColor = activeHarakatColor,
                                        baseColor = activeWordsColor,
                                        isGlassModeEnabled = isGlassModeEnabled,
                                        onQuoteClick = { selectedQuoteForDetail = quote },
                                        onToggleFavorite = {
                                            coroutineScope.launch {
                                                if (isFav) {
                                                    dao?.deleteFavorite(quote)
                                                } else {
                                                    dao?.insertFavorite(FavoriteQuote(quote))
                                                }
                                            }
                                        },
                                        onExportStory = {
                                            activeQuoteToExport = quote
                                        },
                                        onCopyAndShare = {
                                            // Prepend mandatory prefix: "قال الأمام علي ﴿؏﴾"
                                            val fullMsgText = "قال الأمام علي ﴿؏﴾:\n$quote"
                                            try {
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, fullMsgText)
                                                }
                                                context.startActivity(Intent.createChooser(intent, "مشاركة الحكمة المباركة"))
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "فشلت المشاركة", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onDeleteCustomQuote = if (isCustom) {
                                            {
                                                val updatedList = userCustomQuotesList - quote
                                                userCustomQuotesList = updatedList
                                                prefs?.edit()?.putString("user_custom_quotes", updatedList.joinToString("###"))?.apply()
                                                Toast.makeText(context, "تم حذف الدرة المخصصة بنجاح.", Toast.LENGTH_SHORT).show()
                                            }
                                        } else null,
                                        onExplainWithAi = {
                                            textToExplainByAi = quote
                                            typeToExplainByAi = "quote"
                                            showAiExplanationDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    LaunchedEffect(Unit) {
                        currentTab = 3
                    }
                }
                 2 -> {
                    // Quote of the Day Screen (special rich custom styling card)
                    var indexOfTheDay by remember { mutableStateOf(0) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            val minuteOfLife = (System.currentTimeMillis() / 60000L).toInt()
                            indexOfTheDay = Math.abs(minuteOfLife) % QuotesData.quotes.size
                            kotlinx.coroutines.delay(5000L)
                        }
                    }

                    val quoteOfTheDay = QuotesData.quotes.getOrNull(indexOfTheDay) ?: QuotesData.quotes[0]
                    val isFav = favoritesList.contains(quoteOfTheDay)

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
                    ) {
                        item {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "حِكْمَةُ وَدُرَّةُ هَذِهِ الدَّقِيقَةِ الْمُبَارَكَةِ",
                                    fontFamily = selectedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = goldColor,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                // Special Clean Minimalism gradient card
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(if (isGlassModeEnabled) 0.dp else 8.dp, RoundedCornerShape(24.dp))
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                            if (isGlassModeEnabled) androidx.compose.ui.graphics.SolidColor(Color.Transparent)
                                            else Brush.verticalGradient(
                                                colors = if (isDarkMode) {
                                                    listOf(Color(0xFF1C1C1E), Color(0xFF121214))
                                                } else {
                                                    listOf(Color(0xFFFFFFFF), Color(0xFFF5F5F0))
                                                }
                                            )
                                        )
                                        .drawBehind {
                                            if (!isGlassModeEnabled) {
                                                val strokeWidth = 1.dp.toPx()
                                                val step = 20.dp.toPx()
                                                val col = goldColor.copy(alpha = 0.05f)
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
                                        .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
                                        .padding(24.dp)
                                        .clickable { selectedQuoteForDetail = quoteOfTheDay }
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = "Ornament",
                                            tint = goldColor,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        
                                        // Mandatory prefix "قال الأمام علي ﴿؏﴾"
                                        Text(
                                            text = "قال الأمام علي ﴿؏﴾:",
                                            fontFamily = selectedFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (quoteFontSize + 2).sp,
                                            color = goldColor,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        val annotatedDayQuote = remember(quoteOfTheDay, activeWordsColor, activeHarakatColor) {
                                            buildArabicAnnotatedString(quoteOfTheDay, activeWordsColor, activeHarakatColor)
                                        }
                                        Text(
                                            text = annotatedDayQuote,
                                            fontFamily = selectedFontFamily,
                                            fontSize = quoteFontSize.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 32.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(modifier = Modifier.height(20.dp))

                                        // Bottom Actions inside main daily card
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceAround
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    coroutineScope.launch {
                                                        if (isFav) {
                                                            dao?.deleteFavorite(quoteOfTheDay)
                                                        } else {
                                                            dao?.insertFavorite(FavoriteQuote(quoteOfTheDay))
                                                        }
                                                    }
                                                }
                                                                            ) {
                                                Icon(
                                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                    contentDescription = "Favorite icon",
                                                    tint = if (isFav) Color.Red else goldColor
                                                )
                                            }



                                            IconButton(
                                                onClick = {
                                                    activeQuoteToExport = quoteOfTheDay
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = "Export to story",
                                                    tint = goldColor
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    textToExplainByAi = quoteOfTheDay
                                                    typeToExplainByAi = "quote"
                                                    showAiExplanationDialog = true
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Info,
                                                    contentDescription = "AI Explanation",
                                                    tint = goldColor
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    val fullMsgText = "قال الأمام علي ﴿؏﴾:\n$quoteOfTheDay"
                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, fullMsgText)
                                                    }
                                                    context.startActivity(Intent.createChooser(shareIntent, "مشاركة مع الأصدقاء"))
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Send,
                                                    contentDescription = "General text share",
                                                    tint = goldColor
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Notification history title block
                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notification History List",
                                    tint = goldColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "سجل الإشعارات والدروس المستلمة (كل ١٠ ساعات):",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = goldColor
                                )
                            }
                        }

                        // History Items list mapping
                        if (notificationHistoryList.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "بانتظار تلقي الإشعارات والدروس المباركة...",
                                        fontFamily = selectedFontFamily,
                                        fontSize = 12.sp,
                                        color = secondaryTextColor
                                    )
                                }
                            }
                        } else {
                            items(notificationHistoryList) { histText ->
                                val histIsFav = favoritesList.contains(histText)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(cardColor)
                                        .border(1.dp, goldColor.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                        .padding(14.dp)
                                ) {
                                    Column {
                                        val annotatedHistText = remember(histText, activeWordsColor, activeHarakatColor) {
                                            buildArabicAnnotatedString(histText, activeWordsColor, activeHarakatColor)
                                        }
                                        Text(
                                            text = annotatedHistText,
                                            fontFamily = selectedFontFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            lineHeight = 24.sp
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    coroutineScope.launch {
                                                        if (histIsFav) {
                                                            dao?.deleteFavorite(histText)
                                                        } else {
                                                            dao?.insertFavorite(FavoriteQuote(histText))
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (histIsFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                    contentDescription = "Fav hist",
                                                    tint = if (histIsFav) Color.Red else goldColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            IconButton(
                                                onClick = {
                                                    activeQuoteToExport = histText
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = "Share story",
                                                    tint = goldColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            IconButton(
                                                onClick = {
                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, "قال الأمام علي ﴿؏﴾:\n$histText")
                                                    }
                                                    context.startActivity(Intent.createChooser(shareIntent, "مشاركة الحكمة"))
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Send,
                                                    contentDescription = "Share hist text",
                                                    tint = goldColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    SettingsTabContent(
                        context = context,
                        prefs = prefs,
                        isDarkMode = isDarkMode,
                        onDarkModeToggle = onDarkModeToggle,
                        selectedFontFamily = selectedFontFamily,
                        textColor = textColor,
                        secondaryTextColor = secondaryTextColor,
                        goldColor = goldColor,
                        cardColor = cardColor,
                        backgroundColor = backgroundColor,
                        selectedThemeIndex = selectedFontIndex,
                        onThemeIndexChange = onFontIndexChange,
                        quoteFontSize = quoteFontSize,
                        onFontSizeChange = onFontSizeChange,
                        customFontPath = customFontPath,
                        onCustomFontPathChange = onCustomFontPathChange,
                        showNavLabels = showNavLabels,
                        onShowNavLabelsChange = { showNavLabels = it; prefs?.edit()?.putBoolean("show_nav_labels", it)?.apply() },
                        showOrnamentalCrest = showOrnamentalCrest,
                        onShowOrnamentalCrestChange = { showOrnamentalCrest = it; prefs?.edit()?.putBoolean("show_ornamental_crest", it)?.apply() },
                        showWatermark = false,
                        onShowWatermarkChange = {},
                        elementsScaleFactor = elementsScaleFactor,
                        onElementsScaleFactorChange = { elementsScaleFactor = it; prefs?.edit()?.putFloat("app_elements_size_scale", it)?.apply() },
                        customThemePrimaryInt = customThemePrimaryInt,
                        onCustomThemePrimaryChange = { customThemePrimaryInt = it },
                        customThemeBackgroundInt = customThemeBackgroundInt,
                        onCustomThemeBackgroundChange = { customThemeBackgroundInt = it },
                        customHarakatColorInt = customHarakatColorInt,
                        onCustomHarakatColorChange = onCustomHarakatColorChange,
                        customWordsColorInt = customWordsColorInt,
                        onCustomWordsColorChange = onCustomWordsColorChange,
                        showAddFab = showAddFab,
                        onShowAddFabChange = { showAddFab = it; prefs?.edit()?.putBoolean("show_add_fab", it)?.apply() },
                        fabShapeIndex = fabShapeIndex,
                        onFabShapeChange = { fabShapeIndex = it; prefs?.edit()?.putInt("fab_shape_index", it)?.apply() },
                        fabOpacity = fabOpacity,
                        onFabOpacityChange = { fabOpacity = it; prefs?.edit()?.putFloat("fab_opacity", it)?.apply() },
                        fabPositionIndex = fabPositionIndex,
                        onFabPositionChange = { fabPositionIndex = it; prefs?.edit()?.putInt("fab_position_index", it)?.apply() },
                        onShowLogsClick = { logsContent = ErrorLogger.readLogs(context); showLogsDialog = true },
                        notificationHistoryList = notificationHistoryList,
                        isNotificationsEnabled = isNotificationsEnabled,
                        onNotificationsEnabledChange = { isNotificationsEnabled = it; prefs?.edit()?.putBoolean("notifications_enabled", it)?.apply() },
                        notificationHour = notificationHour,
                        onNotificationHourChange = { notificationHour = it; prefs?.edit()?.putInt("notification_hour", it)?.apply() },
                        selectedInternalIconIndex = selectedInternalIconIndex,
                        onSelectedInternalIconIndexChange = { selectedInternalIconIndex = it; prefs?.edit()?.putInt("selected_internal_app_icon_index", it)?.apply() },
                        selectedFontIndex = selectedFontIndex,
                        onFontIndexChange = onFontIndexChange,
                        elementsShapeIndex = elementsShapeIndex,
                        onElementsShapeIndexChange = { elementsShapeIndex = it; prefs?.edit()?.putInt("app_elements_shape_index", it)?.apply() },
                        showQuoteExplanations = showQuoteExplanations,
                        onShowQuoteExplanationsChange = { showQuoteExplanations = it; prefs?.edit()?.putBoolean("show_quote_explanations", it)?.apply() },
                        showCategoriesBar = showCategoriesBar,
                        onShowCategoriesBarChange = { showCategoriesBar = it; prefs?.edit()?.putBoolean("show_categories_bar", it)?.apply() },
                        showNotificationHistory = showNotificationHistory,
                        onShowNotificationHistoryChange = { showNotificationHistory = it; prefs?.edit()?.putBoolean("show_notification_history", it)?.apply() },
                        showHelpSection = showHelpSection,
                        onShowHelpSectionChange = { showHelpSection = it; prefs?.edit()?.putBoolean("show_help_section", it)?.apply() },
                        showAudioQuickBar = showAudioQuickBar,
                        onShowAudioQuickBarChange = { showAudioQuickBar = it; prefs?.edit()?.putBoolean("show_audio_quick_bar", it)?.apply() },
                        showVideoInstructions = showVideoInstructions,
                        onShowVideoInstructionsChange = { showVideoInstructions = it; prefs?.edit()?.putBoolean("show_video_instructions", it)?.apply() },
                        showContributorsBox = showContributorsBox,
                        onShowContributorsBoxChange = { showContributorsBox = it; prefs?.edit()?.putBoolean("show_contributors_box", it)?.apply() },
                        isGlassModeEnabled = isGlassModeEnabled,
                        onGlassModeToggle = onGlassModeToggle,
                        onPermanentLockTriggered = onPermanentLockTriggered,
                        permissionLauncher = permissionLauncher,
                        fontPickerLauncher = fontPickerLauncher,
                        favoritesList = favoritesList,
                        onToggleFavorite = { favQuote ->
                            coroutineScope.launch {
                                val isFav = favoritesList.contains(favQuote)
                                if (isFav) {
                                    dao?.deleteFavorite(favQuote)
                                } else {
                                    dao?.insertFavorite(FavoriteQuote(favQuote))
                                }
                            }
                        },
                        onExplainWithAi = { favQuote ->
                            textToExplainByAi = favQuote
                            typeToExplainByAi = "quote"
                            showAiExplanationDialog = true
                        },
                        onExportStory = { favQuote ->
                            activeQuoteToExport = favQuote
                        }
                    )
                }
                4 -> {
                    // Poems Screen (الأشعار)
                    var poemSearchQuery by remember { mutableStateOf("") }
                    val filteredPoems = remember(poemSearchQuery, userCustomPoemsList) {
                        val combinedPoems = userCustomPoemsList + PoemsData.poems
                        combinedPoems.filter { poem ->
                            poem.title.contains(poemSearchQuery) || poem.lines.any { it.contains(poemSearchQuery) }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TextField(
                            value = poemSearchQuery,
                            onValueChange = { poemSearchQuery = it },
                            placeholder = {
                                Text(
                                    "ابحث في الأشعار والقصائد...",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 14.sp
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search icon",
                                    tint = goldColor
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = if (isGlassModeEnabled) Color.Transparent else cardColor,
                                unfocusedContainerColor = if (isGlassModeEnabled) Color.Transparent else cardColor,
                                focusedIndicatorColor = goldColor,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = textColor,
                                unfocusedTextColor = textColor
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Beautiful AI Poem Generation Trigger Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.35f)),
                            colors = CardDefaults.cardColors(containerColor = if (isGlassModeEnabled) Color.Transparent else cardColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showAiPoemGenDialog = true }
                                    .background(
                                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                                            colors = listOf(goldColor.copy(alpha = 0.08f), Color.Transparent)
                                        )
                                    )
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "AI Spark Poem",
                                        tint = goldColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "صياغة قصيدة ديوانية بالذكاء الاصطناعي ❖",
                                            fontFamily = selectedFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = goldColor
                                        )
                                        Text(
                                            text = "توليد قصائد شيعية (حزن، فرح، رثاء، مولد) ببحور بليغة",
                                            fontFamily = selectedFontFamily,
                                            fontSize = 10.sp,
                                            color = secondaryTextColor.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowLeft,
                                    contentDescription = "Arrow Left",
                                    tint = goldColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        if (filteredPoems.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize().weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "لم يتم العثور على أي قصيدة مطابقة.",
                                    fontFamily = selectedFontFamily,
                                    color = secondaryTextColor,
                                    fontSize = 14.sp
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(bottom = 80.dp)
                            ) {
                                items(filteredPoems) { poem ->
                                    var isExpanded by remember { mutableStateOf(false) }
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .shadow(if (isGlassModeEnabled) 0.dp else 4.dp, RoundedCornerShape(16.dp))
                                            .clickable { isExpanded = !isExpanded },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = if (isGlassModeEnabled) Color.Transparent else cardColor),
                                        border = BorderStroke(1.dp, if (isExpanded) goldColor else if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.08f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = poem.title,
                                                    fontFamily = selectedFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    color = goldColor
                                                )
                                                Icon(
                                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                    contentDescription = "Expand",
                                                    tint = goldColor
                                                )
                                            }

                                            if (isExpanded) {
                                                HorizontalDivider(color = goldColor.copy(alpha = 0.1f))
                                                val pairedLines = poem.lines.chunked(2)
                                                pairedLines.forEachIndexed { index, pair ->
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 4.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        if (pair.size == 2) {
                                                            Text(
                                                                text = pair[0],
                                                                fontFamily = selectedFontFamily,
                                                                fontSize = (quoteFontSize - 1).coerceAtLeast(14f).sp,
                                                                color = textColor,
                                                                textAlign = TextAlign.Center,
                                                                fontWeight = FontWeight.Medium,
                                                                modifier = Modifier.padding(horizontal = 6.dp)
                                                            )
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                            Text(
                                                                text = "❊    ❊    ❊",
                                                                fontSize = 11.sp,
                                                                color = goldColor.copy(alpha = 0.5f),
                                                                textAlign = TextAlign.Center
                                                            )
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                            Text(
                                                                text = pair[1],
                                                                fontFamily = selectedFontFamily,
                                                                fontSize = (quoteFontSize - 1).coerceAtLeast(14f).sp,
                                                                color = textColor,
                                                                textAlign = TextAlign.Center,
                                                                fontWeight = FontWeight.Medium,
                                                                modifier = Modifier.padding(horizontal = 6.dp)
                                                            )
                                                        } else {
                                                            Text(
                                                                text = pair[0],
                                                                fontFamily = selectedFontFamily,
                                                                fontSize = (quoteFontSize - 1).coerceAtLeast(14f).sp,
                                                                color = textColor,
                                                                textAlign = TextAlign.Center,
                                                                fontWeight = FontWeight.Medium,
                                                                modifier = Modifier.padding(horizontal = 6.dp)
                                                            )
                                                        }

                                                        //  EXPORT SPECIFIC VERSE 
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Row(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(goldColor.copy(alpha = 0.08f))
                                                                .clickable {
                                                                    val verseText = if (pair.size == 2) "${pair[0]}\n${pair[1]}" else pair[0]
                                                                    activeQuoteToExport = verseText
                                                                }
                                                                .padding(horizontal = 10.dp, vertical = 5.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Share,
                                                                contentDescription = "Export Verse",
                                                                tint = goldColor,
                                                                modifier = Modifier.size(11.dp)
                                                            )
                                                            Text(
                                                                text = "تصدير هذا البيت كصورة/فيديو",
                                                                fontFamily = selectedFontFamily,
                                                                fontSize = 9.sp,
                                                                color = goldColor
                                                            )
                                                        }
                                                        if (index < pairedLines.size - 1) {
                                                            Spacer(modifier = Modifier.height(10.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .width(40.dp)
                                                                    .height(1.dp)
                                                                    .background(goldColor.copy(alpha = 0.15f))
                                                            )
                                                        }
                                                    }
                                                }
                                                HorizontalDivider(color = goldColor.copy(alpha = 0.05f))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.End,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    IconButton(onClick = {
                                                        val paired = mutableListOf<String>()
                                                        for (idx in poem.lines.indices step 2) {
                                                            if (idx + 1 < poem.lines.size) {
                                                                paired.add("${poem.lines[idx]}    ❊    ${poem.lines[idx + 1]}")
                                                            } else {
                                                                paired.add(poem.lines[idx])
                                                            }
                                                        }
                                                        val fullPoemText = "قصيدة: ${poem.title}\n" + paired.joinToString("\n")
                                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                        val clip = android.content.ClipData.newPlainText("poem", fullPoemText)
                                                        clipboard.setPrimaryClip(clip)
                                                        Toast.makeText(context, "تم نسخ القصيدة كأبيات (صدر وعجز) بنجاح!", Toast.LENGTH_SHORT).show()
                                                    }) {
                                                        Icon(Icons.Default.Share, contentDescription = "Copy", tint = goldColor)
                                                    }
                                                    IconButton(onClick = {
                                                        val paired = mutableListOf<String>()
                                                        for (idx in poem.lines.indices step 2) {
                                                            if (idx + 1 < poem.lines.size) {
                                                                paired.add("${poem.lines[idx]}    ❊    ${poem.lines[idx + 1]}")
                                                            } else {
                                                                paired.add(poem.lines[idx])
                                                            }
                                                        }
                                                        activeQuoteToExport = paired.joinToString("\n")
                                                    }) {
                                                        Icon(Icons.Default.PlayArrow, contentDescription = "Export", tint = goldColor)
                                                    }
                                                    IconButton(onClick = {
                                                        val paired = mutableListOf<String>()
                                                        for (idx in poem.lines.indices step 2) {
                                                            if (idx + 1 < poem.lines.size) {
                                                                paired.add("${poem.lines[idx]}    \n    ${poem.lines[idx + 1]}")
                                                            } else {
                                                                paired.add(poem.lines[idx])
                                                            }
                                                        }
                                                        textToExplainByAi = "قصيدة: ${poem.title}\n" + paired.joinToString("\n")
                                                        typeToExplainByAi = "poem"
                                                        showAiExplanationDialog = true
                                                    }) {
                                                        Icon(Icons.Default.Info, contentDescription = "Explain with AI", tint = goldColor)
                                                    }
                                                    
                                                    val containsCustomPoem = userCustomPoemsList.any { it.title == poem.title }
                                                    if (containsCustomPoem) {
                                                        IconButton(onClick = {
                                                            val updatedList = userCustomPoemsList.filter { it.title != poem.title }
                                                            userCustomPoemsList = updatedList
                                                            saveCustomPoems(updatedList)
                                                            Toast.makeText(context, "تم حذف القصيدة بنجاح.", Toast.LENGTH_SHORT).show()
                                                        }) {
                                                            Icon(Icons.Default.Delete, contentDescription = "Delete Custom Poem", tint = Color(0xFFEA4335))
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
                }
                5 -> {
                    // Bios & Biography Screen (السيرة والبطاقات)
                    var bioSubTab by remember { mutableStateOf(0) } // 0: السيرة المباركة, 1: بطاقات الدرر
                    var bioSearchQuery by remember { mutableStateOf("") }
                    val filteredBios = remember(bioSearchQuery) {
                        BiosData.bios.filter { bio ->
                            bio.title.contains(bioSearchQuery) || bio.quote.contains(bioSearchQuery)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Dual Sub-tab selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (bioSubTab == 0) goldColor else if (isGlassModeEnabled) Color.Transparent else Color(0xFF2C2C35), RoundedCornerShape(50))
                                    .border(1.dp, if (isGlassModeEnabled && bioSubTab != 0) Color.White.copy(alpha = 0.2f) else Color.Transparent, RoundedCornerShape(50))
                                    .clickable { bioSubTab = 0 }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "السيرة العطرة للإمام ؏",
                                    fontFamily = selectedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (bioSubTab == 0) Color.Black else textColor
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (bioSubTab == 1) goldColor else if (isGlassModeEnabled) Color.Transparent else Color(0xFF2C2C35), RoundedCornerShape(50))
                                    .border(1.dp, if (isGlassModeEnabled && bioSubTab != 1) Color.White.copy(alpha = 0.2f) else Color.Transparent, RoundedCornerShape(50))
                                    .clickable { bioSubTab = 1 }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "بطاقات الحكمة والدرر",
                                    fontFamily = selectedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (bioSubTab == 1) Color.Black else textColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Joint Telegram widget card displayed elegantly in both subtabs
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isGlassModeEnabled) Color.Transparent else goldColor.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                                .border(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                .clickable { SecurityUtils.openTelegramSecurely(context) }
                                .padding(12.dp)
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
                                    TelegramIconSvg(tint = goldColor, modifier = Modifier.size(24.dp))
                                    Column {
                                        Text(
                                            text = "تابعنا على قناة التلغرام الرسمية",
                                            fontFamily = selectedFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = goldColor
                                        )
                                        Text(
                                            text = "قناة المطور على تلجرام",
                                            fontFamily = selectedFontFamily,
                                            fontSize = 9.5.sp,
                                            color = textColor.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowLeft,
                                    contentDescription = "Join",
                                    tint = goldColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (bioSubTab == 0) {
                            // Biography Screen - Majestic list of events
                            val biographyEvents = remember {
                                listOf(
                                    Triple("الولادة المباركة في الكعبة المشرفة", "١٣ رجب - ٢٣ قبل الهجرة", "ولد أمير المؤمنين علي بن أبي طالب (؏) في داخل الكعبة المشرفة بمكة المكرمة، في حادثة فريدة لم تتكرر لأحد غيره قط، ولدته أمه فاطمة بنت أسد (عليها السلام) لتشرق بمولده أنوار العدالة الإلهية في الأرض."),
                                    Triple("النشأة المباركة في كنف النبوة", "الطفولة الذهبية", "تربى الإمام علي (؏) في حجر رسول الله محمد (ص)، حيث احتضنه صغيراً ليخفف عن أبيه مئونة العيش، فنهل من آدابه وأخلاقه وعلمه مباشرة، فكان ربيبه وصاحبه الأقرب طوال مسيرة حياته ومبعثه الشريف."),
                                    Triple("السبق والريادة في الإسلام والمبيت", "فدائي الهجرة المباركة", "هو أول من أسلم من الصبيان والرجال عامة، ولم يسجد لصنم قط، فكافأ الله طهارته بأن جعل جبهته ساجدة لله وحده منذ البداية، وصاحب المبيت المبارك المفدي في فراش رسول الله ليلة الهجرة لإنقاذ حياته."),
                                    Triple("بطل الفتوحات الكبرى وحيدرة الكرار", "البسالة وباب خيبر العظيم", "صاحب لواء رسول الله في المحافل الكبرى، بطل دك حصون خيبر الفولاذية، وفاتح القلوب في معارك بدر وأحد والجنود والخندق وحنين، الذي قال فيه رسول الله (ص): 'لا فتى إلا علي، ولا سيف إلا ذو الفقار'."),
                                    Triple("الخلافة الراشدة والعدالة المطلقة", "٣٥ - ٤٠ للهجرة المباركة", "تولى الخلافة بطلب وإجماع شعبي ضخم، فرسم أروع صور العدالة الاجتماعية الإنسانية، وكان لا يميز في العطاء بمثقال ذرة، وصاحب العهد الخالد لمالك الأشتر الذي أعلن فيه: 'الناس صنفان: إما أخ لك في الدين، أو نظير لك في الخلق'."),
                                    Triple("الشهادة العظيمة بمحراب الكوفة", "٢١ رمضان - ٤٠ للهجرة", "استشهد (؏) مضرّجاً بدمائه المباركة في محراب مسجد الكوفة شهيداً ساجداً في ليلة القدر المعظمة أثناء الصلاة، على يد الشقي عبد الرحمن بن ملجم، ليكون قوله الأخير مخلداً في عنان السماء والقلوب: 'فزت ورب الكعبة'."),
                                    Triple(
                                        "أسماء الإمام علي عند الله والملائكة والمخلوقات",
                                        "الألقاب الشريفة والكنى المأثورة في السماء والأرض",
                                        "هذه أسماء أمير المؤمنين علي بن أبي طالب (عليه السلام) والشرائف والألقاب المأثورة في كل موطن في ملكوت الله عزّ وجلّ:\n\n" +
                                        "❖ أهـل السمـاء يسمونـه : شمساطـيـل\n\n" +
                                        "❖ وفــــي الأرض : حـمـحـامـيـل\n\n" +
                                        "❖ و عـلــى الـلــوح : قـنـســوم\n\n" +
                                        "❖ و عـلــى الـقـلـم : مـنـســور\n\n" +
                                        "❖ و عـلــى الـعــرش : مـعـيــن\n\n" +
                                        "❖ و عـنــد الـمـلائـكـة الـمـقـربـيـن : حـبـيـب"
                                    )
                                )
                            }

                            LazyColumn(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(bottom = 80.dp)
                            ) {
                                items(biographyEvents) { event ->
                                    var isExpanded by remember { mutableStateOf(false) }
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { isExpanded = !isExpanded },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = cardColor),
                                        border = BorderStroke(1.dp, if (isExpanded) goldColor else goldColor.copy(alpha = 0.08f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "❖ ${event.first}",
                                                        fontFamily = selectedFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = goldColor
                                                    )
                                                    Text(
                                                        text = event.second,
                                                        fontFamily = selectedFontFamily,
                                                        fontSize = 10.sp,
                                                        color = secondaryTextColor
                                                    )
                                                }
                                                Icon(
                                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                    contentDescription = "Expand info",
                                                    tint = goldColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            
                                            if (isExpanded) {
                                                HorizontalDivider(color = goldColor.copy(alpha = 0.08f))
                                                Text(
                                                    text = event.third,
                                                    fontFamily = selectedFontFamily,
                                                    fontSize = (quoteFontSize - 1.5f).coerceAtLeast(12f).sp,
                                                    color = textColor,
                                                    lineHeight = 22.sp,
                                                    textAlign = TextAlign.Right,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.End
                                                ) {
                                                    IconButton(onClick = {
                                                        val fullText = "سيرة أمير المؤمنين الإمام علي ؏ - ${event.first}\n${event.third}"
                                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                        val clip = android.content.ClipData.newPlainText("bio_event", fullText)
                                                        clipboard.setPrimaryClip(clip)
                                                        Toast.makeText(context, "تم نسخ حدث السيرة المباركة!", Toast.LENGTH_SHORT).show()
                                                    }) {
                                                        Icon(Icons.Default.Share, contentDescription = "Copy text", tint = goldColor, modifier = Modifier.size(16.dp))
                                                     }
                                                     IconButton(onClick = {
                                                         textToExplainByAi = "الحدث: ${event.first}\nالأثر والتاريخ: ${event.second}\nالتفاصيل العميقة:\n${event.third}"
                                                         typeToExplainByAi = "bio"
                                                         showAiExplanationDialog = true
                                                     }) {
                                                         Icon(Icons.Default.Info, contentDescription = "Explain with AI", tint = goldColor, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            val fullBioText = biographyEvents.joinToString("\n\n") {
                                                "الحدث الميمون: ${it.first}\nالتاريخ والمقام: ${it.second}\nالتفاصيل: ${it.third}"
                                            }
                                            bioEventsFullText = fullBioText
                                            showAiBioQuoteDialog = true
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp)
                                            .height(44.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = goldColor,
                                            contentColor = Color.Black
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Favorite,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "اقتبس من حياة الإمام علي عليه السلام",
                                                fontFamily = selectedFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                            }
                        } else {
                            // Cards list sub-tab (بطاقات الدرر وحكم المعاني)
                            TextField(
                                value = bioSearchQuery,
                                onValueChange = { bioSearchQuery = it },
                                placeholder = {
                                    Text(
                                        "ابحث في بطاقات الحكمة والموضوعات...",
                                        fontFamily = selectedFontFamily,
                                        fontSize = 14.sp
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = "Search icon",
                                        tint = goldColor
                                    )
                                },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = cardColor,
                                    unfocusedContainerColor = cardColor,
                                    focusedIndicatorColor = goldColor,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            if (filteredBios.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize().weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "لم يتم العثور على أي بطاقة مطابقة.",
                                        fontFamily = selectedFontFamily,
                                        color = secondaryTextColor,
                                        fontSize = 14.sp
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(bottom = 80.dp)
                                ) {
                                    items(filteredBios) { bio ->
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .shadow(if (isGlassModeEnabled) 0.dp else 4.dp, RoundedCornerShape(16.dp)),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = if (isGlassModeEnabled) Color.Transparent else cardColor),
                                            border = BorderStroke(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.08f))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "❖ ${bio.title}",
                                                        fontFamily = selectedFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp,
                                                        color = goldColor
                                                    )
                                                    Row {
                                                        IconButton(onClick = {
                                                            val fullText = "في ${bio.title} - قال الإمام علي ؏: ${bio.quote}"
                                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                            val clip = android.content.ClipData.newPlainText("bio", fullText)
                                                            clipboard.setPrimaryClip(clip)
                                                            Toast.makeText(context, "تم النسخ بنجاح!", Toast.LENGTH_SHORT).show()
                                                        }) {
                                                            Icon(Icons.Default.Share, contentDescription = "Copy", tint = goldColor, modifier = Modifier.size(16.dp))
                                                         }
                                                         IconButton(onClick = {
                                                             textToExplainByAi = "الموضوع والدرة: ${bio.title}\nشذرات وقول بليغ لللإمام علي ؏:\n${bio.quote}"
                                                             typeToExplainByAi = "bio"
                                                             showAiExplanationDialog = true
                                                         }) {
                                                             Icon(Icons.Default.Info, contentDescription = "Explain with AI", tint = goldColor, modifier = Modifier.size(16.dp))
                                                        }
                                                        IconButton(onClick = {
                                                            activeQuoteToExport = bio.quote
                                                        }) {
                                                            Icon(Icons.Default.PlayArrow, contentDescription = "Export", tint = goldColor, modifier = Modifier.size(16.dp))
                                                        }
                                                    }
                                                }
                                                HorizontalDivider(color = goldColor.copy(alpha = 0.06f))
                                                Text(
                                                    text = bio.quote,
                                                    fontFamily = selectedFontFamily,
                                                    fontSize = (quoteFontSize - 1).coerceAtLeast(13f).sp,
                                                    color = textColor,
                                                    lineHeight = 22.sp,
                                                    textAlign = TextAlign.Right,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                6 -> {
                    com.example.ui.SanctuaryTabContent(
                        context = context,
                        state = sanctuaryState,
                        viewModel = sanctuaryViewModel,
                        selectedFontFamily = selectedFontFamily,
                        textColor = textColor,
                        secondaryTextColor = secondaryTextColor,
                        goldColor = goldColor,
                        cardColor = cardColor,
                        backgroundColor = backgroundColor,
                        elementsScaleFactor = elementsScaleFactor,
                        onExplainWithAi = { eventText, eventType ->
                            textToExplainByAi = "في شذرات المأثورات اليومية وعلم العتبة - الحدث:\n$eventText"
                            typeToExplainByAi = eventType
                            showAiExplanationDialog = true
                        },
                        isMuharramActive = isMuharramActive,
                        isGlassModeEnabled = isGlassModeEnabled
                    )
                }
            }
        }
    }
}
}
}

@Composable
fun TelegramSubscriptionDialog(
    show: Boolean,
    cardColor: Color,
    goldColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    selectedFontFamily: FontFamily,
    onDismiss: () -> Unit,
    onSubscribe: () -> Unit
) {
    if (show) {
        AlertDialog(
            onDismissRequest = onDismiss,
            shape = RoundedCornerShape(16.dp),
            containerColor = cardColor,
            modifier = Modifier.border(1.dp, goldColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
            title = {
                Text(
                    text = "قناة قلعة التقنيات",
                    fontFamily = selectedFontFamily,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = goldColor,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "عزيزي المستخدم، يسعدنا انضمامك إلى قناة \"قلعة التقنيات\" لتلقي كافة التحديثات والدرر الحصرية التقنية والدينية.",
                        fontFamily = selectedFontFamily,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "اضغط على زر الاشتراك للتوجه الفوري للتطبيق.",
                        fontFamily = selectedFontFamily,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF30D158)
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF30D158), contentColor = Color.Black),
                    onClick = onSubscribe,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "اشـتـراك",
                        fontFamily = selectedFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "سأشترك لاحقاً",
                        fontFamily = selectedFontFamily,
                        color = secondaryTextColor
                    )
                }
            }
        )
    }
}

@Composable
fun ExitConfirmDialog(
    show: Boolean,
    cardColor: Color,
    goldColor: Color,
    textColor: Color,
    selectedFontFamily: FontFamily,
    onDismiss: () -> Unit,
    onExit: () -> Unit
) {
    if (show) {
        AlertDialog(
            onDismissRequest = onDismiss,
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.Transparent,
            modifier = Modifier.sacredGlass(enabled = true, alpha = 0.15f, blurIntensity = 20.dp, shape = RoundedCornerShape(28.dp)),
            title = {
                Text(
                    text = "تأكيد الخروج",
                    fontFamily = selectedFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = goldColor
                )
            },
            text = {
                Text(
                    text = "هل تود مغادرة تطبيق درر الإمام علي (ع)؟ نحن بانتظار عودتك العطرة لقراءة المزيد من درر باب علم الرسول.",
                    fontFamily = selectedFontFamily,
                    color = textColor
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA11C1C), contentColor = Color.White),
                    onClick = onExit
                ) {
                    Text("خروج", fontFamily = selectedFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("إلغاء", fontFamily = selectedFontFamily, color = textColor)
                }
            }
        )
    }
}

@Composable
fun AddQuoteDialog(
    show: Boolean,
    cardColor: Color,
    goldColor: Color,
    textColor: Color,
    selectedFontFamily: FontFamily,
    onDismiss: () -> Unit,
    onSaveQuote: (String) -> Unit
) {
    if (show) {
        var newQuoteText by remember { mutableStateOf("") }
        var inputError by remember { mutableStateOf<String?>(null) }
        
        AlertDialog(
            onDismissRequest = onDismiss,
            shape = RoundedCornerShape(24.dp),
            containerColor = cardColor,
            modifier = Modifier.border(1.dp, goldColor.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
            title = {
                Text(
                    text = "إضافة درة أو حكمة جديدة",
                    fontFamily = selectedFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = goldColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "اكتب هنا حكمة، موعظة، أو قولاً مأثوراً للإمام علي (ع) ليتم إضافته للمجموعة الخاصة بك في التطبيق.",
                        fontFamily = selectedFontFamily,
                        fontSize = 11.sp,
                        color = textColor.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                    
                    OutlinedTextField(
                        value = newQuoteText,
                        onValueChange = {
                            newQuoteText = it
                            inputError = null
                        },
                        label = { Text("نص الحكمة أو الدرة الشريفة", fontFamily = selectedFontFamily, fontSize = 11.sp) },
                        placeholder = { Text("أكتب القول المبارك هنا...", fontFamily = selectedFontFamily, fontSize = 11.sp) },
                        isError = inputError != null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = goldColor,
                            unfocusedBorderColor = textColor.copy(alpha = 0.2f),
                            focusedLabelColor = goldColor,
                            cursorColor = goldColor
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    )
                    
                    if (inputError != null) {
                        Text(
                            text = inputError!!,
                            color = Color.Red,
                            fontSize = 11.sp,
                            fontFamily = selectedFontFamily,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Right
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = goldColor, contentColor = Color.Black),
                    onClick = {
                        if (newQuoteText.trim().isEmpty()) {
                            inputError = "الرجاء كتابة نص الحكمة المقولة."
                            return@Button
                        }
                        onSaveQuote(newQuoteText)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("حفظ وإضافة للدرر", fontFamily = selectedFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إلغاء وتراجع", fontFamily = selectedFontFamily, color = textColor)
                }
            }
        )
    }
}

@Composable
fun SystemDiagnosticsDialog(
    show: Boolean,
    cardColor: Color,
    goldColor: Color,
    backgroundColor: Color,
    textColor: Color,
    selectedFontFamily: FontFamily,
    logsContent: String,
    onDismiss: () -> Unit
) {
    if (show) {
        AlertDialog(
            onDismissRequest = onDismiss,
            shape = RoundedCornerShape(16.dp),
            containerColor = cardColor,
            modifier = Modifier.border(1.dp, goldColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
            title = {
                Text(
                    text = "سجل تشخيص واستثناءات النظام",
                    fontFamily = selectedFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = goldColor
                )
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(backgroundColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .border(1.dp, goldColor.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    val scrollState = rememberScrollState()
                    Text(
                        text = if (logsContent.isEmpty()) "السجل فارغ ومستقر بالكامل حالياً. لم يتم رصد أي أخطاء أو أعطال في التطبيق." else logsContent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = textColor,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = goldColor, contentColor = Color.Black),
                    onClick = onDismiss
                ) {
                    Text(
                        text = "إغلاق",
                        fontFamily = selectedFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
fun QuoteExportDialog(
    activeQuote: String?,
    selectedFontFamily: FontFamily,
    goldColor: Color,
    context: Context,
    customExportBgUri: String?,
    customAudioUri: Uri?,
    coroutineScope: CoroutineScope,
    onPickImage: () -> Unit,
    onPickAudio: () -> Unit,
    onDismiss: () -> Unit,
    hijriDateStr: String = "",
    gregorianDateStr: String = ""
) {
    if (activeQuote != null) {
        val quoteTextVal = activeQuote
        var exportModeTab by remember { mutableStateOf(-1) } // -1: Selection, 0: Image, 1: Video
        var selectedImageFilterIndex by remember { mutableStateOf(0) }
        var selectedVideoFilterIndex by remember { mutableStateOf(0) }
        var selectedStyleIndex by remember { mutableStateOf(0) }
        var selectedImageEffectIndex by remember { mutableStateOf(0) }
        var exportTextFontSizeFactor by remember { mutableStateOf(1.0f) }
        var exportTextColorIndex by remember { mutableStateOf(0) }
        var exportTextShadowEnabled by remember { mutableStateOf(true) }
        var exportWatermarkEnabled by remember { mutableStateOf(true) }
        var exportFrameStyleIndex by remember { mutableStateOf(0) }
        var selectedResolutionIndex by remember { mutableStateOf(1) } // 0: Low, 1: Medium, 2: High, 3: Ultra HD 4K
        var selectedExportBgIndex by remember { mutableStateOf(if (quoteTextVal.contains("\n") && !quoteTextVal.contains("###")) -1 else 0) }
        var selectedExportSizeIndex by remember { mutableStateOf(1) }

        androidx.compose.ui.window.Dialog(
            onDismissRequest = onDismiss,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF09090D)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Studio Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF111116))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.White
                                )
                            }
                            Column {
                                Text(
                                    text = "استوديو التصميم السينمائي المتقدم",
                                    fontFamily = selectedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = goldColor
                                )
                                Text(
                                    text = "تحرير وتصدير مخصص للستوري والمنشورات",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (exportModeTab == 0) "صيغة: صورة ثابتة" else if (exportModeTab == 1) "صيغة: فيديو متحرك" else "اختر الصيغة",
                                fontFamily = selectedFontFamily,
                                fontSize = 11.sp,
                                color = goldColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(goldColor.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    if (exportModeTab == -1) {
                        // Choice Screen
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                                modifier = Modifier.widthIn(max = 480.dp)
                            ) {
                                Text(
                                    text = "مرحبا بك في استوديو المونتاج المتقدم. يرجى اختيار نوع التصدير للبدء بتعديل المحتوى وتحريره بكامل الميزات الاحترافية:",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // Option 1: Image (PicsArt Style)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0xFF14141A))
                                            .border(1.dp, goldColor.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                                            .clickable { exportModeTab = 0 }
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = "Image Studio",
                                                tint = goldColor,
                                                modifier = Modifier.size(48.dp)
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "محرر الصور الاحترافي",
                                                fontFamily = selectedFontFamily,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "تعديل الخلفيات، الفلاتر والظلال الفنية للمنشورات الثابتة مثل بيكس ارت",
                                                fontFamily = selectedFontFamily,
                                                fontSize = 10.sp,
                                                color = Color.White.copy(alpha = 0.5f),
                                                textAlign = TextAlign.Center,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }

                                    // Option 2: Video (CapCut Style)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0xFF14141A))
                                            .border(1.dp, goldColor.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                                            .clickable { exportModeTab = 1 }
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Video Studio",
                                                tint = goldColor,
                                                modifier = Modifier.size(48.dp)
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "محرر الفيديو المتحرك",
                                                fontFamily = selectedFontFamily,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "توليد ستوري متحرك بمسارات صوتية، جزيئات متحركة وتأثير زووم مثل كابكات",
                                                fontFamily = selectedFontFamily,
                                                fontSize = 10.sp,
                                                color = Color.White.copy(alpha = 0.5f),
                                                textAlign = TextAlign.Center,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Workspace layout: Full scrollable workspace for premium editing tools
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                val hDateStr = hijriDateStr
                                val gDateStr = gregorianDateStr

                                if (exportModeTab == 0) {
                                    ImageExportSection(
                                        context = context,
                                        quoteTextVal = quoteTextVal,
                                        selectedFontFamily = selectedFontFamily,
                                        goldColor = goldColor,
                                        selectedExportBgIndex = selectedExportBgIndex,
                                        onSelectedExportBgIndexChange = { selectedExportBgIndex = it },
                                        selectedExportSizeIndex = selectedExportSizeIndex,
                                        onSelectedExportSizeIndexChange = { selectedExportSizeIndex = it },
                                        customExportBgUri = customExportBgUri,
                                        onPickImage = onPickImage,
                                        selectedImageFilterIndex = selectedImageFilterIndex,
                                        onSelectedImageFilterIndexChange = { selectedImageFilterIndex = it },
                                        selectedImageEffectIndex = selectedImageEffectIndex,
                                        onSelectedImageEffectIndexChange = { selectedImageEffectIndex = it },
                                        exportTextFontSizeFactor = exportTextFontSizeFactor,
                                        onExportTextFontSizeFactorChange = { exportTextFontSizeFactor = it },
                                        exportTextColorIndex = exportTextColorIndex,
                                        onExportTextColorIndexChange = { exportTextColorIndex = it },
                                        exportTextShadowEnabled = exportTextShadowEnabled,
                                        onExportTextShadowEnabledChange = { exportTextShadowEnabled = it },
                                        exportWatermarkEnabled = exportWatermarkEnabled,
                                        onExportWatermarkEnabledChange = { exportWatermarkEnabled = it },
                                        exportFrameStyleIndex = exportFrameStyleIndex,
                                        onExportFrameStyleIndexChange = { exportFrameStyleIndex = it },
                                        selectedResolutionIndex = selectedResolutionIndex,
                                        onDismiss = onDismiss,
                                        hijriDateStr = hDateStr,
                                        gregorianDateStr = gDateStr
                                    )
                                } else if (exportModeTab == 1) {
                                    VideoExportSection(
                                        context = context,
                                        quoteTextVal = quoteTextVal,
                                        selectedFontFamily = selectedFontFamily,
                                        goldColor = goldColor,
                                        selectedVideoFilterIndex = selectedVideoFilterIndex,
                                        onSelectedVideoFilterIndexChange = { selectedVideoFilterIndex = it },
                                        customExportBgUri = customExportBgUri,
                                        selectedImageEffectIndex = selectedImageEffectIndex,
                                        exportTextFontSizeFactor = exportTextFontSizeFactor,
                                        exportTextColorIndex = exportTextColorIndex,
                                        exportTextShadowEnabled = exportTextShadowEnabled,
                                        exportWatermarkEnabled = exportWatermarkEnabled,
                                        exportFrameStyleIndex = exportFrameStyleIndex,
                                        selectedResolutionIndex = selectedResolutionIndex,
                                        onSelectedResolutionIndexChange = { selectedResolutionIndex = it },
                                        selectedStyleIndex = selectedStyleIndex,
                                        onSelectedStyleIndexChange = { selectedStyleIndex = it },
                                        customAudioUri = customAudioUri,
                                        onPickAudio = onPickAudio,
                                        coroutineScope = coroutineScope,
                                        onDismiss = onDismiss,
                                        hijriDateStr = hDateStr,
                                        gregorianDateStr = gDateStr
                                    )
                                }
                            }

                            // Studio Footer bar with switch option
                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF111116))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { exportModeTab = -1 },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("تغيير صيغة الإنتاج", fontFamily = selectedFontFamily, fontSize = 11.sp, color = Color.White)
                                }

                                Button(
                                    onClick = onDismiss,
                                    colors = ButtonDefaults.buttonColors(containerColor = goldColor),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("إنهاء وتصدير", fontFamily = selectedFontFamily, fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SecureSubscriptionPrompt(
    selectedFontFamily: FontFamily,
    textColor: Color,
    secondaryTextColor: Color
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val iosGreen = Color(0xFF30D158)
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1C1C1E))
            .border(1.dp, iosGreen.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .clickable {
                SecurityUtils.openTelegramSecurely(context)
            }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Shield/Lock Icon representation
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(iosGreen.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .border(1.dp, iosGreen.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Secure status logo",
                        tint = iosGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Column {
                    Text(
                        text = "قناة قلعة التقنيات",
                        fontFamily = selectedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                    Text(
                        text = "القناة الرسمية لتطوير التطبيقات بشكل مجاني",
                        fontFamily = selectedFontFamily,
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
            
            Button(
                onClick = { SecurityUtils.openTelegramSecurely(context) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = iosGreen,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(
                    text = "إشترك الآن",
                    fontFamily = selectedFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun TelegramIconSvg(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.87f, h * 0.14f)
            lineTo(w * 0.08f, h * 0.47f)
            cubicTo(w * 0.03f, h * 0.49f, w * 0.03f, h * 0.54f, w * 0.08f, h * 0.56f)
            lineTo(w * 0.28f, h * 0.63f)
            lineTo(w * 0.75f, h * 0.31f)
            cubicTo(w * 0.77f, h * 0.29f, w * 0.79f, h * 0.31f, w * 0.77f, h * 0.33f)
            lineTo(w * 0.39f, h * 0.71f)
            lineTo(w * 0.39f, h * 0.85f)
            cubicTo(w * 0.39f, h * 0.90f, w * 0.44f, h * 0.90f, w * 0.47f, h * 0.87f)
            lineTo(w * 0.59f, h * 0.75f)
            lineTo(w * 0.79f, h * 0.91f)
            cubicTo(w * 0.84f, h * 0.94f, w * 0.88f, h * 0.91f, w * 0.89f, h * 0.85f)
            lineTo(w * 0.99f, h * 0.22f)
            cubicTo(w * 1.01f, h * 0.14f, w * 0.94f, h * 0.09f, w * 0.87f, h * 0.14f)
        }
        drawPath(path, color = tint)
    }
}

@Composable
fun InstagramIconSvg(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        
        // Draw outer rounded box stroke
        drawRoundRect(
            color = tint,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.05f, h * 0.05f),
            size = androidx.compose.ui.geometry.Size(w * 0.9f, h * 0.9f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.25f, h * 0.25f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.1f)
        )
        // Draw central circle stroke
        drawCircle(
            color = tint,
            radius = w * 0.22f,
            center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.5f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.1f)
        )
        // Draw top-right dot
        drawCircle(
            color = tint,
            radius = w * 0.06f,
            center = androidx.compose.ui.geometry.Offset(w * 0.73f, h * 0.27f)
        )
    }
}

@Composable
fun PersonaIconSvg(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        
        // Draw head
        val headRadius = w * 0.22f
        val headCenter = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.3f)
        drawCircle(
            color = tint,
            radius = headRadius,
            center = headCenter
        )
        
        // Draw torso/shoulders
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.15f, h * 0.85f)
            cubicTo(
                w * 0.15f, h * 0.60f,
                w * 0.85f, h * 0.60f,
                w * 0.85f, h * 0.85f
            )
            close()
        }
        drawPath(path, color = tint)
    }
}

fun buildArabicAnnotatedString(
    text: String,
    baseColor: Color,
    harakatColor: Color
): AnnotatedString {
    return buildAnnotatedString {
        text.forEach { char ->
            val code = char.code
            val isHarakah = (code in 0x064B..0x065F) || 
                           (code == 0x0670) || 
                           (code in 0x06D6..0x06ED) || 
                           (code in 0x0610..0x0615)
            if (isHarakah) {
                withStyle(style = SpanStyle(color = harakatColor)) {
                    append(char)
                }
            } else {
                withStyle(style = SpanStyle(color = baseColor)) {
                    append(char)
                }
            }
        }
    }
}

fun getFileFromUri(context: Context, uri: Uri): File? {
    return try {
        var extension = "mp3" // Default fallback
        val mimeType = context.contentResolver.getType(uri) ?: ""
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1 && cursor.moveToFirst()) {
                    val displayName = cursor.getString(nameIndex) ?: ""
                    val lastDot = displayName.lastIndexOf('.')
                    if (lastDot != -1 && lastDot < displayName.length - 1) {
                        extension = displayName.substring(lastDot + 1).lowercase()
                    }
                }
            }
        } catch (e: Exception) {
            extension = when {
                mimeType.contains("mpeg") || mimeType.contains("mp3") -> "mp3"
                mimeType.contains("wav") -> "wav"
                mimeType.contains("aac") -> "aac"
                mimeType.contains("ogg") -> "ogg"
                mimeType.contains("m4a") || mimeType.contains("mp4") -> "m4a"
                mimeType.contains("flac") -> "flac"
                mimeType.contains("amr") -> "amr"
                else -> "mp3"
            }
        }
        val destinationFile = File(context.cacheDir, "temp_audio_track_${System.currentTimeMillis()}.$extension")
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(destinationFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        destinationFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    selectedFontFamily: FontFamily,
    showLabel: Boolean = true,
    isGlassModeEnabled: Boolean = false
) {
    val activeColor = if (isGlassModeEnabled) Color.White else MaterialTheme.colorScheme.primary
    val inactiveColor = if (isGlassModeEnabled) Color.White.copy(alpha = 0.4f) else Color(0xFF8E8E93)

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected && isGlassModeEnabled) Color.White.copy(alpha = 0.12f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) activeColor else inactiveColor,
            modifier = Modifier.size(22.dp)
        )
        if (showLabel) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 9.sp,
                color = if (isSelected) activeColor else inactiveColor,
                fontFamily = selectedFontFamily,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun VolumeUpIcon(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.15f, h * 0.35f)
            lineTo(w * 0.4f, h * 0.35f)
            lineTo(w * 0.65f, h * 0.15f)
            lineTo(w * 0.65f, h * 0.85f)
            lineTo(w * 0.4f, h * 0.65f)
            lineTo(w * 0.15f, h * 0.65f)
            close()
        }
        drawPath(path = path, color = tint)
        
        // Draw volume wave arc
        drawArc(
            color = tint,
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.35f, h * 0.2f),
            size = androidx.compose.ui.geometry.Size(w * 0.5f, h * 0.6f),
            style = Stroke(width = 1.8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
    }
}

@Composable
fun StopIcon(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = tint,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.25f),
            size = androidx.compose.ui.geometry.Size(w * 0.5f, h * 0.5f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
    }
}

@Composable
fun QuoteCard(
    quoteText: String,
    isFavorite: Boolean,
    selectedFontFamily: FontFamily,
    fontSize: Float,
    cardColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    goldColor: Color,
    onToggleFavorite: () -> Unit,
    onExportStory: () -> Unit,
    onCopyAndShare: () -> Unit,
    harakatColor: Color = goldColor,
    baseColor: Color = textColor,
    onDeleteCustomQuote: (() -> Unit)? = null,
    onExplainWithAi: (() -> Unit)? = null,
    isGlassModeEnabled: Boolean = false,
    onQuoteClick: () -> Unit = {}
) {
    val isCardDark = cardColor.red < 0.5f
    val buttonBgColor = if (isCardDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f)
    var isExplanationVisible by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.08f, blurIntensity = 16.dp, shape = RoundedCornerShape(32.dp))
            .clickable { onQuoteClick() }
            .border(
                1.dp,
                if (isExplanationVisible) goldColor.copy(alpha = 0.4f) else goldColor.copy(alpha = 0.12f),
                RoundedCornerShape(32.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = if (isGlassModeEnabled) Color.Transparent else cardColor),
        shape = RoundedCornerShape(32.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Sacred Prefix rule mandatory: "قال الأمام علي ﴿؏﴾"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "قال الأمام علي ﴿؏﴾:",
                    fontFamily = selectedFontFamily,
                    color = goldColor,
                    fontSize = (fontSize - 2).sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Mosque ornament silhouette",
                    tint = goldColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            
            val annotatedText = remember(quoteText, baseColor, harakatColor) {
                buildArabicAnnotatedString(quoteText, baseColor, harakatColor)
            }
            
            // Custom text styling with Arabic text direction support
            Text(
                text = annotatedText,
                fontFamily = selectedFontFamily,
                fontSize = fontSize.sp,
                lineHeight = (fontSize + 8).sp,
                textAlign = TextAlign.Start,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDirection = TextDirection.Rtl
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = goldColor.copy(alpha = 0.15f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Action row buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Favorite Button
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Add to favorites",
                            tint = if (isFavorite) Color.Red else goldColor
                        )
                    }



                    // Explanation Toggle Button ( شرح الحكمة)
                    IconButton(onClick = { isExplanationVisible = !isExplanationVisible }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Show explanation",
                            tint = if (isExplanationVisible) goldColor else goldColor.copy(alpha = 0.5f)
                        )
                    }

                    if (onDeleteCustomQuote != null) {
                        IconButton(onClick = onDeleteCustomQuote) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete custom quote",
                                tint = Color(0xFFEA4335)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Export high-res story button (9:16 portrait style)
                    Button(
                        onClick = onExportStory,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = goldColor,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.height(34.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تصدير ستوري", fontSize = 11.sp, fontFamily = selectedFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Copy & Share button
                    Button(
                        onClick = onCopyAndShare,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonBgColor,
                            contentColor = goldColor
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.height(34.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("مشاركة", fontSize = 11.sp, fontFamily = selectedFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Beautiful Expandable Explanation section
            if (isExplanationVisible) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(goldColor.copy(alpha = 0.05f))
                        .border(1.dp, goldColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Spark",
                                tint = goldColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "شرح وتدبُّر في الحكمة:",
                                fontFamily = selectedFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = goldColor
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = getQuoteExplanation(quoteText),
                            fontFamily = selectedFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = textColor.copy(alpha = 0.9f),
                            textAlign = TextAlign.Start,
                            style = androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Rtl)
                        )

                        if (onExplainWithAi != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = goldColor.copy(alpha = 0.1f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = onExplainWithAi,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = goldColor.copy(alpha = 0.12f),
                                    contentColor = goldColor
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "تفسير بالذكاء الاصطناعي ❖",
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
        }
    }
}

// Arabic-optimized fuzzy search helpers for instant typo-tolerant recommendations




/**
 * Handles generating the 1440x2560 ultra HD portrait PNG story image of the selected quote and shares it securely.
 */

fun getFuzzySuggestions(query: String, allQuotes: List<String>): List<String> {
    if (query.trim().isEmpty()) {
        return allQuotes
    }
    
    val normalizedQuery = normalizeArabic(query)
    val queryWords = normalizedQuery.split("\\s+".toRegex()).filter { it.isNotBlank() }
    
    return allQuotes.filter { quote ->
        val normalizedQuote = normalizeArabic(quote)
        
        // Match if quote contains any of the query words as standard substring
        val hasSubstringMatch = queryWords.any { qWord -> normalizedQuote.contains(qWord) }
        if (hasSubstringMatch) return@filter true
        
        // Fuzzy match using character-level Levenshtein similarity on words
        val quoteWords = normalizedQuote.split("\\s+".toRegex()).filter { it.isNotBlank() }
        val hasFuzzyMatch = queryWords.any { qWord ->
            quoteWords.any { qtWord ->
                levenshteinSimilarity(qWord, qtWord) >= 0.65 // 65% typo tolerance threshold
            }
        }
        hasFuzzyMatch
    }
}

fun normalizeArabic(text: String): String {
    var str = text
    // Remove Arabic short vowels (diacritics)
    str = str.replace("[\\u064B-\\u065F]".toRegex(), "")
    // Normalize forms of Alef
    str = str.replace("[أإآ]".toRegex(), "ا")
    // Normalize Teh Marbuta
    str = str.replace("ة".toRegex(), "ه")
    // Normalize Yeh
    str = str.replace("ى".toRegex(), "ي")
    return str.lowercase().trim()
}

fun exportStoryAndShare(context: Context, quoteText: String, fontIndex: Int) {
    val width = 1440
    val height = 2560
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)

    // Load custom Amiri Regular TTF font for native painting
    val customTypeface = try {
        androidx.core.content.res.ResourcesCompat.getFont(context, R.font.amiri_regular)
    } catch (e: Exception) {
        Typeface.SERIF
    }

    // Clean Minimalism premium dark slate linear gradient background
    val bgPaint = Paint().apply {
        isAntiAlias = true
        shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(0xFF0F1012.toInt(), 0xFF1C1C20.toInt(), 0xFF050506.toInt()),
            null, Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // Champagne gold double border lines
    val borderPaint = Paint().apply {
        isAntiAlias = true
        color = 0xFFE2C391.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 10f
    }
    canvas.drawRect(60f, 60f, width.toFloat() - 60f, height.toFloat() - 60f, borderPaint)
    
    borderPaint.strokeWidth = 3f
    canvas.drawRect(80f, 80f, width.toFloat() - 80f, height.toFloat() - 80f, borderPaint)

    // Corner decorative circles
    val circlePaint = Paint().apply {
        isAntiAlias = true
        color = 0xFFE2C391.toInt()
        style = Paint.Style.FILL
    }
    val radius = 18f
    canvas.drawCircle(60f, 60f, radius, circlePaint)
    canvas.drawCircle(width.toFloat() - 60f, 60f, radius, circlePaint)
    canvas.drawCircle(60f, height.toFloat() - 60f, radius, circlePaint)
    canvas.drawCircle(width.toFloat() - 60f, height.toFloat() - 60f, radius, circlePaint)

    // Header prefix styled in majestic Amiri Font
    val headerPaint = Paint().apply {
        isAntiAlias = true
        color = 0xFFE2C391.toInt()
        textSize = 80f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(customTypeface, Typeface.BOLD)
    }
    canvas.drawText("قَالَ الإمَامُ عَلِيٌّ ﴿؏﴾", width / 2f, 420f, headerPaint)

    // Visual dividers
    canvas.drawLine(width / 2f - 280f, 480f, width / 2f + 280f, 480f, borderPaint)
    canvas.drawCircle(width / 2f, 480f, 14f, circlePaint)

    // Quote Text body (wrapped nicely for portrait 9:16 layout)
    val textPaint = Paint().apply {
        isAntiAlias = true
        color = 0xFFFFFDD0.toInt() // Sacred Cream text color
        textSize = 62f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(customTypeface, Typeface.NORMAL)
    }

    val maxLineWidth = width - 320
    val words = quoteText.split(" ")
    var line = StringBuilder()
    var currY = 880f

    for (word in words) {
        val testLine = if (line.isEmpty()) word else "${line} $word"
        val widthOfLine = textPaint.measureText(testLine)
        if (widthOfLine > maxLineWidth) {
            canvas.drawText(line.toString(), width / 2f, currY, textPaint)
            currY += 110f
            line = StringBuilder(word)
        } else {
            line.append(if (line.isEmpty()) word else " $word")
        }
    }
    if (line.isNotEmpty()) {
        canvas.drawText(line.toString(), width / 2f, currY, textPaint)
    }

    // Wrap and draw the explanation for the quote if applicable and not a poem
    val isPoem = quoteText.contains(" ❊ ") || quoteText.contains(" ❀ ") || quoteText.contains("ء") && quoteText.split("\n").size > 1
    val explanation = if (isPoem) "" else getQuoteExplanation(quoteText)
    if (explanation.isNotBlank()) {
        currY += 100f
        // Draw decorative separator
        borderPaint.alpha = 80
        canvas.drawLine(width / 2f - 240f, currY, width / 2f + 240f, currY, borderPaint)
        
        currY += 80f
        // "الشرح والتدبّر:"
        val explTitlePaint = Paint().apply {
            isAntiAlias = true
            color = 0xFFE2C391.toInt()
            textSize = 48f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(customTypeface, Typeface.BOLD)
        }
        canvas.drawText("الشرح والتدبُّر:", width / 2f, currY, explTitlePaint)
        currY += 95f

        // Wrap explanation text and render
        val explPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFFCCCCCC.toInt()
            textSize = 38f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(customTypeface, Typeface.NORMAL)
            alpha = 220
        }
        val explWords = explanation.split(" ")
        var explLine = StringBuilder()
        for (w in explWords) {
            val testExplLine = if (explLine.isEmpty()) w else "${explLine} $w"
            if (explPaint.measureText(testExplLine) <= maxLineWidth) {
                explLine.append(if (explLine.isEmpty()) w else " $w")
            } else {
                canvas.drawText(explLine.toString(), width / 2f, currY, explPaint)
                currY += 75f
                explLine = StringBuilder(w)
            }
        }
        if (explLine.isNotEmpty()) {
            canvas.drawText(explLine.toString(), width / 2f, currY, explPaint)
        }
    }

    // Champagne gold signature watermark footer matching requirements
    val footerPaint = Paint().apply {
        isAntiAlias = true
        color = 0xFFE2C391.toInt()
        textSize = 42f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(customTypeface, Typeface.BOLD)
        alpha = 200
    }
    val footerY1 = height - 280f
    val footerY2 = height - 200f
    canvas.drawText("درر وحكم الإمام علي ﴿؏﴾", width / 2f, footerY1, footerPaint)
    
    footerPaint.textSize = 34f
    canvas.drawText("@TechCsl | @wwgtr", width / 2f, footerY2, footerPaint)

    // Save story cache and prompt share intent sheet
    val rootFolder = File(context.cacheDir, "shared_images")
    if (!rootFolder.exists()) {
        rootFolder.mkdirs()
    }
    val tempFile = File(rootFolder, "share_story_temp_${System.currentTimeMillis()}.png")
    try {
        val stream = FileOutputStream(tempFile)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        stream.flush()
        stream.close()

        val providerAuthority = "${context.packageName}.fileprovider"
        val shareableUri = FileProvider.getUriForFile(context, providerAuthority, tempFile)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, shareableUri)
            putExtra(Intent.EXTRA_TEXT, "قال الإمام علي ﴿؏﴾:\n$quoteText")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة ستوري الحكمة"))
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "فشل تجهيز الستوري للمشاركة.", Toast.LENGTH_SHORT).show()
    }
}

fun getQuoteCategory(quote: String): String {
    val q = normalizeArabic(quote)
    return when {
        q.contains("صبر") || q.contains("بلاء") || q.contains("مصيبه") || q.contains("محنه") || q.contains("المحن") || q.contains("جزع") || q.contains("انكاس") -> "الصبر"
        q.contains("علم") || q.contains("حكمه") || q.contains("عقل") || q.contains("جهل") || q.contains("ادب") || q.contains("فكر") || q.contains("بصيره") || q.contains("حكيم") -> "الحكمة"
        q.contains("عدل") || q.contains("ظلم") || q.contains("جور") || q.contains("رئاسه") || q.contains("سلطان") || q.contains("قسط") || q.contains("حكم") || q.contains("والي") || q.contains("سلطه") || q.contains("رعيه") -> "العدل"
        q.contains("خلق") || q.contains("ادب") || q.contains("صدق") || q.contains("كذب") || q.contains("امانه") || q.contains("غش") || q.contains("تواضع") || q.contains("كبر") || q.contains("حسد") || q.contains("غيبه") -> "الأخلاق"
        else -> "الكل"
    }
}

fun getQuoteExplanation(quote: String): String {
    val q = normalizeArabic(quote)
    return when {
         q.contains("صبر") || q.contains("بلاء") -> "يدعو أمير المؤمنين (؏) إلى التسلح بالصبر والثبات عند النوازل والشدائد كطريق وحيد للفرج والنصر الدنيوي والأخروي."
         q.contains("علم") || q.contains("حكمه") || q.contains("عقل") -> "يؤكد الإمام (؏) على شرف العلم والتعقل، مبيناً أن العقل زينة الإنسان الحقيقية والعلم قائد النفوس للحق والفضيلة."
         q.contains("صدق") || q.contains("كذب") -> "الصداقة والصدق من أركان الإيمان، ويدعو الإمام (؏) إلى لزوم الصدق وتجنب الكذب لأنه رأس كل فساد وضلالة."
         q.contains("عدل") || q.contains("ظلم") -> "يقرر الإمام (؏) مبدأ العدالة كأساس وثيق للملك واستقرار الرعية، محذراً من وخامة وثمرة الظلم وعاقبته الوخيمة."
         q.contains("خلق") || q.contains("ادب") -> "مكارم الأخلاق ومحاسن الآداب هي جوهر التربية السليمة، وقد ضرب الإمام (؏) أروع الأمثلة في أدبه وسيرته العطرة."
         q.contains("امانه") || q.contains("خيان") -> "الأمانة هي صفة الشرفاء وحارس العقيدة، والخيانة هي آفة المروءة وهادمة الروابط والعهود."
         else -> "درة باهرة من حكم أمير المؤمنين علي بن أبي طالب (؏)، تدعو العقل للتفكر ورسم المنهج الأخلاقي والروحي السليم المتكامل للحياة المباركة."
    }
}

fun levenshteinSimilarity(s1: String, s2: String): Double {
    if (s1 == s2) return 1.0
    val len1 = s1.length
    val len2 = s2.length
    if (len1 == 0) return 0.0
    if (len2 == 0) return 0.0
    
    val dp = Array(len1 + 1) { IntArray(len2 + 1) }
    for (i in 0..len1) dp[i][0] = i
    for (j in 0..len2) dp[0][j] = j
    
    for (i in 1..len1) {
        val c1 = s1[i - 1]
        for (j in 1..len2) {
            val c2 = s2[j - 1]
            if (c1 == c2) {
                dp[i][j] = dp[i - 1][j - 1]
            } else {
                dp[i][j] = minOf(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + 1)
            }
        }
    }
    val maxLen = maxOf(len1, len2)
    return 1.0 - (dp[len1][len2].toDouble() / maxLen)
}

@Composable
fun NewsTickerBar(
    text: String,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    color: Color,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var shouldAnimate by remember { mutableStateOf(true) }
    
    LaunchedEffect(key1 = shouldAnimate) {
        while (shouldAnimate) {
            val maxVal = scrollState.maxValue
            if (maxVal > 0) {
                scrollState.animateScrollTo(
                    value = maxVal,
                    animationSpec = tween(22000, easing = LinearEasing)
                )
                scrollState.scrollTo(0)
                kotlinx.coroutines.delay(100)
            } else {
                kotlinx.coroutines.delay(500)
            }
        }
    }
    
    Box(
        modifier = modifier
            .sacredGlass(enabled = true, alpha = 0.12f, blurIntensity = 0.dp)
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState, enabled = false),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = " $text      •      $text ",
                fontFamily = fontFamily,
                fontSize = 11.sp,
                color = color,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String): Uri? {
    val contentResolver = context.contentResolver
    val imageDetails = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.png")
        put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/AhlAlBaytQuotes")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
    }

    val imageUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imageDetails)
    if (imageUri != null) {
        try {
            contentResolver.openOutputStream(imageUri).use { outputStream ->
                if (outputStream != null) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                imageDetails.clear()
                imageDetails.put(MediaStore.MediaColumns.IS_PENDING, 0)
                contentResolver.update(imageUri, imageDetails, null, null)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
    return imageUri
}

fun blurBitmap(sentBitmap: Bitmap, radius: Int): Bitmap {
    if (radius < 1) return sentBitmap
    val bitmap = sentBitmap.copy(sentBitmap.config ?: Bitmap.Config.ARGB_8888, true)
    val w = bitmap.width
    val h = bitmap.height
    val pix = IntArray(w * h)
    bitmap.getPixels(pix, 0, w, 0, 0, w, h)
    val wm = w - 1
    val hm = h - 1
    val wh = w * h
    val div = radius + radius + 1
    val r = IntArray(wh)
    val g = IntArray(wh)
    val b = IntArray(wh)
    var rsum: Int
    var gsum: Int
    var bsum: Int
    var x: Int
    var y: Int
    var i: Int
    var p: Int
    var yp: Int
    var yi: Int
    var yw: Int
    val vmin = IntArray(Math.max(w, h))
    var divsum = (div + 1) shr 1
    divsum *= divsum
    val dv = IntArray(256 * divsum)
    for (idx in 0 until 256 * divsum) {
        dv[idx] = (idx / divsum)
    }
    yw = 0
    yi = 0
    val stack = Array(div) { IntArray(3) }
    var stackpointer: Int
    var stackstart: Int
    var rcol: Int
    var gcol: Int
    var bcol: Int
    var rsumout: Int
    var gsumout: Int
    var bsumout: Int
    var rsumin: Int
    var gsumin: Int
    var bsumin: Int
    for (yIndex in 0 until h) {
        bsumin = 0
        gsumin = bsumin
        rsumin = gsumin
        bsumout = rsumin
        gsumout = bsumout
        rsumout = gsumout
        bsum = rsumout
        gsum = bsum
        rsum = gsum
        val sir = stack[0]
        p = pix[yi]
        sir[0] = (p and 0xff0000) shr 16
        sir[1] = (p and 0x00ff00) shr 8
        sir[2] = (p and 0x0000ff)
        for (radiusIdx in 1..radius) {
            p = pix[yi + if (radiusIdx < wm) radiusIdx else wm]
            rsum += (p and 0xff0000) shr 16
            gsum += (p and 0x00ff00) shr 8
            bsum += (p and 0x0000ff)
        }
        for (radiusIdx in 0 until radius + 1) {
            val currentSir = stack[radiusIdx]
            p = pix[yi]
            currentSir[0] = (p and 0xff0000) shr 16
            currentSir[1] = (p and 0x00ff00) shr 8
            currentSir[2] = (p and 0x0000ff)
            rsum += currentSir[0] * (radius + 1 - radiusIdx)
            gsum += currentSir[1] * (radius + 1 - radiusIdx)
            bsum += currentSir[2] * (radius + 1 - radiusIdx)
        }
        stackpointer = radius
        for (xIndex in 0 until w) {
            r[yi] = dv[rsum]
            g[yi] = dv[gsum]
            b[yi] = dv[bsum]
            rsum -= rsumout
            gsum -= gsumout
            bsum -= bsumout
            stackstart = stackpointer - radius + div
            var sir = stack[stackstart % div]
            rsumout -= sir[0]
            gsumout -= sir[1]
            bsumout -= sir[2]
            if (yIndex == 0) {
                vmin[xIndex] = Math.min(xIndex + radius + 1, wm)
            }
            p = pix[yw + vmin[xIndex]]
            sir[0] = (p and 0xff0000) shr 16
            sir[1] = (p and 0x00ff00) shr 8
            sir[2] = (p and 0x0000ff)
            rsumin += sir[0]
            gsumin += sir[1]
            bsumin += sir[2]
            rsum += rsumin
            gsum += gsumin
            bsum += bsumin
            stackpointer = (stackpointer + 1) % div
            sir = stack[(stackpointer) % div]
            rsumout += sir[0]
            gsumout += sir[1]
            bsumout += sir[2]
            rsumin -= sir[0]
            gsumin -= sir[1]
            bsumin -= sir[2]
            yi++
        }
        yw += w
    }
    for (xIndex in 0 until w) {
        bsumin = 0
        gsumin = bsumin
        rsumin = gsumin
        bsumout = rsumin
        gsumout = bsumout
        rsumout = gsumout
        bsum = rsumout
        gsum = bsum
        rsum = gsum
        yp = -radius * w
        for (idx in -radius..radius) {
            yi = Math.max(0, yp) + xIndex
            val sir = stack[idx + radius]
            sir[0] = r[yi]
            sir[1] = g[yi]
            sir[2] = b[yi]
            rsum += r[yi] * (radius + 1 - Math.abs(idx))
            gsum += g[yi] * (radius + 1 - Math.abs(idx))
            bsum += b[yi] * (radius + 1 - Math.abs(idx))
            if (idx > 0) {
                rsumin += r[yi]
                gsumin += g[yi]
                bsumin += b[yi]
            } else {
                rsumout += r[yi]
                gsumout += g[yi]
                bsumout += b[yi]
            }
            if (idx < hm) {
                yp += w
            }
        }
        yi = xIndex
        stackpointer = radius
        for (yIndex in 0 until h) {
            pix[yi] = (0xff000000.toInt() and pix[yi]) or (dv[rsum] shl 16) or (dv[gsum] shl 8) or dv[bsum]
            rsum -= rsumout
            gsum -= gsumout
            bsum -= bsumout
            stackstart = stackpointer - radius + div
            var sir = stack[stackstart % div]
            rsumout -= sir[0]
            gsumout -= sir[1]
            bsumout -= sir[2]
            if (xIndex == 0) {
                vmin[yIndex] = Math.min(yIndex + radius + 1, hm) * w
            }
            p = xIndex + vmin[yIndex]
            sir[0] = r[p]
            sir[1] = g[p]
            sir[2] = b[p]
            rsumin += sir[0]
            gsumin += sir[1]
            bsumin += sir[2]
            rsum += rsumin
            gsum += gsumin
            bsum += bsumin
            stackpointer = (stackpointer + 1) % div
            sir = stack[stackpointer]
            rsumout += sir[0]
            gsumout += sir[1]
            bsumout += sir[2]
            rsumin -= sir[0]
            gsumin -= sir[1]
            bsumin -= sir[2]
            yi += w
        }
    }
    bitmap.setPixels(pix, 0, w, 0, 0, w, h)
    return bitmap
}

fun wrapTextLines(text: String, paint: Paint, maxWidth: Float): List<String> {
    val wrapped = mutableListOf<String>()
    val paragraphs = text.split("\n")
    for (paragraph in paragraphs) {
        if (paragraph.isBlank()) {
            wrapped.add("")
            continue
        }
        val words = paragraph.split("\\s+".toRegex()).filter { it.isNotEmpty() }
        var line = StringBuilder()
        for (word in words) {
            val testLine = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(testLine) <= maxWidth) {
                line.append(if (line.isEmpty()) word else " $word")
            } else {
                if (line.isNotEmpty()) {
                    wrapped.add(line.toString())
                }
                line = StringBuilder(word)
            }
        }
        if (line.isNotEmpty()) {
            wrapped.add(line.toString())
        }
    }
    return wrapped
}

fun renderQuoteBitmap(
    context: Context,
    quoteText: String,
    bgIndex: Int, // 0 to 4 for gradients, -1 for transparent, -2 for custom URI photo
    highRes4k: Boolean, 
    customBgUriString: String? = null,
    manualSizeIndex: Int = 1, // 0: 1:1, 1: 9:16, 2: 16:9, 3: 4K
    isBlurEnabled: Boolean = false,
    blurIntensity: Float = 10f,
    effectStyleIndex: Int = 0, // 0 to 15 (Our 15 Image Effects)
    fontSizeFactor: Float = 1.0f,
    textColorIndex: Int = 0, // 0: Cream, 1: Pure White, 2: Light Gold, 3: Turquoise, 4: Pale Rose
    shadowEnabled: Boolean = true,
    watermarkEnabled: Boolean = true,
    frameStyleIndex: Int = 0, // 0: Double line, 1: Single line, 2: Arched, 3: No borders
    resolutionIndex: Int = 1, // 0: Low, 1: Medium, 2: High, 3: Ultra HD 4K
    imageFilterIndex: Int = 0,
    showExportHijriDate: Boolean = false,
    showExportGregorianDate: Boolean = false,
    hijriDateStr: String = "",
    gregorianDateStr: String = ""
): Bitmap {
    // Determine canvas dimensions based on chosen aspect ratio and resolution
    var width = 1440
    var height = 2560
    when (manualSizeIndex) {
        0 -> { // Square
            when (resolutionIndex) {
                0 -> { width = 720; height = 720 }
                1 -> { width = 1080; height = 1080 }
                2 -> { width = 1440; height = 1440 }
                3 -> { width = 4000; height = 4000 }
                else -> { width = 1080; height = 1080 }
            }
        }
        1 -> { // Story
            when (resolutionIndex) {
                0 -> { width = 720; height = 1280 }
                1 -> { width = 1080; height = 1920 }
                2 -> { width = 1440; height = 2560 }
                3 -> { width = 2160; height = 3840 }
                else -> { width = 1440; height = 2560 }
            }
        }
        2 -> { // Landscape (16:9)
            when (resolutionIndex) {
                0 -> { width = 1280; height = 720 }
                1 -> { width = 1920; height = 1080 }
                2 -> { width = 2560; height = 1440 }
                3 -> { width = 3840; height = 2160 }
                else -> { width = 2560; height = 1440 }
            }
        }
        3 -> { // Ultra-HD 4K Square
            width = 4000
            height = 4000
        }
    }
    if (highRes4k) {
        width = 4000
        height = 4000
    }

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)

    val customTypeface = try {
        androidx.core.content.res.ResourcesCompat.getFont(context, R.font.amiri_regular)
    } catch (e: Exception) {
        Typeface.SERIF
    }

    // 1. Draw Background (with potential color filters applied via saveLayer)
    val useColorFilter = (effectStyleIndex in listOf(1, 3, 4, 5, 7, 13))
    val effectPaint = Paint().apply { isAntiAlias = true }
    if (useColorFilter) {
        val matrix = android.graphics.ColorMatrix()
        when (effectStyleIndex) {
            1 -> { // 1. الصبغة الكلاسيكية (Sepia / Ancient)
                matrix.set(floatArrayOf(
                    0.393f, 0.769f, 0.189f, 0f, 0f,
                    0.349f, 0.686f, 0.168f, 0f, 0f,
                    0.272f, 0.534f, 0.131f, 0f, 0f,
                    0f,     0f,     0f,     1f, 0f
                ))
            }
            3 -> { // 3. الليل الملكي (Indigo Night)
                matrix.set(floatArrayOf(
                    0.15f, 0.15f, 0.3f, 0f, 0f,
                    0.1f, 0.2f, 0.4f, 0f, 0f,
                    0.1f, 0.1f, 0.7f, 0f, 20f,
                    0f,   0f,   0f,   1f, 0f
                ))
            }
            4 -> { // 4. ضباب الصحراء (Desert Mist)
                matrix.set(floatArrayOf(
                    0.5f, 0.3f, 0.1f, 0f, 30f,
                    0.4f, 0.4f, 0.1f, 0f, 15f,
                    0.3f, 0.3f, 0.3f, 0f, 0f,
                    0f,   0f,   0f,   1f, 0f
                ))
            }
            5 -> { // 5. الأحادي الكوفي (Mono High Contrast)
                matrix.setSaturation(0f)
            }
            7 -> { // 7. المحراب الأخضر (Emerald Tint)
                matrix.set(floatArrayOf(
                    0.1f, 0.15f, 0.1f, 0f, 0f,
                    0.15f, 0.65f, 0.15f, 0f, 15f,
                    0.1f, 0.15f, 0.1f, 0f, 0f,
                    0f,   0f,   0f,   1f, 0f
                ))
            }
            13 -> { // 13. البريق الفيروزي (Turquoise Sparkle)
                matrix.set(floatArrayOf(
                    0.1f, 0.15f, 0.25f, 0f, 0f,
                    0.1f, 0.6f, 0.45f, 0f, 15f,
                    0.2f, 0.3f, 0.8f, 0f, 25f,
                    0f,   0f,   0f,   1f, 0f
                ))
            }
        }
        effectPaint.colorFilter = android.graphics.ColorMatrixColorFilter(matrix)
    }

    if (useColorFilter) {
        canvas.saveLayer(null, effectPaint)
    }

    // Now dry draw the background
    if (bgIndex == -2 && customBgUriString != null) {
        try {
            val selectedUri = Uri.parse(customBgUriString)
            val inputStream = context.contentResolver.openInputStream(selectedUri)
            val originalBgBitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            if (originalBgBitmap != null) {
                var scaledBg = Bitmap.createScaledBitmap(originalBgBitmap, width, height, true)
                if (isBlurEnabled) {
                    scaledBg = blurBitmap(scaledBg, blurIntensity.toInt().coerceIn(1, 25))
                }
                val bgPaint = Paint().apply { 
                     isAntiAlias = true
                     if (imageFilterIndex > 0) {
                         colorFilter = VideoExporter.getAndroidFilter(imageFilterIndex)
                     }
                }
                canvas.drawBitmap(scaledBg, 0f, 0f, bgPaint)
                scaledBg.recycle()
                originalBgBitmap.recycle()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback gradient if file selection loads with failure
            val bgPaint = Paint().apply {
                isAntiAlias = true
                if (imageFilterIndex > 0) {
                    colorFilter = VideoExporter.getAndroidFilter(imageFilterIndex)
                }
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    intArrayOf(0xFF0F1012.toInt(), 0xFF1C1C20.toInt(), 0xFF050506.toInt()),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        }
    } else if (bgIndex >= 0) {
        val colors = when (bgIndex) {
            1 -> intArrayOf(0xFF031C0E.toInt(), 0xFF0B4225.toInt(), 0xFF021209.toInt()) // Royal Green
            2 -> intArrayOf(0xFF0C0516.toInt(), 0xFF210D3D.toInt(), 0xFF05010B.toInt()) // Royal Purple
            3 -> intArrayOf(0xFF1B0205.toInt(), 0xFF3F0A15.toInt(), 0xFF0C0001.toInt()) // Ruby Red
            4 -> intArrayOf(0xFF050A12.toInt(), 0xFF122336.toInt(), 0xFF020408.toInt()) // Indigo Blue
            else -> intArrayOf(0xFF0F1012.toInt(), 0xFF1C1C20.toInt(), 0xFF050506.toInt()) // Slate Dark (Default)
        }
        val bgPaint = Paint().apply {
            isAntiAlias = true
            if (imageFilterIndex > 0) {
                colorFilter = VideoExporter.getAndroidFilter(imageFilterIndex)
            }
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                colors,
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
    }

    if (useColorFilter) {
        canvas.restore()
    }

    val isLargeCanvas = width >= 2500 || height >= 2500

    // Draw overlay gradients/watermarks for non-color-filter styles
    when (effectStyleIndex) {
        2 -> { // 2. الغروب الدافئ (Warm Sunset)
            val overlayPaint = Paint().apply {
                isAntiAlias = true
                shader = LinearGradient(0f, 0f, 0f, height.toFloat(), 0xAAFFA500.toInt(), 0x33FF4500.toInt(), Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)
        }
        6 -> { // 6. شروق الفجر (Dawn Rise)
            val overlayPaint = Paint().apply {
                isAntiAlias = true
                shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), 0x884B0082.toInt(), 0x55FF7F50.toInt(), Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)
        }
        8 -> { // 8. نقش الأرابيسك (Arabesque Overlay)
            val lacePaint = Paint().apply {
                isAntiAlias = true
                color = 0xFFE2C391.toInt()
                style = Paint.Style.STROKE
                strokeWidth = if (isLargeCanvas) 6f else 2.5f
                alpha = 35
            }
            val step = if (isLargeCanvas) 300f else 120f
            for (i in 0..10) {
                canvas.drawCircle(width / 2f, height / 2f, i * step, lacePaint)
                canvas.drawCircle(0f, 0f, i * step, lacePaint)
                canvas.drawCircle(width.toFloat(), 0f, i * step, lacePaint)
                canvas.drawCircle(0f, height.toFloat(), i * step, lacePaint)
                canvas.drawCircle(width.toFloat(), height.toFloat(), i * step, lacePaint)
            }
        }
        9 -> { // 9. النجوم الثمانية (8-Point Star Mandala)
            val starPaint = Paint().apply {
                isAntiAlias = true
                color = 0xFFE2C391.toInt()
                style = Paint.Style.STROKE
                strokeWidth = if (isLargeCanvas) 5f else 2f
                alpha = 40
            }
            canvas.save()
            canvas.translate(width / 2f, height / 2f)
            for (i in 0 until 4) {
                val size = if (isLargeCanvas) 800f else 320f
                val rect = android.graphics.RectF(-size, -size, size, size)
                canvas.drawRoundRect(rect, 40f, 40f, starPaint)
                canvas.rotate(45f)
            }
            for (i in 0 until 4) {
                val size2 = if (isLargeCanvas) 400f else 160f
                val rect2 = android.graphics.RectF(-size2, -size2, size2, size2)
                canvas.drawRoundRect(rect2, 20f, 20f, starPaint)
                canvas.rotate(45f)
            }
            canvas.restore()
        }
        10 -> { // 10. الظلال المذهبة (Gold Vignette)
            val vignettePaint = Paint().apply {
                isAntiAlias = true
                shader = android.graphics.RadialGradient(
                    width / 2f, height / 2f, width.toFloat() * 0.8f,
                    intArrayOf(0x00000000, 0xAA000000.toInt()),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), vignettePaint)
        }
        11 -> { // 11. الوهج الروحاني (Spiritual Amber Glow)
            val glowPaint = Paint().apply {
                isAntiAlias = true
                shader = android.graphics.RadialGradient(
                    width / 2f, height / 2f, width.toFloat(),
                    intArrayOf(0x44FFE4AA.toInt(), 0xCC000000.toInt()),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)
        }
        12 -> { // 12. التحفة القديمة (Vintage Paper)
            val linePaint = Paint().apply {
                isAntiAlias = true
                color = 0xFF8B4513.toInt()
                strokeWidth = if (isLargeCanvas) 2f else 0.8f
                alpha = 25
            }
            val step = if (isLargeCanvas) 20f else 8f
            var y = 0f
            while (y < height) {
                canvas.drawLine(0f, y, width.toFloat(), y, linePaint)
                y += step
            }
        }
        14 -> { // 14. الهالة النورانية (Aura Highlight)
            val auraPaint = Paint().apply {
                isAntiAlias = true
                shader = android.graphics.RadialGradient(
                    width / 2f, height / 2f, width / 2f,
                    intArrayOf(0x55FFFFFF, 0x00000000),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), auraPaint)
        }
        15 -> { // 15. النقش الدمشقي (Damascene Lace)
            val lacePaint = Paint().apply {
                isAntiAlias = true
                color = 0xFFE2C391.toInt()
                style = Paint.Style.STROKE
                strokeWidth = if (isLargeCanvas) 4f else 1.5f
                alpha = 30
            }
            val r = if (isLargeCanvas) 500f else 220f
            val pts = listOf(
                Pair(0f, 0f), Pair(width.toFloat(), 0f),
                Pair(0f, height.toFloat()), Pair(width.toFloat(), height.toFloat()),
                Pair(width / 2f, height / 2f)
            )
            for (pt in pts) {
                canvas.drawCircle(pt.first, pt.second, r, lacePaint)
                canvas.drawCircle(pt.first, pt.second, r * 1.5f, lacePaint)
            }
        }
    }

    // Draw frame decorations if not transparent mode
    if ((bgIndex >= 0 || bgIndex == -2) && frameStyleIndex != 3) {
        val borderPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFFE2C391.toInt()
            style = Paint.Style.STROKE
            strokeWidth = if (isLargeCanvas) 24f else 10f
        }
        val padding1 = if (isLargeCanvas) 150f else 60f
        val padding2 = if (isLargeCanvas) 200f else 80f
        
        when (frameStyleIndex) {
            0 -> { // Double Decorative
                canvas.drawRect(padding1, padding1, width.toFloat() - padding1, height.toFloat() - padding1, borderPaint)
                borderPaint.strokeWidth = if (isLargeCanvas) 8f else 3f
                canvas.drawRect(padding2, padding2, width.toFloat() - padding2, height.toFloat() - padding2, borderPaint)

                // Double corner circles
                val circlePaint = Paint().apply {
                    isAntiAlias = true
                    color = 0xFFE2C391.toInt()
                    style = Paint.Style.FILL
                }
                val radius = if (isLargeCanvas) 45f else 18f
                canvas.drawCircle(padding1, padding1, radius, circlePaint)
                canvas.drawCircle(width.toFloat() - padding1, padding1, radius, circlePaint)
                canvas.drawCircle(padding1, height.toFloat() - padding1, radius, circlePaint)
                canvas.drawCircle(width.toFloat() - padding1, height.toFloat() - padding1, radius, circlePaint)
            }
            1 -> { // Single Elegant
                borderPaint.strokeWidth = if (isLargeCanvas) 14f else 6f
                canvas.drawRect(padding1, padding1, width.toFloat() - padding1, height.toFloat() - padding1, borderPaint)
            }
            2 -> { // Islamic Corner Arches
                borderPaint.strokeWidth = if (isLargeCanvas) 12f else 5f
                val path = android.graphics.Path().apply {
                    val r = if (isLargeCanvas) 250f else 100f
                    addRoundRect(
                        android.graphics.RectF(padding1, padding1, width.toFloat() - padding1, height.toFloat() - padding1),
                        floatArrayOf(r, r, r, r, r, r, r, r),
                        android.graphics.Path.Direction.CW
                    )
                }
                canvas.drawPath(path, borderPaint)
            }
        }
    }

    // 2. Draw Header
    val headerPaint = Paint().apply {
        isAntiAlias = true
        color = 0xFFE2C391.toInt()
        textSize = if (isLargeCanvas) 220f else 80f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(customTypeface, Typeface.BOLD)
        if (shadowEnabled && bgIndex != -1) {
            setShadowLayer(
                if (isLargeCanvas) 15f else 6f,
                if (isLargeCanvas) 5f else 2f,
                if (isLargeCanvas) 5f else 2f,
                0xCC000000.toInt()
            )
        }
    }
    val headerY = if (isLargeCanvas) (height * 0.18f) else (height * 0.16f)
    canvas.drawText("قَالَ الإمَامُ عَلِيٌّ ﴿؏﴾", width / 2f, headerY, headerPaint)

    // Visual divider
    if (bgIndex >= 0 || bgIndex == -2) {
        val dividerPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFFE2C391.toInt()
            style = Paint.Style.STROKE
            strokeWidth = if (isLargeCanvas) 8f else 3f
        }
        val divY = headerY + (if (isLargeCanvas) 120f else 60f)
        val divHalfWidth = if (isLargeCanvas) 600f else 280f
        canvas.drawLine(width / 2f - divHalfWidth, divY, width / 2f + divHalfWidth, divY, dividerPaint)
        
        val circlePaint = Paint().apply {
            isAntiAlias = true
            color = 0xFFE2C391.toInt()
            style = Paint.Style.FILL
        }
        canvas.drawCircle(width / 2f, divY, if (isLargeCanvas) 32f else 14f, circlePaint)
    }

    // 3. Draw Body text wrapped with Auto-Fit Centering
    val activeTextColor = when (textColorIndex) {
        1 -> 0xFFFFFFFF.toInt() // Pure White
        2 -> 0xFFFFD700.toInt() // Gold Accent
        3 -> 0xFF80FDF4.toInt() // Cyan Accent
        4 -> 0xFFFFB6C1.toInt() // Pale Rose Soft
        else -> 0xFFFFFDD0.toInt() // Classic Cream
    }

    val textPaint = Paint().apply {
        isAntiAlias = true
        color = if (bgIndex == -1) 0xFFE2C391.toInt() else activeTextColor
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(customTypeface, Typeface.NORMAL)
        if (shadowEnabled && bgIndex != -1) {
            setShadowLayer(
                if (isLargeCanvas) 18f else 8f,
                if (isLargeCanvas) 6f else 2.5f,
                if (isLargeCanvas) 6f else 2.5f,
                0xCC000000.toInt()
            )
        }
    }

    val isOriginallyPoem = quoteText.contains("❊") || quoteText.contains("❀")
    val formattedQuoteText = if (isOriginallyPoem) {
        val rawLines = quoteText.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        val formattedParts = mutableListOf<String>()
        for (line in rawLines) {
            val parts = when {
                line.contains("❊") -> line.split("❊")
                line.contains("❀") -> line.split("❀")
                else -> listOf(line)
            }
            for (p in parts) {
                val trimmed = p.trim()
                if (trimmed.isNotEmpty()) {
                    formattedParts.add(trimmed)
                }
            }
        }
        formattedParts.joinToString("\n")
    } else {
        quoteText
    }

    val maxLineWidth = width - (if (isLargeCanvas) 800 else 320)
    // Check if quote text belongs to a poem couplet
    val isPoem = isOriginallyPoem || formattedQuoteText.contains("\n") || formattedQuoteText.contains("ء") && formattedQuoteText.split("\n").size > 1
    val explanation = if (isPoem) "" else getQuoteExplanation(formattedQuoteText)

    val usableTop = headerY + (if (isLargeCanvas) 180f else 80f)
    val usableBottom = height - (if (isLargeCanvas) 500f else 320f)
    val usableCenterY = usableTop + (usableBottom - usableTop) / 2f

    if (isPoem) {
        val poemLines = formattedQuoteText.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        var poemFontSize = (if (isLargeCanvas) 110f else 46f) * fontSizeFactor
        val minPoemFontSize = if (isLargeCanvas) 22f else 10f
        var poemBlockHeight = 0f
        var spacing = poemFontSize * 1.8f

        while (poemFontSize > minPoemFontSize) {
            textPaint.textSize = poemFontSize
            spacing = poemFontSize * 1.8f
            var fits = true
            for (pLine in poemLines) {
                val lineWidth = textPaint.measureText(pLine)
                if (lineWidth > maxLineWidth) {
                    fits = false
                    break
                }
            }
            val neededHeight = poemLines.size * spacing
            if (neededHeight > (usableBottom - usableTop)) {
                fits = false
            }
            if (fits) {
                poemBlockHeight = neededHeight
                break
            }
            poemFontSize *= 0.92f
        }

        textPaint.textSize = poemFontSize
        var startY = usableCenterY - (poemBlockHeight / 2f) + (poemFontSize * 0.8f)
        for (line in poemLines) {
            canvas.drawText(line, width / 2f, startY, textPaint)
            startY += spacing
        }
    } else {
        var currentFontSize = (if (isLargeCanvas) 140f else 54f) * fontSizeFactor
        val minFontSize = if (isLargeCanvas) 30f else 12f
        val lineSpacingMultiplier = 1.6f
        
        var lines = emptyList<String>()
        var explLines = emptyList<String>()
        var textBlockHeight = 0f
        
        while (currentFontSize > minFontSize) {
            textPaint.textSize = currentFontSize
            lines = wrapTextLines(formattedQuoteText, textPaint, maxLineWidth.toFloat())
            
            val spacing = currentFontSize * lineSpacingMultiplier
            var heightNeeded = lines.size * spacing
            
            if (explanation.isNotBlank()) {
                val explPaint = Paint().apply {
                    isAntiAlias = true
                    textSize = currentFontSize * 0.65f
                    typeface = Typeface.create(customTypeface, Typeface.NORMAL)
                }
                explLines = wrapTextLines(explanation, explPaint, maxLineWidth.toFloat())
                heightNeeded += (if (isLargeCanvas) 130f else 60f) // Spacer
                heightNeeded += (if (isLargeCanvas) 70f else 32f) // Explanation title
                heightNeeded += explLines.size * (currentFontSize * 0.65f * 1.5f)
            }
            
            if (heightNeeded <= (usableBottom - usableTop)) {
                textBlockHeight = heightNeeded
                break
            }
            currentFontSize *= 0.92f
        }

        textPaint.textSize = currentFontSize
        val spacing = currentFontSize * lineSpacingMultiplier
        var startY = usableCenterY - (textBlockHeight / 2f) + currentFontSize

        for (line in lines) {
            canvas.drawText(line, width / 2f, startY, textPaint)
            startY += spacing
        }

        if (explanation.isNotBlank()) {
            startY += (if (isLargeCanvas) 50f else 20f)
            // Draw separator line
            val sepPaint = Paint().apply {
                isAntiAlias = true
                color = 0xFFE2C391.toInt()
                style = Paint.Style.STROKE
                strokeWidth = if (isLargeCanvas) 4f else 1.5f
                alpha = 80
            }
            canvas.drawLine(width / 2f - (if (isLargeCanvas) 250f else 100f), startY, width / 2f + (if (isLargeCanvas) 250f else 100f), startY, sepPaint)
            
            startY += (if (isLargeCanvas) 80f else 35f)
            val explTitlePaint = Paint().apply {
                isAntiAlias = true
                color = 0xFFE2C391.toInt()
                textSize = currentFontSize * 0.75f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(customTypeface, Typeface.BOLD)
            }
            canvas.drawText("الشرح والتدبُّر:", width / 2f, startY, explTitlePaint)

            startY += (if (isLargeCanvas) 50f else 22f)
            val explPaint = Paint().apply {
                isAntiAlias = true
                color = 0xFFCCCCCC.toInt()
                textSize = currentFontSize * 0.6f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(customTypeface, Typeface.NORMAL)
                alpha = 210
            }
            val explSpacing = currentFontSize * 0.6f * 1.5f
            for (line in explLines) {
                canvas.drawText(line, width / 2f, startY, explPaint)
                startY += explSpacing
            }
        }
    }

    // 4. Draw Footer
    if (watermarkEnabled) {
        val footerPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFFE2C391.toInt()
            textSize = if (isLargeCanvas) 110f else 42f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(customTypeface, Typeface.BOLD)
            alpha = 220
            if (shadowEnabled && bgIndex != -1) {
                setShadowLayer(
                    if (isLargeCanvas) 12f else 5f,
                    if (isLargeCanvas) 3f else 1.5f,
                    if (isLargeCanvas) 3f else 1.5f,
                    0xCC000000.toInt()
                )
            }
        }
        val footerY1 = height - (if (isLargeCanvas) 450f else 280f)
        val footerY2 = height - (if (isLargeCanvas) 300f else 200f)

        canvas.drawText("درر وحكم الإمام علي ﴿؏﴾", width / 2f, footerY1, footerPaint)
        
        footerPaint.textSize = if (isLargeCanvas) 90f else 34f
        canvas.drawText("@TechCsl | @wwgtr", width / 2f, footerY2, footerPaint)
    }

    // Draw custom overlay dates if selected
    if (showExportHijriDate || showExportGregorianDate) {
        val datePaint = Paint().apply {
            isAntiAlias = true
            color = 0xFFE2C391.toInt()
            textSize = if (isLargeCanvas) 80f else 32f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(customTypeface, Typeface.NORMAL)
            alpha = 180
            if (shadowEnabled && bgIndex != -1) {
                setShadowLayer(
                    if (isLargeCanvas) 8f else 3f,
                    if (isLargeCanvas) 2f else 1f,
                    if (isLargeCanvas) 2f else 1f,
                    0xCC000000.toInt()
                )
            }
        }
        
        val dateParts = mutableListOf<String>()
        if (showExportHijriDate) {
            val hDate = if (hijriDateStr.isNotEmpty()) hijriDateStr else "١٨ ذو الحجة ١٤٤٧ هـ"
            dateParts.add(hDate.toArabicNumbers())
        }
        if (showExportGregorianDate) {
            val gDate = if (gregorianDateStr.isNotEmpty()) gregorianDateStr else {
                val gregFormatter = java.text.SimpleDateFormat("yyyy / MM / dd", java.util.Locale("en"))
                gregFormatter.format(java.util.Date()) + " م"
            }
            dateParts.add(formatGregorianToYMD(gDate).toArabicNumbers())
        }
        
        val combinedDateStr = dateParts.joinToString("  •  ")
        if (combinedDateStr.isNotEmpty()) {
            val dateY = height - (if (isLargeCanvas) 180f else 125f)
            canvas.drawText("﴿ $combinedDateStr ﴾", width / 2f, dateY, datePaint)
        }
    }

    return bitmap
}

fun exportQuoteImage(
    context: Context,
    quoteText: String,
    bgIndex: Int, // 0 to 4 for gradients, -1 for transparent, -2 for custom URI photo
    highRes4k: Boolean, 
    actionType: String, // "SHARE" or "SAVE"
    customBgUriString: String? = null,
    manualSizeIndex: Int = 1, // 0: 1:1, 1: 9:16, 2: 16:9, 3: 4K
    isBlurEnabled: Boolean = false,
    blurIntensity: Float = 10f,
    effectStyleIndex: Int = 0, // 0 to 15 (Our 15 Image Effects)
    fontSizeFactor: Float = 1.0f,
    textColorIndex: Int = 0, // 0: Cream, 1: Pure White, 2: Light Gold, 3: Turquoise, 4: Pale Rose
    shadowEnabled: Boolean = true,
    watermarkEnabled: Boolean = true,
    frameStyleIndex: Int = 0, // 0: Double line, 1: Single line, 2: Arched, 3: No borders
    resolutionIndex: Int = 1, // 0: Low, 1: Medium, 2: High, 3: Ultra HD 4K
    imageFilterIndex: Int = 0,
    showExportHijriDate: Boolean = false,
    showExportGregorianDate: Boolean = false,
    hijriDateStr: String = "",
    gregorianDateStr: String = ""
) {
    val bitmap = renderQuoteBitmap(
        context, quoteText, bgIndex, highRes4k, customBgUriString, manualSizeIndex,
        isBlurEnabled, blurIntensity, effectStyleIndex, fontSizeFactor, textColorIndex,
        shadowEnabled, watermarkEnabled, frameStyleIndex, resolutionIndex, imageFilterIndex,
        showExportHijriDate = showExportHijriDate,
        showExportGregorianDate = showExportGregorianDate,
        hijriDateStr = hijriDateStr,
        gregorianDateStr = gregorianDateStr
    )

    // Output compression and action execution
    if (actionType == "SAVE") {
        val fileName = if (bgIndex == -1) "AhlAlBayt_Transparent_4k_${System.currentTimeMillis()}" else "AhlAlBayt_Quote_${System.currentTimeMillis()}"
        val uri = saveBitmapToGallery(context, bitmap, fileName)
        if (uri != null) {
            Toast.makeText(context, "تم حفظ الصورة بنجاح في الاستوديو!", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(context, "فشل حفظ الصورة المعرّفة في الاستوديو.", Toast.LENGTH_SHORT).show()
        }
    } else {
        // SHARE
        val rootFolder = File(context.cacheDir, "shared_images")
        if (!rootFolder.exists()) {
            rootFolder.mkdirs()
        }
        val tempFile = File(rootFolder, "share_story_temp_${System.currentTimeMillis()}.png")
        try {
            val stream = FileOutputStream(tempFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.flush()
            stream.close()

            val providerAuthority = "${context.packageName}.fileprovider"
            val shareableUri = FileProvider.getUriForFile(context, providerAuthority, tempFile)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, shareableUri)
                putExtra(Intent.EXTRA_TEXT, "قال الأمام علي ﴿؏﴾:\n$quoteText")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "مشاركة درَر الحكمة"))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "فشل تجهيز الصورة للمشاركة.", Toast.LENGTH_SHORT).show()
        }
    }
}
