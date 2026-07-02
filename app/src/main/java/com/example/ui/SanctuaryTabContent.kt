package com.example.ui

import android.content.Context
import com.example.R
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.SanctuaryUiState
import com.example.SanctuaryViewModel
import com.example.database.LiveAudioTrack
import com.example.toArabicNumbers
import com.example.cleanEmojis
import com.example.translateEnglishMonthsToArabic
import com.example.sacredGlass

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SanctuaryTabContent(
    context: Context,
    state: SanctuaryUiState,
    viewModel: SanctuaryViewModel,
    selectedFontFamily: FontFamily,
    textColor: Color,
    secondaryTextColor: Color,
    goldColor: Color,
    cardColor: Color,
    backgroundColor: Color,
    elementsScaleFactor: Float,
    onExplainWithAi: (String, String) -> Unit,
    isMuharramActive: Boolean = false,
    isGlassModeEnabled: Boolean = false
) {
    var expandedSections by remember { mutableStateOf(setOf<String>()) }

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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // 1. Shahi Hijri Date Card Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.12f, blurIntensity = 16.dp, shape = RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = if (isGlassModeEnabled) Color.Transparent else cardColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(goldColor.copy(alpha = 0.05f), Color.Transparent)
                            )
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Top beautiful Islamic ornament line
                    Text(
                        text = "❖  بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ  ❖".cleanEmojis(isMuharramActive),
                        fontFamily = selectedFontFamily,
                        fontSize = 13.sp,
                        color = goldColor.copy(alpha = 0.8f),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "﴿ وَتِلۡكَ ٱلۡأَيَّامُ نُدَاوِلُهَا بَيۡنَ ٱلنَّاسِ ﴾",
                            fontFamily = amiriFontFamily,
                            fontSize = 15.sp,
                            color = goldColor,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "سورة آل عمران ، الآية ١٤٠",
                            fontFamily = amiriFontFamily,
                            fontSize = 9.5.sp,
                            color = secondaryTextColor,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "التَّقْوِيمُ الْهِجْرِيُّ الْيَوْمِيُّ لِلْعَتَبَةِ الْعَلَوِيَّةِ الْمُقَدَّسَةِ".cleanEmojis(isMuharramActive),
                        fontFamily = selectedFontFamily,
                        fontSize = 11.sp,
                        color = secondaryTextColor,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    
                    val lines = state.hijri.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                    val dates = if (lines.size == 1) {
                        // If only Hijri date is present, append Gregorian
                        val rawGreg = java.text.SimpleDateFormat("yyyy / MM / dd", java.util.Locale.US).format(java.util.Date()) + " م"
                        listOf(lines[0], rawGreg)
                    } else {
                        val hijriPart = lines[0]
                        val rawGregPart = lines[1]
                        val formattedGreg = com.example.formatGregorianToYMD(rawGregPart)
                        listOf(hijriPart, formattedGreg)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 6.dp)
                    ) {
                        dates.forEach { dateStr ->
                            Box(
                                modifier = Modifier
                                    .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.05f, blurIntensity = 10.dp, shape = RoundedCornerShape(12.dp))
                                    .background(if (isGlassModeEnabled) Color.Transparent else goldColor.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                    .border(1.dp, goldColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "﴿  ${dateStr.translateEnglishMonthsToArabic().toArabicNumbers().cleanEmojis(isMuharramActive)}  ﴾",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 18.sp,
                                    color = goldColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 26.sp
                                )
                            }
                        }
                    }

                    // Bottom beautiful Islamic ornament line
                    Text(
                        text = "ﷺ  اللَّهُمَّ عَجِّلْ لِوَلِيِّكَ الْفَرَجَ  ﷺ".cleanEmojis(isMuharramActive),
                        fontFamily = selectedFontFamily,
                        fontSize = 12.sp,
                        color = goldColor.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 2. Daily Event Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .sacredGlass(enabled = isGlassModeEnabled, alpha = 0.08f, blurIntensity = 16.dp, shape = RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (isGlassModeEnabled) Color.White.copy(alpha = 0.2f) else goldColor.copy(alpha = 0.15f)),
                colors = CardDefaults.cardColors(containerColor = if (isGlassModeEnabled) Color.Transparent else cardColor)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                imageVector = Icons.Default.Info,
                                contentDescription = "Daily Shia Event Symbol",
                                tint = goldColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "حدث اليوم الإسلامي".cleanEmojis(isMuharramActive),
                                fontFamily = selectedFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Reload/Refresh Event trigger
                            IconButton(
                                onClick = {
                                    viewModel.refreshData()
                                    Toast.makeText(context, "جاري تحديث الحدث والتقويم الإسلامي...", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reload Daily Event",
                                    tint = goldColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // AI explainer trigger
                            IconButton(
                                onClick = {
                                    onExplainWithAi(state.event, "sanctuary_event")
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Explain event with Shia AI lens",
                                    tint = goldColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = goldColor.copy(alpha = 0.1f))

                    Text(
                        text = state.event.toArabicNumbers().cleanEmojis(isMuharramActive),
                        fontFamily = selectedFontFamily,
                        fontSize = 14.sp,
                        color = textColor,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                var textToCopy = state.event
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                val clip = android.content.ClipData.newPlainText("Daily Event", textToCopy)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "تم نسخ حدث اليوم بنجاح!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Copy text",
                                tint = goldColor.copy(alpha = 0.8f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

    }
}

@Composable
fun ListItemTrackRow(
    track: LiveAudioTrack,
    isPlaying: Boolean,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    selectedFontFamily: FontFamily,
    textColor: Color,
    secondaryTextColor: Color,
    goldColor: Color,
    cardColor: Color,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onDeleteClick: () -> Unit,
    isMuharramActive: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isPlaying) goldColor.copy(alpha = 0.08f) else Color.Transparent)
            .border(
                1.dp,
                if (isPlaying) goldColor.copy(alpha = 0.25f) else goldColor.copy(alpha = 0.04f),
                RoundedCornerShape(10.dp)
            )
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Play/Pause button
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(goldColor.copy(alpha = 0.15f))
                    .clickable { onPlayClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Close else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause Audio",
                    tint = goldColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.name.toArabicNumbers().cleanEmojis(isMuharramActive),
                    fontFamily = selectedFontFamily,
                    fontSize = 12.sp,
                    fontWeight = if (isPlaying) FontWeight.Bold else FontWeight.Normal,
                    color = if (isPlaying) goldColor else textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isDownloaded) "محفـوظ بوضع الأوفـلاين ".cleanEmojis(isMuharramActive) else "بـث مباشـر أونـلاين ".cleanEmojis(isMuharramActive),
                    fontFamily = selectedFontFamily,
                    fontSize = 9.5.sp,
                    color = if (isDownloaded) Color(0xFF30D158) else secondaryTextColor
                )
            }
        }

        // Download Action Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isDownloading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = goldColor,
                    strokeWidth = 2.dp
                )
            } else if (isDownloaded) {
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Offline track",
                        tint = Color.Red.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            } else {
                IconButton(
                    onClick = onDownloadClick,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow, // representing downloading via a clean icon
                        contentDescription = "Download to Offline",
                        tint = goldColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
