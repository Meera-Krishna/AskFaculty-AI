package com.example.askfaculty.ui.screens.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.askfaculty.AppBackground
import com.example.askfaculty.PrimaryPurple
import com.example.askfaculty.PrimaryText
import com.example.askfaculty.SecondaryText
import com.example.askfaculty.data.model.Query
import com.example.askfaculty.data.model.User
import com.example.askfaculty.data.repository.FacultyDirectoryRepository
import com.example.askfaculty.ui.components.CustomButton
import com.example.askfaculty.ui.components.CustomTextField
import com.example.askfaculty.viewmodel.StudentViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDashboardScreen(
    user: User,
    studentViewModel: StudentViewModel,
    onNavigateToAskFaculty: () -> Unit,
    onNavigateToQueries: () -> Unit,
    onNavigateToAIDoubt: () -> Unit,
    onNavigateToAIQuiz: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val studentQueries by studentViewModel.studentQueries.collectAsState()

    var showAskQuestionModal by remember { mutableStateOf(false) }
    var selectedStatusFilter by remember { mutableStateOf("All") } // "All", "Pending", "In Progress", "Resolved"

    val studentName = user.fullName.ifBlank { "Meera Krishna" }
    val studentUid = user.uid.ifBlank { "STU_2026_8891" }
    val institution = user.institution.ifBlank { "Lovely Professional University" }
    val course = user.course.ifBlank { "B.Tech Computer Science" }
    val department = user.department.ifBlank { "CSE" }
    val year = user.year.ifBlank { "4" }
    val semester = user.semester.ifBlank { "7" }

    // Actual Statistics from Student Queries
    val totalSubmitted = studentQueries.size
    val pendingCount = studentQueries.count { it.status.equals("pending", ignoreCase = true) || it.status.equals("open", ignoreCase = true) }
    val inProgressCount = studentQueries.count { it.status.equals("in_progress", ignoreCase = true) }
    val resolvedCount = studentQueries.count { it.status.equals("resolved", ignoreCase = true) || it.status.equals("answered", ignoreCase = true) }

    val filteredQueries = studentQueries.filter { query ->
        when (selectedStatusFilter) {
            "Pending" -> query.status.equals("pending", ignoreCase = true) || query.status.equals("open", ignoreCase = true)
            "In Progress" -> query.status.equals("in_progress", ignoreCase = true)
            "Resolved" -> query.status.equals("resolved", ignoreCase = true) || query.status.equals("answered", ignoreCase = true)
            else -> true
        }
    }

    val gradientBrush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF6A4CFF),
            Color(0xFF8B79FF),
            Color(0xFF4C30E3)
        )
    )

    LaunchedEffect(Unit) {
        studentViewModel.loadQueries()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = PrimaryPurple.copy(alpha = 0.12f),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("AskFaculty AI", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = PrimaryPurple
                ),
                actions = {
                    IconButton(onClick = onNavigateToNotifications) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = PrimaryPurple)
                    }
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Profile", tint = PrimaryPurple)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = Color(0xFFE53935))
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAskQuestionModal = true },
                containerColor = PrimaryPurple,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ask Question", fontWeight = FontWeight.Bold)
            }
        },
        containerColor = AppBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Hero Banner Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(gradientBrush)
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("Welcome back,", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                                        Text(studentName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "● Student",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("UID: $studentUid", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text("$course ($department) • Year $year, Sem $semester", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
                            }
                            Text(institution, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                        }
                    }
                }
            }

            // 4 Real-Time Dashboard Statistics Cards
            item {
                Text("Questions Overview", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudentStatCard(
                            title = "Total Submitted",
                            count = totalSubmitted,
                            color = PrimaryPurple,
                            icon = Icons.Default.AutoAwesome,
                            modifier = Modifier.weight(1f)
                        )
                        StudentStatCard(
                            title = "Pending",
                            count = pendingCount,
                            color = Color(0xFFE65100),
                            icon = Icons.Default.HourglassTop,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudentStatCard(
                            title = "In Progress",
                            count = inProgressCount,
                            color = Color(0xFF0288D1),
                            icon = Icons.Default.Sync,
                            modifier = Modifier.weight(1f)
                        )
                        StudentStatCard(
                            title = "Resolved",
                            count = resolvedCount,
                            color = Color(0xFF2E7D32),
                            icon = Icons.Default.CheckCircle,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // AI Tools Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("AI Academic Tools", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PrimaryPurple.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "Gemini 1.5 Powered",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        onClick = onNavigateToAIDoubt,
                        modifier = Modifier
                            .weight(1f)
                            .height(130.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.15f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PrimaryPurple.copy(alpha = 0.12f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Psychology, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(22.dp))
                                }
                            }
                            Column {
                                Text("AI Tutor", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryText)
                                Text("Ask any doubt 24/7", fontSize = 11.sp, color = SecondaryText)
                            }
                        }
                    }

                    Card(
                        onClick = onNavigateToAIQuiz,
                        modifier = Modifier
                            .weight(1f)
                            .height(130.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.15f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF2E7D32).copy(alpha = 0.12f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Quiz, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(22.dp))
                                }
                            }
                            Column {
                                Text("Quiz Generator", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryText)
                                Text("Test your topic", fontSize = 11.sp, color = SecondaryText)
                            }
                        }
                    }
                }
            }

            // Ask Question Card Action
            item {
                Card(
                    onClick = { showAskQuestionModal = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PrimaryPurple,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ask a Faculty Question", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryText)
                            Text("Select course code & faculty member to submit", fontSize = 12.sp, color = SecondaryText)
                        }
                    }
                }
            }

            // My Questions Section with Status Filters
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("My Questions", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Pending", "In Progress", "Resolved").forEach { status ->
                        val isSelected = selectedStatusFilter == status
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedStatusFilter = status },
                            label = { Text(status, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (filteredQueries.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Box(modifier = Modifier.padding(32.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No questions found for '$selectedStatusFilter' filter.", color = SecondaryText, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                items(filteredQueries) { query ->
                    StudentQueryDetailCard(query = query)
                }
            }
        }

        // Ask a Question Modal Dialog
        if (showAskQuestionModal) {
            AskQuestionModalDialog(
                studentViewModel = studentViewModel,
                onDismiss = { showAskQuestionModal = false }
            )
        }
    }
}

