package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.example.data.MusicTrack
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.WaveformType
import com.example.data.Lesson
import com.example.data.QuizQuestion
import com.example.data.QuizScore
import com.example.ui.theme.DarkListeningCard
import com.example.ui.theme.DarkPurple
import com.example.ui.theme.EditorialBackground
import com.example.ui.theme.LightAccent
import com.example.ui.theme.LightPurpleContainer
import com.example.ui.theme.MediumPurpleLavender
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.SlateGray
import com.example.ui.theme.TextDark
import com.example.ui.theme.White
import com.example.viewmodel.ModifierViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppContent()
                }
            }
        }
    }
}

@Composable
fun MainAppContent() {
    val viewModel: ModifierViewModel = viewModel()
    
    // UI Navigation screens
    var currentTab by remember { mutableStateOf("home") } // "home", "audio", "practice", "saved", "tutor"
    
    // Detail screen override for active reading lesson
    var showDetailView by remember { mutableStateOf(false) }

    val activeLesson by viewModel.activeReadingLesson.collectAsState()
    val isPlaying by viewModel.isSynthPlaying.collectAsState()
    val playProgress by viewModel.synthPlayProgress.collectAsState()
    val activeTrackTitle by viewModel.currentSynthTrackTitle.collectAsState()
    
    val isMusicPlaying by viewModel.isMusicPlaying.collectAsState()
    val musicPlayProgress by viewModel.musicPlayProgress.collectAsState()
    val musicTrackTitle by viewModel.musicTrackTitle.collectAsState()
    val isMusicPlayerEnabled by viewModel.isMusicPlayerEnabled.collectAsState()
    
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = EditorialBackground,
        bottomBar = {
            if (!isTablet) {
                EditorialBottomNavigation(
                    currentTab = currentTab,
                    onTabSelected = {
                        currentTab = it
                        showDetailView = false // Return to main lists
                    }
                )
            }
        }
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Adaptive design side rails for tablets
            if (isTablet) {
                TabletNavigationRail(
                    currentTab = currentTab,
                    onTabSelected = {
                        currentTab = it
                        showDetailView = false
                    }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
            ) {
                // Editorial Header (Logo + Brand + Subtext)
                EditorialHeader()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    if (isTablet) {
                        // Master-Detail canonical layout for tablets
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .fillMaxHeight()
                                    .border(width = 1.dp, color = OutlineBorder)
                            ) {
                                when (currentTab) {
                                    "home" -> HomeScreenContent(
                                        viewModel = viewModel,
                                        onLessonClick = {
                                            viewModel.selectLesson(it)
                                        },
                                        onQuizModuleClick = { subject, grade ->
                                            viewModel.loadQuizQuestions(subject, grade)
                                            currentTab = "practice"
                                        }
                                    )
                                    "audio" -> AudioTabContent(viewModel = viewModel)
                                    "practice" -> PracticeTabContent(viewModel = viewModel)
                                    "saved" -> SavedTabContent(
                                        viewModel = viewModel,
                                        onLessonClick = {
                                            viewModel.selectLesson(it)
                                        }
                                    )
                                    "tutor" -> TutorTabContent(viewModel = viewModel)
                                }
                            }
                            
                            Box(
                                modifier = Modifier
                                    .weight(1.4f)
                                    .fillMaxHeight()
                            ) {
                                activeLesson?.let { lesson ->
                                    LessonDetailContent(
                                        lesson = lesson,
                                        viewModel = viewModel,
                                        onBackClick = {} // Implicit detail layout on tablet
                                    )
                                } ?: Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Select a curriculum lesson to read and listen.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = SlateGray,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        // Handheld layout: list-to-detail navigation overlay
                        if (showDetailView && activeLesson != null) {
                            LessonDetailContent(
                                lesson = activeLesson!!,
                                viewModel = viewModel,
                                onBackClick = { showDetailView = false }
                            )
                        } else {
                            when (currentTab) {
                                "home" -> HomeScreenContent(
                                    viewModel = viewModel,
                                    onLessonClick = {
                                        viewModel.selectLesson(it)
                                        showDetailView = true
                                    },
                                    onQuizModuleClick = { subject, grade ->
                                        viewModel.loadQuizQuestions(subject, grade)
                                        currentTab = "practice"
                                    }
                                )
                                "audio" -> AudioTabContent(viewModel = viewModel)
                                "practice" -> PracticeTabContent(viewModel = viewModel)
                                "saved" -> SavedTabContent(
                                    viewModel = viewModel,
                                    onLessonClick = {
                                        viewModel.selectLesson(it)
                                        showDetailView = true
                                    }
                                )
                                "tutor" -> TutorTabContent(viewModel = viewModel)
                            }
                        }
                    }
                }

                // Small background playing bar at bottom (active across all screens except dedicated audio tab)
                if (isMusicPlayerEnabled && isMusicPlaying && currentTab != "audio" && !showDetailView) {
                    MiniAudioPlaybar(
                        trackTitle = musicTrackTitle,
                        progress = musicPlayProgress,
                        isPlaying = isMusicPlaying,
                        viewModel = viewModel,
                        onBarClick = {
                            currentTab = "audio"
                        }
                    )
                }
            }
        }
    }
}

// ==========================================
// COMPONENT: Header & Navigation
// ==========================================

@Composable
fun EditorialHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MODIFIER",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    color = PrimaryPurple
                ),
                modifier = Modifier.testTag("app_title")
            )
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = SlateGray,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                // Profile Circle (Editorial Design)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(LightPurpleContainer)
                        .border(1.dp, PrimaryPurple.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "KM",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPurple
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Zambian Secondary School Music & Curriculum Hub",
            fontSize = 10.sp,
            color = SlateGray,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(OutlineBorder.copy(alpha = 0.4f))
        )
    }
}

