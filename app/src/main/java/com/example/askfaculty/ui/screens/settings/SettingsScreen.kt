package com.example.askfaculty.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.askfaculty.AppBackground
import com.example.askfaculty.PrimaryPurple
import com.example.askfaculty.PrimaryText
import com.example.askfaculty.SecondaryText
import com.example.askfaculty.local.LocalPreferences
import com.example.askfaculty.ui.components.CustomButton
import com.example.askfaculty.ui.components.CustomTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onLogout: () -> Unit
) {
    var apiKeyText by remember { mutableStateOf(LocalPreferences.getGeminiApiKey()) }
    var apiKeySavedNotice by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val hasCustomKey = !apiKeyText.isBlank() && !apiKeyText.contains("MOCK")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Gemini AI Configuration Card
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryPurple)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gemini AI Integration", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryText)
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (hasCustomKey) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                        ) {
                            Text(
                                text = if (hasCustomKey) "Live Key Active" else "Smart Tutor Mode",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasCustomKey) Color(0xFF2E7D32) else Color(0xFFE65100),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Configure your official Google Gemini API Key (AIzaSy...) for real live AI Tutor responses and AI Quiz generation.",
                        fontSize = 12.sp,
                        color = SecondaryText
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    CustomTextField(
                        value = apiKeyText,
                        onValueChange = { apiKeyText = it },
                        label = "Gemini API Key (AIzaSy...)",
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = PrimaryPurple) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    CustomButton(
                        text = "Save Gemini API Key",
                        onClick = {
                            LocalPreferences.saveGeminiApiKey(apiKeyText)
                            apiKeySavedNotice = "Gemini API Key saved successfully!"
                        }
                    )
                }
            }

            // Account & Security Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Account & System", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryText)
                    Spacer(modifier = Modifier.height(12.dp))

                    SettingsTile(
                        icon = Icons.Default.LockReset,
                        title = "Password Recovery",
                        subtitle = "Reset account credentials",
                        onClick = {}
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF0F0F0))

                    SettingsTile(
                        icon = Icons.Default.Info,
                        title = "About AskFaculty AI",
                        subtitle = "Version 1.0.0 (Production)",
                        onClick = {}
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF0F0F0))

                    SettingsTile(
                        icon = Icons.Default.DeleteForever,
                        title = "Delete Account",
                        subtitle = "Permanently delete account and user data",
                        titleColor = Color.Red,
                        onClick = { showDeleteDialog = true }
                    )
                }
            }
        }

        apiKeySavedNotice?.let { msg ->
            AlertDialog(
                onDismissRequest = { apiKeySavedNotice = null },
                title = { Text("Settings Saved", fontWeight = FontWeight.Bold) },
                text = { Text(msg) },
                confirmButton = {
                    Button(
                        onClick = { apiKeySavedNotice = null },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        Text("OK")
                    }
                }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Account", fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to delete your account? All saved queries, responses, and AI conversation history will be permanently erased.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteDialog = false
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    titleColor: Color = PrimaryText,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = if (titleColor == Color.Red) Color.Red else PrimaryPurple, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = titleColor)
                Text(subtitle, fontSize = 12.sp, color = SecondaryText)
            }
        }
    }
}
