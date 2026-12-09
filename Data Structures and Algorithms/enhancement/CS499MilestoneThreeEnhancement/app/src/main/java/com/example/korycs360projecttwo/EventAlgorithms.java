package com.example.korycs360projecttwo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EventAlgorithms {

    /**
     * Sorts events chronologically using Quicksort.
     * In-place sorting reduces overhead on mobile devices while still
     * having O(n log n) average time complexity
     */
    public static void quickSortChronological(List<Event> events, int low, int high) {
        // Base case to prevent recursion and avoids out of bounds errors
        if (low >= high || low < 0) {
            return;
        }
        int p = partitionDateTime(events, low, high);

        // Recursion to split the list in half to sort each side
        quickSortChronological(events, low, p - 1);
        quickSortChronological(events, p + 1, high);
    }


    // Sorts events alphabetically using Quicksort.
    public static void quickSortAlphabetical(List<Event> events, int low, int high){
        if (low >= high || low < 0) {
            return;
        }

        int p = partitionAlphabetical(events, low, high);

        quickSortAlphabetical(events, low, p - 1);
        quickSortAlphabetical(events, p + 1, high);
    }

    /**
     * Performs binary search to find all events exactly matching query
     * Assumes the input list is already sorted so it runs in O(log n + k)
     * time rather than going through the entire list
     */
    public static List<Event> binarySearch(List<Event> events, String search) {
        List<Event> matches = new ArrayList<>();

        // Fail on invalid or empty queries to avoid issues
        if (events == null || search == null || search.isBlank()) {
            return matches;
        }

        int l = 0;
        int r = events.size() - 1;
        int found = -1;

        while (l <= r) {
            // Prevent integer overflow while calculating midpoint index
            int m = l + (int) Math.floor((r - l)/ 2);

            // Make search case-insensitive
            int c = events.get(m).getEventName().compareToIgnoreCase(search);

            if (c == 0) {
                found = m;
                break;
            } else if (c < 0) {
                l = m + 1;
            } else {
                r = m - 1;
            }
        }

        if (found == -1) {
            return matches;
        }

        // Because multiple events can have the same name, perform binary search more than once
        int i = found;
        while (i >= 0 && events.get(i).getEventName().equalsIgnoreCase(search)) {
            matches.add(0, events.get(i));
            i--;
        }

        i = found + 1;
        while (i < events.size() && events.get(i).getEventName().equalsIgnoreCase(search)) {
            matches.add(events.get(i));
            i++;
        }

        return matches;
    }

    // Filter events within an inclusive date range. Uses linear time complexity (O(n))
    public static List<Event> filterByDateRange(List<Event> events, LocalDate startDate,
                                                LocalDate endDate) {
        List<Event> eventResults = new ArrayList<>();

        for (Event event: events) {
            LocalDate eventDate = event.getDate();

            // Uses isBefore/isAfter to make the range inclusive
            if (eventDate != null && !eventDate.isBefore(startDate) && !eventDate.isAfter(endDate)) {
                eventResults.add(event);
            }
        }
        return eventResults;
    }

    // Filter events matching a specific date string using ISO-8601
    public static List<Event> filterByDate(List<Event> events, String date) {
        List<Event> eventResults = new ArrayList<>();

        if (events == null || date == null || date.isEmpty()) {
            return eventResults;
        }

        // Parsing outside the loop avoids unnecessary parsing
        LocalDate searchDate = LocalDate.parse(date);
        for (Event event : events) {
            // Protect against null dates on incomplete event records to prevent app crashes
            if (event.getDate() != null && event.getDate().equals(searchDate)) {
                eventResults.add(event);
            }
        }
        return eventResults;
    }

    // Partitions the list around a pivot using the Lomuto partition scheme for date/time sorting
    public static int partitionDateTime(List<Event> events, int low, int high){
        Event pivot = events.get(high);

        // Temp pivot index
        int i = low - 1;

        for (int j = low; j < high; j++) {
            int c = events.get(j).getDate().compareTo(pivot.getDate());

            // Secondary sort ensures events on the same day end up in results
            if (c == 0) {
                c = events.get(j).getTime().compareTo(pivot.getTime());
            }

            if (c <= 0) {
                i++;

                Event temp = events.get(i);
                events.set(i, events.get(j));
                events.set(j, temp);
            }
        }

        // Place pivot directly after the smaller elements
        Event temp = events.get(i + 1);
        events.set(i + 1, events.get(high));
        events.set(high, temp);

        return i + 1;
    }

    // Partition list around a pivot for alphabetical sorting
    public static int partitionAlphabetical(List<Event> events, int low, int high){
        Event pivot = events.get(high);

        // Temp pivot index
        int i = low - 1;

        for (int j = low; j < high; j++) {
            int c = events.get(j).getEventName().compareToIgnoreCase(pivot.getEventName());

            // Ensure that events with duplicate names still have proper chronological order
            if (c == 0) {
                c = events.get(j).getDate().compareTo(pivot.getDate());
            }

            if (c <= 0) {
                i++;

                Event temp = events.get(i);
                events.set(i, events.get(j));
                events.set(j, temp);
            }
        }

        Event temp = events.get(i + 1);
        events.set(i + 1, events.get(high));
        events.set(high, temp);

        return i + 1;
    }
}
