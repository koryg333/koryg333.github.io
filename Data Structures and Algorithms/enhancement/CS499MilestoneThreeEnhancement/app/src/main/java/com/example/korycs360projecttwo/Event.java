package com.example.korycs360projecttwo;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.time.LocalDate;
import java.time.LocalTime;

// Database object, each event instance maps to one row in the event table
@Entity(tableName = "event")
public class Event {
    // Database variables
    // Room generates this identifier for new records which allows other screens
    // and alarms to refer to an event consistently
    @PrimaryKey(autoGenerate = true)
    private int id;
    @ColumnInfo(name = "Event Name")
    private String eventName;
    private String eventDescription;
    @ColumnInfo(name = "Date")
    private LocalDate date;
    @ColumnInfo(name = "Time")
    private LocalTime time;

    // Constructor for event database. The same constructor supports new records and existing records
    // which IDs are retained during edits.
    public Event(int id, String eventName, String eventDescription, LocalDate date, LocalTime time) {
        this.eventName = eventName;
        this.eventDescription = eventDescription;
        this.date = date;
        this.time = time;
        this.id = id;
    }

    // Accessors for the Room database
    public int getId(){
        return id;
    }
    public String getEventName(){
        return eventName;
    }

    public String getEventDescription(){
        return eventDescription;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }
}