@Composable
fun EditorialBottomNavigation(
    currentTab: String,
    onTabSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .border(width = 1.dp, color = OutlineBorder.copy(alpha = 0.3f), shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        color = MediumPurpleLavender,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                Triple("home", "Home", Icons.Default.Home),
                Triple("audio", "Audio Lab", Icons.Default.Headphones),
                Triple("practice", "Practice", Icons.Default.Quiz),
                Triple("saved", "Saved", Icons.Default.Bookmark),
                Triple("tutor", "AI Tutor", Icons.Default.MenuBook)
            )

            tabs.forEach { (tabId, label, icon) ->
                val selected = currentTab == tabId
                val animBgColor by animateColorAsState(
                    targetValue = if (selected) LightPurpleContainer else Color.Transparent,
                    animationSpec = tween(300)
                )

                Column(
                    modifier = Modifier
                        .testTag("nav_$tabId")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onTabSelected(tabId) }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(animBgColor)
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) DarkPurple else SlateGray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) DarkPurple else SlateGray
                    )
                }
            }
        }
    }
}

@Composable
fun TabletNavigationRail(
    currentTab: String,
    onTabSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .width(96.dp)
            .fillMaxHeight(),
        color = MediumPurpleLavender,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            val tabs = listOf(
                Triple("home", "Home", Icons.Default.Home),
                Triple("audio", "Audio", Icons.Default.Headphones),
                Triple("practice", "Practice", Icons.Default.Quiz),
                Triple("saved", "Saved", Icons.Default.Bookmark),
                Triple("tutor", "AI Tutor", Icons.Default.MenuBook)
            )

            tabs.forEach { (tabId, label, icon) ->
                val selected = currentTab == tabId
                val animBgColor by animateColorAsState(
                    targetValue = if (selected) LightPurpleContainer else Color.Transparent
                )

                Column(
                    modifier = Modifier
                        .testTag("nav_rail_$tabId")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onTabSelected(tabId) }
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(animBgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) DarkPurple else SlateGray,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) DarkPurple else SlateGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ==========================================
// COMPONENT: Home Screen Content
// ==========================================

@Composable
fun HomeScreenContent(
    viewModel: ModifierViewModel,
    onLessonClick: (Lesson) -> Unit,
    onQuizModuleClick: (String, String) -> Unit
) {
    val featured by viewModel.featuredLesson.collectAsState()
    val filteredLessons by viewModel.filteredLessons.collectAsState()
    val selectedSubject by viewModel.selectedSubject.collectAsState()
    val selectedGrade by viewModel.selectedGrade.collectAsState()
    val query by viewModel.searchQuery.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Featured Lesson Section (The "Editorial Poster" layout)
        featured?.let { lesson ->
            item {
                FeaturedLessonPoster(
                    lesson = lesson,
                    onReadClick = { onLessonClick(lesson) },
                    onListenClick = { viewModel.playLessonAudio(lesson) }
                )
            }
        }

        // 1.5 Academic Progress Tracker (Visual Progress Logs)
        item {
            AcademicProgressTracker(
                viewModel = viewModel,
                onLessonClick = onLessonClick,
                onQuizModuleClick = onQuizModuleClick
            )
        }

        // 2. Search & Curriculum Filtering Panel
        item {
            CurriculumFilterPanel(
                query = query,
                onQueryChange = { viewModel.searchQuery.value = it },
                selectedSubject = selectedSubject,
                onSubjectSelect = { viewModel.selectedSubject.value = it },
                selectedGrade = selectedGrade,
                onGradeSelect = { viewModel.selectedGrade.value = it }
            )
        }

        // 3. Lessons Headers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Curriculum Library",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )
                Text(
                    text = "${filteredLessons.size} lessons found",
                    fontSize = 11.sp,
                    color = SlateGray,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // 4. Lessons Grid/List Items
        if (filteredLessons.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No study materials match your search filters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(filteredLessons) { lesson ->
                LessonCardItem(
                    lesson = lesson,
                    onCardClick = { onLessonClick(lesson) },
                    onBookmarkToggle = { viewModel.toggleBookmark(lesson) }
                )
            }
        }
        
        // Add padding at the bottom of lists for smooth scrolling
        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun FeaturedLessonPoster(
    lesson: Lesson,
    onReadClick: () -> Unit,
    onListenClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("featured_lesson_card")
            .padding(top = 8.dp),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = LightPurpleContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(DarkPurple)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "FEATURED STUDY",
                        color = LightPurpleContainer,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "${lesson.subject}:",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = DarkPurple
                    )
                )
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.displayMedium.copy(
                        color = DarkPurple,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 34.sp
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "ZAMBIAN CURRICULUM",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPurple.copy(alpha = 0.6f),
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "${lesson.grade} • ${lesson.chapter}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkPurple
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Quick Listen button
                    IconButton(
                        onClick = onListenClick,
                        modifier = Modifier
                            .testTag("featured_listen_button")
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkListeningCard)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = "Listen to synthetic song",
                            tint = LightAccent
                        )
                    }

                    // Read book button
                    IconButton(
                        onClick = onReadClick,
                        modifier = Modifier
                            .testTag("featured_read_button")
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PrimaryPurple)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoStories,
                            contentDescription = "Read lesson",
                            tint = White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CurriculumFilterPanel(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedSubject: String,
    onSubjectSelect: (String) -> Unit,
    selectedGrade: String,
    onGradeSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, OutlineBorder, RoundedCornerShape(20.dp))
            .background(White, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        // Search Input
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_field"),
            placeholder = { Text("Search lessons, topics...", color = SlateGray, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, "Search", tint = SlateGray) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryPurple,
                unfocusedBorderColor = OutlineBorder,
                focusedContainerColor = EditorialBackground.copy(alpha = 0.5f),
                unfocusedContainerColor = EditorialBackground.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(12.dp))

        // Subject Badges Row
        Text(
            text = "SUBJECTS",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = SlateGray,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val subjects = listOf("All", "Music", "Biology", "Civics")
            subjects.forEach { subject ->
                val active = selectedSubject == subject
                Box(
                    modifier = Modifier
                        .testTag("filter_subject_$subject")
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (active) PrimaryPurple else MediumPurpleLavender)
                        .clickable { onSubjectSelect(subject) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = subject,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) White else DarkPurple
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Grade Badges Row
        Text(
            text = "GRADES",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = SlateGray,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val grades = listOf("All", "Grade 10", "Grade 11", "Grade 12")
            grades.forEach { grade ->
                val active = selectedGrade == grade
                Box(
                    modifier = Modifier
                        .testTag("filter_grade_${grade.replace(" ", "_")}")
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (active) DarkListeningCard else EditorialBackground)
                        .border(1.dp, if (active) Color.Transparent else OutlineBorder, RoundedCornerShape(50.dp))
                        .clickable { onGradeSelect(grade) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = grade,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) LightAccent else SlateGray
                    )
                }
            }
        }
    }
}

