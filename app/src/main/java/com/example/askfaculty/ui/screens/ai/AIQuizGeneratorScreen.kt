package com.example.askfaculty.ui.screens.ai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.askfaculty.AppBackground
import com.example.askfaculty.PrimaryPurple
import com.example.askfaculty.PrimaryText
import com.example.askfaculty.SecondaryText
import com.example.askfaculty.ui.components.CustomButton
import com.example.askfaculty.ui.components.CustomTextField
import com.example.askfaculty.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIQuizGeneratorScreen(
    quizViewModel: QuizViewModel,
    onBackClick: () -> Unit,
    onQuizReady: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("Medium") }
    var numQuestionsText by remember { mutableStateOf("5") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val handleGenerate = {
        val count = numQuestionsText.toIntOrNull() ?: 5
        when {
            subject.isBlank() -> errorMessage = "Please enter the subject name."
            topic.isBlank() -> errorMessage = "Please enter the topic name."
            else -> {
                isLoading = true
                errorMessage = null
                quizViewModel.generateQuiz(subject, topic, difficulty, count)
            }
        }
    }

    val quizState by quizViewModel.quizState.collectAsState()

    LaunchedEffect(quizState) {
        when (val state = quizState) {
            is com.example.askfaculty.utils.ResultState.Success -> {
                isLoading = false
                quizViewModel.resetQuizState()
                onQuizReady()
            }
            is com.example.askfaculty.utils.ResultState.Error -> {
                isLoading = false
                errorMessage = state.message
                quizViewModel.resetQuizState()
            }
            is com.example.askfaculty.utils.ResultState.Loading -> {
                isLoading = true
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Quiz, contentDescription = null, tint = PrimaryPurple)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Quiz Generator", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryPurple)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = PrimaryPurple
                )
            )
        },
        containerColor = AppBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Customize Your Practice Test", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    Text("Gemini AI will format personalized MCQ questions based on your specifications.", fontSize = 13.sp, color = SecondaryText)

                    Spacer(modifier = Modifier.height(20.dp))

                    CustomTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = "Subject (e.g. Operating Systems)"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    CustomTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = "Topic (e.g. Process Scheduling)"
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text("Difficulty Level", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = PrimaryText)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Easy", "Medium", "Hard").forEach { level ->
                            FilterChip(
                                selected = difficulty == level,
                                onClick = { difficulty = level },
                                label = { Text(level) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    CustomTextField(
                        value = numQuestionsText,
                        onValueChange = { numQuestionsText = it },
                        label = "Number of Questions (1-10)"
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    CustomButton(
                        text = "Generate AI Quiz Now",
                        onClick = handleGenerate,
                        isLoading = isLoading
                    )
                }
            }
        }

        errorMessage?.let { msg ->
            AlertDialog(
                onDismissRequest = { errorMessage = null },
                title = { Text("Quiz Generator Notice", fontWeight = FontWeight.Bold) },
                text = { Text(msg) },
                confirmButton = {
                    Button(onClick = { errorMessage = null }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)) {
                        Text("OK")
                    }
                }
            )
        }
    }
}
