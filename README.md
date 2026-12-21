# Simple Contacts Manager

A feature-rich Android Contacts Management application built with **Kotlin**, **XML Layouts**, **ViewBinding**, **Room Local Database**, **Implicit Intents**, and an **AI-powered Gemini Assistant Agent** capable of autonomous function calling.

---

##  Key Features

###  Contact Management (Full CRUD)
- **Create:** Add new contacts with name, phone number, email, and favorite status validation.
- **Read:** View contact details with automatically generated name initials avatars.
- **Update:** Modify contact details and toggle favorite status seamlessly.
- **Delete:** Remove contacts with instant database sync.

###  Search & Filtering
- **Real-Time Search:** Live filtering across names and phone numbers.
- **Favorite Prioritization:** Favorite contacts are prioritized and sorted at the top of the list.
- **State Preservation:** Search state persists seamlessly across screen rotations.

###  Quick Actions (Implicit Intents)
- **Direct Phone Dialing:** Launch system dialer with `Intent.ACTION_DIAL`.
- **SMS Messaging:** Send direct messages via `Intent.ACTION_SENDTO`.
- **Email Dispatch:** Compose emails via `Intent.ACTION_SENDTO`.
- **System Share Sheet:** Share contact details across other apps via `Intent.ACTION_SEND`.

###  AI Gemini Assistant Agent (Autonomous Tool Calling)
- Powered by **Gemini 3.5 Flash Lite** with autonomous **Function Calling**.
- Interacts via natural language chat interface (`AgentActivity`).
- Equipped with 5 tools executing direct operations on Room Database:
  1. `search_contacts`: Search contacts by name or phone fragment.
  2. `add_contact`: Create new contacts with validation.
  3. `update_contact`: Modify existing contact fields by ID.
  4. `delete_contact`: Remove contacts by ID.
  5. `toggle_favorite`: Toggle favorite status.

###  Companion Flutter Project
- Includes an independent Flutter companion application located in the `flutter_contacts/` directory.

---

##  Architecture & Component Mapping

The application follows the **MVVM / Repository Pattern** ensuring separation of concerns:

```
app/src/main/java/com/example/myapplication2/
├── MainActivity.kt               # Main list screen, live search & navigation
├── ContactDetailActivity.kt      # Detailed view & quick action intents
├── ContactEditActivity.kt        # Form validation for create/update operations
├── AgentActivity.kt              # Interactive AI Assistant chat UI
│
├── data/                         # Data Persistence Layer
│   ├── Contact.kt                # Room Entity (@Entity)
│   ├── ContactDao.kt             # Room Data Access Object (@Dao)
│   ├── ContactDatabase.kt        # Room Database Singleton instance
│   ├── ContactRepository.kt      # Single source of truth repository
│   └── ContactValidator.kt       # Input validation logic
│
├── agent/                        # AI Agentic Layer
│   ├── AgentModels.kt            # ToolCall & ToolResult data structures
│   ├── AgentTool.kt              # OpenAPI function declarations
│   ├── ContactAgent.kt           # Autonomous tool execution engine
│   └── GeminiClient.kt           # Gemini API client & conversation loop
│
└── UI/                           # Custom Views & Intent Helpers
    ├── ContactAdapter.kt         # Custom ArrayAdapter for ListView
    └── ContactIntents.kt         # Implicit Intent helper extensions
```

---

##  CRUD Mapping Matrix

| Operation | User Action / AI Tool | Implementation | Data Source |
| :--- | :--- | :--- | :--- |
| **Create** | Tap "Add Contact" OR ask Assistant | `ContactEditActivity` / `ContactAgent.add()` | `ContactDao.insert()` |
| **Read** | Launch app OR search query | `MainActivity` / `ContactAgent.search()` | `ContactDao.getAllContacts()` / `searchContacts()` |
| **Update** | Tap "Edit" OR ask Assistant | `ContactEditActivity` / `ContactAgent.update()` | `ContactDao.update()` |
| **Delete** | Tap "Delete" OR ask Assistant | `ContactDetailActivity` / `ContactAgent.delete()` | `ContactDao.delete()` |
| **Favorite** | Toggle checkbox OR ask Assistant | `ContactDetailActivity` / `ContactAgent.toggleFavorite()` | `ContactDao.update()` |

---

##  Getting Started & Configuration

### Prerequisites
- Android Studio Ladybug or newer
- Android SDK 35/37 (Minimum SDK 24)
- JDK 17+

###  1. Setup Gemini API Key
The AI Assistant requires a valid Gemini API key.
1. Obtain a free API key from [Google AI Studio](https://aistudio.google.com/app/apikey).
2. Open or create `local.properties` in the root project directory.
3. Add the following key entry:
   ```properties
   GEMINI_API_KEY=your_actual_gemini_api_key_here
   ```
*(Note: `local.properties` is gitignored to protect secret credentials).*

###  2. Build & Run
1. Open the project in Android Studio.
2. Select the `app` run configuration and target an Android device or emulator.
3. Press **Run** (`Shift + F10`).

---

##  Testing Coverage

The project maintains comprehensive unit and UI test suites:

### Unit Tests (JUnit 4 & Mockito)
Tests repository methods, validation rules, and agent tool executions.
```powershell
.\gradlew.bat :app:testDebugUnitTest
```
* **Coverage:** `ContactValidatorTest`, `ContactRepositoryTest`, `ContactAgentTest` (15 passing tests).

### UI Tests (Espresso)
Automated end-to-end user interface testing with isolated database cleanup.
```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```
* **Coverage:** `ContactFlowTest` (Flow validation for adding contacts, searching, and UI assertions).
