package com.example.askfaculty.ui.screens.ai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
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
import com.example.askfaculty.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizResultScreen(
    score: Int,
    total: Int,
    quizViewModel: QuizViewModel,
    onDoneClick: () -> Unit
) {
    val quiz by quizViewModel.currentQuiz.collectAsState()
    val percentage = if (total > 0) (score * 100) / total else 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz Results", fontWeight = FontWeight.Bold) },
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
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(64.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Quiz Completed!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    Text("Here is your performance breakdown", fontSize = 13.sp, color = SecondaryText)

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("$score / $total", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                    Text("$percentage% Score", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = PrimaryText)

                    Spacer(modifier = Modifier.height(24.dp))

                    CustomButton(
                        text = "Return to Dashboard",
                        onClick = onDoneClick
                    )
                }
            }

            if (quiz != null && quiz!!.questions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text("Answer Explanations", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(12.dp))

                quiz!!.questions.forEachIndexed { idx, q ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Q${idx + 1}. ${q.text}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryText)
                            Spacer(modifier = Modifier.height(6.dp))
                            val correctText = q.options.getOrNull(q.correctAnswerIndex) ?: "N/A"
                            Text("Correct Answer: $correctText", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32))
                            if (q.explanation.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(q.explanation, fontSize = 12.sp, color = SecondaryText)
                            }
                        }
                    }
                }
            }
        }
    }
}
