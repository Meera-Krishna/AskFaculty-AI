package com.example.askfaculty.ui.screens.faculty

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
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
import com.example.askfaculty.data.model.Query
import com.example.askfaculty.ui.components.CustomButton
import com.example.askfaculty.ui.components.CustomTextField
import com.example.askfaculty.viewmodel.FacultyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyQueriesScreen(
    facultyViewModel: FacultyViewModel,
    onBackClick: () -> Unit
) {
    val queries by facultyViewModel.facultyQueries.collectAsState()
    var selectedQueryForAnswer by remember { mutableStateOf<Query?>(null) }

    LaunchedEffect(Unit) {
        facultyViewModel.loadQueries()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Queries Queue", fontWeight = FontWeight.Bold) },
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
        if (queries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No student queries found.", color = SecondaryText, fontSize = 16.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(queries) { query ->
                    FacultyQueryCard(
                        query = query,
                        onAnswerClick = { selectedQueryForAnswer = query }
                    )
                }
            }
        }

        selectedQueryForAnswer?.let { query ->
            AnswerDialog(
                query = query,
                facultyViewModel = facultyViewModel,
                onDismiss = { selectedQueryForAnswer = null }
            )
        }
    }
}

@Composable
fun FacultyQueryCard(query: Query, onAnswerClick: () -> Unit) {
    val isAnswered = query.status.equals("answered", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PrimaryPurple.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = query.subject.ifBlank { "General" },
                        color = PrimaryPurple,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isAnswered) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isAnswered) Icons.Default.CheckCircle else Icons.Default.HourglassTop,
                            contentDescription = null,
                            tint = if (isAnswered) Color(0xFF2E7D32) else Color(0xFFE65100),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isAnswered) "Answered" else "Pending Response",
                            color = if (isAnswered) Color(0xFF2E7D32) else Color(0xFFE65100),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("From: ${query.studentName.ifBlank { "Student" }}", fontSize = 12.sp, color = SecondaryText)
            Text(query.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(query.description, fontSize = 14.sp, color = SecondaryText)

            if (isAnswered) {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Your Submitted Answer:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryPurple)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(query.response, fontSize = 14.sp, color = PrimaryText)
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAnswerClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Respond to Student Query")
                }
            }
        }
    }
}

@Composable
fun AnswerDialog(
    query: Query,
    facultyViewModel: FacultyViewModel,
    onDismiss: () -> Unit
) {
    var responseText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val handleAnswerSubmit = {
        if (responseText.isNotBlank()) {
            isLoading = true
            facultyViewModel.answerQuery(query.queryId, responseText)
            isLoading = false
            onDismiss()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Respond to Query", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Student: ${query.studentName}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Question: ${query.title}", fontSize = 14.sp, color = PrimaryText)
                Spacer(modifier = Modifier.height(12.dp))
                CustomTextField(
                    value = responseText,
                    onValueChange = { responseText = it },
                    label = "Write your detailed explanation / answer...",
                    singleLine = false,
                    modifier = Modifier.height(120.dp)
                )
            }
        },
        confirmButton = {
            CustomButton(
                text = "Post Response",
                onClick = handleAnswerSubmit,
                isLoading = isLoading
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
