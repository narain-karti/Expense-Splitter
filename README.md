# 💰 Splitify — Expense Splitter & Financial Planner

A professional, feature-rich Android expense management app built with **Kotlin**, **Jetpack Compose**, and **Material Design 3**. Splitify helps you split expenses across groups, track budgets, manage wallets, and plan finances — all from a beautifully designed native interface.

---

## ✨ Features

### 🏠 Core Expense Tracking
- **Spaces (Groups)** — Create shared expense groups (e.g., "Trip to Goa", "Flatmates")
- **Smart Splitting** — Split expenses equally, by percentage, or by custom amounts
- **Balance Tracking** — Real-time net balance calculations showing who owes whom
- **Multi-User Support** — Switch between profiles seamlessly

### 💳 Wallet Management
- Track expenses across multiple funding sources (Cash, Bank, Credit Card, UPI)
- Horizontal wallet selector on the Add Expense screen
- Per-wallet balance tracking

### 📂 Category System
- Parent/Child nested categories (e.g., Food → Groceries, Food → Restaurants)
- Custom category creation with Material Design icons
- Full Category Manager in Settings

### 📊 Budget Planning
- Set monthly spending limits globally or per-category
- Visual circular progress indicators on the Home screen
- Color-coded alerts — green when healthy, orange when exceeding 80%

### 🔄 Recurring Transactions
- Add subscriptions (Netflix, Rent, etc.) with custom billing cycles
- **Background WorkManager** auto-inserts expenses on scheduled dates — no app launch needed

### 📎 Bill Attachments
- Attach up to 5 images per expense using Android's PhotoPicker
- Image URIs stored locally and linked to expense records

### 📤 Export Engine
- **Excel (.xlsx)** export via Apache POI
- **PDF Reports** with native `PdfDocument` — charts, totals, line-by-line itemization
- Share via Android's native `Intent.ACTION_SEND`

### 🧮 Financial Tools
- **EMI Calculator** — Monthly installment calculations for loans
- **Simple & Compound Interest Calculator** — Track savings or debt growth
- **GST/Tax Calculator** — Add or extract tax percentages from bills
- Each tool has a **"Save as Expense"** button to carry calculated amounts directly into the Add Expense flow

### 🎨 Theming
- Professional **Light Mode** with deep blue, coral, and green accents
- **Dark Mode** toggle available in the top bar
- Clean Material Design 3 color system with proper theme tokens

### 🇮🇳 Localization
- Indian Rupee (₹) as the default currency throughout the app

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| **Language** | Kotlin |
| **UI** | Jetpack Compose + Material Design 3 |
| **Architecture** | MVVM (ViewModel + Repository) |
| **Database** | Room (SQLite) |
| **Background Work** | WorkManager |
| **Camera/Barcode** | CameraX + ML Kit |
| **QR Code** | ZXing |
| **Image Loading** | Coil |
| **Export** | Apache POI (Excel) + PdfDocument (PDF) |
| **Build** | Gradle 9.3.1 + AGP 9.1.1 |
| **Min SDK** | 24 (Android 7.0) |
| **Target SDK** | 35 (Android 15) |

---

## 📁 Project Structure

```
app/src/main/java/com/example/
├── data/
│   ├── AppDatabase.kt          # Room database with all entities
│   ├── ExpenseDao.kt           # Data Access Object
│   └── ExpenseRepository.kt    # Repository pattern
├── ui/
│   ├── ExpenseSplitterApp.kt   # Main app scaffold, navigation, all screens
│   ├── ExpenseViewModel.kt     # ViewModel with all business logic
│   ├── ToolsScreen.kt          # EMI, Interest, GST calculators
│   ├── CategoryManagerScreen.kt # Category CRUD with nesting
│   ├── FinancialPlanningScreens.kt # Budget & Subscription managers
│   └── theme/
│       ├── Color.kt            # Color palette definitions
│       ├── Theme.kt            # Light/Dark theme configuration
│       └── Type.kt             # Typography system
├── worker/
│   └── RecurringExpenseWorker.kt # WorkManager for auto-inserting subscriptions
└── MainActivity.kt             # Entry point
```

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Ladybug or newer
- JDK 17+ (bundled with Android Studio)
- Android SDK 35

### Build & Run

```bash
# Clone the repository
git clone https://github.com/narain-karti/Expense-Splitter.git
cd Expense-Splitter

# Build the debug APK
./gradlew assembleDebug

# Install on connected device/emulator
./gradlew installDebug
```

The debug APK will be generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 📸 Screenshots

> Coming soon — Install the APK to explore the full UI!

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

## 🤝 Contributing

Contributions, issues, and feature requests are welcome! Feel free to open a PR or issue.

---

Built with ❤️ using Kotlin & Jetpack Compose
