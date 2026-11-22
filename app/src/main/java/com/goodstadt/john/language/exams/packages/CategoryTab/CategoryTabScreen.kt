package com.goodstadt.john.language.exams.packages.CategoryTab

import com.goodstadt.john.language.exams.utils.findActivity
import com.goodstadt.john.language.exams.packages.reference.NavigationViewModel
import kotlinx.coroutines.delay
import com.goodstadt.john.language.exams.packages.UsageQuiz.EntryTipBanner
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goodstadt.john.language.exams.BuildConfig.DEBUG
import com.goodstadt.john.language.exams.data.QuizHistoryManager
import com.goodstadt.john.language.exams.managers.XPManager
import com.goodstadt.john.language.exams.models.Category
import com.goodstadt.john.language.exams.models.Format0Word
import com.goodstadt.john.language.exams.models.SaveReminder
import com.goodstadt.john.language.exams.models.Sentence
import com.goodstadt.john.language.exams.packages.SavedPractice.SavedInfoSheetContent
import com.goodstadt.john.language.exams.packages.Translate.TranslateSheet
import com.goodstadt.john.language.exams.packages.VocabQuiz.VocabQuizScreen
import com.goodstadt.john.language.exams.packages.VocabQuiz.VocabSectionQuizViewModel
import com.goodstadt.john.language.exams.packages.me.PremiumUpgradeSheet
import com.goodstadt.john.language.exams.screens.RateLimitDailyPaywallBottomSheet
import com.goodstadt.john.language.exams.screens.RateLimitHourlyPaywallBottomSheet
import com.goodstadt.john.language.exams.screens.shared.CacheProgressBar
import com.goodstadt.john.language.exams.screens.shared.GridVocabCard
import com.goodstadt.john.language.exams.screens.shared.HelpInfoSheet
import com.goodstadt.john.language.exams.screens.shared.HighlightedWordInSentenceRow
import com.goodstadt.john.language.exams.screens.shared.LaunchSpinner
import com.goodstadt.john.language.exams.screens.shared.MenuItemChip
import com.goodstadt.john.language.exams.screens.shared.NoConnectionBar
import com.goodstadt.john.language.exams.screens.shared.SessionFeedbackBar
import com.goodstadt.john.language.exams.screens.shared.SessionFeedbackManager
import com.goodstadt.john.language.exams.screens.shared.SwipeableVocabRow
import com.goodstadt.john.language.exams.screens.shared.VoiceSettingsBottomSheet
import com.goodstadt.john.language.exams.screens.shared.gamification.VocabGamificationStatsSheet
import com.goodstadt.john.language.exams.ui.LocalIsExpanded
import com.goodstadt.john.language.exams.ui.theme.LocalExtendedColors
import com.goodstadt.john.language.exams.utils.buildSentenceParts
import com.johngoodstadt.memorize.language.ui.screen.RateLimitOKReasonsBottomSheet
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import removeContentInBracketsAndTrim
import timber.log.Timber
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed

@EntryPoint
@InstallIn(SingletonComponent::class)
interface StatsSheetEntryPoint {
    fun getXPManager(): XPManager
    fun getQuizManager(): QuizHistoryManager
}

