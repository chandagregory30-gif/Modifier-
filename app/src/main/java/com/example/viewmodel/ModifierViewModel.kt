package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioSynthManager
import com.example.audio.WaveformType
import com.example.data.AppDatabase
import com.example.data.CurriculumInitialData
import com.example.data.Lesson
import com.example.data.QuizQuestion
import com.example.data.QuizScore
import com.example.data.MusicTrack
import com.example.audio.MusicPlayerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.net.Uri
import android.content.Context
import android.provider.OpenableColumns
import com.example.data.UserPdf
import com.example.data.GeminiTutorHelper
import com.example.data.ChatMessage
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

class ModifierViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val lessonDao = db.lessonDao()
    private val quizDao = db.quizDao()
    private val userPdfDao = db.userPdfDao()

    // ------------------------------------------
    // Database State Streams
    // ------------------------------------------
    val allLessons: StateFlow<List<Lesson>> = lessonDao.getAllLessons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedLessons: StateFlow<List<Lesson>> = lessonDao.getBookmarkedLessons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val featuredLesson: StateFlow<Lesson?> = lessonDao.getFeaturedLesson()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allScores: StateFlow<List<QuizScore>> = quizDao.getAllScores()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ------------------------------------------
    // User Uploaded PDFs and AI Tutor State
    // ------------------------------------------
    val allUserPdfs: StateFlow<List<UserPdf>> = userPdfDao.getAllPdfs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPdf = MutableStateFlow<UserPdf?>(null)
    val selectedPdf: StateFlow<UserPdf?> = _selectedPdf

    private val _isGeneratingKeyPoints = MutableStateFlow(false)
    val isGeneratingKeyPoints: StateFlow<Boolean> = _isGeneratingKeyPoints

    private val _isGeneratingQuiz = MutableStateFlow(false)
    val isGeneratingQuiz: StateFlow<Boolean> = _isGeneratingQuiz

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages

    private val _isSendingChat = MutableStateFlow(false)
    val isSendingChat: StateFlow<Boolean> = _isSendingChat

    private val _pdfQuizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val pdfQuizQuestions: StateFlow<List<QuizQuestion>> = _pdfQuizQuestions

    private val _currentPdfQuestionIndex = MutableStateFlow(0)
    val currentPdfQuestionIndex: StateFlow<Int> = _currentPdfQuestionIndex

    private val _selectedPdfOption = MutableStateFlow<Int?>(null)
    val selectedPdfOption: StateFlow<Int?> = _selectedPdfOption

    private val _isPdfAnswerSubmitted = MutableStateFlow(false)
    val isPdfAnswerSubmitted: StateFlow<Boolean> = _isPdfAnswerSubmitted

    private val _pdfQuizScoreValue = MutableStateFlow(0)
    val pdfQuizScoreValue: StateFlow<Int> = _pdfQuizScoreValue

    private val _isPdfQuizFinished = MutableStateFlow(false)
    val isPdfQuizFinished: StateFlow<Boolean> = _isPdfQuizFinished

    // ------------------------------------------
    // Music Player and Local Library States
    // ------------------------------------------
    private val musicTrackDao = db.musicTrackDao()
    val allSongs: StateFlow<List<MusicTrack>> = musicTrackDao.getAllSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isMusicPlayerEnabled = MutableStateFlow(true) // Music Player Switch

    val isMusicPlaying: StateFlow<Boolean> = MusicPlayerManager.isPlaying
    val currentMusicTrack: StateFlow<MusicTrack?> = MusicPlayerManager.currentTrack
    val musicTrackTitle: StateFlow<String> = MusicPlayerManager.trackTitle
    val musicPlayProgress: StateFlow<Float> = MusicPlayerManager.progress

    // ------------------------------------------
    // UI Filters and State
    // ------------------------------------------
    val selectedSubject = MutableStateFlow("All") // "All", "Music", "Biology", "Civics"
    val selectedGrade = MutableStateFlow("All")   // "All", "Grade 10", "Grade 11", "Grade 12"
    val searchQuery = MutableStateFlow("")

    // Filtered Lessons
    val filteredLessons: StateFlow<List<Lesson>> = combine(
        allLessons,
        selectedSubject,
        selectedGrade,
        searchQuery
    ) { lessons, subject, grade, query ->
        lessons.filter { lesson ->
            val matchesSubject = (subject == "All" || lesson.subject.equals(subject, ignoreCase = true))
            val matchesGrade = (grade == "All" || lesson.grade.equals(grade, ignoreCase = true))
            val matchesSearch = (query.isEmpty() || 
                    lesson.title.contains(query, ignoreCase = true) || 
                    lesson.content.contains(query, ignoreCase = true) ||
                    lesson.description.contains(query, ignoreCase = true))
            matchesSubject && matchesGrade && matchesSearch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently Active Reading Lesson
    private val _activeReadingLesson = MutableStateFlow<Lesson?>(null)
    val activeReadingLesson: StateFlow<Lesson?> = _activeReadingLesson

    // ------------------------------------------
    // Interactive Quiz State
    // ------------------------------------------
    val quizSubject = MutableStateFlow("Music")
    val quizGrade = MutableStateFlow("Grade 10")

    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex

    private val _selectedOption = MutableStateFlow<Int?>(null) // 1, 2, 3, 4
    val selectedOption: StateFlow<Int?> = _selectedOption

    private val _isAnswerSubmitted = MutableStateFlow(false)
    val isAnswerSubmitted: StateFlow<Boolean> = _isAnswerSubmitted

    private val _quizScoreValue = MutableStateFlow(0)
    val quizScoreValue: StateFlow<Int> = _quizScoreValue

    private val _isQuizFinished = MutableStateFlow(false)
    val isQuizFinished: StateFlow<Boolean> = _isQuizFinished

    // ------------------------------------------
    // Audio Synth Flow Forwarding
    // ------------------------------------------
    val isSynthPlaying = AudioSynthManager.isPlaying
    val currentSynthNoteName = AudioSynthManager.currentNoteName
    val currentSynthFrequency = AudioSynthManager.currentFrequency
    val activeWaveformType = AudioSynthManager.activeWaveform
    val synthTempoMultiplier = AudioSynthManager.tempoMultiplier
    val currentSynthTrackTitle = AudioSynthManager.currentTrackTitle
    val synthPlayProgress = AudioSynthManager.playProgress

    init {
        // Prepopulate database if empty on launch
        viewModelScope.launch {
            val existingLessons = allLessons.first()
            if (existingLessons.isEmpty()) {
                lessonDao.insertLessons(CurriculumInitialData.getPrepopulatedLessons())
                quizDao.insertQuestions(CurriculumInitialData.getPrepopulatedQuestions())
                
                // Select featured lesson as starting lesson
                _activeReadingLesson.value = CurriculumInitialData.getPrepopulatedLessons().first()
            } else {
                _activeReadingLesson.value = existingLessons.firstOrNull { it.isFeatured } ?: existingLessons.firstOrNull()
            }
            // Load default quiz questions
            loadQuizQuestions("Music", "Grade 10")

            // Automatically pre-populate default songs so they are already there
            try {
                // Read from database directly to verify
                val existingSongs = musicTrackDao.getAllSongs().first()
                if (existingSongs.isEmpty()) {
                    syncDefaultSongsInternal()
                }
            } catch (e: Exception) {
                // fallback
                syncDefaultSongsInternal()
            }
        }
    }

    // ------------------------------------------
    // Lesson Action Operations
    // ------------------------------------------
    fun selectLesson(lesson: Lesson) {
        _activeReadingLesson.value = lesson
        // Mark as completed
        if (!lesson.isCompleted) {
            viewModelScope.launch {
                lessonDao.updateLesson(lesson.copy(isCompleted = true))
            }
        }
    }

    fun toggleBookmark(lesson: Lesson) {
        viewModelScope.launch {
            val updated = lesson.copy(isBookmarked = !lesson.isBookmarked)
            lessonDao.updateLesson(updated)
            // Sync with current reading screen state if active
            if (_activeReadingLesson.value?.id == lesson.id) {
                _activeReadingLesson.value = updated
            }
        }
    }

    fun toggleLessonCompletion(lesson: Lesson) {
        viewModelScope.launch {
            val updated = lesson.copy(isCompleted = !lesson.isCompleted)
            lessonDao.updateLesson(updated)
            // Sync with current reading screen state if active
            if (_activeReadingLesson.value?.id == lesson.id) {
                _activeReadingLesson.value = updated
            }
        }
    }

    // ------------------------------------------
    // Audio & Integrated Music Player Operations
    // ------------------------------------------
    private suspend fun syncDefaultSongsInternal() {
        val defaultTracks = listOf(
            MusicTrack(title = "Zambian Kalindula Bass-line", artist = "Traditional Kalindula", duration = "2:15", sourcePath = "synth:kalindula_beat", isSynced = true),
            MusicTrack(title = "J.S. Bach - Minuet in G", artist = "Classical Period", duration = "1:40", sourcePath = "synth:bach_minuet", isSynced = true),
            MusicTrack(title = "C Major Pitch Scale", artist = "Ear Training", duration = "1:15", sourcePath = "synth:classical_scale", isSynced = true),
            MusicTrack(title = "1970s Zamrock Psychedelic Loop", artist = "Zamrock Legend", duration = "2:30", sourcePath = "synth:zamrock_groove", isSynced = true),
            MusicTrack(title = "Ambient Study Harmonics", artist = "Concentration Backdrop", duration = "3:00", sourcePath = "synth:study_harmonics", isSynced = true)
        )
        musicTrackDao.insertSongs(defaultTracks)
    }

    fun syncDefaultSongs() {
        viewModelScope.launch {
            syncDefaultSongsInternal()
        }
    }

    fun importMusicTrack(uri: Uri, context: Context) {
        viewModelScope.launch {
            val resolver = context.contentResolver
            var trackName = "Imported Track ${System.currentTimeMillis()}"
            var durationStr = "3:00"

            if (uri.scheme == "content") {
                resolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            val rawName = cursor.getString(nameIndex)
                            // Strip file extensions like .mp3 or .wav
                            trackName = rawName.substringBeforeLast(".")
                        }
                    }
                }
            }

            val importedTrack = MusicTrack(
                title = trackName,
                artist = "Local Device File",
                duration = durationStr,
                sourcePath = uri.toString(),
                isSynced = false
            )
            musicTrackDao.insertSong(importedTrack)
        }
    }

    fun deleteSong(songId: Int) {
        viewModelScope.launch {
            musicTrackDao.deleteSongById(songId)
        }
    }

    fun playMusicTrack(context: Context, track: MusicTrack) {
        MusicPlayerManager.playTrack(context, track)
    }

    fun pauseMusic() {
        MusicPlayerManager.pause()
    }

    fun resumeMusic(context: Context) {
        MusicPlayerManager.resume(context)
    }

    fun stopMusic() {
        MusicPlayerManager.stop()
    }

    fun toggleMusicPlayerSwitch(enabled: Boolean) {
        isMusicPlayerEnabled.value = enabled
        if (!enabled) {
            stopMusic()
        }
    }

    fun playLessonAudio(lesson: Lesson) {
        AudioSynthManager.playTrack(lesson.audioFileName)
    }

    fun playTrack(fileName: String) {
        AudioSynthManager.playTrack(fileName)
    }

    fun pauseAudio() {
        AudioSynthManager.pause()
    }

    fun stopAudio() {
        AudioSynthManager.stop()
    }

    fun changeWaveform(type: WaveformType) {
        AudioSynthManager.setWaveform(type)
    }

    fun changeTempo(multiplier: Float) {
        AudioSynthManager.setTempo(multiplier)
    }

    // ------------------------------------------
    // Interactive Quiz Operations
    // ------------------------------------------
    fun loadQuizQuestions(subject: String, grade: String) {
        quizSubject.value = subject
        quizGrade.value = grade
        
        viewModelScope.launch {
            quizDao.getQuestions(subject, grade).collect { questions ->
                _quizQuestions.value = questions
                resetQuiz()
            }
        }
    }

    fun selectQuizOption(option: Int) {
        if (!_isAnswerSubmitted.value) {
            _selectedOption.value = option
        }
    }

    fun submitAnswer() {
        val currentIdx = _currentQuestionIndex.value
        val questions = _quizQuestions.value
        val selectedOpt = _selectedOption.value

        if (currentIdx < questions.size && selectedOpt != null && !_isAnswerSubmitted.value) {
            val question = questions[currentIdx]
            _isAnswerSubmitted.value = true
            if (selectedOpt == question.correctOption) {
                _quizScoreValue.value += 1
            }
        }
    }

    fun nextQuestion() {
        val currentIdx = _currentQuestionIndex.value
        val questions = _quizQuestions.value

        if (currentIdx + 1 < questions.size) {
            _currentQuestionIndex.value = currentIdx + 1
            _selectedOption.value = null
            _isAnswerSubmitted.value = false
        } else {
            // Quiz finished! Save the score
            _isQuizFinished.value = true
            saveQuizScore()
        }
    }

    fun resetQuiz() {
        _currentQuestionIndex.value = 0
        _selectedOption.value = null
        _isAnswerSubmitted.value = false
        _quizScoreValue.value = 0
        _isQuizFinished.value = false
    }

    private fun saveQuizScore() {
        val subject = quizSubject.value
        val grade = quizGrade.value
        val score = _quizScoreValue.value
        val total = _quizQuestions.value.size

        viewModelScope.launch {
            quizDao.saveScore(
                QuizScore(
                    subjectAndGrade = "${subject}_${grade}",
                    subject = subject,
                    grade = grade,
                    highScore = score,
                    totalQuestions = total,
                    lastAttemptTimestamp = System.currentTimeMillis()
                )
            )
        }
    }

    // ------------------------------------------
    // Uploaded PDFs and AI Tutor Operations
    // ------------------------------------------

    fun uploadPdf(uri: Uri, context: Context) {
        viewModelScope.launch {
            val resolver = context.contentResolver
            var fileName = "uploaded_doc_${System.currentTimeMillis()}.pdf"
            var sizeStr = "Unknown Size"

            if (uri.scheme == "content") {
                resolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            fileName = cursor.getString(nameIndex)
                        }
                        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (sizeIndex != -1) {
                            val sizeBytes = cursor.getLong(sizeIndex)
                            val kb = sizeBytes / 1024.0
                            val mb = kb / 1024.0
                            sizeStr = if (mb >= 1.0) {
                                String.format(Locale.US, "%.1f MB", mb)
                            } else {
                                String.format(Locale.US, "%.0f KB", kb)
                            }
                        }
                    }
                }
            }

            val localFile = File(context.filesDir, "user_pdf_${System.currentTimeMillis()}_$fileName")
            try {
                resolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(localFile).use { output ->
                        input.copyTo(output)
                    }
                }

                val newPdf = UserPdf(
                    title = fileName.removeSuffix(".pdf"),
                    uriString = uri.toString(),
                    localFilePath = localFile.absolutePath,
                    dateAdded = System.currentTimeMillis(),
                    fileSize = sizeStr
                )

                val id = userPdfDao.insertPdf(newPdf)
                val insertedPdf = newPdf.copy(id = id.toInt())
                selectPdf(insertedPdf)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun selectPdf(pdf: UserPdf?) {
        _selectedPdf.value = pdf
        _pdfQuizQuestions.value = emptyList()
        _isPdfQuizFinished.value = false
        resetPdfQuiz()

        if (pdf != null) {
            _chatMessages.value = listOf(
                ChatMessage(
                    text = "Hello! I am your AI Music and Curriculum Study Tutor. I see you've selected your study document: **${pdf.title}** (${pdf.fileSize}).\n\nI can help you read key points, generate practice questions, or answer any specific questions you have. What would you like to study first?",
                    isUser = false
                )
            )
        } else {
            _chatMessages.value = emptyList()
        }
    }

    fun deletePdf(pdf: UserPdf) {
        viewModelScope.launch {
            try {
                val file = File(pdf.localFilePath)
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            userPdfDao.deletePdfById(pdf.id)
            if (_selectedPdf.value?.id == pdf.id) {
                selectPdf(null)
            }
        }
    }

    fun generatePdfKeyPoints(pdf: UserPdf) {
        if (_isGeneratingKeyPoints.value) return
        _isGeneratingKeyPoints.value = true

        viewModelScope.launch {
            val file = File(pdf.localFilePath)
            if (file.exists()) {
                val points = GeminiTutorHelper.generateKeyPoints(file)
                if (points != null) {
                    val updatedPdf = pdf.copy(keyPoints = points)
                    userPdfDao.updatePdf(updatedPdf)
                    if (_selectedPdf.value?.id == pdf.id) {
                        _selectedPdf.value = updatedPdf
                    }
                } else {
                    _chatMessages.value = _chatMessages.value + ChatMessage(
                        text = "I failed to analyze this PDF study document. Please make sure your network is connected and your GEMINI_API_KEY is configured in your AI Studio Secrets panel.",
                        isUser = false
                    )
                }
            }
            _isGeneratingKeyPoints.value = false
        }
    }

    fun generatePdfQuiz(pdf: UserPdf) {
        if (_isGeneratingQuiz.value) return
        _isGeneratingQuiz.value = true

        viewModelScope.launch {
            val file = File(pdf.localFilePath)
            if (file.exists()) {
                val quizJson = GeminiTutorHelper.generateQuiz(file)
                if (quizJson != null) {
                    val updatedPdf = pdf.copy(quizQuestionsJson = quizJson)
                    userPdfDao.updatePdf(updatedPdf)
                    if (_selectedPdf.value?.id == pdf.id) {
                        _selectedPdf.value = updatedPdf
                        startPdfQuiz(updatedPdf)
                    }
                } else {
                    _chatMessages.value = _chatMessages.value + ChatMessage(
                        text = "I was unable to generate exam questions for this PDF. Please check your network and your GEMINI_API_KEY.",
                        isUser = false
                    )
                }
            }
            _isGeneratingQuiz.value = false
        }
    }

    fun startPdfQuiz(pdf: UserPdf) {
        val jsonStr = pdf.quizQuestionsJson
        if (!jsonStr.isNullOrEmpty()) {
            val questions = parseQuizQuestions(jsonStr)
            _pdfQuizQuestions.value = questions
            resetPdfQuiz()
        }
    }

    private fun parseQuizQuestions(jsonStr: String): List<QuizQuestion> {
        val list = mutableListOf<QuizQuestion>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    QuizQuestion(
                        id = i,
                        subject = "Uploaded PDF Exam",
                        grade = "AI Generated",
                        question = obj.optString("question", "No question text"),
                        optionA = obj.optString("optionA", "A"),
                        optionB = obj.optString("optionB", "B"),
                        optionC = obj.optString("optionC", "C"),
                        optionD = obj.optString("optionD", "D"),
                        correctOption = obj.optInt("correctOption", 1),
                        explanation = obj.optString("explanation", "Review the study guide.")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun selectPdfQuizOption(option: Int) {
        if (!_isPdfAnswerSubmitted.value) {
            _selectedPdfOption.value = option
        }
    }

    fun submitPdfAnswer() {
        val currentIdx = _currentPdfQuestionIndex.value
        val questions = _pdfQuizQuestions.value
        val selectedOpt = _selectedPdfOption.value

        if (currentIdx < questions.size && selectedOpt != null && !_isPdfAnswerSubmitted.value) {
            val question = questions[currentIdx]
            _isPdfAnswerSubmitted.value = true
            if (selectedOpt == question.correctOption) {
                _pdfQuizScoreValue.value += 1
            }
        }
    }

    fun nextPdfQuestion() {
        val currentIdx = _currentPdfQuestionIndex.value
        val questions = _pdfQuizQuestions.value

        if (currentIdx + 1 < questions.size) {
            _currentPdfQuestionIndex.value = currentIdx + 1
            _selectedPdfOption.value = null
            _isPdfAnswerSubmitted.value = false
        } else {
            _isPdfQuizFinished.value = true
        }
    }

    fun resetPdfQuiz() {
        _currentPdfQuestionIndex.value = 0
        _selectedPdfOption.value = null
        _isPdfAnswerSubmitted.value = false
        _pdfQuizScoreValue.value = 0
        _isPdfQuizFinished.value = false
    }

    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty() || _isSendingChat.value) return

        val userMsg = ChatMessage(text = text, isUser = true)
        val currentHistory = _chatMessages.value
        _chatMessages.value = currentHistory + userMsg
        _isSendingChat.value = true

        viewModelScope.launch {
            val selected = _selectedPdf.value
            val file = selected?.let { File(it.localFilePath) }
            val response = GeminiTutorHelper.chatWithTutor(
                pdfFile = if (file?.exists() == true) file else null,
                history = currentHistory,
                message = text
            )

            val tutorMsg = ChatMessage(
                text = response ?: "I had a temporary connection issue. Please verify that your GEMINI_API_KEY is active and valid in the AI Studio Secrets panel.",
                isUser = false
            )
            _chatMessages.value = _chatMessages.value + tutorMsg
            _isSendingChat.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        AudioSynthManager.stop()
    }
}
