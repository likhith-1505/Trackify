package com.example.trackifytheexpensemanager.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.trackifytheexpensemanager.data.dao.CategoryDao;
import com.example.trackifytheexpensemanager.data.dao.DashboardDao;
import com.example.trackifytheexpensemanager.data.dao.RecurringRuleDao;
import com.example.trackifytheexpensemanager.data.dao.SavingGoalDao;
import com.example.trackifytheexpensemanager.data.dao.TransactionDao;
import com.example.trackifytheexpensemanager.data.dao.UnlockedBadgeDao;
import com.example.trackifytheexpensemanager.data.dao.UserGameStatsDao;
import com.example.trackifytheexpensemanager.data.model.Category;
import com.example.trackifytheexpensemanager.data.model.RecurringRule;
import com.example.trackifytheexpensemanager.data.model.SavingGoal;
import com.example.trackifytheexpensemanager.data.model.Transaction;
import com.example.trackifytheexpensemanager.data.model.UnlockedBadge;
import com.example.trackifytheexpensemanager.data.model.UserGameStats;

import java.util.concurrent.Executors;

/**
 * AppDatabase - Room Database Singleton
 * 
 * Features:
 * - Thread-safe singleton pattern
 * - All entities and DAOs registered
 * - Automatic migrations support
 * 
 * @author Trackify Team
 */