private const val HELP_TRIGGER_VOICE_SELECTION_COUNT =
    15 //after 15 plays - show choose voice help screen

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CategoryTabScreen(
    tabIdentifier: String? = null,
    categoryTitle: String? = null,
    selectedVoiceName: String,
    viewModel: CategoryTabViewModel = hiltViewModel()
) {


    val context = LocalContext.current
    // Notification permission (Android 13+) is requested lazily, on first save‑for‑practice below. The
    // reminder still schedules if denied; it just can't post a notification.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* result ignored: scheduling proceeds regardless */ }
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.uiState.collectAsState()
    val swipeHintSentence by viewModel.swipeHintSentence.collectAsStateWithLifecycle()

    // --- Bottom Sheets ---
    var selectedWordForSheet by remember { mutableStateOf<Format0Word?>(null) }
    var selectedCategoryForSheet by remember { mutableStateOf<Category?>(null) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showHelpBottomSheet by remember { mutableStateOf(false) }

    var showGamificationSheet by remember { mutableStateOf(false) }

    // Freemium: tapping a locked section (header or teaser) opens the Premium upgrade sheet.
    var showUpgradeSheet by remember { mutableStateOf(false) }

    // Shown after swipe-left Save: confirms the save + offers practice reminders.
    var showSavedSheet by remember { mutableStateOf(false) }
    var savedWordText by remember { mutableStateOf("") }

    // Legend sheet explaining the section status dots + streak stars (opened by tapping them).
    var showQuizLegendSheet by remember { mutableStateOf(false) }

    // Global Translate sheet, opened from the "T" button in the stats row.
    var showTranslateSheet by remember { mutableStateOf(false) }

    // Learn, then quiz.
    // 1) One-time guide on tab 1 after the first readiness audit (signalled through the activity NavigationViewModel).
    val tabActivity = context.findActivity() as? androidx.activity.ComponentActivity
    val navViewModel: NavigationViewModel? = tabActivity?.let { hiltViewModel(it) }
    var showVocabStartGuide by remember { mutableStateOf(false) }
    val isTabOne = (tabIdentifier?.filter { it.isDigit() }?.toIntOrNull() ?: 0) == 1
    if (isTabOne && navViewModel != null) {
        // Collect inside one long-lived effect. (Keying a LaunchedEffect on the flag and then clearing it
        // restarted the effect and cancelled it mid-delay, so the guide never appeared.)
        LaunchedEffect(navViewModel) {
            navViewModel.showVocabStartGuide.collect { wanted ->
                if (!wanted) return@collect
                if (!LearnThenQuiz.hasSeenStartGuide(context)) {
                    delay(800) // let the audit close and the tab settle
                    LearnThenQuiz.setSeenStartGuide(context, true)
                    showVocabStartGuide = true
                }
                navViewModel.showVocabStartGuide.value = false
            }
        }
    }
    // 2) "Section heard - now quiz yourself", held until no other sheet is in the way.
    val sectionQuizPrompt by viewModel.sectionQuizPrompt.collectAsStateWithLifecycle()
    val currentQuizCategoryForPrompt by viewModel.currentQuizCategory.collectAsStateWithLifecycle()
    val promptCategory = sectionQuizPrompt?.takeIf {
        !showMoreSheet && !showSavedSheet && !showVocabStartGuide && currentQuizCategoryForPrompt == null
    }
    val promptScope = rememberCoroutineScope()

    // Forget the last-played sentence when the user leaves this tab, so the Translate prefill starts blank.
    DisposableEffect(Unit) {
        onDispose { viewModel.clearLastPlayedSentence() }
    }

    // Bumps when quiz progress changes, so each section's status dots recompute.
    val quizStatusVersion by viewModel.quizStatusVersion.collectAsStateWithLifecycle()
    // Which section (if any) is currently playing its sentences in sequence.
    val playingSectionTitle by viewModel.playingSectionTitle.collectAsStateWithLifecycle()

    // ✅ Watch for celebration trigger
//    val showCelebration by viewModel.showCelebration.collectAsState()
    val bannerTitle by viewModel.celebrationTitle.collectAsState()
    val bannerSubtitle by viewModel.celebrationSubtitle.collectAsState()
    val currentExamName by viewModel.currentExamName.collectAsStateWithLifecycle()


//    val activity = LocalContext.current.findActivity() as ComponentActivity
//    val speakerVm: SpeakerSelectionViewModel = hiltViewModel(activity)
//
//   // val showSpeakerSheet by viewModel.showSpeakerSheet.collectAsState()
//    //val speakerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
//
//    val showSPEAKERSheet by viewModel.showSPEAKERSheet.collectAsState()
//    val SPEAKERSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
//
    var showVoiceSheet by remember { mutableStateOf(false) }
    val hasSeenHelp by viewModel.hasSeenVoiceHelp.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.showSpeakerSheet.collect {


            viewModel.refreshGamificationStatsAndWait()
//            val (heard, _) = viewModel.calculateGrandTotals()
            //val heard = viewModel.totalHeardFlow.value


//            val h = viewModel.checkTotalsNow()
            val heard = viewModel.calculateGrandTotalsNow()

            Timber.v("LaunchedEffect() freshly calculated Exam Total is: $heard")

            if (heard > HELP_TRIGGER_VOICE_SELECTION_COUNT) {
                Timber.v("Screen has been triggered")
            }
            if (!hasSeenHelp && (heard > HELP_TRIGGER_VOICE_SELECTION_COUNT)) {
                viewModel.markVoiceHelpAsSeen() // Save to DataStore
                showVoiceSheet = true    // Show UI
            }
        }
    }


    // --- Lifecycle & Loading ---
    LaunchedEffect(Unit) {
        viewModel.setTestExamGoal()
    }

    LaunchedEffect(key1 = tabIdentifier, key2 = selectedVoiceName, key3 = currentExamName) {
        if (selectedVoiceName.isNotEmpty()) {
            if (selectedVoiceName.isNotEmpty() && currentExamName.isNotEmpty()) {
                if (tabIdentifier != null) {
                    // Determine Int tab number from string identifier if needed
                    val tabNumber = tabIdentifier.filter { it.isDigit() }.toIntOrNull() ?: 1
                    viewModel.loadContentForTab(tabNumber)
                }
            }
        } else {
            Timber.i("CategoryTabScreen: selectedVoiceName IS NULL!")
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshCacheState(selectedVoiceName)
                viewModel.connectToBilling()
                viewModel.onResume()
            } else if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.saveDataOnExit()
            } else if (event == Lifecycle.Event.ON_STOP) {
                viewModel.stopSectionPlayback() // app minimised/backgrounded -> stop section playback
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopSectionPlayback() // leaving the tab -> stop section playback
        }
    }

    // --- UI Events (Snackbar) ---
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = event.actionLabel,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    // --- UI Setup ---
    val lazyListState = rememberLazyListState()
    // Tablet (V4_tablet Phase 2): a separate grid state, used when the vocab list becomes a grid.
    val lazyGridState = rememberLazyGridState()
    val isExpanded = LocalIsExpanded.current
    val coroutineScope = rememberCoroutineScope()

    // Safely extract data from State
    val categories = (uiState as? CategoryTabUiState.Success)?.categories ?: emptyList()

    // Menu Logic
    val menuItems = remember(categories) { categories.map { it.title } }
    val categoryIndexMap = remember(categories) {
        var currentIndex = 0
        val map = mutableMapOf<String, Int>()
        categories.forEach { category ->
            map[category.title] = currentIndex
            currentIndex += 1 + category.words.size
        }
        map
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { snackbarData ->
                Snackbar(
                    snackbarData = snackbarData,
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                    actionColor = MaterialTheme.colorScheme.inversePrimary
                )
            }
        }
    ) { innerPadding ->

        // ✅ 1. ROOT CONTAINER MUST BE A BOX (To allow overlapping)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalExtendedColors.current.groupedPage) // iOS-style grouped page behind the section panels
                .padding(top = innerPadding.calculateTopPadding())
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {

                // --- Loading State ---
                // Only on a tab/level not yet seen this session: a skeleton of the screen (placeholder
                // menu, disabled Translate/Award) with a spinner in the middle until the words arrive.
                if (uiState is CategoryTabUiState.Loading) {
                    CategoryTabSkeleton(
                        loading = uiState as CategoryTabUiState.Loading,
                        showMenu = tabIdentifier != null
                    )
                }

                // --- Success State ---
                else if (uiState is CategoryTabUiState.Success) {
                    val state = uiState as CategoryTabUiState.Success
                    // rememberSaveable (not plain remember) so the highlighted sub-tab survives leaving this
                    // tab (e.g. to Reference) and coming back - matching the LazyColumn scroll position, which
                    // is likewise preserved. Plain remember() reset it to the first chip on every re-entry even
                    // though the list still showed the old section. Still keyed on menuItems so it resets to
                    // the first chip if the category set itself changes (e.g. a different exam level is loaded).
                    var selectedChipTitle by rememberSaveable(menuItems) {
                        mutableStateOf(
                            menuItems.firstOrNull() ?: ""
                        )
                    }

                    Column(modifier = Modifier.fillMaxSize()) {

                        // 1. Horizontal Menu
                        if (tabIdentifier != null) {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(menuItems, key = { it }) { title ->
                                    MenuItemChip(
                                        text = title,
                                        isSelected = (title == selectedChipTitle),
                                        onClick = {
                                            selectedChipTitle = title
                                            // Grid linear item indices match the LazyColumn's (header + N words
                                            // per category), so the same categoryIndexMap drives either scroller.
                                            if (isExpanded) {
                                                scrollToCategory(
                                                    title = title,
                                                    coroutineScope = coroutineScope,
                                                    lazyGridState = lazyGridState,
                                                    indexMap = categoryIndexMap
                                                )
                                            } else {
                                                scrollToCategory(
                                                    title = title,
                                                    coroutineScope = coroutineScope,
                                                    lazyListState = lazyListState,
                                                    indexMap = categoryIndexMap
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        SessionFeedbackBar(SessionFeedbackManager.Area.TABS)
                        NoConnectionBar(SessionFeedbackManager.Area.TABS)

                        // 2. Stats Bar & Gamification Button
                        CategoryStatsBar(
                            heardCount = state.heardCountOnTab,
                            totalCount = state.totalWordsOnTab,
                            onTranslate = { viewModel.recordTranslateTap(); showTranslateSheet = true },
                            onShowStats = { showGamificationSheet = true },
                        )

                        // 3. Main Vocabulary List.
                        // Tablet (V4_tablet Phase 2): a responsive card grid; phones keep the LazyColumn.
                        if (isExpanded) {
                            VocabGrid(
                                categories = categories,
                                state = state,
                                lazyGridState = lazyGridState,
                                playingSectionTitle = playingSectionTitle,
                                quizStatusVersion = quizStatusVersion,
                                viewModel = viewModel,
                                onUpgrade = { showUpgradeSheet = true },
                                onShowLegend = { showQuizLegendSheet = true },
                                onTap = { s, cat -> viewModel.handleTap(s.sentence, cat) },
                                onFocus = { w -> viewModel.onFocusClicked(w) },
                                onCancel = { w -> viewModel.onCancelClicked(w) },
                                onMore = { w, cat ->
                                    selectedWordForSheet = w
                                    selectedCategoryForSheet = cat
                                    showMoreSheet = true
                                },
                                onSaveResult = { w, nowSaved ->
                                    if (nowSaved) {
                                        savedWordText = w.word
                                        showSavedSheet = true
                                    }
                                },
                            )
                        } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = lazyListState,
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            categories.forEachIndexed { catIdx, category ->
                                // Freemium gate: sections past the free preview (B1/B2 only) are locked.
                                val locked = viewModel.isCategoryLocked(catIdx)

                                // Each section's rows form one rounded panel on the grouped page. No spacer
                                // items (categoryIndexMap counts header + words), so the gap is row padding.
                                val lastWordIndex = category.words.lastIndex

                                stickyHeader {
                                    CategorySectionHeader(
                                        category = category,
                                        locked = locked,
                                        isQuizAvailable = state.isQuizAvailable,
                                        isFirstCategory = category == categories.first(),
                                        isPlaying = playingSectionTitle == category.title,
                                        quizStatusVersion = quizStatusVersion,
                                        viewModel = viewModel,
                                        onUpgrade = { showUpgradeSheet = true },
                                        onShowLegend = { showQuizLegendSheet = true },
                                    )
                                }

                                if (locked) {
                                    // Locked section: hide the words behind a single Premium teaser row.
                                    item(key = "locked-teaser-${category.title}") {
                                        Row(
                                            modifier = Modifier
                                                .padding(bottom = SectionPanelGap)
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(SectionPanelRadius))
                                                .background(LocalExtendedColors.current.groupedPanel)
                                                .clickable { showUpgradeSheet = true }
                                                .padding(horizontal = 16.dp, vertical = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "🔒", fontSize = 16.sp)
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = "Unlock with Premium to see these words",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else itemsIndexed(
                                    category.words,
                                    // Add 'index' to the key to guarantee uniqueness
                                    key = { index, word -> "${word.id}-${word.word}-$index" }
                                ) { index, wordEntry -> // You now get 'index' and 'wordEntry'

                                    val sentenceEntry = wordEntry.sentences.firstOrNull()

                                    if (sentenceEntry != null) {

//                                    val contentID = FirebaseAudioService.generateContentID(sentenceEntry.sentence)
                                        //val unifiedFilename = FirebaseAudioService.generateUnifiedFilename(sentenceEntry.sentence, selectedVoiceName)
                                        //val isDownloading = state.downloadingSentenceId == unifiedFilename
                                        // Pass the Sentence so the lookups use its precomputed hash when
                                        // present (else compute). The old separate isHeard() call was dead
                                        // (isSentenceAlreadyHeard is derived from playCount) - removed.
                                        val playCount =
                                            viewModel.getPlayCount(sentenceEntry)

                                        SwipeableVocabRow(
                                            word = wordEntry,
                                            sentence = sentenceEntry,
                                            isSentenceAlreadyHeard = playCount > 0,
                                            isDownloading = false,//isDownloading,
                                            playCount = playCount,
                                            // Spaced-repetition dot: red -> amber -> green as the sentence
                                            // is heard on 1/2/3 separate occasions (>= gap apart).
                                            masteryLevel = viewModel.getSpacedCount(sentenceEntry),
                                            recalledWordKeys = state.recalledWordKeys,
                                            // One-time swipe hint on the row just played (5th play).
                                            playSwipeHint = swipeHintSentence == sentenceEntry.sentence,
                                            onSwipeHintDone = { viewModel.swipeHintDone() },
                                            backgroundColor = LocalExtendedColors.current.groupedPanel,
                                            modifier = Modifier
                                                .padding(bottom = if (index == lastWordIndex) SectionPanelGap else 0.dp)
                                                .clip(sectionPanelShape(isFirst = index == 0, isLast = index == lastWordIndex)),

                                            // ✅ TAP HANDLER (Delegate to ViewModel)
                                            onRowTapped = { w, s ->
//                                                val sentence = s.sentence
                                                viewModel.handleTap(s.sentence, category)
                                            },

                                            onFocus = {
                                                Timber.i("CategoryTabScreen().onFocus")
                                                viewModel.onFocusClicked(wordEntry)
                                            },
                                            onCancel = {
                                                Timber.i("CategoryTabScreen().onCancel")
                                                viewModel.onCancelClicked(wordEntry)
                                            },
                                            onMore = {
                                                selectedWordForSheet = wordEntry
                                                selectedCategoryForSheet = category
                                                showMoreSheet = true
                                            },
                                            // Swipe LEFT -> Save (toggle) the whole word into the level-aware practice list.
                                            isSaved = viewModel.isWordSaved(wordEntry),
                                            onSave = {
                                                val nowSaved = viewModel.onSaveWord(
                                                    word = wordEntry,
                                                    categoryTitle = category.title
                                                )
                                                if (nowSaved) {
                                                    savedWordText = wordEntry.word
                                                    showSavedSheet = true
                                                }
                                            }
                                        )
                                    } else {
                                        Text(
                                            "Error: No sentence found",
                                            color = Color.Red,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                        HorizontalDivider()
                                    }
                                }
                            }
                        }
                        } //: else - phone LazyColumn (tablet uses VocabGrid above)
                    }
                } // End Success

                // --- Error State ---
                else if (uiState is CategoryTabUiState.Error) {
                    val errorMsg = (uiState as CategoryTabUiState.Error).message
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Error: $errorMsg", color = MaterialTheme.colorScheme.error)
                    }
                }


            } //: Column
            // ✅ Overlay on top
//            if (showCelebration) {
//                viewModel.playSuccessSound()
//                Box(
//                    modifier = Modifier
//                        .align(Alignment.TopCenter) // This is now valid!
//                        .zIndex(10f) // Ensures it floats above the list headers
//                ) {
//                    AchievementBanner(
//                        isVisible = showCelebration,
//                        title = bannerTitle,       // ✅ Pass Dynamic Title
//                        subtitle = bannerSubtitle, // ✅ Pass Dynamic Subtitle
//                        onDismiss = {
//                            Timber.i("User did dismiss")
//                        }
//                    )
//                }
//            }


            // --- Sheets & Overlays --- (all extracted to CategoryTabSheets below, called once from
            // the Scaffold content; bottom sheets are overlays, so their tree position is immaterial.)
        }

        CategoryTabSheets(
            viewModel = viewModel,
            context = context,
            onRequestNotificationPermission = {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            },
            showUpgradeSheet = showUpgradeSheet,
            onDismissUpgrade = { showUpgradeSheet = false },
            showSavedSheet = showSavedSheet,
            savedWordText = savedWordText,
            onDismissSaved = { showSavedSheet = false },
            showMoreSheet = showMoreSheet,
            selectedWord = selectedWordForSheet,
            selectedCategory = selectedCategoryForSheet,
            onDismissMore = { showMoreSheet = false },
            showGamificationSheet = showGamificationSheet,
            onDismissGamification = { showGamificationSheet = false },
            showVoiceSheet = showVoiceSheet,
            onDismissVoice = { showVoiceSheet = false },
            showTranslateSheet = showTranslateSheet,
            onDismissTranslate = { showTranslateSheet = false },
            showQuizLegendSheet = showQuizLegendSheet,
            onDismissLegend = { showQuizLegendSheet = false },
        )

        if (showVocabStartGuide) {
            val firstSection = (uiState as? CategoryTabUiState.Success)?.categories?.firstOrNull()?.title
            VocabStartGuideSheet(firstSectionTitle = firstSection, onDone = { showVocabStartGuide = false })
        }
        promptCategory?.let { category ->
            SectionQuizPromptSheet(
                sectionTitle = category.title,
                onQuiz = {
                    viewModel.clearSectionQuizPrompt()
                    viewModel.stopSectionPlayback()
                    // Let the prompt slide away before the quiz sheet comes up.
                    promptScope.launch {
                        delay(400)
                        viewModel.openQuizForCategory(category)
                    }
                },
                onLater = { viewModel.clearSectionQuizPrompt() }
            )
        }

    } //: Box
}

/**
 * Loading skeleton: the menu (remembered titles, or placeholder blocks the first time ever), the stats
 * bar with its buttons disabled, and a centred spinner.
 */
@Composable
private fun CategoryTabSkeleton(loading: CategoryTabUiState.Loading, showMenu: Boolean) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (showMenu) {
            if (loading.menuTitles.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    userScrollEnabled = false
                ) {
                    itemsIndexed(loading.menuTitles) { index, title ->
                        MenuItemChip(text = title, isSelected = index == 0, onClick = {})
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(72.dp, 96.dp, 64.dp, 88.dp).forEach { w ->
                        Box(
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .width(w)
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        )
                    }
                }
            }
        }
        CategoryStatsBar(
            heardCount = loading.heardCount,
            totalCount = loading.totalCount,
            onTranslate = {},
            onShowStats = {},
            enabled = false
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LaunchSpinner() // same spinner as app start (tabs 1-3 can be the first page shown)
        }
    }
}

/** Cache/progress bar with the Translate (left) and gamification-stats (right) buttons. */
@Composable
private fun CategoryStatsBar(
    heardCount: Int,
    totalCount: Int,
    onTranslate: () -> Unit,
    onShowStats: () -> Unit,
    enabled: Boolean = true,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        CacheProgressBar(
            cachedCount = heardCount,
            totalCount = totalCount,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 64.dp, vertical = 8.dp)
        )
        // Translate: mirrors the stats button on the far left. Opens the global
        // Translate sheet, pre-filled with the last sentence played on this tab.
        IconButton(
            onClick = onTranslate,
            enabled = enabled,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Translate,
                contentDescription = "Translate",
                tint = LocalExtendedColors.current.iconAccent.copy(alpha = if (enabled) 1f else 0.35f)
            )
        }
        IconButton(
            onClick = onShowStats,
            enabled = enabled,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = "Stats",
                tint = LocalExtendedColors.current.iconAccent.copy(alpha = if (enabled) 1f else 0.35f)
            )
        }
    }
}


