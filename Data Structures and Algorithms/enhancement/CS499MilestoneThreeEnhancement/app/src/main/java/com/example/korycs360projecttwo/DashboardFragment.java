package com.example.korycs360projecttwo;



import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Arrays;


public class DashboardFragment extends Fragment implements DashboardGridAdapter.OnEventActionListener {
    private EventDAO eventDAO;
    private RecyclerView recyclerView;

    // Clearing/refilling the list updates displayed data without needing to create new adapter
    private final List<Event> dataList = new ArrayList<>();

    private Button addButton;
    private Button smsNotifButton;

    private Button searchFilterButton;


    // Ensure database operations do not run on main UI thread. Database
    // work on one background thread to prevent interference with main thread
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    // Inflate the dashboard fragment and initialize database instance
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate dashboard fragment into view
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        // Create RecyclerView for GridLayout of event objects
        recyclerView = view.findViewById(R.id.eventRecyclerView);

        // Initialize the Room database and DAO
        EventDatabase eventDatabase = EventDatabase.getDatabase(requireContext());
        eventDAO = eventDatabase.eventDao();

        // Return the view
        return view;
    }

    // Called after view is created, sets up the Recycler view and loads events within
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Queue seeding before loadEvents(). The initial list load runs after any first
	// time sample inserts. Seed sample events for testing and demonstrative purposes
        seedSampleEvents();

	// Setup recycler view and UI buttons
        recyclerView = view.findViewById(R.id.eventRecyclerView);
        addButton = view.findViewById(R.id.addButton);
        smsNotifButton = view.findViewById(R.id.smsNotifButton);
        searchFilterButton = view.findViewById(R.id.searchFilterButton);

        // Display events in the grid
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 1));
        recyclerView.setAdapter(new DashboardGridAdapter(dataList, this));

	// Load all events
        loadEvents();

	// Create on click listeners for all buttons (not including the recycler view's own) present 
        addButton.setOnClickListener(v -> navigateToAddEvent());
        smsNotifButton.setOnClickListener(v -> navigateToSMS());
        searchFilterButton.setOnClickListener(v -> navigateToSearchFilter());

        // Listen for returned event IDs so the dashboard can reflect filters and sorting criteria.
	// Use the view lifecycle owner so the callback is part of the current dashboard view and is
	// deleted when that view is destroyed
        getParentFragmentManager().setFragmentResultListener(
            SearchFilterFragment.RESULT_REQUEST_KEY,
                getViewLifecycleOwner(),
                (requestKey, result) -> {
                    ArrayList<Integer> eventIds =
                            result.getIntegerArrayList(
                                    SearchFilterFragment.RESULT_EVENT_IDS
                            );

                    if (eventIds != null) {
                        displayEventsByIds(eventIds);
                    }
                }
        );
    }

    // Navigate to SMS permissions screen
    private void navigateToSMS() {
        NavController navController = NavHostFragment.findNavController(this);

        navController.navigate(R.id.smsFragment);
    }

    // Navigate to add event screen
    private void navigateToAddEvent() {
        NavController navController = NavHostFragment.findNavController(this);

        navController.navigate(R.id.addEventFragment);
    }

    // Navigate to search, filter, and sort screen
    private void navigateToSearchFilter() {
        NavController navController = NavHostFragment.findNavController(this);

        navController.navigate(R.id.searchFilterFragment);
    }

    // Fetch records and reorder them by the ID for displaying events in the user's chosen criteria
    private void displayEventsByIds(ArrayList<Integer> eventIds) {
        // Offload database reads to a background thread to avoid blocking the main thread
        executor.execute(() -> {
            try {
                List<Event> allEvents = eventDAO.getEvents();

		// The filter screen returns IDs in the order requested, not whole
		// Event objects. Index events by ID for constant time lookups
                Map<Integer, Event> eventMap = new HashMap<>();

                for (Event event : allEvents) {
                    eventMap.put(event.getId(), event);
                }

                // Iterating over the IDs preserves order produced by
		// the selected sort. Reconstruct the result list in the user's selected order
                List<Event> results = new ArrayList<>();

                for (Integer id : eventIds) {
                    Event event = eventMap.get(id);

                    // Skip null entries in case an event was deleted before events show
                    if (event != null) {
                        results.add(event);
                    }
                }
		
		// Switch to the main thread because UI components like RecyclerView cannot be updated from a background thread
                requireActivity().runOnUiThread(() -> {
		    // Prevent crashes if the fragment was removed or deleted while the background task was running
                    if (!isAdded() || recyclerView == null) {
                        return;
                    }

                    dataList.clear();
                    dataList.addAll(results);

                    RecyclerView.Adapter adapter = recyclerView.getAdapter();

                    if (adapter != null) {
			// Refresh the entire list to reflect the updated dataset
                        adapter.notifyDataSetChanged();
                    }

                    // Provide feedback when filter criteria yields no results
                    if (results.isEmpty()) {
                        Toast.makeText(
                                requireContext(),
                                "No matching events found",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
            } catch (Exception e) {
                if (getActivity() != null) {
                    requireActivity().runOnUiThread(() ->
                            Toast.makeText(
                                    requireContext(),
                                    "Error displaying search results",
                                    Toast.LENGTH_SHORT
                            ).show()
                    );
                }
            }
        });
    }

    // Fetch events from the database and updates the RecyclerView
    private void loadEvents() {
        executor.execute(() -> {

            try {
		// Load records on the worker thread because Room must
		// not work on the main thread
                List<Event> events = eventDAO.getEvents();

                requireActivity().runOnUiThread(() -> {
                    dataList.clear();
                    dataList.addAll(events);

                    RecyclerView.Adapter adapter = recyclerView.getAdapter();

                    if (adapter != null) {
                        adapter.notifyDataSetChanged();
                    }
                });
            } catch (Exception exception) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Error loading events", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    // Deletes events and cancels any related reminders
    private void deleteEvent(Event event) {
        executor.execute(() -> {
            try {
                // Cancel SMS reminder. Alarms exist seperately from Room rows, so
		// cancel scheduled reminder before deleting its event
                SMSReminderScheduler.cancelReminder(requireContext(), event);

                // Delete from Room database
                eventDAO.deleteEvent(event);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Event deleted successfully", Toast.LENGTH_SHORT).show();
                    loadEvents();
                });
            } catch (Exception exception) {
                requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Error deleting event", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    // Navigate to the edit screen, passing event ID as the argument
    private void editEvent(Event event) {
        executor.execute(() -> {

            try {
		// Re-read the record by the primary key so the navigation
		// uses the current version rather than the adapter's
                Event databaseEvent = eventDAO.getEventById(event.getId());

                requireActivity().runOnUiThread(() -> {

                    if (databaseEvent == null) {

                        Toast.makeText(requireContext(), "Event could not be found.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Bundle args = new Bundle();

                    args.putInt("eventId", databaseEvent.getId());

                    NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);
                    navController.navigate(R.id.editEventFragment, args);
                });
            } catch (Exception exception) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Error loading event", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    // Interface method triggered when the edit button is tapped
    @Override
    public void onEditTap(Event event, int pos, View view) {
        editEvent(event);
    }

    // Interface method triggered when the delete button is tapped
    @Override
    public void onDeleteTap(Event event, int pos) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete event \"" + event.getEventName() + "\"")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", ((dialog, which) -> deleteEvent(event))).show();
    }

    // Interface method triggered when the view button is tapped and navigates to the view event fragment
    @Override
    public void onViewClick(Event event, int pos) {
        executor.execute(() -> {
            try {
                // Set current event to event given
                Event databaseEvent = eventDAO.getEventById(event.getId());

                requireActivity().runOnUiThread(() -> {
                    if (databaseEvent == null) {
                        Toast.makeText(requireContext(), "Event could not be found.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Bundle args = new Bundle();

                    args.putInt("eventId", databaseEvent.getId());

                    // Navigate to view fragment based on event chosen
                    NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);
                    navController.navigate(R.id.viewEventFragment, args);
                });
            } catch (Exception exception) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Error loading event", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    // Seed the database with sample events for testing
    private void seedSampleEvents() {
        Context context = requireContext().getApplicationContext();

	// Run seeding on the same worker as database access, preventing
	// initialization inserts from colliding with other Room operations
        executor.execute(() -> {
            SharedPreferences preferences = context.getSharedPreferences(
                    "EventSeedPreferences", Context.MODE_PRIVATE);

            // Prevent sample events from being inserted more than one time
            if (preferences.getBoolean("sample_events_inserted", false)) {
                return;
            }

            // Save the flag before insertion. Commit the one-time flag before inserting
	    // so a dashboard does not queue another copy of the sample set
            boolean saved = preferences.edit()
                    .putBoolean("sample_events_inserted", true)
                    .commit();

            if (!saved) {
                android.util.Log.e("EventSeed", "Could not save seed flag.");
                return;
            }
	
	    // Several sample names repeat on purpose, giving the search code
            // duplicate matches to search and the sort code multiple records to order
            List<Event> sampleEvents = Arrays.asList(
                    new Event(0, "Study Session", "Review coursework and assignments.",
                            LocalDate.parse("2026-12-01"), LocalTime.parse("09:00")),

                    new Event(0, "Team Meeting", "Discuss project progress.",
                            LocalDate.parse("2026-12-01"), LocalTime.parse("14:30")),

                    new Event(0, "Doctor Appointment", "Routine medical appointment.",
                            LocalDate.parse("2026-12-03"), LocalTime.parse("10:00")),

                    new Event(0, "Study Session", "Work on programming assignments.",
                            LocalDate.parse("2026-12-05"), LocalTime.parse("13:00")),

                    new Event(0, "Grocery Shopping", "Purchase weekly groceries.",
                            LocalDate.parse("2026-12-05"), LocalTime.parse("17:30")),

                    new Event(0, "Project Deadline", "Submit the completed project.",
                            LocalDate.parse("2026-12-07"), LocalTime.parse("23:59")),

                    new Event(0, "Gym Workout", "Complete a morning workout.",
                            LocalDate.parse("2026-12-09"), LocalTime.parse("07:00")),

                    new Event(0, "Team Meeting", "Review team objectives.",
                            LocalDate.parse("2026-12-09"), LocalTime.parse("11:00")),

                    new Event(0, "Birthday Party", "Attend a birthday celebration.",
                            LocalDate.parse("2026-12-12"), LocalTime.parse("18:00")),

                    new Event(0, "Study Session", "Prepare for upcoming exams.",
                            LocalDate.parse("2026-12-12"), LocalTime.parse("15:00")),

                    new Event(0, "Dentist Appointment", "Routine dental checkup.",
                            LocalDate.parse("2026-12-15"), LocalTime.parse("09:30")),

                    new Event(0, "Gym Workout", "Complete an afternoon workout.",
                            LocalDate.parse("2026-12-15"), LocalTime.parse("16:00")),

                    new Event(0, "Family Dinner", "Have dinner with family.",
                            LocalDate.parse("2026-12-18"), LocalTime.parse("19:00")),

                    new Event(0, "Job Interview", "Attend a scheduled job interview.",
                            LocalDate.parse("2026-12-20"), LocalTime.parse("10:30")),

                    new Event(0, "Grocery Shopping", "Pick up household supplies.",
                            LocalDate.parse("2026-12-20"), LocalTime.parse("12:00")),

                    new Event(0, "Team Meeting", "Discuss project updates.",
                            LocalDate.parse("2026-12-22"), LocalTime.parse("08:30")),

                    new Event(0, "Holiday Shopping", "Purchase holiday gifts.",
                            LocalDate.parse("2026-12-24"), LocalTime.parse("14:00")),

                    new Event(0, "Family Dinner", "Enjoy a holiday family dinner.",
                            LocalDate.parse("2026-12-24"), LocalTime.parse("18:30")),

                    new Event(0, "New Year's Planning", "Plan upcoming New Year's activities.",
                            LocalDate.parse("2026-12-28"), LocalTime.parse("20:00")),

                    new Event(0, "Gym Workout", "Complete an early morning workout.",
                            LocalDate.parse("2026-12-28"), LocalTime.parse("06:30"))
            );

            try {
                for (Event event : sampleEvents) {
                    eventDAO.insert(event);
                }
            } catch (Exception exception) {
                android.util.Log.e("EventSeed",
                        "Error inserting sample events.", exception);
            }
        });
    }
}
