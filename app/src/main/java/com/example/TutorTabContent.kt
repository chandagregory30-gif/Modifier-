package com.example

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserPdf
import com.example.ui.theme.*
import com.example.viewmodel.ModifierViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TutorTabContent(viewModel: ModifierViewModel) {
    val selectedPdf by viewModel.selectedPdf.collectAsState()
    val allPdfs by viewModel.allUserPdfs.collectAsState()

    val context = LocalContext.current
    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.uploadPdf(uri, context)
        }
    }

    if (selectedPdf == null) {
        // Document Selection & Upload Dashboard
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Zambian Curriculum AI Tutor",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )
                Text(
                    text = "Upload local music worksheets, grade syllabus notes, or exam study materials (PDF) to study with your personalized AI coach.",
                    fontSize = 11.sp,
                    color = SlateGray,
                    lineHeight = 16.sp
                )
            }

            // Central Editorial Upload Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_pdf_card")
                        .clickable { pickerLauncher.launch("application/pdf") },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = LightPurpleContainer),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryPurple.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(White)
                                .border(1.dp, PrimaryPurple.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = "Upload icon",
                                tint = PrimaryPurple,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "UPLOAD STUDY DOCUMENT (PDF)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkPurple,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Extracts structure, definitions, and theories instantly to support offline reading and questioning.",
                            fontSize = 10.sp,
                            color = SlateGray,
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "MY UPLOADED WORKBOOKS (${allPdfs.size})",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlateGray,
                    letterSpacing = 0.8.sp
                )
            }

            if (allPdfs.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp, horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Your study shelf is empty.\nUpload a music textbook chapter, ECZ notes sheet, or lesson guide to begin.",
                                fontSize = 11.sp,
                                color = SlateGray,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            } else {
                items(allPdfs) { pdf ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pdf_item_${pdf.id}")
                            .clickable { viewModel.selectPdf(pdf) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(LightPurpleContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = "PDF File",
                                        tint = PrimaryPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = pdf.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${pdf.fileSize} • Added ${SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(pdf.dateAdded))}",
                                        fontSize = 9.sp,
                                        color = SlateGray
                                    )
                                }
                            }

                            IconButton(
                                onClick = { viewModel.deletePdf(pdf) },
                                modifier = Modifier.testTag("delete_pdf_${pdf.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete notes",
                                    tint = SlateGray.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Active Study Environment for Selected PDF
        ActivePdfStudySuite(pdf = selectedPdf!!, viewModel = viewModel)
    }
}

@Composable
fun ActivePdfStudySuite(pdf: UserPdf, viewModel: ModifierViewModel) {
    var activeSubTab by remember { mutableStateOf("chat") } // "chat", "points", "quiz"

    Column(modifier = Modifier.fillMaxSize()) {
        // Core Top Suite Panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = { viewModel.selectPdf(null) },
                    modifier = Modifier.size(32.dp).testTag("back_to_shelf")
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Back to list",
                        tint = DarkPurple,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "STUDYING DOCUMENT",
                        fontSize = 8.sp,
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = pdf.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            fontFamily = FontFamily.Serif
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(LightPurpleContainer)
                    .clickable { viewModel.selectPdf(null) }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Close File",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Sub-navigation bar inside active file environment (Editorial Tab Indicators)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(MediumPurpleLavender.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val subTabs = listOf(
                Triple("chat", "AI Chat", Icons.Default.Chat),
                Triple("points", "Key Points", Icons.Default.MenuBook),
                Triple("quiz", "Exam Practice", Icons.Default.School)
            )

            subTabs.forEach { (tabId, name, icon) ->
                val active = activeSubTab == tabId
                val bg by animateColorAsState(
                    targetValue = if (active) White else Color.Transparent,
                    animationSpec = tween(250)
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("subtab_$tabId")
                        .clip(RoundedCornerShape(8.dp))
                        .background(bg)
                        .clickable { activeSubTab = tabId }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = name,
                        tint = if (active) DarkPurple else SlateGray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = name,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) DarkPurple else SlateGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Render Active Panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (activeSubTab) {
                "chat" -> TutorChatPanel(pdf = pdf, viewModel = viewModel)
                "points" -> TutorKeyPointsPanel(pdf = pdf, viewModel = viewModel)
                "quiz" -> TutorQuizPanel(pdf = pdf, viewModel = viewModel)
            }
        }
    }
}

