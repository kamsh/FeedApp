package com.example.feedapp.data.local.db;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;
import com.example.feedapp.data.model.User;
import com.example.feedapp.data.local.dao.UserDao;
import com.example.feedapp.security.PassphraseManager;
import net.sqlcipher.database.SQLiteDatabase;
import net.sqlcipher.database.SupportFactory;

@Database(
    entities = {User.class},
    version = 1,
    exportSchema = false
)
public abstract class UserDatabase extends RoomDatabase {
    public abstract UserDao userDao();
    
    private static volatile UserDatabase INSTANCE;
    
    public static UserDatabase getDatabase(Context context, String passphrase) {
        if (INSTANCE == null) {
            synchronized (UserDatabase.class) {
                if (INSTANCE == null) {
                    SupportFactory factory = new SupportFactory(SQLiteDatabase.getBytes(passphrase.toCharArray()));
                    
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        UserDatabase.class,
                        "user_database"
                    )
                    .openHelperFactory(factory) // SQLCipher encryption
                    .build();
                }
            }
        }
        return INSTANCE;
    }
    
    // Convenience method - automatically gets passphrase
    public static UserDatabase getDatabase(Context context) {
        String passphrase = PassphraseManager.getUserPassphrase(context);
        return getDatabase(context, passphrase);
    }
}