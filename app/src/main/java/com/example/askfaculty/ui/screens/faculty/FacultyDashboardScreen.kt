package com.example.askfaculty.ui.screens.faculty

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Person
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
import com.example.askfaculty.viewmodel.FacultyViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyDashboardScreen(
    user: User,
    facultyViewModel: FacultyViewModel,
    onNavigateToQueries: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val queries by facultyViewModel.facultyQueries.collectAsState()

    var selectedCourseFilter by remember { mutableStateOf<String?>(null) }
    var selectedDoubtForDetail by remember { mutableStateOf<Query?>(null) }
    var facultyDirectorySearchQuery by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf(0) } // 0: Doubts Queue, 1: Faculty Directory

    val facultyName = user.fullName.ifBlank { "Ankitha Sharma" }
    val facultyUid = user.uid.ifBlank { "ANKITHA_HOD_CSE_001" }
    val designation = user.designation.ifBlank { "HOD" }
    val department = user.department.ifBlank { "Computer Science and Engineering" }
    val institution = user.institution.ifBlank { "Lovely Professional University" }

    // Actual Doubt Statistics
    val totalDoubts = queries.size
    val pendingDoubts = queries.count { it.status.equals("pending", ignoreCase = true) || it.status.equals("open", ignoreCase = true) }
    val inProgressDoubts = queries.count { it.status.equals("in_progress", ignoreCase = true) }
    val resolvedDoubts = queries.count { it.status.equals("resolved", ignoreCase = true) || it.status.equals("answered", ignoreCase = true) }

    val coursesList = listOf(
        Pair("CSE 202", "Data Structures & Algorithms"),
        Pair("CSE 226", "Web Development"),
        Pair("CSE 224", "Object Oriented Programming"),
        Pair("CSE 440", "Software Engineering"),
        Pair("INT 411", "Cloud Computing"),
        Pair("MTH 401", "Discrete Mathematics"),
        Pair("BTY 411", "Bioinformatics")
    )

    val gradientBrush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF6A4CFF),
            Color(0xFF8B79FF),
            Color(0xFF4C30E3)
        )
    )

    val filteredQueries = queries.filter { query ->
        if (selectedCourseFilter == null) true
        else query.courseCode.equals(selectedCourseFilter, ignoreCase = true) || query.subject.contains(selectedCourseFilter!!, ignoreCase = true)
    }

    val searchedFacultyList = FacultyDirectoryRepository.searchFaculty(facultyDirectorySearchQuery)

    LaunchedEffect(Unit) {
        facultyViewModel.loadQueries()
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
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("Welcome Professor,", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                                        Text(facultyName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "● Verified $designation",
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
                                Text("UID: $facultyUid", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text("$department • $institution", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Dashboard Statistics (4 Cards)
            item {
                Text("Dashboard Overview", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FacultyStatCard(
                            title = "Total Received",
                            count = totalDoubts,
                            color = PrimaryPurple,
                            icon = Icons.Default.AutoAwesome,
                            modifier = Modifier.weight(1f)
                        )
                        FacultyStatCard(
                            title = "Pending",
                            count = pendingDoubts,
                            color = Color(0xFFE65100),
                            icon = Icons.Default.HourglassTop,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FacultyStatCard(
                            title = "In Progress",
                            count = inProgressDoubts,
                            color = Color(0xFF0288D1),
                            icon = Icons.Default.Sync,
                            modifier = Modifier.weight(1f)
                        )
                        FacultyStatCard(
                            title = "Resolved",
                            count = resolvedDoubts,
                            color = Color(0xFF2E7D32),
                            icon = Icons.Default.CheckCircle,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Course Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Assigned Courses", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    if (selectedCourseFilter != null) {
                        TextButton(onClick = { selectedCourseFilter = null }) {
                            Text("Clear Filter", color = PrimaryPurple, fontSize = 12.sp)
                        }
                    }
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(coursesList) { (code, name) ->
                        val isSelected = selectedCourseFilter == code
                        val coursePending = queries.count { (it.courseCode.equals(code, ignoreCase = true) || it.subject.contains(code, ignoreCase = true)) && (it.status.equals("pending", ignoreCase = true) || it.status.equals("open", ignoreCase = true)) }
                        val courseResolved = queries.count { (it.courseCode.equals(code, ignoreCase = true) || it.subject.contains(code, ignoreCase = true)) && (it.status.equals("resolved", ignoreCase = true) || it.status.equals("answered", ignoreCase = true)) }

                        Card(
                            onClick = { selectedCourseFilter = if (isSelected) null else code },
                            modifier = Modifier.width(180.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) PrimaryPurple.copy(alpha = 0.1f) else Color.White
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) PrimaryPurple else Color(0xFFE0E0E0)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PrimaryPurple.copy(alpha = 0.12f)
                                ) {
                                    Text(code, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryPurple, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = PrimaryText, maxLines = 1)

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Pending: $coursePending", fontSize = 11.sp, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                                    Text("Resolved: $courseResolved", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Tab Switcher: Student Doubts Queue vs Faculty Directory
            item {
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = Color.White,
                    contentColor = PrimaryPurple,
                    modifier = Modifier.clip(RoundedCornerShape(14.dp))
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text("Student Doubts (${filteredQueries.size})", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = { Text("Faculty Directory", fontWeight = FontWeight.Bold) }
                    )
                }
            }

            if (activeTab == 0) {
                // Student Doubts Section
                if (filteredQueries.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Box(modifier = Modifier.padding(32.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text("No doubts found for selected view.", color = SecondaryText, fontSize = 14.sp)
                            }
                        }
                    }
                } else {
                    items(filteredQueries) { doubt ->
                        FacultyDoubtCard(
                            query = doubt,
                            onOpenDetail = { selectedDoubtForDetail = doubt }
                        )
                    }
                }
            } else {
                // Faculty Directory Section
                item {
                    CustomTextField(
                        value = facultyDirectorySearchQuery,
                        onValueChange = { facultyDirectorySearchQuery = it },
                        label = "Search Faculty by Name, UID, or Department...",
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrimaryPurple) }
                    )
                }

                items(searchedFacultyList) { fac ->
                    FacultyDirectoryCard(faculty = fac)
                }
            }
        }

        // Interactive Detail & Response Modal Dialog
        selectedDoubtForDetail?.let { doubt ->
            FacultyDoubtResponseDialog(
                query = doubt,
                facultyViewModel = facultyViewModel,
                onDismiss = { selectedDoubtForDetail = null }
            )
        }
    }
}

@Composable
fun FacultyStatCard(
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
fun FacultyDoubtCard(query: Query, onOpenDetail: () -> Unit) {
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
        onClick = onOpenDetail,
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

            Text("Student: ${query.studentName.ifBlank { "Student" }} (${query.studentUid.ifBlank { "UID" }})", fontSize = 12.sp, color = SecondaryText)
            Text(query.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(query.description, fontSize = 13.sp, color = SecondaryText, maxLines = 2)

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(formattedDate, fontSize = 11.sp, color = Color.Gray)
                Text("Tap to Review & Answer →", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
            }
        }
    }
}

@Composable
fun FacultyDoubtResponseDialog(
    query: Query,
    facultyViewModel: FacultyViewModel,
    onDismiss: () -> Unit
) {
    var responseText by remember { mutableStateOf(query.response) }
    var selectedStatus by remember { mutableStateOf(if (query.status.isBlank() || query.status == "open") "pending" else query.status) }
    var statusDropdownExpanded by remember { mutableStateOf(false) }

    val formattedDate = try {
        SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(query.createdAt))
    } catch (_: Exception) { "Recent" }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Review & Resolve Doubt", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Student: ${query.studentName} (${query.studentUid})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PrimaryPurple)
                Text("Course: ${query.courseCode.ifBlank { "CSE 202" }} • $formattedDate", fontSize = 11.sp, color = SecondaryText)

                Spacer(modifier = Modifier.height(8.dp))

                Text("Question Title:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(query.title, fontSize = 14.sp, color = PrimaryText)

                Spacer(modifier = Modifier.height(8.dp))

                Text("Description:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(query.description, fontSize = 13.sp, color = SecondaryText)

                Spacer(modifier = Modifier.height(16.dp))

                Text("Update Status:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Box {
                    OutlinedButton(onClick = { statusDropdownExpanded = true }) {
                        Text("Status: ${selectedStatus.replace("_", " ").uppercase()}")
                    }
                    DropdownMenu(
                        expanded = statusDropdownExpanded,
                        onDismissRequest = { statusDropdownExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("PENDING") },
                            onClick = { selectedStatus = "pending"; statusDropdownExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("IN PROGRESS") },
                            onClick = { selectedStatus = "in_progress"; statusDropdownExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("RESOLVED") },
                            onClick = { selectedStatus = "resolved"; statusDropdownExpanded = false }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                CustomTextField(
                    value = responseText,
                    onValueChange = { responseText = it },
                    label = "Write your official answer...",
                    singleLine = false,
                    modifier = Modifier.height(120.dp)
                )
            }
        },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CustomButton(
                    text = "Submit Answer",
                    onClick = {
                        val finalStatus = if (selectedStatus == "pending" && responseText.isNotBlank()) "resolved" else selectedStatus
                        facultyViewModel.updateQueryStatusAndAnswer(query.queryId, finalStatus, responseText)
                        onDismiss()
                    }
                )

                OutlinedButton(
                    onClick = {
                        facultyViewModel.updateQueryStatusAndAnswer(query.queryId, "resolved", responseText)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mark as Resolved")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun FacultyDirectoryCard(faculty: User) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PrimaryPurple.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(faculty.fullName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryText)
                Text("${faculty.designation} • ${faculty.department}", fontSize = 12.sp, color = SecondaryText)
                Text("UID: ${faculty.uid}", fontSize = 10.sp, color = PrimaryPurple, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
