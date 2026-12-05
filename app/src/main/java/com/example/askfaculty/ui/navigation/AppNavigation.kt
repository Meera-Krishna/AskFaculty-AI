package com.example.askfaculty.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.askfaculty.data.model.User
import com.example.askfaculty.data.repository.UserRepository
import com.example.askfaculty.ui.screens.ai.AIDoubtAssistantScreen
import com.example.askfaculty.ui.screens.ai.AIQuizGeneratorScreen
import com.example.askfaculty.ui.screens.ai.QuizResultScreen
import com.example.askfaculty.ui.screens.ai.QuizScreen
import com.example.askfaculty.ui.screens.auth.FacultyLoginScreen
import com.example.askfaculty.ui.screens.auth.FacultyRegistrationScreen
import com.example.askfaculty.ui.screens.auth.StudentLoginScreen
import com.example.askfaculty.ui.screens.auth.StudentRegistrationScreen
import com.example.askfaculty.ui.screens.faculty.FacultyDashboardScreen
import com.example.askfaculty.ui.screens.faculty.FacultyProfileScreen
import com.example.askfaculty.ui.screens.faculty.FacultyQueriesScreen
import com.example.askfaculty.ui.screens.notifications.NotificationScreen
import com.example.askfaculty.ui.screens.settings.SettingsScreen
import com.example.askfaculty.ui.screens.student.AskFacultyScreen
import com.example.askfaculty.ui.screens.student.StudentDashboardScreen
import com.example.askfaculty.ui.screens.student.StudentProfileScreen
import com.example.askfaculty.ui.screens.student.StudentQueriesScreen
import com.example.askfaculty.ui.screens.welcome.WelcomeScreen
import com.example.askfaculty.utils.Constants
import com.example.askfaculty.viewmodel.*

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    studentViewModel: StudentViewModel = viewModel(),
    facultyViewModel: FacultyViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel(),
    quizViewModel: QuizViewModel = viewModel(),
    notificationViewModel: NotificationViewModel = viewModel()
) {
    var loggedInUser by remember { mutableStateOf(UserRepository.getCurrentUser()) }

    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME
    ) {
        // Welcome Screen
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onStudentClick = { navController.navigate(Routes.buildLoginRoute(Constants.ROLE_STUDENT)) },
                onFacultyClick = { navController.navigate(Routes.buildLoginRoute(Constants.ROLE_FACULTY)) }
            )
        }

        // Student Login
        composable(
            route = Routes.LOGIN,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: Constants.ROLE_STUDENT
            if (role.equals(Constants.ROLE_STUDENT, ignoreCase = true)) {
                StudentLoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = { user ->
                        loggedInUser = user
                        navController.navigate(Routes.STUDENT_DASHBOARD) {
                            popUpTo(Routes.WELCOME) { inclusive = true }
                        }
                    },
                    onRegisterClick = { navController.navigate(Routes.buildRegistrationRoute(Constants.ROLE_STUDENT)) },
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                FacultyLoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = { user ->
                        loggedInUser = user
                        navController.navigate(Routes.FACULTY_DASHBOARD) {
                            popUpTo(Routes.WELCOME) { inclusive = true }
                        }
                    },
                    onRegisterClick = { navController.navigate(Routes.buildRegistrationRoute(Constants.ROLE_FACULTY)) },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        // Registration Screen
        composable(
            route = Routes.REGISTRATION,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: Constants.ROLE_STUDENT
            if (role.equals(Constants.ROLE_STUDENT, ignoreCase = true)) {
                StudentRegistrationScreen(
                    authViewModel = authViewModel,
                    onSuccess = { navController.popBackStack() },
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                FacultyRegistrationScreen(
                    authViewModel = authViewModel,
                    onSuccess = { navController.popBackStack() },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        // Student Dashboard
        composable(Routes.STUDENT_DASHBOARD) {
            val user = loggedInUser ?: User(fullName = "Student")
            StudentDashboardScreen(
                user = user,
                studentViewModel = studentViewModel,
                onNavigateToAskFaculty = { navController.navigate(Routes.ASK_FACULTY) },
                onNavigateToQueries = { navController.navigate(Routes.STUDENT_QUERIES) },
                onNavigateToAIDoubt = { navController.navigate(Routes.AI_DOUBT_ASSISTANT) },
                onNavigateToAIQuiz = { navController.navigate(Routes.AI_QUIZ_GENERATOR) },
                onNavigateToNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onNavigateToProfile = { navController.navigate(Routes.STUDENT_PROFILE) },
                onLogout = {
                    authViewModel.logout()
                    loggedInUser = null
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Faculty Dashboard
        composable(Routes.FACULTY_DASHBOARD) {
            val user = loggedInUser ?: User(fullName = "Faculty")
            FacultyDashboardScreen(
                user = user,
                facultyViewModel = facultyViewModel,
                onNavigateToQueries = { navController.navigate(Routes.FACULTY_QUERIES) },
                onNavigateToNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onNavigateToProfile = { navController.navigate(Routes.FACULTY_PROFILE) },
                onLogout = {
                    authViewModel.logout()
                    loggedInUser = null
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Ask Faculty Question Screen
        composable(Routes.ASK_FACULTY) {
            AskFacultyScreen(
                studentViewModel = studentViewModel,
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = {
                    navController.navigate(Routes.STUDENT_QUERIES) {
                        popUpTo(Routes.STUDENT_DASHBOARD)
                    }
                }
            )
        }

        // Student Questions Screen
        composable(Routes.STUDENT_QUERIES) {
            StudentQueriesScreen(
                studentViewModel = studentViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Student Profile Screen
        composable(Routes.STUDENT_PROFILE) {
            val user = loggedInUser ?: User(fullName = "Student")
            StudentProfileScreen(
                user = user,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Faculty Queries Screen
        composable(Routes.FACULTY_QUERIES) {
            FacultyQueriesScreen(
                facultyViewModel = facultyViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Faculty Profile Screen
        composable(Routes.FACULTY_PROFILE) {
            val user = loggedInUser ?: User(fullName = "Faculty")
            FacultyProfileScreen(
                user = user,
                onBackClick = { navController.popBackStack() }
            )
        }

        // AI Doubt Assistant Chat
        composable(Routes.AI_DOUBT_ASSISTANT) {
            AIDoubtAssistantScreen(
                chatViewModel = chatViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // AI Quiz Generator
        composable(Routes.AI_QUIZ_GENERATOR) {
            AIQuizGeneratorScreen(
                quizViewModel = quizViewModel,
                onBackClick = { navController.popBackStack() },
                onQuizReady = { navController.navigate(Routes.QUIZ_SCREEN) }
            )
        }

        // Interactive Quiz Screen
        composable(Routes.QUIZ_SCREEN) {
            QuizScreen(
                quizViewModel = quizViewModel,
                onBackClick = { navController.popBackStack() },
                onQuizCompleted = { score, total ->
                    navController.navigate(Routes.buildQuizResultRoute(score, total)) {
                        popUpTo(Routes.STUDENT_DASHBOARD)
                    }
                }
            )
        }

        // Quiz Result Screen
        composable(
            route = Routes.QUIZ_RESULT,
            arguments = listOf(
                navArgument("score") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val total = backStackEntry.arguments?.getInt("total") ?: 0
            QuizResultScreen(
                score = score,
                total = total,
                quizViewModel = quizViewModel,
                onDoneClick = {
                    navController.navigate(Routes.STUDENT_DASHBOARD) {
                        popUpTo(Routes.STUDENT_DASHBOARD) { inclusive = true }
                    }
                }
            )
        }

        // Notifications Screen
        composable(Routes.NOTIFICATIONS) {
            NotificationScreen(
                notificationViewModel = notificationViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Settings Screen
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onLogout = {
                    authViewModel.logout()
                    loggedInUser = null
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
