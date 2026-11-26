package com.goodstadt.john.language.exams.packages.Focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goodstadt.john.language.exams.config.LanguageConfig
import com.goodstadt.john.language.exams.data.CategoryQuizRepository
import com.goodstadt.john.language.exams.data.CategoryScore
import com.goodstadt.john.language.exams.data.GrammarRow
import com.goodstadt.john.language.exams.data.GrammarSheetMapping
import com.goodstadt.john.language.exams.data.repository.ContentRepository
import com.goodstadt.john.language.exams.data.ReadinessAuditRepository
import com.goodstadt.john.language.exams.data.UserPreferencesRepository
import com.goodstadt.john.language.exams.data.strength.ReferenceStrength
import com.goodstadt.john.language.exams.data.strength.ReferenceStrengthLevel
import com.goodstadt.john.language.exams.data.strength.ReferenceStrengthRepository
import com.goodstadt.john.language.exams.managers.AuditEngine
import com.goodstadt.john.language.exams.packages.ReadinessAudit.AuditStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/** One line for the Focus screen: a grammar category at a CEFR level, with its tally. */
data class FocusRow(
    val category: String,
    val level: String,
    val score: CategoryScore
) {
    // True if it's a weakness at all: any wrong OR any admitted "don't know" (correct count ignored).
    val weakness: Int get() = score.incorrect + score.dontKnow
    val total: Int get() = score.correct + score.incorrect + score.dontKnow

    // How well the learner scores in this category, 0f..1f (e.g. 3 of 10 -> 0.3). Lower = weaker.
    // A don't-know counts against you just like a wrong answer. No answers yet -> treated as 1f
    // (nothing to worry about), though such rows are filtered out before ranking anyway.
    val accuracy: Float get() = if (total == 0) 1f else score.correct.toFloat() / total
}

/** What the Focus screen should show. */
sealed interface FocusUiState {
    /** Not assessed yet (baseline not done) -> nudge them to take the audit. */
    data object NotEnoughData : FocusUiState
    /** Assessed, but nothing weak at/below their level. */
    data object AllCaughtUp : FocusUiState
    /** The prioritised weak areas (already capped and sorted). */
    data class Priorities(val rows: List<FocusRow>) : FocusUiState
}

/** Which (category, level) the Focus screen is practising right now - drives the quiz bottom sheet. */
data class PracticeTarget(val category: String, val level: String)

/** A catalogue row paired with the learner's current tally for it (all-zero if never answered). */
data class GrammarCatalogEntry(val row: GrammarRow, val score: CategoryScore)

/**
 * Focus page data. Reads the shared (category, level) tally the Audit/Usage quizzes write into and
 * produces:
 *  - [focusRows]: the priority list = categories at/below the learner's current level that have at
 *    least one incorrect or don't-know. Empty => "not enough data yet" (show the take-the-audit prompt).
 *  - [allRows]: everything, unfiltered, for the debug section at the bottom.
 *  - [auditStats]: drives the prompt's "Verify Part N" button label.
 */
