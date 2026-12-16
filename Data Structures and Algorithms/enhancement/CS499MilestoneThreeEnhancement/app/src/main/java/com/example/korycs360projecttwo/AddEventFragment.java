package com.example.korycs360projecttwo;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEventFragment extends Fragment {
    // Database instances and their executor
    private EventDatabase eventDatabase;
    private EventDAO eventDAO;
    // Keep Room calls off the UI thread and run fragment's tasks in order
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    // Text fields
    private EditText eventNameField;
    private EditText dateField;
    private EditText timeField;
    private EditText descriptionField;

    // Button instances
    private Button cancelButton;

    // When navigated to add event screen
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the add event fragment
        View view = inflater.inflate(R.layout.fragment_addevent, container, false);

        // Show text fields
        eventNameField = view.findViewById(R.id.eventNameField);
        dateField = view.findViewById(R.id.dateField);
        timeField = view.findViewById(R.id.timeField);
        descriptionField = view.findViewById(R.id.descriptionField);

        // Show buttons
        Button addEventButton = view.findViewById(R.id.addEventButton);
        Button cancelButton = view.findViewById(R.id.cancelButton);

        // Include databases so this screen works with the persisted records
        eventDatabase = eventDatabase.getDatabase(requireContext());
        eventDAO = eventDatabase.eventDao();

        // On-click listeners for buttons
        addEventButton.setOnClickListener(v -> addEvent());
        cancelButton.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());

        // Return the view created
        return view;

    }

    // Add event function
    private void addEvent() {
        // Set event details to the user input fields
        String eventName = eventNameField.getText().toString().trim();
        String dateText = dateField.getText().toString().trim();
        String timeText = timeField.getText().toString().trim();
        String description = descriptionField.getText().toString().trim();

        // Input validation for empty user input fields. Reject incomplete records before parsing
	// or starting database tasks to prevent issues with blank values.
        if (eventName.isEmpty() || dateText.isEmpty() || timeText.isEmpty() || description.isEmpty()) {
            Toast.makeText(requireContext(), "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        // Insert event into the database using insert query
        try {
	    // Parse into java time values so the model and Room converters
	    // receive dates and times instead of unvalidated text
            LocalDate date = LocalDate.parse(dateText);
            LocalTime time = LocalTime.parse(timeText);

            Event event = new Event(0, eventName, description, date, time);

            // Run database query off the main thread
            executor.execute(() -> {
                try {
		    // Use the ID for the object because the alarm
	            // uses it to identify and later cancel the reminder
                    long eventId = eventDAO.insert(event);

                    // Create a new event
                    Event savedEvent = new Event((int) eventId, eventName, description, date, time);

                    // Schedule the event's SMS reminder
                    SMSReminderScheduler.scheduleReminder(requireContext(), savedEvent);

                    // Toast and navigate back to dashboard using the UI thread
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(), "Event successfully added", Toast.LENGTH_SHORT).show();
                        NavHostFragment.findNavController(this).popBackStack();

                    });
                } catch (Exception exception) {
                    // Catch any add event errors
                    requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), "Error adding an event", Toast.LENGTH_SHORT).show());
                }
            });
        } catch (Exception exception) {
            // Prevent users from adding events with the wrong format
            Toast.makeText(requireContext(), "Invalid date or time format", Toast.LENGTH_SHORT).show();
        }

    }

    // Ensure the executor is shut down
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        executor.shutdown();
    }
}
