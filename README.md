# AskFaculty-AI 🎓

### An AI-Powered Academic Assistance and Faculty Collaboration Platform

AskFaculty-AI is an Android application designed to bridge the communication gap between students and faculty through intelligent academic assistance, interactive learning tools, and seamless academic collaboration.

The application provides dedicated experiences for students and faculty, enabling students to ask academic questions, interact with AI-powered learning features, and connect with faculty members while allowing faculty to manage student queries and academic interactions.

---

## 📌 Table of Contents

- [About the Project](#-about-the-project)
- [Objectives](#-project-objectives)
- [Key Features](#-key-features)
- [Application Modules](#-application-modules)
- [Technology Stack](#-technology-stack)
- [Application Architecture](#-application-architecture)
- [Project Structure](#-project-structure)
- [Installation and Setup](#-installation-and-setup)
- [Configuration](#-configuration)
- [Screenshots](#-screenshots)
- [Future Enhancements](#-future-enhancements)
- [Contributing](#-contributing)
- [Author](#-author)

---

## 📖 About the Project

AskFaculty-AI is an AI-powered academic Android application developed to improve interaction between students and faculty members within an educational institution.

Traditional academic communication often involves delays in getting answers, difficulty finding the appropriate faculty member, and limited access to personalized academic assistance.

AskFaculty-AI addresses these challenges by bringing academic communication, AI-powered assistance, and student-faculty collaboration together in one mobile application.

The application supports two primary user roles:

- **Student:** Access academic assistance, ask questions, interact with AI-powered tools, and manage their academic profile.
- **Faculty:** Access faculty-specific features, view student queries, manage their profile, and communicate with students.

---

## 🎯 Project Objectives

1. Develop a centralized Android platform for student-faculty communication.
2. Provide AI-powered academic assistance to support student learning.
3. Simplify the process of asking and managing academic queries.
4. Introduce AI-assisted quiz generation and interactive learning.
5. Provide role-based interfaces for students and faculty.
6. Improve accessibility and efficiency in academic collaboration.

---

## ✨ Key Features

### 👨‍🎓 Student Module

- Student registration and login.
- Personalized student dashboard.
- Student profile management.
- Ask Faculty functionality.
- Academic query management.
- AI-powered academic assistance.
- AI quiz generation.
- Interactive quiz interface.
- Quiz results and performance feedback.
- Notification management.
- Application settings.

### 👩‍🏫 Faculty Module

- Faculty registration and login.
- Faculty dashboard.
- Faculty profile management.
- View student academic queries.
- Faculty directory and discovery.
- Student-faculty interaction.
- Notifications and application settings.

### 🤖 AI-Powered Features

- AI academic assistant.
- AI-powered question answering.
- AI quiz generation.
- Interactive learning support.
- AI integration through Google's Gemini API.

### 🔐 Authentication and User Management

- Separate student and faculty authentication screens.
- Role-based application navigation.
- User profile management.
- Input validation.
- Authentication repository.

---

## 🧩 Application Modules

| Module | Description |
|---|---|
| Authentication | Student and faculty registration and login |
| Student Dashboard | Student-specific application dashboard |
| Faculty Dashboard | Faculty-specific application dashboard |
| AI Assistant | AI-powered academic assistance |
| AI Quiz Generator | Generates quizzes using AI |
| Quiz Module | Interactive quiz experience |
| Ask Faculty | Academic query submission |
| Faculty Directory | Faculty discovery |
| Notifications | Notification management |
| Profile Management | User profile information |
| Settings | Application preferences |

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Android Studio | Android development environment |
| Jetpack Compose | Modern declarative UI development |
| Material 3 | UI components and design system |
| MVVM | Application architecture |
| Kotlin Coroutines | Asynchronous programming |
| Firebase | Backend integration |
| Google Gemini API | AI-powered academic assistance |
| Gradle Kotlin DSL | Project build configuration |
| Git and GitHub | Version control and collaboration |

---

## 🏗️ Application Architecture

AskFaculty-AI follows the Model-View-ViewModel (MVVM) architectural pattern to maintain separation of concerns, improve maintainability, and organize application components.

### Architecture Components

**1. UI Layer (View)**
- Jetpack Compose screens.
- Reusable UI components.
- Navigation and application themes.
- Student and faculty interfaces.

**2. ViewModel Layer**
- Authentication ViewModel.
- Chat ViewModel.
- Faculty ViewModel.
- Notification ViewModel.
- Quiz ViewModel.
- Student ViewModel.

**3. Data Layer**
- Authentication repository.
- Chat repository.
- Faculty directory repository.
- Notification repository.
- Query repository.
- Quiz repository.
- User repository.

**4. AI Integration Layer**
- Gemini AI service.
- AI prompt templates.
- AI-powered academic assistance.
- Quiz generation functionality.

### Architecture Flow

`UI → ViewModel → Repository → Data Source`

This architecture helps keep UI components independent from business logic and data management.

---

## 📂 Project Structure

```text
AskFaculty-AI/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/askfaculty/
│   │   │   │
│   │   │   ├── data/
│   │   │   │   ├── ai/
│   │   │   │   ├── model/
│   │   │   │   └── repository/
│   │   │   │
│   │   │   ├── local/
│   │   │   │
│   │   │   ├── ui/
│   │   │   │   ├── components/
│   │   │   │   ├── navigation/
│   │   │   │   ├── screens/
│   │   │   │   ├── theme/
│   │   │   │   └── utils/
│   │   │   │
│   │   │   ├── viewmodel/
│   │   │   │
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   ├── androidTest/
│   │   └── test/
│   │
│   ├── build.gradle.kts
│   └── proguard-rules.pro
│
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
│
├── .gitignore
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── settings.gradle.kts
│
└── README.md
```

---

## 💻 Installation and Setup

Follow these steps to run AskFaculty-AI locally.

### Prerequisites

- Android Studio
- Android SDK
- JDK compatible with the project's Gradle configuration
- Git
- Firebase project configuration
- Gemini API credentials (if using AI functionality)

### Step 1: Clone the Repository

```bash
git clone https://github.com/Meera-Krishna/AskFaculty-AI.git
```

### Step 2: Navigate to the Project

```bash
cd AskFaculty-AI
```

### Step 3: Open in Android Studio

1. Launch Android Studio.
2. Select **Open**.
3. Choose the cloned AskFaculty-AI directory.
4. Allow Gradle to synchronize the project.
5. Wait for dependency downloads to complete.

### Step 4: Configure Firebase

1. Open the Firebase Console.
2. Create or select your Firebase project.
3. Register your Android application using its actual application ID.
4. Download the `google-services.json` configuration file.
5. Place it inside the `app/` directory.
6. Ensure the required Firebase Gradle plugins and dependencies are configured.

### Step 5: Configure Gemini API

1. Obtain your Gemini API credentials.
2. Configure the API key using a secure local configuration method.
3. Ensure that credentials are not committed to GitHub.
4. Verify the Gemini service configuration before running AI features.

### Step 6: Run the Application

1. Connect an Android device or start an emulator.
2. Select the application run configuration.
3. Click **Run ▶** in Android Studio.
4. Wait for the application to install and launch.

---

## 🔑 Configuration

Some integrations require individual developer configuration.

| Configuration | Requirement |
|---|---|
| Firebase | Own Firebase project and configuration |
| Gemini API | Valid API credentials |
| Android SDK | Compatible installed SDK |
| Gradle | Project-compatible Gradle configuration |

**Security Note:** Never upload API keys, service credentials, private configuration files, or sensitive user data to a public GitHub repository.

---

## 📱 Screenshots

Application screenshots will be added here to demonstrate the user interface and application functionality.

Suggested screenshots:

| Screen | Description |
|---|---|
| Welcome Screen | Application introduction |
| Student Login | Student authentication |
| Faculty Login | Faculty authentication |
| Student Dashboard | Student home interface |
| Faculty Dashboard | Faculty home interface |
| AI Assistant | AI academic assistance |
| AI Quiz Generator | Quiz generation |
| Ask Faculty | Academic query interface |
| Profile Screen | User profile management |

To add screenshots, create a `screenshots` folder in the repository and insert images using:

```markdown
![Student Dashboard](screenshots/student-dashboard.png)
```

---

## 🚀 Future Enhancements

The following features can be considered for future development:

- Real-time student-faculty messaging.
- Advanced academic analytics.
- Personalized learning recommendations.
- Improved AI-generated academic content.
- Advanced quiz performance tracking.
- File and document sharing.
- Push notification integration.
- Enhanced faculty search and filtering.
- Accessibility and multilingual support.

---

## 🤝 Contributing

Contributions, suggestions, and improvements are welcome.

To contribute:

1. Fork the repository.
2. Create a new feature branch.
3. Make your changes.
4. Commit your changes with a meaningful message.
5. Push the branch to your fork.
6. Submit a pull request.

---

## 👩‍💻 Author

**Meera Krishna**

B.Tech – Computer Science and Engineering

GitHub: [@Meera-Krishna](https://github.com/Meera-Krishna)

Project Repository: [AskFaculty-AI](https://github.com/Meera-Krishna/AskFaculty-AI)

---

## 📄 License

No license has currently been specified for this repository. A license can be added when the project distribution terms are decided.

---

<p align="center">

**AskFaculty-AI**

*Bridging Students, Faculty, and Artificial Intelligence.*

Developed with ❤️ using Kotlin and Android Studio.

</p>
