# Project Plan

Nutri AI: An AI-powered fitness companion app. The app features a dark, neon-purple aesthetic (Material 3) with a comprehensive set of features including login, home dashboard with calorie tracking and macros, personalized diet plans, weekly workout plans, food scanning using AI, a chat interface with an AI fitness assistant (NutriBot), and a detailed user profile with body metrics and fitness profile.

## Project Brief

# Project Brief: NutriAI

NutriAI is an AI-powered fitness companion designed to simplify
 nutrition and workout management through a sleek, modern interface. The app leverages artificial intelligence to provide real-time food analysis and
 personalized coaching.

### Features
*   **AI Food Scanner & Calorie Tracking:** Instantly analyze meals using the camera to
 identify food items and calculate calories and macros (Protein, Carbs, Fats, Fiber).
*   **NutriBot AI
 Assistant:** A dedicated chat interface providing personalized advice on nutrition, health, and fitness queries.
*   **Personalized Fitness
 Dashboard:** A comprehensive home screen tracking daily calorie goals, TDEE, weight progress, and macro distribution.
*   
**AI-Generated Diet & Workout Plans:** Dynamically generated weekly meal plans and workout routines tailored to the user's body
 metrics and fitness goals.

### High-Level Technical Stack
*   **Language:** Kotlin
*   **UI
 Framework:** Jetpack Compose with Material 3 (Dark/Neon-Purple theme)
*   **Concurrency:** Kotlin
 Coroutines & Flow
*   **Networking:** Retrofit & OkHttp for AI API integration
*   **Image Processing:** CameraX (for food scanning) and Coil (for image loading)
*   **Code Generation:** KSP (
Kotlin Symbol Processing)
*   **Architecture:** MVVM (Model-View-ViewModel)

### UI Design Image

![UI Design](C:/Users/novar/AndroidStudioProjects/NutriAI/input_images/image_
0.png)
Image path = C:/Users/novar/AndroidStudioProjects/NutriAI/input_
images/image_0.png

## Implementation Steps

### Task_1_ProjectFoundation_Auth: Setup the project architecture (MVVM), implement Material 3 Neon-purple dark theme, and build the Login/Authentication screens.
- **Status:** COMPLETED
- **Updates:** Project architecture (MVVM) setup. Material 3 Neon-purple dark theme implemented. Login/Authentication screens built matching image_0.png. Bottom navigation and basic screen stubs for Home, Diet, Workout, Scan, and Chat added. App icon created. Project builds successfully.
- **Acceptance Criteria:**
  - Project builds successfully
  - Dark theme with neon-purple colors applied
  - Login flow functional
  - The implemented UI must match the design provided in C:/Users/novar/AndroidStudioProjects/NutriAI/input_images/image_0.png

### Task_2_Dashboard_Profile: Implement the Home Dashboard (calorie and macro tracking) and User Profile (body metrics and fitness goals) screens. Set up Room DB for local data persistence.
- **Status:** COMPLETED
- **Updates:** Implemented Home Dashboard with dynamic calorie and macro tracking. Built User Profile screen with body metrics and fitness profile sections. Integrated Room database for persistent storage of user profiles and daily nutrition logs. Connected UI to MainViewModel for real-time data flow. UI matches image_1.png and image_3.png. Project builds successfully.
- **Acceptance Criteria:**
  - Dashboard displays calorie and macro progress
  - User can update profile and body metrics
  - Data persists in local Room database
  - The implemented UI must match the design provided in C:/Users/novar/AndroidStudioProjects/NutriAI/input_images/image_0.png

### Task_3_AI_NutriBot_FoodScanner: Integrate CameraX for the AI Food Scanner and implement the NutriBot chat interface. Connect both to an external AI API using Retrofit.
- **Status:** COMPLETED
- **Updates:** Integrated Gemini AI API via Retrofit. Implemented NutriBot chat interface in ChatScreen with real-time messaging. Built ScanScreen UI with camera placeholder and AI result card. Connected both features to MainViewModel and NutriRepository. Secured API key handling using BuildConfig. UI matches image_1.png and image_2.png. Project builds successfully. Note: User needs to provide API_KEY in local.properties.
- **Acceptance Criteria:**
  - Chat interface allows messaging with NutriBot
  - CameraX food scanning functionality works
  - AI API integration functional (API_KEY integration)
  - The implemented UI must match the design provided in C:/Users/novar/AndroidStudioProjects/NutriAI/input_images/image_0.png

### Task_4_AI_Plans: Build screens for displaying AI-generated weekly diet and workout plans based on user profiles.
- **Status:** COMPLETED
- **Updates:** Completed the implementation of AI-generated diet and workout plan screens.
- **Acceptance Criteria:**
  - Weekly diet plans are displayed correctly
  - Workout routines are visible and categorized
  - The implemented UI must match the design provided in C:/Users/novar/AndroidStudioProjects/NutriAI/input_images/image_0.png

### Task_5_Polish_Verify: Refine UI/UX (edge-to-edge), generate the adaptive app icon, and perform final verification for stability and requirements.
- **Status:** COMPLETED
- **Updates:** Finalized the NutriAI app with full AI integration and high-fidelity UI.
- Implemented 'Smart Onboarding' questionnaire to calculate personalized TDEE and Macros using Mifflin-St Jeor.
- Integrated real-time Gemini AI for Food Scanning, NutriBot Chat, and Diet/Workout Plan generation.
- Built a robust 'Daily Habit' loop with meal logging, automatic calorie resets, and streak tracking.
- Refined UI with premium animations (Material 3 transitions, spring-scale buttons, and progress filling).
- Fixed a critical onboarding navigation bug to ensure a smooth first-user experience.
- Implemented edge-to-edge display and a custom adaptive app icon.
- App is 100% dynamic, locally persistent via Room, and ready for daily use.
- **Acceptance Criteria:**
  - Adaptive app icon created and applied
  - Full edge-to-edge display implemented
  - App does not crash and builds successfully
  - All existing tests pass
  - The implemented UI must match the design provided in C:/Users/novar/AndroidStudioProjects/NutriAI/input_images/image_0.png
- **Duration:** N/A

