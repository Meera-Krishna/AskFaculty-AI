package com.example.askfaculty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.askfaculty.local.LocalPreferences
import com.example.askfaculty.ui.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        LocalPreferences.init(applicationContext)

        setContent {
            AskFacultyTheme {
                AppNavigation()
            }
        }
    }
}