@Database(
    entities = {
        Category.class,
        Transaction.class,
        RecurringRule.class,
        SavingGoal.class,
        UserGameStats.class,
        UnlockedBadge.class
    },
    version = 7,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "trackify_database";
    private static volatile AppDatabase INSTANCE;

    /**
     * Migration from version 1 to 2: Add budget_limit column to categories table
     */
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Add budget_limit column with default value 0.0
            database.execSQL("ALTER TABLE categories ADD COLUMN budget_limit REAL NOT NULL DEFAULT 0.0");
        }
    };

    /**
     * Migration from version 2 to 3: Add unique constraint on (name, type) to prevent duplicates
     */
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Create new table with unique constraint - columns nullable except id and budget_limit
            database.execSQL("CREATE TABLE IF NOT EXISTS categories_new (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "name TEXT, " +
                "icon_name TEXT, " +
                "color TEXT, " +
                "type TEXT, " +
                "parent_id INTEGER, " +
                "budget_limit REAL NOT NULL DEFAULT 0.0)");
            
            // Copy data from old table, keeping only first occurrence of each (name, type) pair
            database.execSQL("INSERT INTO categories_new " +
                "(id, name, icon_name, color, type, parent_id, budget_limit) " +
                "SELECT id, name, icon_name, color, type, parent_id, budget_limit FROM categories " +
                "WHERE id IN (SELECT MIN(id) FROM categories GROUP BY name, type)");
            
            // Drop old table
            database.execSQL("DROP TABLE categories");
            
            // Rename new table
            database.execSQL("ALTER TABLE categories_new RENAME TO categories");
            
            // Recreate indices
            database.execSQL("CREATE INDEX IF NOT EXISTS index_categories_parent_id ON categories (parent_id)");
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_categories_name_type ON categories (name, type)");
        }
    };

    /**
     * Migration from version 3 to 4: Add saving_goals table
     */
    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Create saving_goals table
            database.execSQL("CREATE TABLE IF NOT EXISTS saving_goals (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "name TEXT, " +
                "target_amount REAL NOT NULL DEFAULT 0.0, " +
                "saved_amount REAL NOT NULL DEFAULT 0.0, " +
                "color TEXT, " +
                "icon TEXT, " +
                "created_at INTEGER NOT NULL DEFAULT 0)");
        }
    };

    /**
     * Migration from version 4 to 5: Add category, reminder, and motivation columns to saving_goals
     */
    static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Add new columns to saving_goals table
            database.execSQL("ALTER TABLE saving_goals ADD COLUMN category_type TEXT DEFAULT 'HOME'");
            database.execSQL("ALTER TABLE saving_goals ADD COLUMN reminder_frequency TEXT DEFAULT 'NEVER'");
            database.execSQL("ALTER TABLE saving_goals ADD COLUMN next_reminder_timestamp INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE saving_goals ADD COLUMN motivation_text TEXT DEFAULT ''");
        }
    };

    /**
     * Migration from version 5 to 6: Add user_game_stats table for gamification
     */
    static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Create user_game_stats table
            database.execSQL("CREATE TABLE IF NOT EXISTS user_game_stats (" +
                "id INTEGER PRIMARY KEY NOT NULL, " +
                "level INTEGER NOT NULL DEFAULT 1, " +
                "current_xp INTEGER NOT NULL DEFAULT 0, " +
                "target_xp INTEGER NOT NULL DEFAULT 1000, " +
                "coins INTEGER NOT NULL DEFAULT 0, " +
                "current_streak INTEGER NOT NULL DEFAULT 0, " +
                "last_login_date INTEGER NOT NULL DEFAULT 0)");
            
            // Insert default row (id=0)
            database.execSQL("INSERT INTO user_game_stats " +
                "(id, level, current_xp, target_xp, coins, current_streak, last_login_date) " +
                "VALUES (0, 1, 0, 1000, 0, 0, " + System.currentTimeMillis() + ")");
        }
    };

    /**
     * Migration from version 6 to 7: Add unlocked_badges table for badge tracking
     */
    static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Create unlocked_badges table
            database.execSQL("CREATE TABLE IF NOT EXISTS unlocked_badges (" +
                "badge_id TEXT PRIMARY KEY NOT NULL, " +
                "unlocked_at INTEGER NOT NULL, " +
                "is_notified INTEGER NOT NULL DEFAULT 0)");
        }
    };

    // Abstract methods to get DAOs
    public abstract CategoryDao categoryDao();
    public abstract TransactionDao transactionDao();
    public abstract RecurringRuleDao recurringRuleDao();
    public abstract DashboardDao dashboardDao();
    public abstract SavingGoalDao savingGoalDao();
    public abstract UserGameStatsDao userGameStatsDao();
    public abstract UnlockedBadgeDao unlockedBadgeDao();

    /**
     * Get database instance (Thread-safe singleton)
     */
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        DATABASE_NAME
                    )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                    .addCallback(new Callback() {
                        @Override
                        public void onCreate(@NonNull SupportSQLiteDatabase db) {
                            super.onCreate(db);
                            seedDefaultCategories();
                        }
                        
                        @Override
                        public void onOpen(@NonNull SupportSQLiteDatabase db) {
                            super.onOpen(db);
                            // Also seed on open to ensure categories exist
                            seedDefaultCategories();
                        }
                    })
                    .fallbackToDestructiveMigration() // For development
                    .build();
                }
            }
        }
        return INSTANCE;
    }
    
    /**
     * Seed default categories if they don't exist
     */
    private static void seedDefaultCategories() {
        Executors.newSingleThreadExecutor().execute(() -> {
            if (INSTANCE != null) {
                CategoryDao categoryDao = INSTANCE.categoryDao();
                // Check if categories already exist
                try {
                    int count = categoryDao.getCategoryCount();
                    if (count == 0) {
                        // Insert default categories
                        categoryDao.insert(new Category("General", "ic_category", "#F2C94C", "Expense", null));
                        categoryDao.insert(new Category("Food", "ic_food", "#FF5252", "Expense", null));
                        categoryDao.insert(new Category("Transport", "ic_transport", "#42A5F5", "Expense", null));
                        categoryDao.insert(new Category("Shopping", "ic_shopping", "#AB47BC", "Expense", null));
                        categoryDao.insert(new Category("Salary", "ic_salary", "#00E676", "Income", null));
                        categoryDao.insert(new Category("Business", "ic_business", "#4CAF50", "Income", null));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Destroy instance (for testing)
     */
    public static void destroyInstance() {
        INSTANCE = null;
    }
}