// Grouped section panels (iOS-style): corner radius and the gap below each section.
private val SectionPanelRadius = 12.dp
private val SectionPanelGap = 16.dp

/** Rounds only the panel's outer corners: top on the section's first row, bottom on its last. */
private fun sectionPanelShape(isFirst: Boolean, isLast: Boolean) = RoundedCornerShape(
    topStart = if (isFirst) SectionPanelRadius else 0.dp,
    topEnd = if (isFirst) SectionPanelRadius else 0.dp,
    bottomStart = if (isLast) SectionPanelRadius else 0.dp,
    bottomEnd = if (isLast) SectionPanelRadius else 0.dp,
)

/** Sticky section header: title + play/pause + quiz status dots + Quiz / lock button. */
@Composable
private fun CategorySectionHeader(
    category: Category,
    locked: Boolean,
    isQuizAvailable: Boolean,
    isFirstCategory: Boolean,
    isPlaying: Boolean,
    quizStatusVersion: Long,
    viewModel: CategoryTabViewModel,
    onUpgrade: () -> Unit,
    onShowLegend: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LocalExtendedColors.current.groupedPage) // Solid (page colour) for sticky behaviour
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ), // Adjust padding as needed
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = category.title.removeContentInBracketsAndTrim(),
            fontSize = 20.sp, // Match your existing CategoryHeader style
            fontWeight = FontWeight.Bold,
            color = LocalExtendedColors.current.screenAccent, // Or MaterialTheme.colorScheme.primary
            modifier = Modifier.weight(1f) // ✅ Pushes the icon to the far right
        )

        // Play the whole section's sentences in sequence (Play <-> Pause).
        IconButton(onClick = {
            // Locked section: its words are hidden behind the Premium teaser,
            // so don't play them - route to the upgrade sheet instead.
            if (locked) {
                onUpgrade()
            } else {
                // Only the FIRST sentence of each word (the one shown on the row).
                val sentences = category.words.mapNotNull { w ->
                    w.sentences.firstOrNull()?.sentence
                }
                viewModel.playSection(category, sentences)
            }
        }) {
            Icon(
                imageVector = if (isPlaying)
                    Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isPlaying)
                    "Stop playing section" else "Play section",
                tint = LocalExtendedColors.current.iconAccent
            )
        }

        // Whole-quiz status summary: coloured dots for this section's quiz
        // (blank if never taken, one green dot if fully mastered).
        val quizStatus = remember(quizStatusVersion, category.title) {
            viewModel.quizStatusFor(category.title)
        }
        val quizStars = remember(quizStatusVersion, category.title) {
            viewModel.quizStarsFor(category.title)
        }
        QuizStatusDots(
            status = quizStatus,
            stars = quizStars,
            onClick = onShowLegend
        )

        if (locked) {
            // Locked section: a lock replaces the game-console (Quiz) icon.
            IconButton(onClick = onUpgrade) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked - unlock with Premium",
                    tint = LocalExtendedColors.current.iconAccent
                )
            }
        } else if (isQuizAvailable) {
            if (isFirstCategory) {
                OutlinedButton(
                    onClick = {
                        viewModel.openQuizForCategory(
                            category
                        )
                    },
                    // 1. Set the Border width and color
                    border = BorderStroke(1.dp, LocalExtendedColors.current.iconAccent),
                    // 2. Set the Text/Icon color
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = LocalExtendedColors.current.iconAccent,
                        containerColor = Color.Transparent
                    ),
                    // 3. Shape (Rounded corners)
                    shape = RoundedCornerShape(8.dp),
                    // Optional: Adjust padding if it feels too big
                    contentPadding = PaddingValues(
                        horizontal = 4.dp,
                        vertical = 0.dp
                    )
                ) {
                    Text(
                        text = "Quiz",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                IconButton(onClick = {
                    viewModel.openQuizForCategory(
                        category
                    )
                }) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = "Take Quiz",
                        tint = LocalExtendedColors.current.iconAccent
                    )
                }
            }
        } else {
            if (DEBUG) {
                Timber.d("am i here")
            }
        }
    }
}


