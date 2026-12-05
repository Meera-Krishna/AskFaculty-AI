package com.example.askfaculty.ui.navigation

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login/{role}"
    const val REGISTRATION = "registration/{role}"
    
    const val STUDENT_DASHBOARD = "student_dashboard"
    const val ASK_FACULTY = "ask_faculty"
    const val STUDENT_QUERIES = "student_queries"
    const val STUDENT_PROFILE = "student_profile"
    
    const val FACULTY_DASHBOARD = "faculty_dashboard"
    const val FACULTY_QUERIES = "faculty_queries"
    const val FACULTY_RESPONSE = "faculty_response/{queryId}"
    const val FACULTY_PROFILE = "faculty_profile"
    
    const val AI_DOUBT_ASSISTANT = "ai_doubt_assistant"
    const val AI_QUIZ_GENERATOR = "ai_quiz_generator"
    const val QUIZ_SCREEN = "quiz_screen"
    const val QUIZ_RESULT = "quiz_result/{score}/{total}"
    
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"

    fun buildLoginRoute(role: String) = "login/$role"
    fun buildRegistrationRoute(role: String) = "registration/$role"
    fun buildFacultyResponseRoute(queryId: String) = "faculty_response/$queryId"
    fun buildQuizResultRoute(score: Int, total: Int) = "quiz_result/$score/$total"
}