@Composable
fun LessonCardItem(
    lesson: Lesson,
    onCardClick: () -> Unit,
    onBookmarkToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .testTag("lesson_card_${lesson.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle Icon representing Subject
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MediumPurpleLavender),
                contentAlignment = Alignment.Center
            ) {
                val icon = when (lesson.subject) {
                    "Music" -> Icons.Default.Headphones
                    "Biology" -> Icons.Default.MenuBook
                    else -> Icons.Default.AutoStories
                }
                Icon(
                    imageVector = icon,
                    contentDescription = lesson.subject,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = lesson.grade,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateGray,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(SlateGray)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = lesson.chapter,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateGray
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = lesson.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = lesson.description,
                    fontSize = 11.sp,
                    color = SlateGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Bookmark Toggle
            IconButton(
                onClick = onBookmarkToggle,
                modifier = Modifier.testTag("bookmark_toggle_${lesson.id}")
            ) {
                Icon(
                    imageVector = if (lesson.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (lesson.isBookmarked) PrimaryPurple else SlateGray.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ==========================================
// COMPONENT: Lesson Detail (Read & Listen)
// ==========================================

@Composable
fun LessonDetailContent(
    lesson: Lesson,
    viewModel: ModifierViewModel,
    onBackClick: () -> Unit
) {
    var waveformType by remember { mutableStateOf(WaveformType.SINE) }
    var tempoMultiplier by remember { mutableStateOf(1.0f) }

    val isPlaying by viewModel.isSynthPlaying.collectAsState()
    val playProgress by viewModel.synthPlayProgress.collectAsState()
    val noteName by viewModel.currentSynthNoteName.collectAsState()
    val freq by viewModel.currentSynthFrequency.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("lesson_detail_${lesson.id}")
            .background(EditorialBackground)
            .padding(horizontal = 20.dp)
    ) {
        // Back Button & Actions Row (only in handheld mode, back button exists)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBackClick != {}) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .testTag("detail_back_button")
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MediumPurpleLavender)
                    ) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = DarkPurple)
                    }
                } else {
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = { viewModel.toggleBookmark(lesson) },
                        modifier = Modifier.testTag("detail_bookmark_toggle")
                    ) {
                        Icon(
                            imageVector = if (lesson.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // Heading & Meta
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(LightPurpleContainer)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = lesson.subject,
                            color = DarkPurple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${lesson.grade} • ${lesson.chapter}",
                        color = SlateGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = TextDark,
                        lineHeight = 36.sp
                    ),
                    modifier = Modifier.testTag("detail_title")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Estimated Study Time: ${lesson.duration} mins",
                    fontSize = 11.sp,
                    color = SlateGray,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(OutlineBorder)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // INTEGRATED SOUND SYNTHESIZER PANEL (Timbre Learning Lab)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TIMBRE STUDY LAB",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (isPlaying) "Playing Synth Guide" else "Synth Audio Player",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TextDark
                            )
                        }

                        // Play/Stop Action buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = {
                                    if (isPlaying) {
                                        viewModel.pauseAudio()
                                    } else {
                                        viewModel.playLessonAudio(lesson)
                                    }
                                },
                                modifier = Modifier
                                    .testTag("detail_play_btn")
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryPurple)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play synth guide",
                                    tint = White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(
                                onClick = { viewModel.stopAudio() },
                                modifier = Modifier
                                    .testTag("detail_stop_btn")
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(DarkListeningCard)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = "Stop synth guide",
                                    tint = LightAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Waveform Visualizer
                    TimbreWaveformVisualizer(
                        frequency = freq,
                        waveformType = waveformType,
                        isPlaying = isPlaying,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MediumPurpleLavender.copy(alpha = 0.5f))
                            .border(1.dp, OutlineBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tone Pitch: ${if (isPlaying && freq > 0) String.format(Locale.getDefault(), "%.1f", freq) + " Hz" else "0.0 Hz"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlateGray
                        )
                        Text(
                            text = "Pitch Degree: $noteName",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlateGray
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Interactive Timbre Modifier (Waveforms)
                    Text(
                        text = "MODIFY TIMBRE WAVE (Grade 10 Syllabus Topic):",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateGray,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val waves = listOf(
                            WaveformType.SINE to "Sine",
                            WaveformType.SQUARE to "Square",
                            WaveformType.TRIANGLE to "Triangle",
                            WaveformType.SAWTOOTH to "Saw"
                        )
                        waves.forEach { (type, name) ->
                            val active = waveformType == type
                            Box(
                                modifier = Modifier
                                    .testTag("detail_wave_$name")
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) DarkListeningCard else MediumPurpleLavender)
                                    .clickable {
                                        waveformType = type
                                        viewModel.changeWaveform(type)
                                    }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = name,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) LightAccent else DarkPurple
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tempo speed multiplier slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tempo:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlateGray,
                            modifier = Modifier.width(48.dp)
                        )
                        Slider(
                            value = tempoMultiplier,
                            onValueChange = {
                                tempoMultiplier = it
                                viewModel.changeTempo(it)
                            },
                            valueRange = 0.5f..2.0f,
                            steps = 3,
                            modifier = Modifier
                                .weight(1f)
                                .height(20.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = PrimaryPurple,
                                activeTrackColor = PrimaryPurple,
                                inactiveTrackColor = OutlineBorder
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${String.format(Locale.getDefault(), "%.1f", tempoMultiplier)}x",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            modifier = Modifier.width(32.dp)
                        )
                    }
                }
            }
        }

        // Lesson Body Text
        item {
            Text(
                text = lesson.content,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = TextDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 40.dp)
            )
        }
    }
}

// ==========================================
// COMPONENT: Audio Tab (Listening Lab)
// ==========================================

