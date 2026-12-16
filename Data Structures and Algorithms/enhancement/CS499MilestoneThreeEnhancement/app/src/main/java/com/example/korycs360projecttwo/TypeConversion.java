package com.example.korycs360projecttwo;

import androidx.room.TypeConverter;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TypeConversion {
    // Date/time formatter instance. Use ISO formats that can be parsed regardless of the locale
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter timeFormatter = DateTimeFormatter.ISO_LOCAL_TIME;

    // Return local date from string. Room calls these when reading and writing Event fields
    // because SQLite stores these values as text rather than LocalDate objects.
    @TypeConverter
    public static LocalDate toLocalDate(String val) {
        return val == null ? null : LocalDate.parse(val, dateFormatter);
    }


    // Return string from local date
    @TypeConverter
    public static String fromLocalDate(LocalDate date) {
        return date == null ? null : date.format(dateFormatter);
    }

    // Return local time from string.
    @TypeConverter
    public static LocalTime toLocalTime(String val) {
        return val == null ? null : LocalTime.parse(val, timeFormatter);
    }

    // Return string from local time
    @TypeConverter
    public static String fromLocalTime(LocalTime time) {
        return time == null ? null : time.format(timeFormatter);
    }

}
