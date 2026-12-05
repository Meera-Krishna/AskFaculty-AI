package com.example.askfaculty.ui.screens.student

import androidx.compose.foundation.background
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
import com.example.askfaculty.viewmodel.StudentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentQueriesScreen(
    studentViewModel: StudentViewModel,
    onBackClick: () -> Unit
) {
    val queries by studentViewModel.studentQueries.collectAsState()

    LaunchedEffect(Unit) {
        studentViewModel.loadQueries()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Questions", fontWeight = FontWeight.Bold) },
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
                Text("No questions submitted yet.", color = SecondaryText, fontSize = 16.sp)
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
                    QueryCard(query = query)
                }
            }
        }
    }
}

@Composable
fun QueryCard(query: Query) {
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
                            text = if (isAnswered) "Answered" else "Pending Faculty Review",
                            color = if (isAnswered) Color(0xFF2E7D32) else Color(0xFFE65100),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(query.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(query.description, fontSize = 14.sp, color = SecondaryText)

            if (isAnswered) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Faculty Response:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryPurple)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(query.response, fontSize = 14.sp, color = PrimaryText)
                    }
                }
            }
        }
    }
}
