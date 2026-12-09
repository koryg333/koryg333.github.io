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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DashboardFragment extends Fragment implements DashboardGridAdapter.OnEventActionListener {
    private EventDAO eventDAO;
    private RecyclerView recyclerView;
    private final List<Event> dataList = new ArrayList<>();

    private Button addButton;
    private Button smsNotifButton;

    // Ensure database operations do not run on main UI thread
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

        recyclerView = view.findViewById(R.id.eventRecyclerView);
        addButton = view.findViewById(R.id.addButton);
        smsNotifButton = view.findViewById(R.id.smsNotifButton);

        // Display events in the grid
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 1));
        recyclerView.setAdapter(new DashboardGridAdapter(dataList, this));

        loadEvents();

        addButton.setOnClickListener(v -> navigateToAddEvent());
        smsNotifButton.setOnClickListener(v -> navigateToSMS());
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

    // Fetch events from the database and updates the RecyclerView
    private void loadEvents() {
        executor.execute(() -> {

            try {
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
                // Cancel SMS reminder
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
}