/** All of this tab's bottom sheets / overlays, extracted so the main composable stays small. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryTabSheets(
    viewModel: CategoryTabViewModel,
    context: android.content.Context,
    onRequestNotificationPermission: () -> Unit,
    showUpgradeSheet: Boolean,
    onDismissUpgrade: () -> Unit,
    showSavedSheet: Boolean,
    savedWordText: String,
    onDismissSaved: () -> Unit,
    showMoreSheet: Boolean,
    selectedWord: Format0Word?,
    selectedCategory: Category?,
    onDismissMore: () -> Unit,
    showGamificationSheet: Boolean,
    onDismissGamification: () -> Unit,
    showVoiceSheet: Boolean,
    onDismissVoice: () -> Unit,
    showTranslateSheet: Boolean,
    onDismissTranslate: () -> Unit,
    showQuizLegendSheet: Boolean,
    onDismissLegend: () -> Unit,
) {
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val helpSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val savedSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val quizLegendSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val quizSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isRateLimitingSheetVisible by viewModel.showRateLimitSheet.collectAsState()
    val isDailyRateLimitingSheetVisible by viewModel.showRateDailyLimitSheet.collectAsState()
    val isHourlyRateLimitingSheetVisible by viewModel.showRateHourlyLimitSheet.collectAsState()
    val showHelpSheet by viewModel.showHelpSheet.collectAsState()
    val currentQuizCategory by viewModel.currentQuizCategory.collectAsStateWithLifecycle()

    // Freemium content lock: shown when the user taps a locked section header or teaser.
    if (showUpgradeSheet) {
        PremiumUpgradeSheet(onDismiss = onDismissUpgrade)
    }
    // Post-Save info + reminder choices.
    if (showSavedSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismissSaved,
            sheetState = savedSheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            SavedInfoSheetContent(
                wordText = savedWordText,
                onReminderSelected = { reminder ->
                    viewModel.scheduleReminder(reminder, savedWordText)
                    // First real use of notifications: ask now (Android 13+) when the user actually
                    // chooses a reminder, so it can appear. "Don't remind me" schedules nothing.
                    if (reminder != SaveReminder.NONE &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        onRequestNotificationPermission()
                    }
                },
                onDismiss = onDismissSaved
            )
        }
    }
    if (isRateLimitingSheetVisible) {
        RateLimitOKReasonsBottomSheet(onCloseSheet = { viewModel.hideRateOKLimitSheet() })
    }
    if (isDailyRateLimitingSheetVisible) {
        if (context is ComponentActivity) {
            RateLimitDailyPaywallBottomSheet(
                onBuyPremiumButtonPressed = { viewModel.buyPremiumButtonPressed(context) },
                onCloseSheet = { viewModel.hideDailyRateLimitSheet() }
            )
        }
    }
    if (isHourlyRateLimitingSheetVisible) {
        if (context is ComponentActivity) {
            RateLimitHourlyPaywallBottomSheet(
                onCloseSheet = { viewModel.hideHourlyRateLimitSheet() },
                onBuyPremiumButtonPressed = { viewModel.buyPremiumButtonPressed(context) }
            )
        }
    }

    // Sentence Detail Sheet
    if (showMoreSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismissMore,
            sheetState = bottomSheetState
        ) {
            selectedWord?.let { word ->
                selectedCategory?.let { category ->
                    val playCount = viewModel.getPlayCount(word)
                    SentencesBottomSheetContent(
                        word = word,
                        playCount,
                        onBottomSheetRowTapped = { w, sentence ->
                            viewModel.handleTap(sentence.sentence, category)
                        }
                    )
                }
            }
        }
    } //: showMoreSheet

    // --- Gamification Stats Sheet ---
    if (showGamificationSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismissGamification,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            // This ensures we get the latest numbers for the graph
            val allProgress = viewModel.buildCategoryProgress()

            val heard by viewModel.totalHeardFlow.collectAsState() // or collectAsStateWithLifecycle()
            val total by viewModel.totalCountFlow.collectAsState()

            val entryPoint = remember(context) {
                EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    StatsSheetEntryPoint::class.java
                )
            }
            Box(modifier = Modifier.fillMaxHeight(0.85f)) {
                VocabGamificationStatsSheet(
                    grandTotalWords = total,
                    grandTotalMastered = heard,
                    categoryProgress = allProgress,
                    skillLevel = viewModel.getCurrentSkillLevel(),
                    xpManager = entryPoint.getXPManager(),
                    quizManager = entryPoint.getQuizManager(),
                    onDismiss = onDismissGamification
                )
            }
        }
    } //: Gamificatinon sheet

    if (showHelpSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissHelpSheet() },
            sheetState = helpSheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            // 3. Set Height to 3/4
            Box(modifier = Modifier.fillMaxHeight(0.90f)) {
                HelpInfoSheet(
                    onDismiss = { viewModel.dismissHelpSheet() }
                )
            }
        }
    }

    if (showVoiceSheet) {
        VoiceSettingsBottomSheet(
            sentence = viewModel.getLatestSentence(),
            onDismiss = onDismissVoice
        )
    }
    if (currentQuizCategory != null) {
        ModalBottomSheet(
            onDismissRequest = {
                viewModel.closeQuizSheet()
            },
            sheetState = quizSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            // Wrapper to initialize the specific quiz
            SectionQuizContainer(categoryTitle = currentQuizCategory!!.title)
        }
    }

    // Global Translate sheet, pre-filled with the last sentence played on this tab (blank if none).
    if (showTranslateSheet) {
        TranslateSheet(
            onDismiss = onDismissTranslate,
            initialText = viewModel.getLatestSentence()
        )
    }

    // Legend explaining the status dots + streak stars (opened by tapping them on a section row).
    if (showQuizLegendSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismissLegend,
            sheetState = quizLegendSheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            QuizStatusLegendSheet()
        }
    }
}


/**
 * Explains the section-row quiz indicators: the gold streak stars and the coloured mastery dots. Rendered
 * as a title followed by one row per symbol (the symbol on the left, its meaning on the right).
 */