// ==================================================
// SUB-PANEL: AI Tutor Chat
// ==================================================
@Composable
fun TutorChatPanel(pdf: UserPdf, viewModel: ModifierViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isSending by viewModel.isSendingChat.collectAsState()
    var inputMsg by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Auto-scroll when messages update
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                val isUser = msg.isUser
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .testTag(if (isUser) "user_msg_card" else "tutor_msg_card"),
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 16.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUser) DarkListeningCard else White
                        ),
                        border = if (isUser) null else androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isUser) "Student" else "AI Tutor",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUser) LightAccent else PrimaryPurple,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.text,
                                fontSize = 12.sp,
                                color = if (isUser) White else TextDark,
                                lineHeight = 18.sp,
                                style = if (isUser) LocalTextStyle.current else MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
            }

            if (isSending) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Card(
                            modifier = Modifier.wrapContentSize(),
                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    color = PrimaryPurple,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Tutor is thinking...",
                                    fontSize = 10.sp,
                                    color = SlateGray,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Message Input Footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputMsg,
                onValueChange = { inputMsg = it },
                placeholder = { Text("Ask anything about this document...", fontSize = 12.sp) },
                maxLines = 3,
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryPurple,
                    unfocusedBorderColor = OutlineBorder
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (inputMsg.trim().isNotEmpty()) {
                        viewModel.sendChatMessage(inputMsg)
                        inputMsg = ""
                    }
                },
                enabled = inputMsg.trim().isNotEmpty() && !isSending,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (inputMsg.trim().isNotEmpty() && !isSending) PrimaryPurple else MediumPurpleLavender)
                    .testTag("chat_send_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send text",
                    tint = if (inputMsg.trim().isNotEmpty() && !isSending) White else SlateGray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ==================================================
// SUB-PANEL: AI Tutor Key Points
// ==================================================
@Composable
fun TutorKeyPointsPanel(pdf: UserPdf, viewModel: ModifierViewModel) {
    val isGenerating by viewModel.isGeneratingKeyPoints.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        if (pdf.keyPoints.isNullOrEmpty()) {
            if (isGenerating) {
                // Loading Study Guide State
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = PrimaryPurple,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Tutor is reading study notes...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextDark
                    )
                    Text(
                        text = "Analyzing concepts, keywords, and curriculum rules to draft key study points.",
                        fontSize = 10.sp,
                        color = SlateGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            } else {
                // Call to Action Screen
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Study points guide",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Draft AI Study Guide",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Let the tutor scan this document to generate core takeaways, formulas, definitions, and highlights arranged strictly around the curriculum.",
                            fontSize = 11.sp,
                            color = SlateGray,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { viewModel.generatePdfKeyPoints(pdf) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("generate_points_btn")
                        ) {
                            Text("Generate Study Guide", fontWeight = FontWeight.Bold, color = White)
                        }
                    }
                }
            }
        } else {
            // Render Study Guide Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("key_points_container"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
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
                                Text(
                                    text = "AI CURRICULUM HIGHLIGHTS",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple,
                                    letterSpacing = 0.8.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(LightPurpleContainer)
                                        .clickable { viewModel.generatePdfKeyPoints(pdf) }
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "Regenerate",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkPurple
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Custom rendering helper for bullet-points & markdown
                            RenderMarkdownKeyPoints(text = pdf.keyPoints!!)
                        }
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
fun RenderMarkdownKeyPoints(text: String) {
    // Elegant, custom Markdown renderer that handles simple bold tags and bullets
    val lines = text.split("\n")
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        lines.forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isNotEmpty()) {
                when {
                    trimmed.startsWith("###") -> {
                        Text(
                            text = trimmed.replace("###", "").trim(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple,
                            fontFamily = FontFamily.Serif,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                        )
                    }
                    trimmed.startsWith("##") -> {
                        Text(
                            text = trimmed.replace("##", "").trim(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkPurple,
                            fontFamily = FontFamily.Serif,
                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                        )
                    }
                    trimmed.startsWith("#") -> {
                        Text(
                            text = trimmed.replace("#", "").trim(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextDark,
                            fontFamily = FontFamily.Serif,
                            modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                        )
                    }
                    trimmed.startsWith("*") || trimmed.startsWith("-") -> {
                        val bulletContent = trimmed.substring(1).trim()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp, bottom = 2.dp)
                        ) {
                            Text(
                                text = "•",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple,
                                modifier = Modifier.width(12.dp)
                            )
                            Text(
                                text = parseInlineBold(bulletContent),
                                fontSize = 12.sp,
                                color = TextDark,
                                lineHeight = 18.sp,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FontFamily.Serif
                                )
                            )
                        }
                    }
                    else -> {
                        Text(
                            text = parseInlineBold(trimmed),
                            fontSize = 12.sp,
                            color = TextDark,
                            lineHeight = 18.sp,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Serif
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun parseInlineBold(text: String): String {
    // Simple inline bold formatting removal or conversion. To make it extremely reliable,
    // we clean out raw double asterisks `**` so it renders beautifully in high-typography fonts.
    return text.replace("**", "")
}

// ==================================================
// SUB-PANEL: AI Practice Quiz
// ==================================================
@Composable
fun TutorQuizPanel(pdf: UserPdf, viewModel: ModifierViewModel) {
    val questions by viewModel.pdfQuizQuestions.collectAsState()
    val isGenerating by viewModel.isGeneratingQuiz.collectAsState()
    val currentIndex by viewModel.currentPdfQuestionIndex.collectAsState()
    val selectedOption by viewModel.selectedPdfOption.collectAsState()
    val isSubmitted by viewModel.isPdfAnswerSubmitted.collectAsState()
    val scoreVal by viewModel.pdfQuizScoreValue.collectAsState()
    val isFinished by viewModel.isPdfQuizFinished.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        if (pdf.quizQuestionsJson.isNullOrEmpty()) {
            if (isGenerating) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = PrimaryPurple,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Formulating questions...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextDark
                    )
                    Text(
                        text = "Developing multiple-choice examinations aligned directly with your uploaded workbook notes.",
                        fontSize = 10.sp,
                        color = SlateGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Practice Exam",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Curriculum AI Practice Exam",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Test your curriculum mastery. AI Tutor will study your file and prepare a customized 5-question multiple choice test complete with diagnostic feedback.",
                            fontSize = 11.sp,
                            color = SlateGray,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { viewModel.generatePdfQuiz(pdf) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("generate_quiz_btn")
                        ) {
                            Text("Generate 5 Exam Questions", fontWeight = FontWeight.Bold, color = White)
                        }
                    }
                }
            }
        } else {
            // Quiz is active or finished
            if (questions.isEmpty()) {
                // Initialize if questions list is empty but JSON exists
                LaunchedEffect(pdf) {
                    viewModel.startPdfQuiz(pdf)
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryPurple)
                }
            } else if (isFinished) {
                // FINISHED RESULT PANEL
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("pdf_quiz_complete_view"),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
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
                                    text = "WORKBOOK EXAM SUCCESS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkPurple,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "$scoreVal / ${questions.size}",
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontStyle = FontStyle.Italic,
                                        color = DarkPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                val pct = (scoreVal.toFloat() / questions.size * 100).toInt()
                                Text(
                                    text = when {
                                        pct >= 80 -> "Outstanding! You have mastered this material!"
                                        pct >= 60 -> "Good work! Review guide to get 100%."
                                        else -> "Keep practicing. Repetition leads to excellence."
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkPurple,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = { viewModel.resetPdfQuiz() },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkPurple),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("pdf_quiz_retry_btn")
                                ) {
                                    Text("Retake Exam", color = White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                // ACTIVE QUESTION DISPLAY
                val question = questions[currentIndex]
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("pdf_active_question_view"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "AI DIAGNOSTIC PRACTICE",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryPurple,
                                        letterSpacing = 0.8.sp
                                    )
                                    Text(
                                        text = "${currentIndex + 1} of ${questions.size}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SlateGray
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = question.question,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark,
                                        lineHeight = 22.sp
                                    )
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                // MCQ Choices
                                val choices = listOf(
                                    1 to question.optionA,
                                    2 to question.optionB,
                                    3 to question.optionC,
                                    4 to question.optionD
                                )

                                choices.forEach { (idx, optText) ->
                                    val selected = selectedOption == idx
                                    val correct = question.correctOption == idx

                                    val containerBg = when {
                                        isSubmitted && correct -> Color(0xFFE8F5E9)
                                        isSubmitted && selected && !correct -> Color(0xFFFFEBEE)
                                        selected -> LightPurpleContainer
                                        else -> EditorialBackground
                                    }

                                    val borderStrokeColor = when {
                                        isSubmitted && correct -> Color(0xFF2E7D32)
                                        isSubmitted && selected && !correct -> Color(0xFFC62828)
                                        selected -> PrimaryPurple
                                        else -> OutlineBorder.copy(alpha = 0.5f)
                                    }

                                    val itemTextColor = when {
                                        isSubmitted && correct -> Color(0xFF1B5E20)
                                        isSubmitted && selected && !correct -> Color(0xFFB71C1C)
                                        selected -> DarkPurple
                                        else -> TextDark
                                    }

                                    val badge = when (idx) {
                                        1 -> "A"
                                        2 -> "B"
                                        3 -> "C"
                                        else -> "D"
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("pdf_option_$badge")
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(containerBg)
                                            .border(1.dp, borderStrokeColor, RoundedCornerShape(12.dp))
                                            .clickable { viewModel.selectPdfQuizOption(idx) }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(if (selected) PrimaryPurple else OutlineBorder),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = badge,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) White else TextDark
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = optText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = itemTextColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Controls
                                if (!isSubmitted) {
                                    Button(
                                        onClick = { viewModel.submitPdfAnswer() },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                        shape = RoundedCornerShape(10.dp),
                                        enabled = selectedOption != null,
                                        modifier = Modifier.fillMaxWidth().height(44.dp).testTag("pdf_quiz_submit_btn")
                                    ) {
                                        Text("Submit Answer", fontWeight = FontWeight.Bold, color = White)
                                    }
                                } else {
                                    Button(
                                        onClick = { viewModel.nextPdfQuestion() },
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkListeningCard),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth().height(44.dp).testTag("pdf_quiz_next_btn")
                                    ) {
                                        Text("Next Question", fontWeight = FontWeight.Bold, color = LightAccent)
                                    }
                                }
                            }
                        }
                    }

                    if (isSubmitted) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().testTag("pdf_quiz_explanation"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    val correct = selectedOption == question.correctOption
                                    Text(
                                        text = if (correct) "✓ CORRECT" else "✗ INCORRECT",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (correct) Color(0xFF2E7D32) else Color(0xFFC62828)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = question.explanation,
                                        fontSize = 11.sp,
                                        color = TextDark,
                                        lineHeight = 16.sp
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
