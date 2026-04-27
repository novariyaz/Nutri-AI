# 🚀 NutriAI: Intelligence in Every Bite

**NutriAI** is a production-grade, AI-powered health and fitness companion designed to turn your nutrition journey into a high-tech, rewarding game. Built with a futuristic "Neon Dark" aesthetic and powered by a **Hybrid Intelligence System**, NutriAI acts as your personal dietitian, fitness coach, and accountability partner—working flawlessly both online and offline.

---

## 💎 The "Stable v4" Advantage: Hybrid Intelligence
Unlike standard fitness apps, NutriAI v4 uses a sophisticated **Decision Engine** to manage data flow:
1.  **Local Logic Engine**: Centralized Mifflin-St Jeor TDEE, macro calculations, and rule-based workout generators.
2.  **Pseudo-RAG System**: An offline chatbot using a structured knowledge base for instant responses.
3.  **AI Enhancement Layer**: Leverages Google Gemini 1.5/2.0 Flash for deep, personalized insights when available.
4.  **Automatic Fallback**: If the API hits a rate limit or goes offline, the app silently switches to local logic—ensuring **zero downtime**.

---

## ✨ Key Features

### 🤖 NutriBot: Advanced Context-Aware Chat
*   **Offline RAG**: Scored retrieval matching finds the best match in the local knowledge base.
*   **Data Injection**: The bot reads your real-time intake and goals to give personalized advice (e.g., "Your protein is 30% low, add eggs!").
*   **Explainability**: Features a "Why this suggestion?" button to show the scientific reasoning behind AI advice.

### 🍱 AI Plan Generators (Professional Grade)
*   **Clinical Dietitian**: Generates scientific meal breakdowns with exact portions and budget tracking (₹).
*   **Strength Specialist**: Creates elite workout routines with Sets, Reps, RPE, and Rest periods.

### 📸 Smart Food Scanner & Search
*   **Visual Recognition**: Identify meals instantly via camera or barcode.
*   **Offline Database Search**: A perfectly aligned, responsive manual search for 60+ common foods for instant logging.

### 🎮 Premium UX & Gamification
*   **Victory Animations**: "Magic Strike-out" effects and glowing popups for goal completion.
*   **XP & Level System**: Earn experience points for logging data and maintaining streaks (Beginner → Elite).
*   **Haptic Feedback**: Tactile confirmation for every major user interaction.

### 👹 Aggressive Meme Notifications
*   **Tiered Accountability**: Sarcastic, Gen-Z meme-style reminders that escalate in intensity if you haven't hit your goals by evening.

---

## 🛠️ Technical Stack
*   **Language**: Kotlin (Modern Android)
*   **UI Framework**: Jetpack Compose (Declarative UI)
*   **State Management**: Centralized NutritionState with Lifecycle-aware flows.
*   **AI Engine**: Google Gemini API (with Self-Healing fallback logic).
*   **Database**: Room (Local storage) + SharedPreferences (Path Caching).
*   **Background Tasks**: WorkManager (Hourly check-ins).
*   **Security**: ProGuard/R8 Obfuscation & Resource Shrinking.

---

## 🚀 Installation & Deployment

1.  **Clone the Repository**:
    ```bash
    git clone https://github.com/novariyaz/Nutri-AI.git
    ```
2.  **Setup API Key**: Add your Gemini key to `local.properties`:
    ```properties
    API_KEY=your_google_ai_studio_key_here
    ```
3.  **Build**: Open in Android Studio and run the `app-debug.apk` or `assembleRelease` for production.

---

## 📁 Project Structure
*   `ui/splash`: Cinematic entry every launch.
*   `ui/components`: Reusable "Neon Dark" UI elements.
*   `util/LogicEngine`: Scientific formulas for TDEE/Macros.
*   `util/KnowledgeBase`: Structured retrieval for offline chat.
*   `viewmodel/NutritionState`: Single source of truth for the entire app.

---

**NutriAI isn't just a tracker—it's a revolution in personal health management.** 🏆🏆🏆🏆🏆
