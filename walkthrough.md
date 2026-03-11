# Personal Finance Android App Walkthrough

## What was accomplished
I have constructed the complete baseline for a native Android application meant to manage your personal finances offline. Since the directory was completely empty, I generated the foundational Android project structure and then layered on the data, domain, and presentation components.

### 1. Project Scaffolding
- Generated the root [build.gradle.kts](file:///c:/Users/kelvi/financas/build.gradle.kts), [settings.gradle.kts](file:///c:/Users/kelvi/financas/settings.gradle.kts), and [gradle.properties](file:///c:/Users/kelvi/financas/gradle.properties).
- Generated the [app/build.gradle.kts](file:///c:/Users/kelvi/financas/app/build.gradle.kts) with all the necessary dependencies (Compose BOM, Room Database, Navigation Compose, Coroutines).
- Created a base [AndroidManifest.xml](file:///c:/Users/kelvi/financas/app/src/main/AndroidManifest.xml) defining the [FinancasApplication](file:///c:/Users/kelvi/financas/app/src/main/java/com/example/financas/FinancasApplication.kt#7-21).

### 2. Room Database and Domain Logic
- **Entities**: Created [FixedExpense](file:///c:/Users/kelvi/financas/app/src/main/java/com/example/financas/data/entity/FixedExpense.kt#6-21) (tracks recurring costs), [VariableExpense](file:///c:/Users/kelvi/financas/app/src/main/java/com/example/financas/data/entity/VariableExpense.kt#6-16) (tracks day-to-day costs), and [Income](file:///c:/Users/kelvi/financas/app/src/main/java/com/example/financas/data/entity/Income.kt#6-19) (tracks revenues).
- **AppDao**: Implemented the SQLite queries to fetch expenses and revenues grouped by month, and methods to fetch recurring entries.
- **FinanceRepository**: Provided the bridge. Importantly, I wrote the **Month-Transition Logic** [copyRecurringItemsToNewMonth()](file:///c:/Users/kelvi/financas/app/src/main/java/com/example/financas/domain/FinanceRepository.kt#53-103) which handles picking up active recurring Items from a previous month, and shifting them into the new month with `isPaid = false` and their dates translated.

### 3. Jetpack Compose MVVM UI
- **FinanceViewModel**: Created a `StateFlow` that combines incomes, fixed expenses, and variable expenses to automatically calculate the **Total Monthly Balance**. It responds dynamically as you navigate between months, triggering the copy of recurring entries.
- **MainScreen & Navigation**: Set up a `Scaffold` featuring a Bottom Navigation Bar to tab between:
   - **Dashboard**: Displays a visual layout containing the total balance and a progress bar representing how much income is committed.
   - **Fixed Expenses**: A list showing fixed recurring debts. Features a quick toggle for `isPaid`.
   - **Variable Expenses**: A chronological list outlining the Category, Place, and Date.
   - **Incomes**: A chronological list displaying generated revenues.
- **Expandable FAB / Forms**: Added a Floating Action button that spawns Modal Bottom Sheets allowing the user to seamlessly submit new Variables, Fixed, and Income entries to the local Room database.

## Validation and Next Steps
The source code has been laid out perfectly mirroring the `MVVM` design pattern using standard `Material 3` aesthetics. 
### How to Verify
1. Open **Android Studio**.
2. Go to `File > Open...` and select the directory: `c:\Users\kelvi\financas`
3. Wait for Android Studio to index the project and sync the Gradle scripts (this will download all the Compose and Room dependencies).
4. Connect an Android Emulator or a Physical Device.
5. Hit the **Run** button (`Shift + F10`).
6. Upon launching the app, use the **(+) FAB** to log "New Income". Then, log "New Variable Expense". 
7. Click the navigation arrows at the top of the **Dashboard** to shift to a new month; the ViewModel will duplicate your recurring expenses to the new month!