@Composable
fun AudioTabContent(viewModel: ModifierViewModel) {
    val isPlaying by viewModel.isSynthPlaying.collectAsState()
    val noteName by viewModel.currentSynthNoteName.collectAsState()
    val freq by viewModel.currentSynthFrequency.collectAsState()
    val waveform by viewModel.activeWaveformType.collectAsState()
    val tempo by viewModel.synthTempoMultiplier.collectAsState()
    val progress by viewModel.synthPlayProgress.collectAsState()
    val trackTitle by viewModel.currentSynthTrackTitle.collectAsState()

    var sliderTempo by remember { mutableStateOf(tempo) }
    var activeSubTab by remember { mutableStateOf("library") } // "library" vs "synth"

    // Library states
    val allSongs by viewModel.allSongs.collectAsState()
    val isMusicPlaying by viewModel.isMusicPlaying.collectAsState()
    val musicPlayProgress by viewModel.musicPlayProgress.collectAsState()
    val musicTrackTitle by viewModel.musicTrackTitle.collectAsState()
    val currentMusicTrack by viewModel.currentMusicTrack.collectAsState()
    val isMusicPlayerEnabled by viewModel.isMusicPlayerEnabled.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            viewModel.importMusicTrack(it, context)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Zambian Audio & Listening Lab",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            )
            Text(
                text = "Explore synthetic waveforms or import and play real background tracks during your study sessions.",
                fontSize = 11.sp,
                color = SlateGray,
                lineHeight = 16.sp
            )
        }

        // Sub-Tab Segmented Selector
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("audio_sub_tabs")
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, OutlineBorder, RoundedCornerShape(12.dp)),
                color = White,
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // My Music Library Tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sub_tab_library")
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeSubTab == "library") LightPurpleContainer else Color.Transparent)
                            .clickable { activeSubTab = "library" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = if (activeSubTab == "library") PrimaryPurple else SlateGray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "My Library",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeSubTab == "library") PrimaryPurple else TextDark
                            )
                        }
                    }

                    // Sound Synth Lab Tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sub_tab_synth")
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeSubTab == "synth") LightPurpleContainer else Color.Transparent)
                            .clickable { activeSubTab = "synth" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = if (activeSubTab == "synth") PrimaryPurple else SlateGray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Synth Lab",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeSubTab == "synth") PrimaryPurple else TextDark
                            )
                        }
                    }
                }
            }
        }

        if (activeSubTab == "synth") {
            // ==========================================
            // SUB-TAB: SOUND SYNTHESIS LAB
            // ==========================================
            
            // 1. Core Synthesis Control Poster (Dark Theme Editorial Card)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("audio_lab_card"),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkListeningCard)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "NOW GENERATING",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LightAccent,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = trackTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = White,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = "Visualizer logo",
                                tint = LightAccent,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // LIVE OSCILLOSCOPE VISUALIZER
                        TimbreWaveformVisualizer(
                            frequency = freq,
                            waveformType = waveform,
                            isPlaying = isPlaying,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF13101E))
                                .border(1.dp, Color(0xFF2C273E), RoundedCornerShape(16.dp))
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "CURRENT PITCH", fontSize = 9.sp, color = LightAccent.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (isPlaying && freq > 0) String.format(Locale.getDefault(), "%.1f", freq) + " Hz" else "0.0 Hz",
                                    style = MaterialTheme.typography.titleLarge.copy(color = White, fontFamily = FontFamily.Monospace, fontSize = 20.sp)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "STAVE NOTE", fontSize = 9.sp, color = LightAccent.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (isPlaying) noteName else "REST",
                                    style = MaterialTheme.typography.titleLarge.copy(color = LightAccent, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Player buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { viewModel.pauseAudio() },
                                modifier = Modifier
                                    .testTag("audio_tab_stop")
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(White.copy(alpha = 0.1f))
                            ) {
                                Icon(Icons.Default.Stop, "Stop", tint = White, modifier = Modifier.size(24.dp))
                            }

                            Spacer(modifier = Modifier.width(20.dp))

                            // Major Play button
                            IconButton(
                                onClick = {
                                    if (isPlaying) {
                                        viewModel.pauseAudio()
                                    } else {
                                        // Play the last active or default study song
                                        viewModel.playLessonAudio(Lesson(audioFileName = "study_harmonics", title = "", subject = "", grade = "", chapter = "", description = "", content = "", duration = ""))
                                    }
                                },
                                modifier = Modifier
                                    .testTag("audio_tab_play_pause")
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryPurple)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. TIMBRE CONFIGURATOR BLOCK (Syllabus Integration)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "TIMBRE WAVE SELECTOR (SELECT TO HEAR INSTRUMENT HARMONICS)",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Timbre is the 'color' of a sound. Different wave shapes produce different harmonic frequencies that mimic physical instruments:",
                            fontSize = 11.sp,
                            color = SlateGray,
                            lineHeight = 15.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Detailed Timbre Buttons with Descriptions
                        val waveforms = listOf(
                            Triple(WaveformType.SINE, "SINE WAVE", "Pure pitch, sounds soft like a flute."),
                            Triple(WaveformType.SQUARE, "SQUARE WAVE", "Hollow, clarinet-like sound with odd harmonics."),
                            Triple(WaveformType.TRIANGLE, "TRIANGLE", "Mellow tone, resembles a sweet recorder flute."),
                            Triple(WaveformType.SAWTOOTH, "SAWTOOTH", "Bright, harsh buzz mimicking brass or synth guitar.")
                        )

                        waveforms.forEach { (type, name, desc) ->
                            val selected = waveform == type
                            Row(
                                modifier = Modifier
                                    .testTag("wave_card_$name")
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) LightPurpleContainer else Color.Transparent)
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) PrimaryPurple else OutlineBorder.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { viewModel.changeWaveform(type) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) PrimaryPurple else SlateGray.copy(alpha = 0.4f))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (selected) DarkPurple else TextDark
                                    )
                                    Text(
                                        text = desc,
                                        fontSize = 10.sp,
                                        color = if (selected) DarkPurple.copy(alpha = 0.8f) else SlateGray
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }

            // 3. CURATED STUDY TUNES SELECTOR
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "CURATED CURRICULUM SONGS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val tracks = listOf(
                            Triple("kalindula_beat", "Zambian Kalindula Bass", "Study bouncy traditional bass-guitar rhythms"),
                            Triple("bach_minuet", "Bach - Minuet in G", "Classical period polyphony"),
                            Triple("zamrock_groove", "Zamrock Psychedelic Loop", "1970s fuzzy rock-funk hybrid"),
                            Triple("classical_scale", "C Major Scale intervals", "Basic pitch ear-training scale"),
                            Triple("study_harmonics", "Study Ambient Harmonics", "Calming sound backdrop for concentration")
                        )

                        tracks.forEach { (fileName, title, subtitle) ->
                            val active = trackTitle.contains(title) || (fileName == "study_harmonics" && trackTitle.contains("Ambient"))
                            Row(
                                modifier = Modifier
                                    .testTag("track_row_$fileName")
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.playTrack(fileName)
                                    }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (active) PrimaryPurple else TextDark
                                    )
                                    Text(text = subtitle, fontSize = 10.sp, color = SlateGray)
                                }

                                Icon(
                                    imageVector = if (active && isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play track",
                                    tint = if (active) PrimaryPurple else SlateGray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(OutlineBorder.copy(alpha = 0.4f))
                            )
                        }
                    }
                }
            }
        } else {
            // ==========================================
            // SUB-TAB: INTEGRATED MUSIC LIBRARY
            // ==========================================
            
            // 1. Music Player Toggle Switch
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("music_switch_card"),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BACKGROUND STUDY MUSIC PLAYER",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Enable background play & show mini bottom playbar",
                                fontSize = 11.sp,
                                color = SlateGray
                            )
                        }
                        Switch(
                            checked = isMusicPlayerEnabled,
                            onCheckedChange = { viewModel.toggleMusicPlayerSwitch(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = White,
                                checkedTrackColor = PrimaryPurple,
                                uncheckedThumbColor = SlateGray,
                                uncheckedTrackColor = OutlineBorder
                            ),
                            modifier = Modifier.testTag("music_player_switch")
                        )
                    }
                }
            }

            // 2. Import & Sync Actions Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("manage_music_card"),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "MANAGE MUSIC LIBRARY",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sinks preloaded syllabus loops, or imports music tracks directly from your local device storage.",
                            fontSize = 11.sp,
                            color = SlateGray,
                            lineHeight = 15.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Import Button
                            Button(
                                onClick = { audioPickerLauncher.launch("audio/*") },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("import_song_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(imageVector = Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(16.dp), tint = White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Import Song", fontSize = 11.sp, color = White, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Sync/Settle Button
                            Button(
                                onClick = { viewModel.syncDefaultSongs() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("sync_songs_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = LightPurpleContainer),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(imageVector = Icons.Default.GraphicEq, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sync Syllabus Tracks", fontSize = 11.sp, color = PrimaryPurple, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Current Unified Player Card
            if (isMusicPlayerEnabled && currentMusicTrack != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("now_playing_status_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkListeningCard)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "NOW PLAYING BACKGROUND TRACK",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LightAccent,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = currentMusicTrack?.title ?: "No Track Selected",
                                        style = MaterialTheme.typography.titleMedium.copy(color = White, fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = currentMusicTrack?.artist ?: "Unknown Source",
                                        fontSize = 11.sp,
                                        color = LightAccent.copy(alpha = 0.8f)
                                    )
                                }

                                Icon(
                                    imageVector = if (currentMusicTrack?.isSynced == true) Icons.Default.GraphicEq else Icons.Default.Headphones,
                                    contentDescription = null,
                                    tint = LightAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Custom Interactive Playback Progress
                            LinearProgressIndicator(
                                progress = { musicPlayProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = LightAccent,
                                trackColor = White.copy(alpha = 0.12f)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Playback Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.stopMusic() },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(White.copy(alpha = 0.1f))
                                        .testTag("library_stop")
                                ) {
                                    Icon(Icons.Default.Stop, "Stop Track", tint = White, modifier = Modifier.size(20.dp))
                                }

                                Spacer(modifier = Modifier.width(20.dp))

                                IconButton(
                                    onClick = {
                                        if (isMusicPlaying) {
                                            viewModel.pauseMusic()
                                        } else {
                                            viewModel.resumeMusic(context)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryPurple)
                                        .testTag("library_play_pause")
                                ) {
                                    Icon(
                                        imageVector = if (isMusicPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Play/Pause Button",
                                        tint = White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Songs Playlist
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("playlist_card"),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "MY LIBRARY PLAYLIST (" + allSongs.size + " SONGS)",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        if (allSongs.isEmpty()) {
                            Text(
                                text = "Your library is empty. Click 'Sync Syllabus Tracks' above to pre-load, or import music from your device storage.",
                                fontSize = 11.sp,
                                color = SlateGray,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            allSongs.forEach { track ->
                                val isActive = currentMusicTrack?.id == track.id
                                val isPlayingThis = isActive && isMusicPlaying

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isActive) LightPurpleContainer else Color.Transparent)
                                        .clickable {
                                            if (isMusicPlayerEnabled) {
                                                viewModel.playMusicTrack(context, track)
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isActive) PrimaryPurple else OutlineBorder.copy(alpha = 0.5f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (track.isSynced) Icons.Default.GraphicEq else Icons.Default.Headphones,
                                                contentDescription = null,
                                                tint = if (isActive) White else SlateGray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = track.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (isActive) PrimaryPurple else TextDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = track.artist + " • " + track.duration,
                                                fontSize = 10.sp,
                                                color = SlateGray
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                if (isMusicPlayerEnabled) {
                                                    if (isActive) {
                                                        if (isMusicPlaying) viewModel.pauseMusic() else viewModel.resumeMusic(context)
                                                    } else {
                                                        viewModel.playMusicTrack(context, track)
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(28.dp).testTag("play_track_" + track.id)
                                        ) {
                                            Icon(
                                                imageVector = if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = "Play track icon",
                                                tint = if (isActive) PrimaryPurple else SlateGray,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        if (!track.isSynced) {
                                            IconButton(
                                                onClick = { viewModel.deleteSong(track.id) },
                                                modifier = Modifier.size(28.dp).testTag("delete_track_" + track.id)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Stop,
                                                    contentDescription = "Delete track",
                                                    tint = Color.Red.copy(alpha = 0.6f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(OutlineBorder.copy(alpha = 0.4f))
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// ==========================================
// COMPONENT: Practice Tab (ECZ Quizzes)
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeTabContent(viewModel: ModifierViewModel) {
    val quizSubject by viewModel.quizSubject.collectAsState()
    val quizGrade by viewModel.quizGrade.collectAsState()
    val questions by viewModel.quizQuestions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedOption by viewModel.selectedOption.collectAsState()
    val isSubmitted by viewModel.isAnswerSubmitted.collectAsState()
    val scoreVal by viewModel.quizScoreValue.collectAsState()
    val isFinished by viewModel.isQuizFinished.collectAsState()
    val scoresList by viewModel.allScores.collectAsState()

    var showSubjectDropdown by remember { mutableStateOf(false) }
    var showGradeDropdown by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Zambian ECZ Practice Hub",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            )
            Text(
                text = "Prepare for examinations council of Zambia (ECZ) Grade 10-12 music and general exams.",
                fontSize = 11.sp,
                color = SlateGray,
                lineHeight = 16.sp
            )
        }

        // Subject and Grade Quiz Selectors
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Subject Dropdown
                ExposedDropdownMenuBox(
                    expanded = showSubjectDropdown,
                    onExpandedChange = { showSubjectDropdown = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = quizSubject,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Subject", fontSize = 10.sp) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showSubjectDropdown) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("quiz_subject_selector"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = OutlineBorder
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = showSubjectDropdown,
                        onDismissRequest = { showSubjectDropdown = false }
                    ) {
                        listOf("Music", "Biology", "Civics").forEach { subj ->
                            DropdownMenuItem(
                                text = { Text(subj, fontSize = 12.sp) },
                                onClick = {
                                    viewModel.loadQuizQuestions(subj, quizGrade)
                                    showSubjectDropdown = false
                                }
                            )
                        }
                    }
                }

                // Grade Dropdown
                ExposedDropdownMenuBox(
                    expanded = showGradeDropdown,
                    onExpandedChange = { showGradeDropdown = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = quizGrade,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Grade", fontSize = 10.sp) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showGradeDropdown) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("quiz_grade_selector"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = OutlineBorder
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = showGradeDropdown,
                        onDismissRequest = { showGradeDropdown = false }
                    ) {
                        listOf("Grade 10", "Grade 11", "Grade 12").forEach { gr ->
                            DropdownMenuItem(
                                text = { Text(gr, fontSize = 12.sp) },
                                onClick = {
                                    viewModel.loadQuizQuestions(quizSubject, gr)
                                    showGradeDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Active Quiz Card
        if (questions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No practice exams found for $quizSubject ($quizGrade).\nSelect another combination.",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            color = SlateGray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else if (isFinished) {
            // QUIZ COMPLETE SCREEN
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_complete_card")
                        .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = LightPurpleContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "EXAM COMPLETED",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Score: $scoreVal / ${questions.size}",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                color = DarkPurple,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val percentage = (scoreVal.toFloat() / questions.size * 100).toInt()
                        Text(
                            text = when {
                                percentage >= 75 -> "Excellent! You are ECZ exam-ready!"
                                percentage >= 50 -> "Good effort. Review lessons to improve."
                                else -> "Keep studying. Hard work yields success!"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { viewModel.resetQuiz() },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkPurple),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("quiz_retry_button")
                        ) {
                            Text("Try Again", color = White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // ACTIVE QUESTION SCREEN
            val question = questions[currentIndex]
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_question_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MOCK TEST: $quizSubject",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Q: ${currentIndex + 1} of ${questions.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateGray
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Question Title
                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                lineHeight = 22.sp
                            ),
                            modifier = Modifier.testTag("question_text")
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Options A, B, C, D
                        val options = listOf(
                            1 to question.optionA,
                            2 to question.optionB,
                            3 to question.optionC,
                            4 to question.optionD
                        )

                        options.forEach { (index, text) ->
                            val selected = selectedOption == index
                            val correct = question.correctOption == index
                            
                            // Color mapping after submission
                            val containerColor = when {
                                isSubmitted && correct -> Color(0xFFE8F5E9) // soft green
                                isSubmitted && selected && !correct -> Color(0xFFFFEBEE) // soft red
                                selected -> LightPurpleContainer
                                else -> EditorialBackground
                            }

                            val borderColor = when {
                                isSubmitted && correct -> Color(0xFF2E7D32) // green border
                                isSubmitted && selected && !correct -> Color(0xFFC62828) // red border
                                selected -> PrimaryPurple
                                else -> OutlineBorder.copy(alpha = 0.5f)
                            }

                            val textColor = when {
                                isSubmitted && correct -> Color(0xFF1B5E20)
                                isSubmitted && selected && !correct -> Color(0xFFB71C1C)
                                selected -> DarkPurple
                                else -> TextDark
                            }

                            val badgePrefix = when (index) {
                                1 -> "A"
                                2 -> "B"
                                3 -> "C"
                                else -> "D"
                            }

                            Row(
                                modifier = Modifier
                                    .testTag("option_$badgePrefix")
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(containerColor)
                                    .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                                    .clickable { viewModel.selectQuizOption(index) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) PrimaryPurple else OutlineBorder),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = badgePrefix,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) White else TextDark
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = text,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Submit / Next Actions
                        if (!isSubmitted) {
                            Button(
                                onClick = { viewModel.submitAnswer() },
                                modifier = Modifier
                                    .testTag("submit_button")
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                shape = RoundedCornerShape(12.dp),
                                enabled = selectedOption != null
                            ) {
                                Text("Submit Answer", fontWeight = FontWeight.Bold, color = White)
                            }
                        } else {
                            Button(
                                onClick = { viewModel.nextQuestion() },
                                modifier = Modifier
                                    .testTag("next_button")
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DarkListeningCard),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Next Question", fontWeight = FontWeight.Bold, color = LightAccent)
                            }
                        }
                    }
                }
            }

            // Corrective Feedback & Explanation Card
            if (isSubmitted) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("explanation_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            val correct = selectedOption == question.correctOption
                            Text(
                                text = if (correct) "✓ CORRECT ANSWER" else "✗ INCORRECT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (correct) Color(0xFF2E7D32) else Color(0xFFC62828),
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = question.explanation,
                                fontSize = 12.sp,
                                color = TextDark,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }

        // 4. HISTORICAL PERFORMANCE SCOREBOARD
        item {
            Text(
                text = "My Scoreboard Progress",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            )
        }

        if (scoresList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder.copy(alpha = 0.5f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No quiz histories yet. Complete your first practice test above to see progress!",
                            fontSize = 11.sp,
                            color = SlateGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(scoresList) { score ->
                QuizScoreRow(score = score)
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun QuizScoreRow(score: QuizScore) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("score_row_${score.subjectAndGrade}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = score.subject,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextDark
                )
                Text(
                    text = score.grade,
                    fontSize = 10.sp,
                    color = SlateGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                val sdf = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                Text(
                    text = "Last: ${sdf.format(Date(score.lastAttemptTimestamp))}",
                    fontSize = 9.sp,
                    color = SlateGray.copy(alpha = 0.7f)
                )
            }

            // Score Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(LightPurpleContainer)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${score.highScore} / ${score.totalQuestions}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = DarkPurple
                )
            }
        }
    }
}

// ==========================================
// COMPONENT: Saved Screen Content
// ==========================================

@Composable
fun SavedTabContent(
    viewModel: ModifierViewModel,
    onLessonClick: (Lesson) -> Unit
) {
    val savedLessons by viewModel.bookmarkedLessons.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Saved Study Materials",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            )
            Text(
                text = "Review and listen to your bookmarked secondary school curriculum topics.",
                fontSize = 11.sp,
                color = SlateGray,
                lineHeight = 16.sp
            )
        }

        if (savedLessons.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "You haven't bookmarked any lessons yet.\nTap the bookmark flag on lessons to save them here.",
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        color = SlateGray,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            items(savedLessons) { lesson ->
                LessonCardItem(
                    lesson = lesson,
                    onCardClick = { onLessonClick(lesson) },
                    onBookmarkToggle = { viewModel.toggleBookmark(lesson) }
                )
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// ==========================================
// COMPONENT: Mini Bottom Playbar Overlay
// ==========================================

@Composable
fun MiniAudioPlaybar(
    trackTitle: String,
    progress: Float,
    isPlaying: Boolean,
    viewModel: ModifierViewModel,
    onBarClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("mini_playbar")
            .clip(RoundedCornerShape(20.dp))
            .clickable { onBarClick() }
            .border(width = 1.dp, color = White.copy(alpha = 0.15f), shape = RoundedCornerShape(20.dp)),
        color = DarkListeningCard,
        tonalElevation = 6.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Live progress bar line
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.0f, 1.0f))
                    .height(3.dp)
                    .background(LightAccent)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Playing synth",
                            tint = White,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "Now Playing",
                            fontSize = 8.sp,
                            color = LightAccent,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = trackTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { 
                            if (isPlaying) {
                                viewModel.pauseMusic()
                            } else {
                                viewModel.resumeMusic(context)
                            }
                        },
                        modifier = Modifier.testTag("mini_play_pause")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.stopMusic() },
                        modifier = Modifier.testTag("mini_stop")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "Stop",
                            tint = LightAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPONENT: Timbre Waveform Visualizer
// ==========================================

@Composable
fun TimbreWaveformVisualizer(
    frequency: Double,
    waveformType: WaveformType,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val path = Path()

        if (!isPlaying || frequency <= 0.0) {
            // Draw baseline silence
            drawLine(
                color = PrimaryPurple.copy(alpha = 0.3f),
                start = Offset(0f, height / 2),
                end = Offset(width, height / 2),
                strokeWidth = 3f
            )
            return@Canvas
        }

        // Scale wavelength physically based on frequency to demonstrate pitch
        val normalizedFreq = (frequency / 200.0).coerceIn(0.5, 4.0)
        val wavelength = (width / (3.0 * normalizedFreq)).toFloat()
        val amplitude = height * 0.35f

        path.moveTo(0f, height / 2)
        for (x in 0..width.toInt() step 2) {
            val relativeX = x.toFloat()
            val angle = (relativeX / wavelength) * (2f * Math.PI.toFloat()) - phase
            val cyclePosition = (((angle / (2f * Math.PI.toFloat())) % 1.0f) + 1.0f) % 1.0f

            val y = when (waveformType) {
                WaveformType.SINE -> {
                    kotlin.math.sin(angle).toFloat() * amplitude
                }
                WaveformType.SQUARE -> {
                    if (cyclePosition < 0.5f) amplitude else -amplitude
                }
                WaveformType.TRIANGLE -> {
                    val value = if (cyclePosition < 0.5f) {
                        -1.0f + 4.0f * cyclePosition
                    } else {
                        3.0f - 4.0f * cyclePosition
                    }
                    value * amplitude
                }
                WaveformType.SAWTOOTH -> {
                    (-1.0f + 2.0f * cyclePosition) * amplitude
                }
            }

            path.lineTo(relativeX, (height / 2) + y)
        }

        drawPath(
            path = path,
            color = PrimaryPurple,
            style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Midline dashboard visual guide
        drawLine(
            color = OutlineBorder.copy(alpha = 0.4f),
            start = Offset(0f, height / 2),
            end = Offset(width, height / 2),
            strokeWidth = 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        )
    }
}

// ==========================================
// COMPONENT: Academic Progress Tracker
// ==========================================

@Composable
fun AcademicProgressTracker(
    viewModel: ModifierViewModel,
    onLessonClick: (Lesson) -> Unit,
    onQuizModuleClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lessons by viewModel.allLessons.collectAsState()
    val scores by viewModel.allScores.collectAsState()

    var isExpanded by remember { mutableStateOf(false) }

    val totalLessons = lessons.size
    val completedLessons = lessons.filter { it.isCompleted }.size
    val lessonsPercentage = if (totalLessons == 0) 0f else completedLessons.toFloat() / totalLessons

    val totalQuizzes = 5
    val attemptedQuizzes = scores.size
    val quizzesPercentage = if (totalQuizzes == 0) 0f else attemptedQuizzes.toFloat() / totalQuizzes

    val overallPercentage = ((lessonsPercentage + quizzesPercentage) / 2f * 100).toInt()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("academic_progress_tracker_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Summary & Expand Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Small circular progress ring
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(44.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { (lessonsPercentage + quizzesPercentage) / 2f },
                            color = PrimaryPurple,
                            strokeWidth = 4.dp,
                            modifier = Modifier.fillMaxSize(),
                            trackColor = MediumPurpleLavender,
                        )
                        Text(
                            text = "$overallPercentage%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )
                    }

                    Column {
                        Text(
                            text = "My Curriculum Progress",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        Text(
                            text = "$completedLessons/$totalLessons lessons read • $attemptedQuizzes/$totalQuizzes exams cleared",
                            fontSize = 11.sp,
                            color = SlateGray
                        )
                    }
                }

                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier.testTag("progress_expand_button")
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse Logs" else "Expand Logs",
                        tint = SlateGray
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Two cards: Study Tracker & Exam Tracker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Study Tracker Card
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = EditorialBackground),
                            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "STUDY MODULES",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    CircularProgressIndicator(
                                        progress = { lessonsPercentage },
                                        color = PrimaryPurple,
                                        strokeWidth = 5.dp,
                                        modifier = Modifier.fillMaxSize(),
                                        trackColor = LightPurpleContainer.copy(alpha = 0.5f),
                                    )
                                    Text(
                                        text = "${(lessonsPercentage * 100).toInt()}%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkPurple
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "$completedLessons of $totalLessons Read",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextDark
                                )
                            }
                        }

                        // Quiz Tracker Card
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = EditorialBackground),
                            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "ECZ EXAM PREP",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    CircularProgressIndicator(
                                        progress = { quizzesPercentage },
                                        color = DarkPurple,
                                        strokeWidth = 5.dp,
                                        modifier = Modifier.fillMaxSize(),
                                        trackColor = LightPurpleContainer.copy(alpha = 0.5f),
                                    )
                                    Text(
                                        text = "${(quizzesPercentage * 100).toInt()}%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkPurple
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "$attemptedQuizzes of $totalQuizzes Attempted",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextDark
                                )
                            }
                        }
                    }

                    // Section 1: Study Topics Checklist (Grouped by Subject)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Study Topics Checklist",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )

                        val groupedLessons = lessons.groupBy { it.subject }
                        groupedLessons.forEach { (subject, subjectLessons) ->
                            val subjectCompleted = subjectLessons.filter { it.isCompleted }.size
                            val subjectTotal = subjectLessons.size
                            val subjectProgress = if (subjectTotal == 0) 0f else subjectCompleted.toFloat() / subjectTotal

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = subject.uppercase(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryPurple,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = "$subjectCompleted / $subjectTotal completed",
                                            fontSize = 10.sp,
                                            color = SlateGray,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { subjectProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                        color = PrimaryPurple,
                                        trackColor = MediumPurpleLavender
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))
                                    subjectLessons.forEach { lesson ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                // High-end custom interactive completion checkmark
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .border(
                                                            1.5.dp,
                                                            if (lesson.isCompleted) Color(0xFF2E7D32) else OutlineBorder,
                                                            CircleShape
                                                        )
                                                        .background(if (lesson.isCompleted) Color(0xFFE8F5E9) else Color.Transparent)
                                                        .clickable { viewModel.toggleLessonCompletion(lesson) }
                                                        .testTag("toggle_completion_lesson_${lesson.id}"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (lesson.isCompleted) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = "Completed",
                                                            tint = Color(0xFF2E7D32),
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }

                                                Column {
                                                    Text(
                                                        text = lesson.title,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TextDark,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${lesson.grade} • ${lesson.chapter}",
                                                        fontSize = 10.sp,
                                                        color = SlateGray
                                                    )
                                                }
                                            }

                                            // Study jump action
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(LightPurpleContainer.copy(alpha = 0.5f))
                                                    .clickable { onLessonClick(lesson) }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.MenuBook,
                                                    contentDescription = "Read",
                                                    tint = DarkPurple,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "Study",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DarkPurple
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section 2: Quiz Modules Progress
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Practice Quiz Modules",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )

                        val standardModules = listOf(
                            Pair("Music", "Grade 10"),
                            Pair("Music", "Grade 11"),
                            Pair("Music", "Grade 12"),
                            Pair("Biology", "Grade 11"),
                            Pair("Civics", "Grade 10")
                        )

                        standardModules.forEach { (subject, grade) ->
                            val scoreMatch = scores.firstOrNull { it.subject == subject && it.grade == grade }
                            val isCompleted = scoreMatch != null

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "$subject Exam Prep",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDark
                                        )
                                        Text(
                                            text = grade,
                                            fontSize = 10.sp,
                                            color = SlateGray
                                        )
                                    }

                                    if (isCompleted && scoreMatch != null) {
                                        val pct = (scoreMatch.highScore.toFloat() / scoreMatch.totalQuestions * 100).toInt()
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // Badge
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (pct >= 75) Color(0xFFE8F5E9) else LightPurpleContainer)
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = if (pct >= 75) "EXCELLENT" else "COMPLETED",
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (pct >= 75) Color(0xFF2E7D32) else DarkPurple
                                                )
                                            }

                                            Text(
                                                text = "${scoreMatch.highScore} / ${scoreMatch.totalQuestions}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = DarkPurple
                                            )

                                            // Small retry button
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(MediumPurpleLavender)
                                                    .clickable { onQuizModuleClick(subject, grade) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Quiz,
                                                    contentDescription = "Retake",
                                                    tint = DarkPurple,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        Button(
                                            onClick = { onQuizModuleClick(subject, grade) },
                                            modifier = Modifier.height(28.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "Take Quiz",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = White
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
}
