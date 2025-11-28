package com.example.feedapp.data.local.db;

import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

public class Migrations {
    
    // Migration from version 1 to 2: Add needsSync column to posts
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE posts ADD COLUMN needsSync INTEGER NOT NULL DEFAULT 0");
        }
    };
    
    // Migration from version 2 to 3: Add syncOperation column to posts
    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE posts ADD COLUMN syncOperation TEXT");
        }
    };
    
    // Migration from version 3 to 4: Add Video table
    public static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS videos (" +
                "id TEXT PRIMARY KEY NOT NULL, " +
                "title TEXT, " +
                "description TEXT, " +
                "videoUrl TEXT, " +
                "hlsUrl TEXT, " +
                "dashUrl TEXT, " +
                "thumbnailUrl TEXT, " +
                "authorId TEXT, " +
                "likes INTEGER NOT NULL, " +
                "views INTEGER NOT NULL)");
        }
    };
    
    // Example: Migration from version 4 to 5 (future)
    public static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Create temporary table with new schema
            database.execSQL("CREATE TABLE posts_new (" +
                "id TEXT PRIMARY KEY NOT NULL, " +
                "title TEXT, " +
                "content TEXT, " +
                "authorId TEXT, " +
                "communityId TEXT, " +
                "needsSync INTEGER NOT NULL DEFAULT 0, " +
                "syncOperation TEXT, " +
                "createdAt INTEGER NOT NULL DEFAULT 0)"); // New column
            
            // Copy existing data
            database.execSQL("INSERT INTO posts_new (id, title, content, authorId, communityId, needsSync, syncOperation) " +
                "SELECT id, title, content, authorId, communityId, needsSync, syncOperation FROM posts");
            
            // Drop old table and rename new one
            database.execSQL("DROP TABLE posts");
            database.execSQL("ALTER TABLE posts_new RENAME TO posts");
        }
    };
    
    // Get all migrations in order
    public static Migration[] getAllMigrations() {
        return new Migration[]{
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5
        };
    }
}