@Composable
private fun QuizStatusLegendSheet() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "What the marks mean",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
        )

        // --- Stars (the achievement) ---
        LegendRow(
            leading = {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(22.dp)
                )
            },
            title = "Gold star — a flawless run",
            body = "You completed the whole section with no errors: every question right, first tap. " +
                "Each star must be earned on a separate day (at least a day apart)."
        )
        LegendRow(
            leading = {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(3) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            },
            title = "Three stars — section mastered",
            body = "Three flawless runs on three separate days masters the section."
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(
            text = "If your last run had a mistake, coloured dots show its make-up instead of stars:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // --- Dots (mastery breakdown) ---
        LegendRow(leadingDot = Color(0xFF4CAF50), title = "Green — Mastered",
            body = "Answered correctly, first try, across 3 spaced sessions.")
        LegendRow(leadingDot = Color(0xFF2196F3), title = "Blue — Review",
            body = "Right first time — building towards mastery.")
        LegendRow(leadingDot = LocalExtendedColors.current.statusOrange, title = "Orange — Learning",
            body = "Got it right, but it took more than one try.")
        LegendRow(leadingDot = Color.Red, title = "Red — Struggling",
            body = "Answered incorrectly — worth another look.")
        LegendRow(leadingDot = Color.Gray, title = "Grey — New / not finished",
            body = "Not attempted yet, or the section isn't complete.")
    }
}

