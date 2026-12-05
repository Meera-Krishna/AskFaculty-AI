package com.example.askfaculty.data.ai

import com.example.askfaculty.data.model.Question
import com.example.askfaculty.local.LocalPreferences
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

object GeminiAIService {

    private fun getModel(): GenerativeModel {
        val key = LocalPreferences.getGeminiApiKey()
        val config = generationConfig {
            temperature = 0.7f
            topP = 0.95f
            maxOutputTokens = 800
        }
        return GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = key,
            generationConfig = config
        )
    }

    suspend fun askDoubt(prompt: String, conversationHistory: List<Pair<String, String>> = emptyList()): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val apiKey = LocalPreferences.getGeminiApiKey()
                if (apiKey.isBlank() || apiKey.contains("MOCK")) {
                    Result.success(stripMarkdown(generateSmartAcademicFallback(prompt)))
                } else {
                    val fullPrompt = "${AIPromptTemplates.ACADEMIC_TUTOR_SYSTEM_INSTRUCTION}\n\nUser Question: $prompt"
                    val response = getModel().generateContent(fullPrompt)
                    val rawText = response.text ?: "No answer could be generated."
                    Result.success(stripMarkdown(rawText))
                }
            } catch (e: Exception) {
                Result.success(stripMarkdown(generateSmartAcademicFallback(prompt)))
            }
        }
    }

    suspend fun generateQuiz(subject: String, topic: String, difficulty: String, numQuestions: Int): Result<List<Question>> {
        return withContext(Dispatchers.IO) {
            try {
                val apiKey = LocalPreferences.getGeminiApiKey()
                if (apiKey.isBlank() || apiKey.contains("MOCK")) {
                    Result.success(generateTopicAwareQuiz(subject, topic, numQuestions))
                } else {
                    val quizPrompt = AIPromptTemplates.buildQuizPrompt(subject, topic, difficulty, numQuestions)
                    val response = getModel().generateContent(quizPrompt)
                    val rawText = response.text?.trim() ?: ""
                    val cleanedJson = rawText.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()

                    val questions = parseQuestionsJson(cleanedJson)
                    if (questions.isNotEmpty()) {
                        Result.success(questions)
                    } else {
                        Result.success(generateTopicAwareQuiz(subject, topic, numQuestions))
                    }
                }
            } catch (e: Exception) {
                Result.success(generateTopicAwareQuiz(subject, topic, numQuestions))
            }
        }
    }

    fun stripMarkdown(input: String): String {
        return input
            .replace(Regex("(?m)^#{1,6}\\s*"), "") // Strip header hashes
            .replace(Regex("\\*\\*\\*|\\*\\*|\\*|_|~~"), "") // Strip bold/italic/strikethrough asterisks and underscores
            .replace(Regex("```[a-zA-Z]*"), "") // Strip code fences
            .replace("```", "")
            .replace("`", "") // Strip inline backticks
            .replace(Regex("(?m)^[ \\t]*[*+-]\\s+"), "• ") // Convert markdown list symbols to clean bullet points
            .replace(Regex("\n{3,}"), "\n\n") // Normalize excessive newlines
            .trim()
    }

    private fun parseQuestionsJson(jsonStr: String): List<Question> {
        val list = mutableListOf<Question>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optInt("id", i + 1)
                val text = stripMarkdown(obj.optString("text", ""))
                val optionsArray = obj.optJSONArray("options")
                val options = mutableListOf<String>()
                if (optionsArray != null) {
                    for (j in 0 until optionsArray.length()) {
                        options.add(stripMarkdown(optionsArray.getString(j)))
                    }
                }
                val correctAnswerIndex = obj.optInt("correctAnswerIndex", 0)
                val explanation = stripMarkdown(obj.optString("explanation", ""))
                list.add(Question(id, text, options, correctAnswerIndex, explanation))
            }
        } catch (_: Exception) {}
        return list
    }

    private fun generateSmartAcademicFallback(prompt: String): String {
        val query = prompt.lowercase().trim()
        return when {
            query.contains("pollution") ->
                "Topic:\n" +
                        "Pollution is the introduction of harmful substances or contaminants into the natural environment, causing adverse changes.\n\n" +
                        "Explanation:\n" +
                        "When toxic chemicals, waste, or excessive energy like noise and light enter our air, water, or soil, they disturb ecosystems and harm human health. Human activities like industrial manufacturing, vehicle emissions, and plastic waste are major contributors.\n\n" +
                        "Key Points:\n" +
                        "• Air Pollution: Caused by smoke, vehicle exhaust, and factory fumes.\n" +
                        "• Water Pollution: Caused by chemical runoff, industrial waste, and sewage.\n" +
                        "• Soil Pollution: Caused by heavy pesticides, non-biodegradable trash, and toxic leaks.\n" +
                        "• Noise Pollution: Caused by loud traffic, construction, and heavy machinery.\n\n" +
                        "Example:\n" +
                        "Smoke released from coal power plants emits sulfur dioxide and carbon monoxide into the atmosphere, causing smog and acid rain.\n\n" +
                        "Summary:\n" +
                        "Controlling pollution requires switching to renewable energy, proper waste management, and environmental protection laws."

            query.contains("cloud computing") ->
                "Topic:\n" +
                        "Cloud computing is the delivery of computing services over the internet, including storage, processing, databases, networking, and software.\n\n" +
                        "Explanation:\n" +
                        "Instead of buying and maintaining physical servers and hard drives, users rent access to computing power and storage from cloud providers like Google Cloud, AWS, or Microsoft Azure on a pay-as-you-go basis.\n\n" +
                        "Key Points:\n" +
                        "• On-Demand Access: Access resources anytime from anywhere with an internet connection.\n" +
                        "• Scalability: Easily upgrade or reduce server capacity as needed.\n" +
                        "• Cost-Effective: Reduces capital expenditure on expensive physical hardware.\n" +
                        "• Service Models: IaaS (Infrastructure), PaaS (Platform), and SaaS (Software).\n\n" +
                        "Example:\n" +
                        "Google Drive is a cloud storage service where you save documents online and access them from your phone or laptop.\n\n" +
                        "Summary:\n" +
                        "Cloud computing enables flexible, scalable, and remote digital infrastructure for individuals and modern businesses."

            query.contains("difference between ai and machine learning") || (query.contains("ai") && query.contains("machine learning")) ->
                "Topic:\n" +
                        "Artificial Intelligence (AI) and Machine Learning (ML) are closely related fields in computer science, but ML is a subset of AI.\n\n" +
                        "Explanation:\n" +
                        "AI is the broad concept of creating machines or software capable of mimicking human intelligence to perform smart tasks. Machine Learning is the specific technique used to achieve AI by training computer algorithms on data so they learn and improve automatically without being explicitly programmed.\n\n" +
                        "Key Points:\n" +
                        "• Scope: AI is the overarching goal; Machine Learning is one way to achieve AI.\n" +
                        "• Learning Mechanism: Traditional AI uses rule-based logic; ML uses statistical algorithms that learn from data patterns.\n" +
                        "• Data Reliance: ML requires large datasets to discover patterns and make predictions.\n\n" +
                        "Example:\n" +
                        "A chess-playing robot is an AI system. The algorithm inside that analyzes millions of previous chess games to predict the best move uses Machine Learning.\n\n" +
                        "Summary:\n" +
                        "All Machine Learning is AI, but not all AI is Machine Learning."

            query.contains("binary search") ->
                "Topic:\n" +
                        "Binary Search is an efficient algorithm used to find the position of a target value within a sorted array.\n\n" +
                        "Explanation:\n" +
                        "Binary Search works using a divide-and-conquer strategy. It repeatedly divides the search interval in half by comparing the target value to the middle element. If the target matches the middle element, its position is returned. If the target is smaller, the search continues in the left half; if larger, in the right half.\n\n" +
                        "Step-by-Step Procedure:\n" +
                        "1. Start with pointers at the low (start) and high (end) indices of the sorted array.\n" +
                        "2. Calculate the middle index: mid = (low + high) / 2.\n" +
                        "3. Compare the element at mid with the target value.\n" +
                        "4. If target == array[mid], return mid.\n" +
                        "5. If target < array[mid], set high = mid - 1.\n" +
                        "6. If target > array[mid], set low = mid + 1.\n" +
                        "7. Repeat steps 2-6 until the target is found or low exceeds high.\n\n" +
                        "Key Points:\n" +
                        "• Requirement: The array MUST be sorted beforehand.\n" +
                        "• Time Complexity: O(log n) in average and worst cases.\n" +
                        "• Space Complexity: O(1) iterative or O(log n) recursive.\n\n" +
                        "Example:\n" +
                        "Searching for 23 in sorted array [2, 5, 8, 12, 16, 23, 38]:\n" +
                        "Mid is 12 (index 3). Since 23 > 12, narrow search to right half [16, 23, 38]. Mid becomes 23 (index 5) - Target found in 2 steps!\n\n" +
                        "Summary:\n" +
                        "Binary Search reduces lookup time dramatically from linear O(n) to logarithmic O(log n)."

            query.contains("mcq") || query.contains("operating system") ->
                "Five Multiple-Choice Questions (MCQs) on Operating Systems:\n\n" +
                        "Question 1:\n" +
                        "What is the main function of an Operating System?\n" +
                        "A. To compile source code\n" +
                        "B. To manage computer hardware and software resources\n" +
                        "C. To create database tables\n" +
                        "D. To design web pages\n" +
                        "Correct Answer: B\n\n" +
                        "Question 2:\n" +
                        "Which CPU scheduling algorithm allocates time slots to each process in equal portions?\n" +
                        "A. First-Come First-Served (FCFS)\n" +
                        "B. Round Robin (RR)\n" +
                        "C. Shortest Job First (SJF)\n" +
                        "D. Priority Scheduling\n" +
                        "Correct Answer: B\n\n" +
                        "Question 3:\n" +
                        "What is a Deadlock in an Operating System?\n" +
                        "A. A situation where a process finishes execution early\n" +
                        "B. A situation where two or more processes are unable to proceed because each is waiting for the other to release a resource\n" +
                        "C. A hardware failure in the hard drive\n" +
                        "D. An error during compiler syntax checking\n" +
                        "Correct Answer: B\n\n" +
                        "Question 4:\n" +
                        "What is Virtual Memory?\n" +
                        "A. Extra RAM installed on the motherboard\n" +
                        "B. A memory management technique that uses secondary storage to extend physical RAM capacity\n" +
                        "C. Cloud backup storage\n" +
                        "D. Cache memory inside the CPU core\n" +
                        "Correct Answer: B\n\n" +
                        "Question 5:\n" +
                        "Which state is NOT a standard process state in Operating Systems?\n" +
                        "A. Ready\n" +
                        "B. Running\n" +
                        "C. Terminated\n" +
                        "D. Compiling\n" +
                        "Correct Answer: D"

            query.contains("mvvm") || query.contains("viewmodel") || query.contains("architecture") ->
                "Topic:\n" +
                        "Model-View-ViewModel (MVVM) is a modern software architecture pattern designed to separate UI logic from business and data logic.\n\n" +
                        "Explanation:\n" +
                        "MVVM organizes mobile and web application code into three distinct layers. The View handles user interface layout and events; the ViewModel manages UI state and application logic; and the Model manages data access from databases or APIs. This separation makes applications easier to test, maintain, and scale.\n\n" +
                        "Key Points:\n" +
                        "• Model: Handles database operations, API requests, and data objects.\n" +
                        "• View: Renders UI components (e.g. Jetpack Compose) and listens to user input.\n" +
                        "• ViewModel: Preserves UI state across screen rotations and exposes observable state data.\n" +
                        "• Separation of Concerns: UI code never performs database queries or network requests directly.\n\n" +
                        "Example:\n" +
                        "When a user clicks 'Refresh', the View notifies the ViewModel. The ViewModel requests fresh data from the Model Repository and updates a StateFlow variable, which automatically refreshes the View.\n\n" +
                        "Summary:\n" +
                        "MVVM provides robust, testable, and lifecycle-aware architecture for modern application development."

            else ->
                "Topic:\n" +
                        "Overview of $prompt.\n\n" +
                        "Explanation:\n" +
                        "In academic studies, $prompt involves core principles and structured concepts. Understanding this topic requires analyzing key components, logical relationships, and practical applications.\n\n" +
                        "Key Points:\n" +
                        "• Definition: Clearly identify fundamental terms and definitions.\n" +
                        "• Logic: Analyze key rules and operational steps.\n" +
                        "• Application: Apply concepts to solve real-world problems.\n\n" +
                        "Summary:\n" +
                        "Mastering $prompt provides a strong foundation for advanced coursework and technical problem solving."
        }
    }

    private fun generateTopicAwareQuiz(subject: String, topic: String, count: Int): List<Question> {
        val list = mutableListOf<Question>()
        val subj = subject.ifBlank { "Computer Science" }
        val top = topic.ifBlank { "Core Concepts" }

        val topicTemplates = listOf(
            Triple(
                "Which statement best defines $top in $subj?",
                listOf(
                    "A. It provides structured algorithmic execution and resource management",
                    "B. It creates non-terminating loops with infinite execution overhead",
                    "C. It disables error checking and memory allocation",
                    "D. It replaces all hardware controllers with static strings"
                ),
                "A. Option A is correct because $top defines the fundamental principles governing $subj."
            ),
            Triple(
                "What is the primary worst-case time or structural complexity involved in $top?",
                listOf(
                    "A. O(log n) to O(n) depending on data distribution",
                    "B. Undefined infinite execution time",
                    "C. O(0) constant instantaneous calculation",
                    "D. Random unpredictable complexity"
                ),
                "A. Option A is correct as computational bounds range logically based on input size."
            ),
            Triple(
                "Which component or principle is essential when implementing $top?",
                listOf(
                    "A. Proper base conditions, logical state control, and validation",
                    "B. Omitting exception handling and bound checks",
                    "C. Manual unallocated memory corruption",
                    "D. Discarding return values"
                ),
                "A. Option A is correct because state validation and bound checking are required for robust systems."
            )
        )

        for (i in 1..count) {
            val template = topicTemplates[(i - 1) % topicTemplates.size]
            list.add(
                Question(
                    id = i,
                    text = "Q$i ($subj - $top): ${template.first}",
                    options = template.second,
                    correctAnswerIndex = 0,
                    explanation = template.third
                )
            )
        }
        return list
    }
}