@HiltViewModel
class FocusViewModel @Inject constructor(
    private val auditRepository: ReadinessAuditRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val categoryQuizRepository: CategoryQuizRepository,
    private val contentRepository: ContentRepository,
    private val referenceStrengthRepository: ReferenceStrengthRepository,
    private val vocabQuizRepository: com.goodstadt.john.language.exams.data.repository.VocabQuizRepository,
    private val usageQuizRepository: com.goodstadt.john.language.exams.data.repository.UsageQuizRepository,
    private val dialsProvider: com.goodstadt.john.language.exams.managers.ReadinessDialsProvider
) : ViewModel() {

    /** The (category, level) whose quiz sheet is open, or null when none is. */
    private val _practiceTarget = MutableStateFlow<PracticeTarget?>(null)
    val practiceTarget: StateFlow<PracticeTarget?> = _practiceTarget.asStateFlow()

    /**
     * Coarse strength per REFERENCE area (Pronouns, Adjectives, Prepositions, Sounds Similar, Word Pairs),
     * rolled up from the per-pattern marks the reference quizzes record. Only areas with enough data to
     * rate (not UNTESTED) appear, so an area with no quiz history is simply absent. Empty until the learner
     * has completed a reference quiz. Drives the Focus "Reference areas" section.
     */
    val referenceStrengths: StateFlow<List<ReferenceStrength>> =
        referenceStrengthRepository.strengths
            .map {
                referenceStrengthRepository.topAreas()
                    .filter { s -> s.level != ReferenceStrengthLevel.UNTESTED }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * The whole canonical grammar grid (category × level) for the "all categories" browse list, each
     * row paired with the learner's current tally (0s if never answered). Reactive so the counts
     * update as quizzes are taken. Later this list can be filtered (e.g. weak-only).
     */
    val grammarCatalog: StateFlow<List<GrammarCatalogEntry>> =
        auditRepository.categoryScores
            .map { scores ->
                categoryQuizRepository.grammarCatalog().map { row ->
                    GrammarCatalogEntry(row, scores["${row.category}|${row.level}"] ?: CategoryScore())
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Vocab sections whose most recent go was weak (< 75% correct first-time), weakest first. Reactive so
     * the list updates as section quizzes are taken. Shown on the Focus tab between grammar and reference.
     */
    val weakVocabSections: StateFlow<List<com.goodstadt.john.language.exams.data.repository.VocabQuizRepository.WeakVocabSection>> =
        vocabQuizRepository.dataUpdateEvents
            .onStart { emit(Unit) }
            .map { vocabQuizRepository.weakVocabSections() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Per-category Vocab Quiz strengths for the Focus screen, shown just like the Reference areas. Only
     * WEAK and OK appear - Focus is about what still needs work, so STRONG (not a weakness) and UNTESTED
     * (too little data to bucket) are hidden. Reactive, so it updates as section quizzes are taken.
     */
    val vocabQuizStrengths: StateFlow<List<ReferenceStrength>> =
        vocabQuizRepository.dataUpdateEvents
            .onStart { emit(Unit) }
            .map {
                vocabQuizRepository.categoryStrengths().filter { s ->
                    s.level == ReferenceStrengthLevel.WEAK || s.level == ReferenceStrengthLevel.OK
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Per-quiz Usage Quiz strengths for the Focus screen, shown just like the Reference and Vocab-Quiz
     * areas. Only WEAK and OK appear (Strong isn't a weakness, Untested has too little data). Reactive, so
     * it updates as usage quizzes are completed.
     */
    val usageQuizStrengths: StateFlow<List<ReferenceStrength>> =
        usageQuizRepository.dataUpdateEvents
            .onStart { emit(Unit) }
            .map {
                usageQuizRepository.usageQuizStrengths().filter { s ->
                    s.level == ReferenceStrengthLevel.WEAK || s.level == ReferenceStrengthLevel.OK
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Ticks now and every 30 s while the screen is shown, so a quiz becomes "ready" when the day rolls over
     *  (DEBUG "days" are 30 s). Mirrors the iOS TimelineView(.periodic(by: 30)). */
    private val readyTicker = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(READY_REFRESH_MS)
        }
    }

    /** Usage quizzes "↻ ready" for today's perfect go (1-2 perfect days, not mastered, none today).
     *  Shown above the Weak/OK rows in the Usage Quiz section. */
    val readyUsageQuizzes: StateFlow<List<com.goodstadt.john.language.exams.data.repository.UsageQuizRepository.ReadyUsageQuiz>> =
        combine(usageQuizRepository.dataUpdateEvents.onStart { emit(Unit) }, readyTicker) { _, now ->
            usageQuizRepository.readyAgainQuizzes(now)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Vocab sections "↻ ready" for today's perfect go (same rule). Shown above the Weak/OK rows in the
     *  Vocab Quiz section. */
    val readyVocabSections: StateFlow<List<com.goodstadt.john.language.exams.data.repository.VocabQuizRepository.ReadyVocabSection>> =
        combine(vocabQuizRepository.dataUpdateEvents.onStart { emit(Unit) }, readyTicker) { _, now ->
            vocabQuizRepository.readySections(now)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // The weak vocab section the learner tapped to practise (nil = none). `category` carries the quiz KEY.
    private val _practiceVocabTarget = MutableStateFlow<PracticeTarget?>(null)
    val practiceVocabTarget: StateFlow<PracticeTarget?> = _practiceVocabTarget.asStateFlow()

    /** Launch the section quiz for a weak vocab row (title carries the language-independent quiz key). */
    fun practiceVocab(section: com.goodstadt.john.language.exams.data.repository.VocabQuizRepository.WeakVocabSection) {
        _practiceVocabTarget.value = PracticeTarget(section.title, section.level)
    }

    /** Launch the vocab quiz for a tapped "Vocab Quiz" strength row. Its areaId is "$level|$category" and
     *  the category part is the language-independent quiz key (as stored by recordCategoryAttempt). */
    fun practiceVocabStrength(area: ReferenceStrength) {
        val parts = area.areaId.split("|", limit = 2)
        val level = parts.getOrElse(0) { "" }
        val category = parts.getOrElse(1) { area.label }
        _practiceVocabTarget.value = PracticeTarget(category, level)
    }

    /** Launch the vocab quiz for a tapped "↻ Ready" row (same sheet the Weak/OK rows open). */
    fun practiceVocabReady(section: com.goodstadt.john.language.exams.data.repository.VocabQuizRepository.ReadyVocabSection) {
        _practiceVocabTarget.value = PracticeTarget(section.category, section.level)
    }

    fun dismissVocabPractice() {
        _practiceVocabTarget.value = null
    }

    /** Practice a weak category from the priority list. */
    fun practiceCategory(row: FocusRow) {
        _practiceTarget.value = PracticeTarget(row.category, row.level)
    }

    /** Practice any category from the "all grammar categories" browse list. */
    fun practiceGrammar(row: GrammarRow) {
        _practiceTarget.value = PracticeTarget(row.category, row.level)
    }

    fun dismissPractice() {
        _practiceTarget.value = null
    }

    // --- DEBUG: exercise the new Format7/10 download for a grammar sheet (result cached, not shown) ---

    /** Logical Firestore doc name for a grammar row, e.g. A1 "ModalVerbs" -> "GermanA1ModalVerbs". */
    fun grammarLogicalName(row: GrammarRow): String =
        GrammarSheetMapping.normalizeToLogicalName(row.fileKey, row.level)

    // Per-sheet download status (keyed by logical name) shown on the debug rows.
    private val _downloadStatus = MutableStateFlow<Map<String, String>>(emptyMap())
    val downloadStatus: StateFlow<Map<String, String>> = _downloadStatus.asStateFlow()

    fun debugDownloadGrammarSheet(row: GrammarRow) {
        val logicalName = grammarLogicalName(row)
        _downloadStatus.value = _downloadStatus.value + (logicalName to "Downloading…")
        viewModelScope.launch {
            val msg = contentRepository.getFormat7or10Data(logicalName).fold(
                onSuccess = { f ->
                    val qs = f.data.sumOf { it.sections.size }
                    Timber.i("Focus DEBUG: downloaded '$logicalName' -> ${f.data.size} list(s), $qs questions")
                    "OK: ${f.data.size} list(s), $qs q (cached)"
                },
                onFailure = { e ->
                    Timber.e(e, "Focus DEBUG: download '$logicalName' failed")
                    "ERROR: ${e.localizedMessage ?: e.toString()}"
                }
            )
            _downloadStatus.value = _downloadStatus.value + (logicalName to msg)
        }
    }

    val currentLevel: StateFlow<String> = userPreferencesRepository.selectedSkillLevelFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LanguageConfig.defaulSkillLevel)

    val allRows: StateFlow<List<FocusRow>> = auditRepository.categoryScores
        .map { toRows(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val focusState: StateFlow<FocusUiState> =
        combine(
            auditRepository.categoryScores,
            currentLevel,
            auditRepository.auditScores // to know if the baseline (part 1) has been completed
        ) { scores, level, partScores ->
            val ceiling = levelRank(level)
            val prioritised = toRows(scores)
                .filter { it.weakness > 0 && levelRank(it.level) in 1..ceiling }
                // Weakest first: lowest score (e.g. 3/10 above 4/10) at the top. Ties broken by more
                // admitted don't-knows, then more evidence (bigger sample), then name for stability.
                .sortedWith(
                    compareBy<FocusRow> { it.accuracy }
                        .thenByDescending { it.score.dontKnow }
                        .thenByDescending { it.total }
                        .thenBy { it.category }
                )
                .take(MAX_FOCUS_ROWS)

            when {
                prioritised.isNotEmpty() -> FocusUiState.Priorities(prioritised)
                partScores.containsKey(1) -> FocusUiState.AllCaughtUp   // baseline done, nothing weak
                else -> FocusUiState.NotEnoughData                      // not assessed yet
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FocusUiState.NotEnoughData)

    // Comfort-band dials re-anchored to the learner's current level (shared with Progress / Readiness
    // Audit via ReadinessDialsProvider, so all three screens show the same numbers).
    val auditStats: StateFlow<AuditStats> =
        dialsProvider.dials(currentLevel)
            .map { AuditStats(it.confidence, it.readiness) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AuditStats(0, 0))

    val auditVersion: StateFlow<Int> = auditRepository.auditVersion
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    private fun toRows(scores: Map<String, CategoryScore>): List<FocusRow> =
        scores.entries
            .map { (key, score) ->
                val parts = key.split("|", limit = 2) // keys stored as "Category|Level"
                FocusRow(parts.getOrElse(0) { key }, parts.getOrElse(1) { "" }, score)
            }
            .sortedWith(compareByDescending<FocusRow> { it.weakness }.thenByDescending { it.total })

    companion object {
        /** Never show more than this many priority areas - keep it focused. */
        const val MAX_FOCUS_ROWS = 5

        /** How often the "ready to retake" rows are re-checked. */
        private const val READY_REFRESH_MS = 30_000L

        /** CEFR ordering A1 < A2 < B1 < B2. Unknown levels rank high so they're excluded from focus. */
        fun levelRank(level: String): Int = when (level.trim().uppercase()) {
            "A1" -> 1
            "A2" -> 2
            "B1" -> 3
            "B2" -> 4
            else -> 99
        }
    }
}
