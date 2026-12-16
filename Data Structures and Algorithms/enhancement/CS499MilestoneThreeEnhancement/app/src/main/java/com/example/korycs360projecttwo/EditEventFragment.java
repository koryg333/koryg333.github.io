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

public class EditEventFragment extends Fragment {
    // DAO to perform database operations on Events and executing them off main thread
    private EventDAO eventDAO;

    // Keep database read/writes off UI thread while editing is
    // responsive while Room works with the event
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // Current event instance loaded from database
    private Event curEvent;

    // Fields for event details
    private EditText eventNameField;
    private EditText eventDescriptionField;
    private EditText eventDateField;
    private EditText eventTimeField;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the edit event fragment
        View view = inflater.inflate(R.layout.fragment_editevent, container, false);

        // Bind EditText fields to class variables
        eventNameField = view.findViewById(R.id.editEventName);
        eventDescriptionField = view.findViewById(R.id.editTextDescription);
        eventDateField = view.findViewById(R.id.editTextDate);
        eventTimeField = view.findViewById(R.id.editTextTime);

        // Bind the buttons to button variables
        Button finishEditingButton = view.findViewById(R.id.finishEditing);
        Button cancelButton = view.findViewById(R.id.cancelButtonEdit);

        // Initialize Room database and obtain the DAO
        EventDatabase eventDatabase = EventDatabase.getDatabase(requireContext());
        eventDAO = eventDatabase.eventDao();

        // Load the event data into the fields
        loadEvent();

        // Set on-click listeners to finish and cancel buttons
        finishEditingButton.setOnClickListener(v -> saveEvent());
        cancelButton.setOnClickListener(v -> cancelEvent());

        // Return the view
        return view;
    }

    private void loadEvent() {
        // Validate that the arguments are present
        if (getArguments() == null || !getArguments().containsKey("eventId")) {
            Toast.makeText( requireContext(), "Event could not be loaded.", Toast.LENGTH_SHORT ).show();
            return;
        }

        // Retrieve the unique identifier passed to the fragment. Passing
	// only the primary key keeps navigation args small and lets the
	// screen retrieve the latest event values from Room.
        int eventId = getArguments().getInt("eventId");

       executor.execute(() -> {
           try {
               Event event = eventDAO.getEventById(eventId);

               requireActivity().runOnUiThread(() -> {
                   if (event == null) {
                       Toast.makeText(requireContext(), "Event not found", Toast.LENGTH_SHORT).show();
                       return;
                   }

                   // Set current event to the event being edited. Retains the original
		   // record so saving edits updates this row and not a new one
                   curEvent = event;

                   // Set the text within the fields to the current details
                   eventNameField.setText(event.getEventName());
                   eventDescriptionField.setText(event.getEventDescription());
                   eventDateField.setText(TypeConversion.fromLocalDate(event.getDate()));
                   eventTimeField.setText(TypeConversion.fromLocalTime(event.getTime()));
               });
               } catch (Exception exception) {
                   requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Error loading event", Toast.LENGTH_SHORT).show());
               }
           });
       }

    // Navigate to dashboard if cancel editing
    private void cancelEvent() {
        NavHostFragment.findNavController(this).popBackStack();
    }

    // Save event to the database
    private void saveEvent() {
        // Prevent saving the event if the event has not finished loading. This
	// means that the update does not go through until the original record is available
        if (curEvent == null) {
            Toast.makeText(requireContext(), "Event has not finished loading", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get event detail from user input fields
        String eventName = eventNameField.getText().toString().trim();
        String eventDescription = eventDescriptionField.getText().toString().trim();
        String eventDate = eventDateField.getText().toString().trim();
        String eventTime = eventTimeField.getText().toString().trim();

        // Input validation for event details
        if (eventName.isEmpty() || eventDescription.isEmpty() || eventDate.isEmpty() || eventTime.isEmpty()) {
            Toast.makeText(requireContext(), "All fields are required",Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Parse text entries into proper date and time format
            LocalDate date = LocalDate.parse(eventDate);
            LocalTime time = LocalTime.parse(eventTime);

            // Construct an updated event. Preserves the primary key so Room
	    // treats this as an update instead of a new event
            Event updatedEvent = new Event(curEvent.getId(), eventName, eventDescription, date, time);

            executor.execute(() -> {
                try {
                    // Cancel old reminder. Old alarm contains previous date and time,
		    // so cancel it before saving
                    SMSReminderScheduler.cancelReminder(
                            requireContext(),
                            curEvent
                    );

                    // Update database
                    eventDAO.updateEvent(updatedEvent);

                    // Schedule new reminder. Recreate the alarm from updated values
                    SMSReminderScheduler.scheduleReminder(
                            requireContext(),
                            updatedEvent
                    );

                    requireActivity().runOnUiThread(() -> {

                        Toast.makeText(
                                requireContext(),
                                "Event updated successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        // Navigate back to dashboard after edit operation complete
                        NavHostFragment
                                .findNavController(this)
                                .popBackStack();
                    });
                } catch (Exception exception) {

                    requireActivity().runOnUiThread(() ->
                            Toast.makeText(
                                    requireContext(),
                                    "Error updating the event",
                                    Toast.LENGTH_SHORT
                            ).show()
                    );
                }
            });
        } catch (Exception exception) {
            Toast.makeText(requireContext(), "Invalid date and/or time format", Toast.LENGTH_SHORT).show();
        }
    }

    // Ensure the executor is shut down
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        executor.shutdown();
    }
}
