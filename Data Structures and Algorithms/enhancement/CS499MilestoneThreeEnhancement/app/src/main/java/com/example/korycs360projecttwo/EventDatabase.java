package com.example.korycs360projecttwo;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

@Database(entities = {Event.class}, version = 1, exportSchema = false)
@TypeConverters({TypeConversion.class})

// Register the Event entity and converters needed
public abstract class EventDatabase extends RoomDatabase {
    // Abstract method to get the DAO for interacting with the database
    public abstract EventDAO eventDao();

    // Volatile variable ensures that changes to the database instance are quickly visible.
    // The synchronized block prevents two threads from creating seperate instances, and volatile
    // makes the singleton visible across threads
    private static volatile EventDatabase INSTANCE;

    // Singleton pattern for getting a single instance of the database.
    // Share one database connection and configuration across the app
    // instead of creating a new Room database with every fragment
    public static EventDatabase getDatabase(final Context context){
        if (INSTANCE == null) {
            synchronized (EventDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), EventDatabase.class, "event_database").build();
                }
            }
        }
        return INSTANCE;
    }
}
