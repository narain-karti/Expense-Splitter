package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        Space::class,
        SpaceMember::class,
        Expense::class,
        ExpenseSplit::class,
        Wallet::class,
        Category::class,
        Budget::class,
        Subscription::class
    ],
    version = 4,
    exportSchema = false
)
@androidx.room.TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "expense_splitter_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            scope.launch(Dispatchers.IO) {
                while (INSTANCE == null) {
                    kotlinx.coroutines.delay(20)
                }
                populateDatabase(INSTANCE!!.expenseDao())
            }
        }

        suspend fun populateDatabase(dao: ExpenseDao) {
            // Prepopulate some sample Users
            val u1 = dao.insertUser(User(name = "Alice", email = "alice@example.com"))
            val u2 = dao.insertUser(User(name = "Bob", email = "bob@example.com"))
            val u3 = dao.insertUser(User(name = "Charlie", email = "charlie@example.com"))
            val u4 = dao.insertUser(User(name = "David", email = "david@example.com"))

            // Prepopulate some sample wallets
            val w1 = dao.insertWallet(Wallet(name = "Personal Cash", type = "Cash", balance = 500.0))
            val w2 = dao.insertWallet(Wallet(name = "Main Bank Account", type = "Bank", balance = 2500.0))
            val w3 = dao.insertWallet(Wallet(name = "My Credit Card", type = "Credit Card", balance = -150.0))

            // Prepopulate some sample categories
            val catFood = dao.insertCategory(Category(name = "Food", iconName = "restaurant"))
            dao.insertCategory(Category(name = "Groceries", iconName = "shopping_cart", parentId = catFood))
            dao.insertCategory(Category(name = "Restaurants", iconName = "local_dining", parentId = catFood))

            val catTransport = dao.insertCategory(Category(name = "Transport", iconName = "directions_car"))
            dao.insertCategory(Category(name = "Fuel", iconName = "local_gas_station", parentId = catTransport))
            dao.insertCategory(Category(name = "Taxi", iconName = "local_taxi", parentId = catTransport))

            val catEntertainment = dao.insertCategory(Category(name = "Entertainment", iconName = "movie_creation"))
            dao.insertCategory(Category(name = "Movies", iconName = "movie", parentId = catEntertainment))
            dao.insertCategory(Category(name = "Events", iconName = "event", parentId = catEntertainment))

            val catGeneral = dao.insertCategory(Category(name = "General", iconName = "toll"))

            // Prepopulate some sample Spaces
            val s1 = dao.insertSpace(Space(name = "Flatmates 206", description = "Monthly shared rent and grocery split"))
            val s2 = dao.insertSpace(Space(name = "Road Trip to Vegas", description = "Split fuel, hotel room, and snacks"))

            // Associate Users with Spaces (Memberships)
            dao.insertSpaceMember(SpaceMember(spaceId = s1, userId = u1))
            dao.insertSpaceMember(SpaceMember(spaceId = s1, userId = u2))
            dao.insertSpaceMember(SpaceMember(spaceId = s1, userId = u3))

            dao.insertSpaceMember(SpaceMember(spaceId = s2, userId = u1))
            dao.insertSpaceMember(SpaceMember(spaceId = s2, userId = u2))
            dao.insertSpaceMember(SpaceMember(spaceId = s2, userId = u3))
            dao.insertSpaceMember(SpaceMember(spaceId = s2, userId = u4))

            // Add some initial expenses
            // Expense 1: Grocery in Flatmates paid by Alice ($90)
            val e1 = dao.insertExpense(
                Expense(
                    spaceId = s1,
                    paidById = u1, // Alice paid
                    description = "Groceries (Trader Joe's)",
                    amount = 90.0,
                    category = "Groceries",
                    walletId = w1
                )
            )
            // Alice paid $90, split is 30 each for Alice, Bob, Charlie (Bob and Charlie owe $30 each to Alice)
            dao.insertExpenseSplit(ExpenseSplit(expenseId = e1, userId = u1, amountOwed = 30.0))
            dao.insertExpenseSplit(ExpenseSplit(expenseId = e1, userId = u2, amountOwed = 30.0))
            dao.insertExpenseSplit(ExpenseSplit(expenseId = e1, userId = u3, amountOwed = 30.0))

            // Expense 2: Gas in Vegas Trip paid by Bob ($120)
            val e2 = dao.insertExpense(
                Expense(
                    spaceId = s2,
                    paidById = u2, // Bob paid
                    description = "Gas station fill-up",
                    amount = 120.0,
                    category = "Fuel",
                    walletId = w2
                )
            )
            // Bob paid $120, split is $30 each for Alice, Bob, Charlie, David
            dao.insertExpenseSplit(ExpenseSplit(expenseId = e2, userId = u1, amountOwed = 30.0))
            dao.insertExpenseSplit(ExpenseSplit(expenseId = e2, userId = u2, amountOwed = 30.0))
            dao.insertExpenseSplit(ExpenseSplit(expenseId = e2, userId = u3, amountOwed = 30.0))
            dao.insertExpenseSplit(ExpenseSplit(expenseId = e2, userId = u4, amountOwed = 30.0))

            // Prepopulate some Budgets for "05/2026"
            dao.insertBudget(Budget(isGlobal = true, categoryName = null, limitAmount = 800.0, monthYear = "05/2026"))
            dao.insertBudget(Budget(isGlobal = false, categoryName = "Groceries", limitAmount = 200.0, monthYear = "05/2026"))
            dao.insertBudget(Budget(isGlobal = false, categoryName = "Fuel", limitAmount = 150.0, monthYear = "05/2026"))

            // Prepopulate some Subscriptions
            // Subscription 1: Netflix, due in 5 days (May 29, 2026 approx)
            dao.insertSubscription(
                Subscription(
                    spaceId = s1,
                    paidById = u1, // Alice pays
                    name = "Netflix",
                    amount = 15.99,
                    category = "Entertainment",
                    walletId = w1,
                    intervalType = "Monthly",
                    nextDueDate = System.currentTimeMillis() + 86400000L * 5
                )
            )

            // Subscription 2: Flat rent, overdue (two days ago) so background worker inserts it immediately
            dao.insertSubscription(
                Subscription(
                    spaceId = s1,
                    paidById = u2, // Bob pays
                    name = "Apartment Rent",
                    amount = 1200.0,
                    category = "General",
                    walletId = w2,
                    intervalType = "Monthly",
                    nextDueDate = System.currentTimeMillis() - 86400000L * 2
                )
            )
        }
    }
}
