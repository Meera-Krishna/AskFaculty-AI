package com.example.askfaculty.ui.screens.student

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.askfaculty.viewmodel.StudentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskFacultyScreen(
    studentViewModel: StudentViewModel,
    onBackClick: () -> Unit,
    onSubmitSuccess: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var facultyName by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val handleSubmit = {
        when {
            subject.isBlank() -> errorMessage = "Please enter the subject name."
            title.isBlank() -> errorMessage = "Please enter the question title."
            description.isBlank() -> errorMessage = "Please describe your question in detail."
            else -> {
                isLoading = true
                errorMessage = null
                studentViewModel.submitQuery("CSE 202", subject, "", facultyName, title, description)
            }
        }
    }

    val submitState by studentViewModel.submitState.collectAsState()

    LaunchedEffect(submitState) {
        when (val state = submitState) {
            is com.example.askfaculty.utils.ResultState.Success -> {
                isLoading = false
                showSuccessDialog = true
                studentViewModel.resetSubmitState()
            }
            is com.example.askfaculty.utils.ResultState.Error -> {
                isLoading = false
                errorMessage = state.message
                studentViewModel.resetSubmitState()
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
                title = { Text("Ask Faculty", fontWeight = FontWeight.Bold) },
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
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text("Submit Question to Professor", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    Text("Your query will be delivered directly to the department faculty queue.", fontSize = 13.sp, color = SecondaryText)

                    Spacer(modifier = Modifier.height(20.dp))

                    CustomTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = "Subject / Course Code (e.g. CS101)"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    CustomTextField(
                        value = facultyName,
                        onValueChange = { facultyName = it },
                        label = "Preferred Faculty Name (Optional)"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    CustomTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = "Question Title"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    CustomTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Detailed Question Description",
                        singleLine = false,
                        modifier = Modifier.height(120.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    CustomButton(
                        text = "Submit Question to Faculty",
                        onClick = handleSubmit,
                        isLoading = isLoading
                    )
                }
            }
        }

        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = {
                    showSuccessDialog = false
                    onSubmitSuccess()
                },
                title = { Text("Question Submitted!", fontWeight = FontWeight.Bold) },
                text = { Text("Your question has been sent to the faculty department. You can track faculty responses in 'My Submitted Questions'.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            onSubmitSuccess()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        Text("View My Questions")
                    }
                }
            )
        }

        errorMessage?.let { msg ->
            AlertDialog(
                onDismissRequest = { errorMessage = null },
                title = { Text("Notice", fontWeight = FontWeight.Bold) },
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