/** One legend line: a leading symbol (a coloured dot, or a custom [leading] composable) then title + body. */
@Composable
private fun LegendRow(
    title: String,
    body: String,
    leadingDot: Color? = null,
    leading: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(30.dp)
                .padding(top = 3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            when {
                leading != null -> leading()
                leadingDot != null -> Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(leadingDot)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Tablet (V4_tablet Phase 2): the vocab list as a responsive card grid.
 *
 * `GridCells.Adaptive(340.dp)` gives one column per ~340dp of width (2 columns on a typical
 * portrait tablet, 3+ landscape). Section headers and the locked-teaser span the full row
 * (`GridItemSpan(maxLineSpan)`) — a grid has no sticky headers, so these scroll normally. Each word
 * is a [GridVocabCard]; the swipe actions move to its long-press menu. Only shown when the window
 * is Expanded; phones keep the original LazyColumn in [CategoryTabScreen].
 */
@Composable
private fun VocabGrid(
    categories: List<Category>,
    state: CategoryTabUiState.Success,
    lazyGridState: LazyGridState,
    playingSectionTitle: String?,
    quizStatusVersion: Long,
    viewModel: CategoryTabViewModel,
    onUpgrade: () -> Unit,
    onShowLegend: () -> Unit,
    onTap: (Sentence, Category) -> Unit,
    onFocus: (Format0Word) -> Unit,
    onCancel: (Format0Word) -> Unit,
    onMore: (Format0Word, Category) -> Unit,
    onSaveResult: (Format0Word, Boolean) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 340.dp),
        modifier = Modifier.fillMaxSize(),
        state = lazyGridState,
        // Phase 5 polish: a bit more breathing room than the phone list, since tablets have the space.
        contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        categories.forEachIndexed { catIdx, category ->
            // Freemium gate: sections past the free preview (B1/B2 only) are locked.
            val locked = viewModel.isCategoryLocked(catIdx)

            item(
                key = "header-${category.title}",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                CategorySectionHeader(
                    category = category,
                    locked = locked,
                    isQuizAvailable = state.isQuizAvailable,
                    isFirstCategory = category == categories.first(),
                    isPlaying = playingSectionTitle == category.title,
                    quizStatusVersion = quizStatusVersion,
                    viewModel = viewModel,
                    onUpgrade = onUpgrade,
                    onShowLegend = onShowLegend,
                )
            }

            if (locked) {
                item(
                    key = "locked-teaser-${category.title}",
                    span = { GridItemSpan(maxLineSpan) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onUpgrade() }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🔒", fontSize = 16.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Unlock with Premium to see these words",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                gridItemsIndexed(
                    category.words,
                    key = { index, word -> "${category.title}-${word.id}-${word.word}-$index" }
                ) { _, wordEntry ->
                    VocabEntryItem(
                        wordEntry = wordEntry,
                        category = category,
                        recalledWordKeys = state.recalledWordKeys,
                        viewModel = viewModel,
                        onTap = onTap,
                        onFocus = onFocus,
                        onCancel = onCancel,
                        onMore = onMore,
                        onSaveResult = onSaveResult,
                    )
                }
            }
        }
    }
}

/** One grid cell: computes the row's data and renders a [GridVocabCard]. Tablet-only (Phase 2). */
@Composable
private fun VocabEntryItem(
    wordEntry: Format0Word,
    category: Category,
    recalledWordKeys: Set<String>,
    viewModel: CategoryTabViewModel,
    onTap: (Sentence, Category) -> Unit,
    onFocus: (Format0Word) -> Unit,
    onCancel: (Format0Word) -> Unit,
    onMore: (Format0Word, Category) -> Unit,
    onSaveResult: (Format0Word, Boolean) -> Unit,
) {
    val sentenceEntry = wordEntry.sentences.firstOrNull()
    if (sentenceEntry == null) {
        Text("Error: No sentence found", color = Color.Red, modifier = Modifier.padding(12.dp))
        return
    }
    // Pass the Sentence so the lookups use its precomputed hash when present (else compute).
    val playCount = viewModel.getPlayCount(sentenceEntry)
    GridVocabCard(
        word = wordEntry,
        sentence = sentenceEntry,
        isSentenceAlreadyHeard = playCount > 0,
        isDownloading = false,
        playCount = playCount,
        // Spaced-repetition dot: red -> amber -> green as the sentence is heard on 1/2/3 occasions.
        masteryLevel = viewModel.getSpacedCount(sentenceEntry),
        recalledWordKeys = recalledWordKeys,
        onRowTapped = { _, s -> onTap(s, category) },
        onFocus = { onFocus(wordEntry) },
        onCancel = { onCancel(wordEntry) },
        onMore = { onMore(wordEntry, category) },
        isSaved = viewModel.isWordSaved(wordEntry),
        onSave = {
            val nowSaved = viewModel.onSaveWord(word = wordEntry, categoryTitle = category.title)
            onSaveResult(wordEntry, nowSaved)
        },
    )
}

private fun scrollToCategory(
    title: String,
    coroutineScope: CoroutineScope,
    lazyListState: LazyListState,
    indexMap: Map<String, Int>
) {
    coroutineScope.launch {
        val index = indexMap[title] ?: return@launch
        lazyListState.animateScrollToItem(index = index)
    }
}

/**
 * Tablet (V4_tablet Phase 2): grid counterpart of [scrollToCategory]. A LazyVerticalGrid indexes
 * its items linearly in emission order (a full-span header and each word cell are one item each),
 * which is the same running total [categoryIndexMap] stores, so the identical map works here.
 */
private fun scrollToCategory(
    title: String,
    coroutineScope: CoroutineScope,
    lazyGridState: LazyGridState,
    indexMap: Map<String, Int>
) {
    coroutineScope.launch {
        val index = indexMap[title] ?: return@launch
        lazyGridState.animateScrollToItem(index = index)
    }
}

@Composable
fun SentencesBottomSheetContent(
    // 1. The composable takes the selected word as its input
    word: Format0Word,
    playCount: Int,
    onBottomSheetRowTapped: (Format0Word, Sentence) -> Unit,
    modifier: Modifier = Modifier
) {
    // Use a Column with vertical scroll in case sentences are long
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        val playCountText = if (playCount == 0) {
            "Not heard"
        } else if (playCount == 1) {
            "1 play"
        } else {
            "${playCount} plays"
        }
        // 2. Display the main word prominently
        Text(
            text = word.word,
            style = MaterialTheme.typography.headlineLarge
        )
        if (word.definition.isNotEmpty()) {
            Text(
                text = word.definition,
                style = MaterialTheme.typography.titleSmall
            )
        }
        if (word.IPA.isNotEmpty()) {
            Text(
                text = word.IPA,
                style = MaterialTheme.typography.titleSmall
            )
        }
        if (word.pronounce.isNotEmpty()) {
            Text(
                text = word.pronounce,
                style = MaterialTheme.typography.titleSmall
            )
        }
        if (playCountText.isNotEmpty()) {
            Text(
                text = playCountText,
                style = MaterialTheme.typography.titleSmall
            )
        }
        HorizontalDivider()

        // 3. Loop through and display each sentence
        word.sentences.forEachIndexed { index, sentence ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val displayData = buildSentenceParts(entry = word, sentence = sentence)
                val playCountForThisRow = if (index == 0) playCount else 0

                Column(
                    modifier = Modifier.clickable {
                        onBottomSheetRowTapped(word, sentence)
                    }
                ) {
                    HighlightedWordInSentenceRow(
                        word = word.word,
                        parts = displayData.parts,
                        sentence = displayData.sentence,
                        isRecalling = false,
                        displayDot = false,
                        playCount = playCountForThisRow,  // ← clean and clear
                        isDownloading = false
                    )
                }
            }
        }

        // Add some space at the bottom for better scrolling
        Spacer(Modifier.height(32.dp))
    }
}
// --- Helpers ---

