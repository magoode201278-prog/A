package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.QuranSurahItem
import com.example.data.repository.CompleteQuranData
import com.example.data.repository.QuranEnrichmentData
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldPrimaryLight
import com.example.ui.viewmodel.MunawwaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    viewModel: MunawwaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bookmarkSurahId by viewModel.quranBookmarkSurahId.collectAsState()
    val bookmarkSurahName by viewModel.quranBookmarkSurahName.collectAsState()
    val bookmarkPage by viewModel.quranBookmarkPage.collectAsState()
    val currentPage by viewModel.quranCurrentPage.collectAsState()

    // 0 = Real Mushaf (المصحف الشريف 604 صفحات), 1 = Index (الفهرس الشامل), 2 = Text & Tafseer (المصحف النصي والتفسير)
    var activeScreenMode by remember { mutableIntStateOf(0) }
    var selectedSurahId by remember { mutableIntStateOf(bookmarkSurahId) }
    var showDuaKhatmDialog by remember { mutableStateOf(false) }
    var showJumpPageDialog by remember { mutableStateOf(false) }

    // Intercept back button to return to real mushaf or index
    BackHandler(enabled = activeScreenMode != 0) {
        activeScreenMode = 0
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("quran_screen")
    ) {
        // Top Navigation Tabs
        PrimaryTabRow(
            selectedTabIndex = activeScreenMode,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = EmeraldPrimaryLight,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = activeScreenMode == 0,
                onClick = { activeScreenMode = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "المصحف الشريف 📖",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                modifier = Modifier.testTag("tab_quran_mushaf")
            )

            Tab(
                selected = activeScreenMode == 1,
                onClick = { activeScreenMode = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "فهرس السور والأجزاء 📜",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                modifier = Modifier.testTag("tab_quran_index")
            )

            Tab(
                selected = activeScreenMode == 2,
                onClick = { activeScreenMode = 2 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "النص والتفسير 💡",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                modifier = Modifier.testTag("tab_quran_text_tafseer")
            )
        }

        // Active View Switching
        AnimatedContent(
            targetState = activeScreenMode,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "quran_main_mode_transition",
            modifier = Modifier.fillMaxSize()
        ) { mode ->
            when (mode) {
                0 -> RealMushafPageView(
                    viewModel = viewModel,
                    currentPage = currentPage,
                    bookmarkPage = bookmarkPage,
                    context = context,
                    onOpenJumpDialog = { showJumpPageDialog = true },
                    onOpenDuaKhatm = { showDuaKhatmDialog = true },
                    onOpenIndex = { activeScreenMode = 1 }
                )
                1 -> QuranIndexView(
                    viewModel = viewModel,
                    bookmarkSurahId = bookmarkSurahId,
                    bookmarkSurahName = bookmarkSurahName,
                    bookmarkPage = bookmarkPage,
                    onOpenDuaKhatm = { showDuaKhatmDialog = true },
                    onSelectSurah = { surahId, page ->
                        selectedSurahId = surahId
                        viewModel.setQuranCurrentPage(page)
                        activeScreenMode = 0
                    },
                    onSelectJuz = { juzNum ->
                        val targetPage = ((juzNum - 1) * 20 + 2).coerceIn(1, 604)
                        viewModel.setQuranCurrentPage(targetPage)
                        activeScreenMode = 0
                    }
                )
                2 -> QuranTextAndTafseerView(
                    viewModel = viewModel,
                    surahId = selectedSurahId,
                    context = context,
                    onOpenDuaKhatm = { showDuaKhatmDialog = true },
                    onNavigateSurah = { newId ->
                        if (newId in 1..114) {
                            selectedSurahId = newId
                            val surahObj = CompleteQuranData.getSurahById(newId)
                            viewModel.setQuranCurrentPage(surahObj.pageNumber)
                        }
                    },
                    onBackToMushaf = { activeScreenMode = 0 }
                )
            }
        }
    }

    // Modal Dialog: Jump directly to any page (الانتقال السريع لصفحة من 1 إلى 604)
    if (showJumpPageDialog) {
        JumpToPageDialog(
            currentPage = currentPage,
            onDismiss = { showJumpPageDialog = false },
            onJumpToPage = { targetPage ->
                viewModel.setQuranCurrentPage(targetPage)
                showJumpPageDialog = false
                activeScreenMode = 0
            }
        )
    }

    // Modal Dialog: Dua Khatm Al-Quran (دعاء ختم القرآن المبارك)
    if (showDuaKhatmDialog) {
        AlertDialog(
            onDismissRequest = { showDuaKhatmDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🤲", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "دعاء ختم القرآن الكريم المبارك",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldPrimaryLight
                    )
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, EmeraldPrimaryLight.copy(alpha = 0.3f)),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = QuranEnrichmentData.duaKhatmQuran,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = 26.sp,
                                    fontFamily = FontFamily.Serif
                                ),
                                textAlign = TextAlign.Justify,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "دعاء ختم القرآن الكريم المبارك:\n\n${QuranEnrichmentData.duaKhatmQuran}\n\n---\nمن تطبيق المنوّع الشامل")
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "مشاركة دعاء ختم القرآن"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimaryLight)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاركة الدعاء", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDuaKhatmDialog = false }) {
                    Text("إغلاق", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

/**
 * Real Physical Mushaf Page View (مصحف المدينة المنورة الحقيقي - 604 صفحات كاملة)
 * Features:
 * - King Fahd Complex authentic high-res page image
 * - Authentic top header: Juz, Surah name, Hizb
 * - Bottom footer with exact page number and navigation slider
 * - Bookmark ribbon hanging from top right
 * - Audio streaming of the current Surah
 */
@Composable
private fun RealMushafPageView(
    viewModel: MunawwaViewModel,
    currentPage: Int,
    bookmarkPage: Int,
    context: Context,
    onOpenJumpDialog: () -> Unit,
    onOpenDuaKhatm: () -> Unit,
    onOpenIndex: () -> Unit
) {
    val surahMeta = remember(currentPage) { CompleteQuranData.getSurahForPage(currentPage) }
    val juzNum = remember(currentPage) { CompleteQuranData.getJuzForPage(currentPage) }
    val isBookmarkedOnThisPage = bookmarkPage == currentPage

    val isAudioPlaying by viewModel.isQuranAudioPlaying.collectAsState()
    val isAudioBuffering by viewModel.isQuranAudioBuffering.collectAsState()
    val currentPlayingSurahId by viewModel.currentPlayingSurahId.collectAsState()
    val isThisSurahPlaying = isAudioPlaying && currentPlayingSurahId == surahMeta.number
    val selectedReciter by viewModel.selectedReciter.collectAsState()

    // Page image url from official Madani Mushaf CDN
    val pageImageUrl = remember(currentPage) {
        String.format(java.util.Locale.US, "https://files.quran.app/hafs/madani/width_1024/page%03d.png", currentPage)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick Navigation Bar: Jump, Bookmark, Audio, Dua
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.4f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Page indicator and Jump Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onOpenJumpDialog() }
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldPrimaryLight.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, EmeraldPrimaryLight.copy(alpha = 0.3f)),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = "صفحة $currentPage",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimaryLight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "انتقال سريع 🔍",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Actions: Bookmark, Audio, Index
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Bookmark Toggle Button
                        IconButton(
                            onClick = {
                                viewModel.saveQuranPageBookmark(currentPage, surahMeta.nameAr)
                                val msg = if (isBookmarkedOnThisPage) "تم تثبيت الفاصلة عند صفحة $currentPage" else "تم حفظ علامة القراءة عند صفحة $currentPage (${surahMeta.nameAr}) 🔖"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (isBookmarkedOnThisPage) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "فاصلة القراءة",
                                tint = if (isBookmarkedOnThisPage) Color(0xFFB45309) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Play Surah Audio Button
                        IconButton(
                            onClick = { viewModel.toggleQuranAudio(surahMeta.number) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            if (isAudioBuffering && currentPlayingSurahId == surahMeta.number) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = EmeraldPrimaryLight)
                            } else {
                                Icon(
                                    imageVector = if (isThisSurahPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "استماع للتلاوة",
                                    tint = if (isThisSurahPlaying) EmeraldPrimaryLight else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Dua Khatm Button
                        IconButton(
                            onClick = onOpenDuaKhatm,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Text("🤲", fontSize = 16.sp)
                        }

                        // Index Button
                        IconButton(
                            onClick = onOpenIndex,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.MenuBook, contentDescription = "الفهرس", tint = EmeraldPrimaryLight)
                        }
                    }
                }
            }
        }

        // The Real Madinah Mushaf Page Container (إطار المصحف الملكي الشريف)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF7EE)), // Creamy ivory parchment
                border = BorderStroke(2.dp, Color(0xFFD4AF37)), // Gold border
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("real_mushaf_page_card")
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Authentic Top Header Bar of the Mushaf Page
                        Surface(
                            color = Color(0xFFF3EEDC),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الجزء $juzNum",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        color = Color(0xFF2D3748)
                                    )
                                )

                                Text(
                                    text = "المصحف الشريف",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        color = Color(0xFFB45309)
                                    )
                                )

                                Text(
                                    text = "سورة ${surahMeta.nameAr}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        color = Color(0xFF2D3748)
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Authentic High-Resolution Page Image from King Fahd Complex CDN
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(pageImageUrl)
                                .crossfade(true)
                                .build(),
                            loading = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(420.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(color = EmeraldPrimaryLight, strokeWidth = 3.dp)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = "جاري عرض صفحة $currentPage من المصحف الشريف...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF4A5568)
                                        )
                                    }
                                }
                            },
                            error = {
                                // Fallback Uthmanic rendered text if offline
                                val surahFallback = CompleteQuranData.getSurahById(surahMeta.number)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (surahFallback.bismillah && surahFallback.id != 9) {
                                        Text(
                                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldPrimaryLight,
                                                fontFamily = FontFamily.Serif
                                            ),
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }
                                    Text(
                                        text = surahFallback.contentAr,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            lineHeight = 30.sp,
                                            fontFamily = FontFamily.Serif,
                                            color = Color(0xFF1A202C)
                                        ),
                                        textAlign = TextAlign.Justify,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                }
                            },
                            contentDescription = "صفحة $currentPage من المصحف الشريف",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.FillWidth
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Authentic Bottom Page Number Footer
                        Surface(
                            color = Color(0xFFF3EEDC),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "- $currentPage -",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    color = Color(0xFF2D3748)
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }

                    // Red Ribbon Bookmark hanging at the top right if this page is bookmarked
                    if (isBookmarkedOnThisPage) {
                        Surface(
                            shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp),
                            color = Color(0xFFDC2626), // Real red ribbon
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 24.dp)
                                .width(28.dp)
                                .height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.BottomCenter) {
                                Text("🔖", fontSize = 14.sp, modifier = Modifier.padding(bottom = 4.dp))
                            }
                        }
                    }
                }
            }
        }

        // Bottom Page Flipping Navigation Bar (Previous / Next / Slider)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Previous and Next buttons with page names
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Previous Page Button
                        OutlinedButton(
                            onClick = {
                                if (currentPage > 1) {
                                    viewModel.setQuranCurrentPage(currentPage - 1)
                                }
                            },
                            enabled = currentPage > 1,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("السابقة (${currentPage - 1})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Bookmark current page shortcut
                        TextButton(
                            onClick = {
                                viewModel.saveQuranPageBookmark(currentPage, surahMeta.nameAr)
                                Toast.makeText(context, "تم حفظ العلامة عند صفحة $currentPage 🔖", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text(
                                text = if (isBookmarkedOnThisPage) "العلامة هنا 🔖" else "تثبيت العلامة 🔖",
                                fontWeight = FontWeight.Bold,
                                color = if (isBookmarkedOnThisPage) Color(0xFFB45309) else EmeraldPrimaryLight,
                                fontSize = 12.sp
                            )
                        }

                        // Next Page Button
                        Button(
                            onClick = {
                                if (currentPage < 604) {
                                    viewModel.setQuranCurrentPage(currentPage + 1)
                                }
                            },
                            enabled = currentPage < 604,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimaryLight)
                        ) {
                            Text("التالية (${currentPage + 1})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Fast Page Slider (1 to 604)
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("صفحة 1", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("تصفح سريع للصفحات (1 - 604)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimaryLight)
                            Text("صفحة 604", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Slider(
                            value = currentPage.toFloat(),
                            onValueChange = { newVal ->
                                viewModel.setQuranCurrentPage(newVal.toInt())
                            },
                            valueRange = 1f..604f,
                            colors = SliderDefaults.colors(
                                thumbColor = EmeraldPrimaryLight,
                                activeTrackColor = EmeraldPrimaryLight
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Jump to Page Dialog: Jump by page number (1..604), Surah, or Juz
 */
@Composable
private fun JumpToPageDialog(
    currentPage: Int,
    onDismiss: () -> Unit,
    onJumpToPage: (Int) -> Unit
) {
    var pageInputText by remember { mutableStateOf(currentPage.toString()) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = By Page, 1 = By Juz, 2 = By Surah

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.FindInPage, contentDescription = null, tint = EmeraldPrimaryLight)
                Spacer(modifier = Modifier.width(8.dp))
                Text("الانتقال إلى صفحة في المصحف", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Selector Tabs: Page Number / Juz / Surah
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("رقم الصفحة" to 0, "الأجزاء" to 1, "السور" to 2).forEach { (label, idx) ->
                        val isSel = selectedTab == idx
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedTab = idx },
                            label = { Text(label, fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimaryLight,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (selectedTab) {
                    0 -> {
                        OutlinedTextField(
                            value = pageInputText,
                            onValueChange = { pageInputText = it },
                            label = { Text("أدخل رقم الصفحة (1 إلى 604)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "💡 صفحات المصحف الشريف تبدأ من صفحة 1 (سورة الفاتحة) وتنتهي في صفحة 604 (سورة الناس).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    1 -> {
                        Text("اختر الجزء المطلوب:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyColumn(modifier = Modifier.height(200.dp)) {
                            items(QuranEnrichmentData.juzInfoList) { (juzNum, name) ->
                                val targetPage = ((juzNum - 1) * 20 + 2).coerceIn(1, 604)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable { onJumpToPage(targetPage) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text("صفحة $targetPage", fontSize = 11.sp, color = EmeraldPrimaryLight, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        Text("اختر السورة المطلوبة للانتقال لبدايتها:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyColumn(modifier = Modifier.height(200.dp)) {
                            items(CompleteQuranData.fullQuranIndex) { surahEntry ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable { onJumpToPage(surahEntry.page) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${surahEntry.number}. سورة ${surahEntry.nameAr}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text("صفحة ${surahEntry.page}", fontSize = 11.sp, color = EmeraldPrimaryLight, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedTab == 0) {
                Button(
                    onClick = {
                        val parsed = pageInputText.toIntOrNull()?.coerceIn(1, 604) ?: currentPage
                        onJumpToPage(parsed)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimaryLight)
                ) {
                    Text("انتقال للصفحة", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", fontWeight = FontWeight.Bold)
            }
        }
    )
}

/**
 * Complete 114 Surahs Index with Search, Filter by Revelation & Juz, Bookmark & Dua
 */
@Composable
private fun QuranIndexView(
    viewModel: MunawwaViewModel,
    bookmarkSurahId: Int,
    bookmarkSurahName: String,
    bookmarkPage: Int,
    onOpenDuaKhatm: () -> Unit,
    onSelectSurah: (Int, Int) -> Unit,
    onSelectJuz: (Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var revelationFilter by remember { mutableStateOf("الكل") }
    var selectedJuzFilter by remember { mutableIntStateOf(0) }

    val allSurahs = CompleteQuranData.all114Surahs

    val filteredSurahs = remember(searchQuery, revelationFilter, selectedJuzFilter) {
        allSurahs.filter { surah ->
            val matchesRevelation = when (revelationFilter) {
                "مكية" -> surah.revelationTypeAr == "مكية"
                "مدنية" -> surah.revelationTypeAr == "مدنية"
                "جزء عم" -> surah.juzNumber == 30
                "سجدة ۩" -> surah.hasSajdah
                else -> true
            }

            val matchesJuz = if (selectedJuzFilter == 0) true else surah.juzNumber == selectedJuzFilter

            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                    surah.nameAr.contains(q) ||
                    surah.nameEn.lowercase().contains(q) ||
                    surah.id.toString() == q

            matchesRevelation && matchesJuz && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick Action Banners (Bookmark + Dua Khatm Al-Quran)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Last Read Bookmark Resume Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, EmeraldPrimaryLight.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1.3f)
                        .clickable { onSelectSurah(bookmarkSurahId, bookmarkPage) }
                        .testTag("last_read_quran_bookmark_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EmeraldPrimaryLight,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "متابعة من صفحة $bookmarkPage 🔖",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldPrimaryLight
                            )
                            Text(
                                text = bookmarkSurahName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Dua Khatm Al-Quran Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenDuaKhatm() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFD4AF37),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🤲", fontSize = 18.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "دعاء الختم 📜",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFB45309)
                            )
                            Text(
                                text = "ختم القرآن",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input"),
                placeholder = { Text("ابحث عن سورة بالاسم أو الرقم (مثال: الكهف، يس، 18)...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = EmeraldPrimaryLight)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "مسح")
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimaryLight,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                ),
                singleLine = true
            )
        }

        // Category Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val filters = listOf(
                    "الكل" to allSurahs.size,
                    "مكية" to 86,
                    "مدنية" to 28,
                    "جزء عم" to 37,
                    "سجدة ۩" to 14
                )
                items(filters) { (label, count) ->
                    val isSelected = revelationFilter == label
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            revelationFilter = label
                            selectedJuzFilter = 0
                        },
                        label = {
                            Text(
                                text = "$label ($count)",
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimaryLight,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Juz Selector Horizontal Row (الأجزاء من 1 إلى 30)
        item {
            Column {
                Text(
                    text = "تصفح حسب الجزء (الأجزاء الثلاثين):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedJuzFilter == 0,
                            onClick = { selectedJuzFilter = 0 },
                            label = { Text("جميع الأجزاء", fontSize = 11.sp, fontWeight = if (selectedJuzFilter == 0) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                    items(QuranEnrichmentData.juzInfoList) { (juzNum, _) ->
                        val isSelected = selectedJuzFilter == juzNum
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedJuzFilter = if (isSelected) 0 else juzNum
                                if (!isSelected) {
                                    onSelectJuz(juzNum)
                                }
                            },
                            label = {
                                Text(
                                    text = "جزء $juzNum",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimaryLight,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        // Results count header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "عدد السور المعروضة: ${filteredSurahs.size} سورة",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldPrimaryLight
                )
                if (selectedJuzFilter > 0) {
                    Text(
                        text = QuranEnrichmentData.juzInfoList.find { it.first == selectedJuzFilter }?.second ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Surahs List
        items(filteredSurahs, key = { it.id }) { surah ->
            SurahIndexCard(
                surah = surah,
                isBookmarked = surah.pageNumber == bookmarkPage || surah.id == bookmarkSurahId,
                viewModel = viewModel,
                onClick = { onSelectSurah(surah.id, surah.pageNumber) },
                onBookmark = {
                    viewModel.saveQuranPageBookmark(surah.pageNumber, surah.nameAr)
                }
            )
        }
    }
}

/**
 * Individual Surah Item Card in Index with badges & quick page jump
 */
@Composable
private fun SurahIndexCard(
    surah: QuranSurahItem,
    isBookmarked: Boolean,
    viewModel: MunawwaViewModel,
    onClick: () -> Unit,
    onBookmark: () -> Unit
) {
    val isPlaying by viewModel.isQuranAudioPlaying.collectAsState()
    val playingSurahId by viewModel.currentPlayingSurahId.collectAsState()
    val isThisSurahPlaying = isPlaying && playingSurahId == surah.id

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isBookmarked || isThisSurahPlaying) 1.5.dp else 1.dp,
            color = if (isThisSurahPlaying) EmeraldGreen else if (isBookmarked) EmeraldPrimaryLight else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isBookmarked || isThisSurahPlaying) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("surah_card_${surah.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Number badge + Names + Badges
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Islamic Number Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isThisSurahPlaying) EmeraldGreen else if (isBookmarked) EmeraldPrimaryLight else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${surah.id}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isThisSurahPlaying || isBookmarked) Color.White else MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = surah.nameAr,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isBookmarked) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EmeraldPrimaryLight.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "صفحة ${surah.pageNumber} 🔖",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimaryLight,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (surah.hasSajdah) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFD4AF37).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "سجدة ۩",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${surah.nameEn} • ${surah.revelationTypeAr} • ${surah.ayahsCount} آية • جزء ${surah.juzNumber} • صفحة ${surah.pageNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quick Play + Bookmark Buttons
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.toggleQuranAudio(surah.id) },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (isThisSurahPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "استماع",
                        tint = if (isThisSurahPlaying) EmeraldPrimaryLight else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onBookmark,
                    modifier = Modifier.size(34.dp).testTag("bookmark_btn_${surah.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "حفظ علامة القراءة",
                        tint = if (isBookmarked) EmeraldPrimaryLight else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Text & Tafseer Mode: For scalable typography and in-depth understanding
 */
@Composable
private fun QuranTextAndTafseerView(
    viewModel: MunawwaViewModel,
    surahId: Int,
    context: Context,
    onOpenDuaKhatm: () -> Unit,
    onNavigateSurah: (Int) -> Unit,
    onBackToMushaf: () -> Unit
) {
    val surah = remember(surahId) { CompleteQuranData.getSurahById(surahId) }
    val fontSizeSp by viewModel.quranFontSizeSp.collectAsState()
    val bookmarkPage by viewModel.quranBookmarkPage.collectAsState()
    val isBookmarked = bookmarkPage == surah.pageNumber

    var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = Text, 1 = Tafseer, 2 = Virtues

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Navigation Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = onBackToMushaf,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("المصحف المصور 📖", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenDuaKhatm) { Text("🤲", fontSize = 18.sp) }

                    // Font Size (+ / -)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                            IconButton(onClick = { viewModel.decreaseQuranFontSize() }, modifier = Modifier.size(30.dp)) {
                                Text("A-", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Text("${fontSizeSp.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { viewModel.increaseQuranFontSize() }, modifier = Modifier.size(30.dp)) {
                                Text("A+", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Subtabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("📖 النص القرآني" to 0, "💡 التفسير الميسر" to 1, "✨ فضل السورة" to 2).forEach { (label, idx) ->
                    val isSel = selectedSubTab == idx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSel) EmeraldPrimaryLight else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedSubTab = idx }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Content
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, Color(0xFFD4AF37).copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (selectedSubTab) {
                        0 -> {
                            if (surah.bismillah && surah.id != 9) {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldPrimaryLight,
                                        fontFamily = FontFamily.Serif
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                            Text(
                                text = surah.contentAr,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.9f).sp,
                                fontWeight = FontWeight.Normal,
                                fontFamily = FontFamily.Serif,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Justify,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )
                        }
                        1 -> {
                            Text(
                                text = "التفسير الميسر ومقاصد سورة ${surah.nameAr}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = EmeraldPrimaryLight),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (surah.tafseerAr.isNotBlank()) surah.tafseerAr else QuranEnrichmentData.getTafseerSummary(surah.id),
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Justify
                            )
                        }
                        2 -> {
                            Text(
                                text = "فضل ومكانة سورة ${surah.nameAr}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFFB45309)),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = surah.virtueAr,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Justify
                            )
                        }
                    }
                }
            }
        }

        // Navigation Footer
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (surah.id > 1) {
                    OutlinedButton(onClick = { onNavigateSurah(surah.id - 1) }, shape = RoundedCornerShape(12.dp)) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("السورة السابقة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (surah.id < 114) {
                    Button(
                        onClick = { onNavigateSurah(surah.id + 1) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimaryLight)
                    ) {
                        Text("السورة التالية", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