@Composable
fun StudentStatCard(
    title: String,
    count: Int,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = color.copy(alpha = 0.12f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 11.sp, color = SecondaryText)
                Text("$count", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            }
        }
    }
}

@Composable
fun StudentQueryDetailCard(query: Query) {
    var expanded by remember { mutableStateOf(false) }

    val statusColor = when (query.status.lowercase()) {
        "resolved", "answered" -> Color(0xFF2E7D32)
        "in_progress" -> Color(0xFF0288D1)
        else -> Color(0xFFE65100)
    }

    val statusText = when (query.status.lowercase()) {
        "resolved", "answered" -> "Resolved"
        "in_progress" -> "In Progress"
        else -> "Pending"
    }

    val formattedDate = try {
        SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(query.createdAt))
    } catch (_: Exception) { "Recent" }

    Card(
        onClick = { expanded = !expanded },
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
                        text = query.courseCode.ifBlank { query.subject.ifBlank { "CSE 202" } },
                        color = PrimaryPurple,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text("Assigned Faculty: ${query.facultyName.ifBlank { "Ankitha Sharma (HOD)" }}", fontSize = 12.sp, color = SecondaryText)
            Text(query.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(query.description, fontSize = 13.sp, color = SecondaryText, maxLines = if (expanded) Int.MAX_VALUE else 2)

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(formattedDate, fontSize = 11.sp, color = Color.Gray)
                Text(if (expanded) "Tap to collapse ▲" else "Tap for details ▼", fontSize = 11.sp, color = PrimaryPurple)
            }

            if (expanded && query.response.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Faculty Answer:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryPurple)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(query.response, fontSize = 14.sp, color = PrimaryText)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskQuestionModalDialog(
    studentViewModel: StudentViewModel,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }

    var selectedCourseCode by remember { mutableStateOf("CSE 202") }
    var courseDropdownExpanded by remember { mutableStateOf(false) }

    val courseCodes = listOf("CSE 202", "CSE 226", "CSE 224", "CSE 440", "INT 411", "MTH 401", "BTY 411")

    val facultyList = FacultyDirectoryRepository.FACULTY_LIST
    var selectedFaculty by remember { mutableStateOf(facultyList.first()) }
    var facultySearchQuery by remember { mutableStateOf("") }
    var facultyDropdownExpanded by remember { mutableStateOf(false) }

    val searchedFacultyList = facultyList.filter {
        it.fullName.contains(facultySearchQuery, ignoreCase = true) ||
                it.uid.contains(facultySearchQuery, ignoreCase = true) ||
                it.department.contains(facultySearchQuery, ignoreCase = true)
    }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val handleQuestionSubmit = {
        when {
            title.isBlank() -> errorMessage = "Please enter question title."
            description.isBlank() -> errorMessage = "Please enter question description."
            else -> {
                isLoading = true
                studentViewModel.submitQuery(
                    courseCode = selectedCourseCode,
                    subject = subject.ifBlank { selectedCourseCode },
                    facultyUid = selectedFaculty.uid,
                    facultyName = selectedFaculty.fullName,
                    title = title,
                    description = description
                )
                isLoading = false
                onDismiss()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ask a Faculty Question", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Select Course Code:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Box {
                    OutlinedButton(
                        onClick = { courseDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Course Code: $selectedCourseCode")
                    }
                    DropdownMenu(
                        expanded = courseDropdownExpanded,
                        onDismissRequest = { courseDropdownExpanded = false }
                    ) {
                        courseCodes.forEach { code ->
                            DropdownMenuItem(
                                text = { Text(code) },
                                onClick = {
                                    selectedCourseCode = code
                                    courseDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Select Faculty Member:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Box {
                    OutlinedButton(
                        onClick = { facultyDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${selectedFaculty.fullName} (${selectedFaculty.designation})")
                    }
                    DropdownMenu(
                        expanded = facultyDropdownExpanded,
                        onDismissRequest = { facultyDropdownExpanded = false },
                        modifier = Modifier.heightIn(max = 250.dp)
                    ) {
                        OutlinedTextField(
                            value = facultySearchQuery,
                            onValueChange = { facultySearchQuery = it },
                            placeholder = { Text("Search Faculty Name or UID...", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrimaryPurple) },
                            modifier = Modifier.padding(8.dp).fillMaxWidth(),
                            singleLine = true
                        )
                        searchedFacultyList.forEach { fac ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(fac.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("${fac.designation} • ${fac.department} (${fac.uid})", fontSize = 11.sp, color = SecondaryText)
                                    }
                                },
                                onClick = {
                                    selectedFaculty = fac
                                    facultyDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                CustomTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = "Subject / Topic Name"
                )

                Spacer(modifier = Modifier.height(12.dp))

                CustomTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Question Title"
                )

                Spacer(modifier = Modifier.height(12.dp))

                CustomTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Complete Description of Question...",
                    singleLine = false,
                    modifier = Modifier.height(120.dp)
                )
            }
        },
        confirmButton = {
            CustomButton(
                text = "Submit Doubt",
                onClick = handleQuestionSubmit,
                isLoading = isLoading
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text("Notice", fontWeight = FontWeight.Bold) },
            text = { Text(msg) },
            confirmButton = { Button(onClick = { errorMessage = null }) { Text("OK") } }
        )
    }
}