// --- Helper Composables for this Screen ---

@Composable
fun CategoryHeader(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = LocalExtendedColors.current.screenAccent,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 16.dp)
    )
}

/**
 * Whole-quiz status summary for a section, shown as small coloured dots before the Quiz button:
 *   - never taken (all words New / no status)        -> nothing,
 *   - fully mastered (every word Mastered)           -> one green dot,
 *   - otherwise one dot per present state            -> red (struggling), orange (learning),
 *     blue (review), green (some mastered), grey (still some New / not finished).
 * Colours match the quiz's own mastery dots.
 */
@Composable
private fun QuizStatusDots(
    status: com.goodstadt.john.language.exams.models.CategoryMasteryState?,
    stars: Int,
    onClick: () -> Unit = {}
) {
    val red = Color.Red
    val orange = LocalExtendedColors.current.statusOrange
    val blue = Color(0xFF2196F3)
    val green = Color(0xFF4CAF50)
    val grey = Color.Gray

    // Status dots (blank if never taken).
    val dots: List<Color> = when {
        status == null || status.total == 0 || status.newCount == status.total -> emptyList()
        status.mastered == status.total -> listOf(green) // fully mastered
        else -> buildList {
            if (status.struggling > 0) add(red)
            if (status.learning > 0) add(orange)
            if (status.review > 0) add(blue)
            if (status.mastered > 0) add(green)
            if (status.newCount > 0) add(grey)
        }
    }

    val starCount = stars.coerceIn(0, 3)
    if (dots.isEmpty() && starCount == 0) return // never taken -> nothing to show

    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() } // tap the dots/stars to explain them
            .padding(end = 6.dp, start = 2.dp, top = 4.dp, bottom = 4.dp)
    ) {
        if (starCount > 0) {
            // Current flawless streak: show ONLY gold stars (a completed no-error run).
            repeat(starCount) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "streak star",
                    tint = Color(0xFFFFC107), // gold/yellow
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            // Latest go had errors (or in progress): show ONLY the mastery status dots.
            dots.forEach { c ->
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(c)
                )
            }
        }
    }
}

