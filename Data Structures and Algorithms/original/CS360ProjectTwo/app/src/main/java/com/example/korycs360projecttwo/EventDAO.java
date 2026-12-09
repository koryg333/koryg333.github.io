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
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Event event);

    // Read or query
    @Query("SELECT * FROM event")
    List<Event> getEvents();

    @Query("SELECT * FROM event WHERE id = :eventId LIMIT 1")
    Event getEventById(int eventId);

    // Update
    @Update
    void updateEvent(Event event);

    // Delete
    @Delete
    void deleteEvent(Event event);

}





