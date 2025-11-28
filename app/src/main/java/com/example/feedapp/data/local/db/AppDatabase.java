package com.example.feedapp.data.local.db;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;
import com.example.feedapp.data.model.Post;
import com.example.feedapp.data.model.Community;
import com.example.feedapp.data.model.Comment;
import com.example.feedapp.data.model.User;
import com.example.feedapp.data.model.Video;
import com.example.feedapp.data.local.dao.PostDao;
import com.example.feedapp.data.local.dao.CommunityDao;
import com.example.feedapp.data.local.dao.CommentDao;
import com.example.feedapp.data.local.dao.VideoDao;

@Database(
    entities = {Post.class, Community.class, Comment.class, Video.class},
    version = 4,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    
    public abstract PostDao postDao();
    public abstract CommunityDao communityDao();
    public abstract CommentDao commentDao();
    public abstract VideoDao videoDao();
    
    private static volatile AppDatabase INSTANCE;
    
    public static AppDatabase getDatabase(Context context) {
        return getDatabase(context, null); // Default without encryption
    }
    
    public static AppDatabase getEncryptedDatabase(Context context, String passphrase) {
        return getDatabase(context, passphrase);
    }
    
    private static AppDatabase getDatabase(Context context, String passphrase) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        "feed_database"
                    )
                    .addMigrations(Migrations.getAllMigrations())
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}