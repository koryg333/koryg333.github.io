package com.example.korycs360projecttwo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ViewEventFragment extends Fragment {
    // Event and database instance
    private EventDAO eventDAO;
    private Event curEvent;

    // Event details
    private TextView nameDisplay;
    private TextView dateDisplay;
    private TextView timeDisplay;
    private TextView descriptionDisplay;

    // Executor, which reads the selected row off the UI thread so
    // that lookups do not interrupt rendering of the screen
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        // Inflate view event fragment
        View view = inflater.inflate(R.layout.fragment_viewevent, container, false);

        // Event details
        nameDisplay = view.findViewById(R.id.eventNameDisplay);
        dateDisplay = view.findViewById(R.id.eventDateDisplay);
        timeDisplay = view.findViewById(R.id.eventTimeDisplay);
        descriptionDisplay = view.findViewById(R.id.eventDescriptionDisplay);

        // Button
        Button closeButton = view.findViewById(R.id.closeButton);

        // Database instance
        EventDatabase eventDatabase = EventDatabase.getDatabase(requireContext());
        eventDAO = eventDatabase.eventDao();

        // Load event into view event fragment
        loadEvent();

        // On-click listeners for closing the view event fragment
        closeButton.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());

        // Return the view
        return view;
    }

    // Load event into view event fragment
    private void loadEvent() {
        // Handle events that cannot be loaded. Fragment receives an ID during navigation,
	// so validate it before starting a query so invalid ones do not trigger database lookups.
        if (getArguments() == null || !getArguments().containsKey("eventId")) {
            Toast.makeText( requireContext(), "Event could not be loaded.", Toast.LENGTH_SHORT ).show();
            return;
        }

        int eventId = getArguments().getInt("eventId");

        // Executor for keeping view events off main thread
        executor.execute(() -> {
            try {
                // Get the event in database by its ID. Query by primary key
		// so that latest version of the event displays
                Event event = eventDAO.getEventById(eventId);

		// Only update TextViews on the main thread after the query
		// has returned its result
                requireActivity().runOnUiThread(() -> {
                    if (event == null) {
                        Toast.makeText(requireContext(), "Event not found.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    curEvent = event;

                    // Set the event details to their respective database entries. Keep display
		    // formatting in the UI, the database retains LocalTime/LocalDate
                    nameDisplay.setText(event.getEventName());
                    descriptionDisplay.setText(event.getEventDescription());
                    dateDisplay.setText(TypeConversion.fromLocalDate(event.getDate()));
                    timeDisplay.setText(TypeConversion.fromLocalTime(event.getTime()));
                });

            } catch (Exception exception) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(
                                requireContext(),
                                "Error loading event",
                                Toast.LENGTH_SHORT
                        ).show()
                );
            }
        });
    }
}
