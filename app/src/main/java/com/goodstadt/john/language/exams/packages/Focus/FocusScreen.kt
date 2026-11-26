package com.goodstadt.john.language.exams.packages.Focus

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
import androidx.compose.material3.Surface
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.goodstadt.john.language.exams.BuildConfig.DEBUG
import com.goodstadt.john.language.exams.data.strength.ReferenceStrength
import com.goodstadt.john.language.exams.data.strength.ReferenceStrengthLevel
import com.goodstadt.john.language.exams.packages.CategoryTab.SectionQuizContainer
import com.goodstadt.john.language.exams.packages.ReadinessAudit.ReadinessAuditScreen
import com.goodstadt.john.language.exams.packages.ReadinessAudit.ReadinessAuditModalCard
import com.goodstadt.john.language.exams.packages.ReferenceQuiz.ReferenceQuizScreen
import com.goodstadt.john.language.exams.screens.shared.gamification.SideQuestNavTarget
import com.goodstadt.john.language.exams.ui.theme.LocalExtendedColors
import com.goodstadt.john.language.exams.ui.theme.orangeLight
import kotlin.math.roundToInt

// The Reference tab's index in the bottom nav (MainTab(3) -> Screen.Tab4 = Reference).
private const val REFERENCE_TAB_INDEX = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(
    viewModel: FocusViewModel = hiltViewModel(),
    // Cross-tab navigation (same mechanism MyProgressScreen uses). Default no-op so previews/standalone use
    // still compile. Usage/Reference rows switch to the Reference main tab through this.
    onNavigate: (com.goodstadt.john.language.exams.screens.shared.gamification.SideQuestNavTarget) -> Unit = {}
) {
    val context = LocalContext.current
    val focusState by viewModel.focusState.collectAsState()
    val currentLevel by viewModel.currentLevel.collectAsState()
    val stats by viewModel.auditStats.collectAsState()
    val auditVersion by viewModel.auditVersion.collectAsState()

    val practiceTarget by viewModel.practiceTarget.collectAsState()
    val grammarCatalog by viewModel.grammarCatalog.collectAsState()
    val downloadStatus by viewModel.downloadStatus.collectAsState()
    val referenceStrengths by viewModel.referenceStrengths.collectAsState()
    val vocabQuizStrengths by viewModel.vocabQuizStrengths.collectAsState()
    val usageQuizStrengths by viewModel.usageQuizStrengths.collectAsState()
    val readyUsageQuizzes by viewModel.readyUsageQuizzes.collectAsState()
    val readyVocabSections by viewModel.readyVocabSections.collectAsState()
    val weakVocabSections by viewModel.weakVocabSections.collectAsState()
    val practiceVocabTarget by viewModel.practiceVocabTarget.collectAsState()
    val vocabSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showAuditSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val quizSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text("Focus Areas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = LocalExtendedColors.current.sectionHeader)
        Text(
            text = "Here is where you can improve area not yet strong enough. Take quizzes and the results, for weak areas, show here",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(12.dp))

        // Order: the three quiz-strength sections first (Usage, Vocab, Reference), then the grammar
        // section, then the DEBUG section.

        // --- Usage Quiz areas. Row/empty-button → Reference tab + the Usage Quiz sub-tab ("quiz", the
        // first reference sub-tab). ---
        UsageQuizAreasSection(
            strengths = usageQuizStrengths,
            ready = readyUsageQuizzes,
            onReadyClick = { onNavigate(SideQuestNavTarget.Reference(tabId = "quiz", documentId = "")) },
            onRowClick = { onNavigate(SideQuestNavTarget.Reference(tabId = "quiz", documentId = "")) },
            onEmptyAction = { onNavigate(SideQuestNavTarget.Reference(tabId = "quiz", documentId = "")) }
        )

        // --- Vocab Quiz areas. A row launches that category's quiz (bottom sheet, like the Vocab Quiz
        // screen); the empty-state button → Reference tab + the Vocab Quiz sub-tab ("vocab_dashboard"). ---
        VocabQuizAreasSection(
            strengths = vocabQuizStrengths,
            ready = readyVocabSections,
            onReadyClick = { viewModel.practiceVocabReady(it) },
            onRowClick = { viewModel.practiceVocabStrength(it) },
            onEmptyAction = { onNavigate(SideQuestNavTarget.Reference(tabId = "vocab_dashboard", documentId = "")) }
        )

        // --- Reference areas. Row/empty-button → the Reference main tab (default sub-tab). ---
        ReferenceAreasSection(
            strengths = referenceStrengths,
            onRowClick = { onNavigate(SideQuestNavTarget.MainTab(REFERENCE_TAB_INDEX)) },
            onEmptyAction = { onNavigate(SideQuestNavTarget.MainTab(REFERENCE_TAB_INDEX)) }
        )

        /*
        when (focusState) {
            is FocusUiState.NotEnoughData ->
                // Always shown: the learner still needs to take the baseline audit.
                NotEnoughDataCard(confidence = stats.confidence, onTakeAudit = { showAuditSheet = true })

            is FocusUiState.AllCaughtUp ->
                // Reassurance card that isn't needed daily: from the day after install it starts collapsed
                // (one tap to reveal); on install day it stays open.
                CollapsibleSection(
                    title = "All caught up",
                    initiallyExpanded = getDaysSinceInstall(context) < 2
                ) {
                    AllCaughtUpCard(currentLevel = currentLevel)
                }

            // Weak areas now surface directly in Category progress below (red segments).
            is FocusUiState.Priorities -> Unit
        }

         */

        // --- Category progress: gamification-style progress bar per category (green correct / red
        // incorrect / grey not done, out of 10), modelled on TopicProgressRow. Per CEFR level, shows
        // only categories with a coloured bar (attempted) PLUS one untouched category as a nudge (the
        // topmost not-yet-attempted at that level). Tapping a row opens that category's quiz.
        // (Later: drop levels above the learner's level.) ---
        if (grammarCatalog.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))
            // Show only the learner's CURRENT level (e.g. on A1, show A1 only). Fall back to all levels
            // if the current level is unknown/unset.
            val levelOrder = listOf("A1", "A2", "B1", "B2")
            val singleLevel = currentLevel in levelOrder
            val levelsToShow = if (singleLevel) listOf(currentLevel) else levelOrder

            // Header was "Bonus Section" + the level ("A2") - the learner already knows their level. Name what
            // the rows ARE (mirrors iOS FocusView.categoryProgressSection).
            Text(
                text = "Grammar practice",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = LocalExtendedColors.current.sectionHeader
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (singleLevel) "$currentLevel topics you've tried, plus a few to try next. Tap one to practise."
                       else "Topics you've tried, plus a few to try next. Tap one to practise.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            fun answeredCount(e: GrammarCatalogEntry) = e.score.correct + e.score.incorrect + e.score.dontKnow

            Spacer(Modifier.height(8.dp))
            levelsToShow.forEach { level ->
                val levelAll = grammarCatalog.filter { it.row.level == level }
                // One nudge per level: the first not-yet-attempted category at this level.
                val nudge = levelAll.firstOrNull { answeredCount(it) == 0 }
                val levelEntries = levelAll.filter { answeredCount(it) > 0 || it === nudge }
                if (levelEntries.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    // The level sub-header only matters in the all-levels fallback; the caption names it otherwise.
                    if (!singleLevel) {
                        Text(
                            level,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalExtendedColors.current.groupedPanel),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            levelEntries.forEach { entry ->
                                CategoryProgressBarRow(
                                    entry = entry,
                                    onClick = { viewModel.practiceGrammar(entry.row) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Weak vocab sections: REMOVED from the screen (not deleted) - it duplicated the "Vocab Quiz"
        // section (shown above), which already surfaces weak vocab. Re-enable by uncommenting. ---
        // WeakVocabSectionsSection(
        //     sections = weakVocabSections,
        //     onPractice = { viewModel.practiceVocab(it) }
        // )

        // --- DEBUG: one Download button per grammar sheet, in A1..B2 sections. Tests the new
        // Format7/10 download code (result is cached to disk, not displayed). ---
        if (DEBUG && grammarCatalog.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))
            Text(
                "DEBUG — Download grammar sheet (Format 7/10)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val byLevel = grammarCatalog.groupBy { it.row.level }
            listOf("A1", "A2", "B1", "B2").forEach { level ->
                val rows = byLevel[level].orEmpty()
                if (rows.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        level,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = LocalExtendedColors.current.sectionHeader
                    )
                    Spacer(Modifier.height(6.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalExtendedColors.current.groupedPanel),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rows.forEach { entry ->
                                DebugGrammarDownloadRow(
                                    label = entry.row.category,
                                    status = downloadStatus[viewModel.grammarLogicalName(entry.row)],
                                    onDownload = { viewModel.debugDownloadGrammarSheet(entry.row) },
                                    onQuiz = { viewModel.practiceGrammar(entry.row) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAuditSheet) {
        // Centred modal card (not full-screen): the audit's own "X" / system-back handles closing,
        // with a mid-quiz "Are you sure?" confirmation.
        Dialog(
            onDismissRequest = { showAuditSheet = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            ReadinessAuditModalCard {
                ReadinessAuditScreen(
                    initialVersion = auditVersion,
                    onFinished = { showAuditSheet = false }
                )
            }
        }
    }

    practiceTarget?.let { target ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissPractice() },
            sheetState = quizSheetState,
            modifier = Modifier.fillMaxHeight(0.92f),
            dragHandle = { BottomSheetDefaults.DragHandle() },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            // Full Usage-Quiz experience (TTS, mastery filter, badges) for this one (category, level).
            ReferenceQuizScreen(category = target.category, level = target.level)
        }
    }

    // Weak vocab section quiz (launched from the "Vocab to review" list). category carries the quiz KEY.
    practiceVocabTarget?.let { target ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissVocabPractice() },
            sheetState = vocabSheetState,
            modifier = Modifier.fillMaxHeight(0.92f),
            dragHandle = { BottomSheetDefaults.DragHandle() },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            SectionQuizContainer(
                categoryTitle = target.category,
                level = target.level,
                isKey = true
            )
        }
    }
}

/** The take-the-audit prompt: same copy/controls as the Progress header, minus the rings and the
 *  Change Level / New Audit buttons. */
@Composable
private fun NotEnoughDataCard(confidence: Int, onTakeAudit: () -> Unit) {
    val nextPartName = when {
        confidence == 0 -> "Part 1: Baseline"
        confidence < 40 -> "Part 1: Baseline (Resume)"
        confidence < 65 -> "Part 2: Logic"
        confidence < 85 -> "Part 3: Lexis"
        else -> "Part 4: Core"
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = LocalExtendedColors.current.groupedPanel),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("📋 Let's get you set up", color = LocalExtendedColors.current.sectionHeader, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Please take the audit so we can configure the app to match your level.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(
            onClick = onTakeAudit,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = orangeLight)
        ) {
            Text("Verify $nextPartName", color = Color.Black, fontWeight = FontWeight.Bold)
        }

        Text(
            "Continue the audit to increase our confidence to 98%",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/** Shown once the learner has been assessed and has no weak areas at/below their level. */
@Composable
private fun AllCaughtUpCard(currentLevel: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LocalExtendedColors.current.groupedPanel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("🎉 You're all caught up", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "No weak areas at or below your level ($currentLevel). Keep practising to stay sharp — new gaps will show up here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * One category as a gamification-style progress bar (modelled on TopicProgressRow). Out of [total]
 * questions: green = correct, red = incorrect, grey = not done. If the learner has answered more
 * than [total] over repeated attempts, the bar scales to that larger total so it never overflows.
 */
@Composable
private fun CategoryProgressBarRow(entry: GrammarCatalogEntry, onClick: () -> Unit, total: Int = 10) {
    val s = entry.score
    val answered = s.correct + s.incorrect + s.dontKnow
    val denom = maxOf(total, answered).toFloat()
    val greenFrac = s.correct / denom
    val redFrac = s.incorrect / denom
    val greyFrac = (1f - greenFrac - redFrac).coerceAtLeast(0f)

    // Whole row is tappable and opens the same quiz as the Play button above.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = entry.row.category,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (answered > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (answered > 0) "${s.correct}/$total" else "-",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Segmented bar: grey track with green + red segments drawn from the left.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Gray.copy(alpha = 0.25f))
        ) {
            if (greenFrac > 0f) Box(Modifier.fillMaxHeight().weight(greenFrac).background(Color(0xFF4CAF50)))
            if (redFrac > 0f) Box(Modifier.fillMaxHeight().weight(redFrac).background(Color(0xFFE53935)))
            if (greyFrac > 0f) Box(Modifier.fillMaxHeight().weight(greyFrac))
        }
    }
}

/**
 * Vocab sections whose latest go was weak (< 75% correct first-time). Each row: section title (left) +
 * first-try score like "12/18" (right) + a green/red flood bar. Hidden when there are no weak sections.
 */
@Composable
private fun WeakVocabSectionsSection(
    sections: List<com.goodstadt.john.language.exams.data.repository.VocabQuizRepository.WeakVocabSection>,
    onPractice: (com.goodstadt.john.language.exams.data.repository.VocabQuizRepository.WeakVocabSection) -> Unit
) {
    if (sections.isEmpty()) return
    Spacer(Modifier.height(24.dp))
    Text(
        text = "Vocab to review",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = "Sections where you got under 75% right first time — worth another go.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(10.dp))
    Card(
        colors = CardDefaults.cardColors(containerColor = LocalExtendedColors.current.groupedPanel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            sections.forEach { WeakVocabRow(it, onClick = { onPractice(it) }) }
        }
    }
}

/** Turn a camel-case quiz key into a display label, e.g. "ComplexSentences" -> "Complex Sentences". */
private fun humanizeVocabKey(key: String): String =
    key.replace(Regex("(?<=[a-z])(?=[A-Z])"), " ").trim()

/** One weak vocab section: title + "firstTryCorrect/total" + a green/red flood bar. Tap launches the quiz. */
@Composable
private fun WeakVocabRow(
    section: com.goodstadt.john.language.exams.data.repository.VocabQuizRepository.WeakVocabSection,
    onClick: () -> Unit
) {
    val denom = maxOf(section.total, 1).toFloat()
    val greenFrac = section.firstTryCorrect / denom
    val redFrac = maxOf(0, section.total - section.firstTryCorrect) / denom
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = humanizeVocabKey(section.title),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${section.firstTryCorrect}/${section.total}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Gray.copy(alpha = 0.25f))
        ) {
            if (greenFrac > 0f) Box(Modifier.fillMaxHeight().weight(greenFrac).background(Color(0xFF4CAF50)))
            if (redFrac > 0f) Box(Modifier.fillMaxHeight().weight(redFrac).background(Color(0xFFE53935)))
        }
    }
}

/** Small outlined button shown as the single row in an empty section - takes the user to where they can
 *  do that quiz. */
@Composable
private fun EmptySectionButton(label: String, onClick: () -> Unit) {
    val blue = LocalExtendedColors.current.buttonBlue
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = blue),
        border = BorderStroke(1.dp, blue)
    ) {
        Text(label)
    }
}

/**
 * The "Vocab Quiz" section: per-category Weak / OK from the vocab section quizzes (Strong is not a
 * weakness, so it's filtered out in the ViewModel). Rendered exactly like the Reference areas, reusing
 * [ReferenceAreaRow]. Always shown: when nothing qualifies yet it shows a subtitle explaining what will
 * appear once a Vocab Quiz is taken.
 */
@Composable
private fun VocabQuizAreasSection(
    strengths: List<ReferenceStrength>,
    ready: List<com.goodstadt.john.language.exams.data.repository.VocabQuizRepository.ReadyVocabSection> = emptyList(),
    onRowClick: (ReferenceStrength) -> Unit = {},
    onReadyClick: (com.goodstadt.john.language.exams.data.repository.VocabQuizRepository.ReadyVocabSection) -> Unit = {},
    onEmptyAction: () -> Unit = {}
) {
    // A section that is both ready and weak shows once, as ready.
    val readyIds = ready.map { it.id }.toSet()
    val weak = strengths.filter { it.areaId !in readyIds }
    Spacer(Modifier.height(24.dp))
    Text(
        text = "Vocab Quiz",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = LocalExtendedColors.current.sectionHeader
    )
    Spacer(Modifier.height(4.dp))
    if (ready.isEmpty() && weak.isEmpty()) {
        Text(
            text = "Take a Vocab Quiz (Reference tab → a vocab section) and the topics you score under 80% on will appear here to review.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        EmptySectionButton(label = "Go to Vocab Quiz", onClick = onEmptyAction)
        return
    }
    Text(
        text = focusQuizSubtitle(
            hasReady = ready.isNotEmpty(), hasWeak = weak.isNotEmpty(),
            weakOnly = "Vocab topics worth another look, from their quiz — anything marked Weak or OK isn't solid yet.",
            kind = "vocab"
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(Modifier.height(10.dp))
    Card(
        colors = CardDefaults.cardColors(containerColor = LocalExtendedColors.current.groupedPanel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ready.forEach { r ->
                ReadyQuizRow(title = humanizeVocabKey(r.category), perfectDays = r.perfectDays, onClick = { onReadyClick(r) })
            }
            weak.forEach { s -> ReferenceAreaRow(s, onClick = { onRowClick(s) }) }
        }
    }
}

/**
 * The "Usage Quiz" section: per-quiz Weak / OK from the usage quizzes (Strong is not a weakness, so it's
 * filtered out in the ViewModel). Rendered exactly like the Reference / Vocab Quiz areas, reusing
 * [ReferenceAreaRow]. Always shown: when nothing qualifies yet it shows a subtitle explaining what will
 * appear once a Usage Quiz is taken.
 */
@Composable
private fun UsageQuizAreasSection(
    strengths: List<ReferenceStrength>,
    ready: List<com.goodstadt.john.language.exams.data.repository.UsageQuizRepository.ReadyUsageQuiz> = emptyList(),
    onRowClick: (ReferenceStrength) -> Unit = {},
    onReadyClick: (com.goodstadt.john.language.exams.data.repository.UsageQuizRepository.ReadyUsageQuiz) -> Unit = {},
    onEmptyAction: () -> Unit = {}
) {
    // A quiz that is both ready and weak shows once, as ready.
    val readyIds = ready.map { it.quizId }.toSet()
    val weak = strengths.filter { it.areaId !in readyIds }
    Spacer(Modifier.height(24.dp))
    Text(
        text = "Usage Quiz",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color =  LocalExtendedColors.current.sectionHeader
    )
    Spacer(Modifier.height(4.dp))
    if (ready.isEmpty() && weak.isEmpty()) {
        Text(
            text = "Take a Usage Quiz (Reference tab → Usage) and the topics you score under 80% on will appear here to review.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        EmptySectionButton(label = "Go to Usage Quiz", onClick = onEmptyAction)
        return
    }
    Text(
        text = focusQuizSubtitle(
            hasReady = ready.isNotEmpty(), hasWeak = weak.isNotEmpty(),
            weakOnly = "Usage topics worth another look, from their quiz — anything marked Weak or OK isn't solid yet.",
            kind = "usage"
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(Modifier.height(10.dp))
    Card(
        colors = CardDefaults.cardColors(containerColor = LocalExtendedColors.current.groupedPanel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ready.forEach { r ->
                ReadyQuizRow(title = r.title, perfectDays = r.perfectDays, onClick = { onReadyClick(r) })
            }
            weak.forEach { s -> ReferenceAreaRow(s, onClick = { onRowClick(s) }) }
        }
    }
}

// --- "Ready to retake" rows (shared by the Usage and Vocab Quiz sections; mirrors iOS FocusView.readyRow) ---

/** Subtitle for a Usage/Vocab Quiz section once it has rows. [weakOnly] is the existing Weak/OK wording. */
private fun focusQuizSubtitle(hasReady: Boolean, hasWeak: Boolean, weakOnly: String, kind: String): String = when {
    hasReady && hasWeak -> "Quizzes ready for today's perfect go, then $kind topics worth another look."
    hasReady -> "Ready for today's go — a perfect score adds another day towards the crown 👑."
    else -> weakOnly
}

/** A quiz due to be retaken today: title, "●○○ · 1 of 3 perfect days" and a blue "↻ Ready" pill (same blue
 *  as the "↻ ready" tag on the quiz picker rows). */
@Composable
private fun ReadyQuizRow(title: String, perfectDays: Int, onClick: () -> Unit, needed: Int = 3) {
    val blue = Color(0xFF2196F3)
    val d = perfectDays.coerceIn(0, needed)
    val dots = "●".repeat(d) + "○".repeat(needed - d)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$dots · $d of $needed perfect days",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(blue.copy(alpha = 0.15f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "↻ Ready",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = blue
            )
        }
    }
}

/**
 * The "Reference areas" section: a coarse Weak / OK / Strong per reference-tab area, summarised from the
 * reference quizzes' per-pattern marks. Areas with too little data to rate are omitted; when none can be
 * rated yet, only the header + explanation show (so the learner knows how to reveal weak areas).
 */
@Composable
private fun ReferenceAreasSection(
    strengths: List<ReferenceStrength>,
    onRowClick: (ReferenceStrength) -> Unit = {},
    onEmptyAction: () -> Unit = {}
) {
    Spacer(Modifier.height(24.dp))
    Text(
        text = "Reference areas",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = LocalExtendedColors.current.sectionHeader
    )
    Spacer(Modifier.height(4.dp))
    if (strengths.isEmpty()) {
        Text(
            text = "Take a Reference quiz (Prepositions, Pronouns, Adjectives … — the Q button) and the " +
                "topics you score under 80% on will appear here to review.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        EmptySectionButton(label = "Go to Reference", onClick = onEmptyAction)
        return
    }
    Text(
        text = "Reference topics worth another look, from their quiz — anything marked Weak or OK isn't solid yet.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(Modifier.height(10.dp))
    Card(
        colors = CardDefaults.cardColors(containerColor = LocalExtendedColors.current.groupedPanel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            strengths.forEach { s -> ReferenceAreaRow(s, onClick = { onRowClick(s) }) }
        }
    }
}

/** One reference area: its name + a coarse stat line, and a coloured Weak/OK/Strong pill. Tappable when
 *  [onClick] is given. */
@Composable
private fun ReferenceAreaRow(strength: ReferenceStrength, onClick: (() -> Unit)? = null) {
    val (label, color) = when (strength.level) {
        ReferenceStrengthLevel.WEAK -> "Weak" to Color(0xFFE53935)
        ReferenceStrengthLevel.OK -> "OK" to LocalExtendedColors.current.statusOrange
        ReferenceStrengthLevel.STRONG -> "Strong" to Color(0xFF4CAF50)
        ReferenceStrengthLevel.UNTESTED -> "—" to Color.Gray
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = strength.label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${(strength.mark * 100).roundToInt()}% · " +
                    "${strength.attempts} ${if (strength.attempts == 1) "quiz" else "quizzes"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.18f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

/** DEBUG row: a grammar sheet name + Download button + a Quiz button (opens the quiz, same as the
 *  rows above) + last download status (OK/ERROR). */
@Composable
private fun DebugGrammarDownloadRow(
    label: String,
    status: String?,
    onDownload: () -> Unit,
    onQuiz: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            if (status != null) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (status.startsWith("ERROR")) Color(0xFFE53935) else Color(0xFF9E9E9E)
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        OutlinedButton(
            onClick = onDownload,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        ) { Text("Download") }
        Spacer(Modifier.width(8.dp))
        OutlinedButton(
            onClick = onQuiz,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        ) { Text("Quiz") }
    }
}