//✅ 4. HELPER COMPOSABLE
// This ensures we get a fresh ViewModel and trigger the load
@Composable
fun SectionQuizContainer(
    categoryTitle: String,
    viewModel: VocabSectionQuizViewModel = hiltViewModel(),
    level: String? = null,
    isKey: Boolean = false,
    onInteraction: (Boolean) -> Unit = {}
) {
    // Trigger load when this view appears
    // Teaching tip shown over the quiz (first time / come back tomorrow) - here so every entry point
    // (Reference rows, the section icon on tabs 1-3, Focus) gets it.
    var entryTip by remember { mutableStateOf<Pair<String, String>?>(null) }
    LaunchedEffect(categoryTitle, level) {
        viewModel.loadSectionQuiz(categoryTitle, level = level, isKey = isKey)
        delay(300) // the section name/level are resolved by the load
        entryTip = viewModel.sectionEntryTip(categoryTitle)
    }

    // 2. ✅ Observe Dirtiness
    // Whenever the internal VM state changes to dirty, notify the parent
    val isDirty by viewModel.isDirty.collectAsStateWithLifecycle()
    LaunchedEffect(isDirty) {
        onInteraction(isDirty)
    }

    // When the quiz bottom sheet closes (this container leaves composition), record this go as a dated
    // attempt and (DEBUG only) log the whole-quiz status plus every attempt, to validate and inform a
    // future dashboard UI.
    DisposableEffect(Unit) {
        onDispose { viewModel.recordAndLogCategoryAttempt() }
    }
    // Render the existing screen
    Box(modifier = Modifier.fillMaxHeight(0.9f)) {
        VocabQuizScreen(viewModel = viewModel)
        EntryTipBanner(tip = entryTip, onDismiss = { entryTip = null },
            modifier = Modifier.align(Alignment.BottomCenter))
    }
}