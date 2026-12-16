package com.example.korycs360projecttwo;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;
import java.util.concurrent.CompletableFuture;

// CRUD operations for the Room database
@Dao
public interface EventDAO {
    // Create or insert
    // Return the generated row ID so future actions like scheduling
    // reminders for newly stored events can be performed
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Event event);

    // Read or query
    @Query("SELECT * FROM event")
    List<Event> getEvents();
	
    // The primary-key lookup is limited to one row because IDs uniquely
    // identify records and the caller needs only the event
    @Query("SELECT * FROM event WHERE id = :eventId LIMIT 1")
    Event getEventById(int eventId);

    // Update. Room matches the object by its primary key, allowing an edited Event to
    // replace the stored values for that same row
    @Update
    void updateEvent(Event event);

    // Delete. Passing the entity allows Room to know which row to remove from its key
    @Delete
    void deleteEvent(Event event);

}





