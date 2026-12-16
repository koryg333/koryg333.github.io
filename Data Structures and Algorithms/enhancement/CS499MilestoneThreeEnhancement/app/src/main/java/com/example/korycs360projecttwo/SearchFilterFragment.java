package com.example.korycs360projecttwo;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SearchFilterFragment extends Fragment {

    public static final String RESULT_REQUEST_KEY = "search_filter_result";
    // The keys form the results shared with DashboardFragment.
    // Returning IDs avoids passing whole database objects
    public static final String RESULT_EVENT_IDS = "eventIds";

    private static final String SELECTED_COLOR = "#03A9F4";
    private static final String DEFAULT_COLOR = "#626262";

    // Sort option for both choices
    private enum SortOption {
        CHRONOLOGICAL,
        ALPHABETICAL
    }

    private SortOption selectedSort = SortOption.CHRONOLOGICAL;
    private boolean ascending = true;

    private EventDAO eventDAO;

    private SearchView searchView;

    private Button chooseDateButton;
    private Button dateRangeButton;
    private Button dateTimeButton;
    private Button eventNameButton;
    private Button ascendingButton;
    private Button descendingButton;
    private Button applyButton;
    private Button clearButton;

    private LocalDate selectedDate;
    private LocalDate rangeStart;
    private LocalDate rangeEnd;

    // Executor service for asynchronous operations
    // Database filtering and sorting take time as list grows,
    // so keep it off the main thread
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search_filter_sort, container, false);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize database access object
        eventDAO = EventDatabase.getDatabase(requireContext()).eventDao();

        searchView = view.findViewById(R.id.searchView);

	// Define buttons for each one on the screen
        chooseDateButton = view.findViewById(R.id.chooseDateButton);
        dateRangeButton = view.findViewById(R.id.dateRangeButton);

        dateTimeButton = view.findViewById(R.id.dateTimeButton);
        eventNameButton = view.findViewById(R.id.eventNameButton);

        ascendingButton = view.findViewById(R.id.ascendingButton);
        descendingButton = view.findViewById(R.id.descendingButton);

        clearButton = view.findViewById(R.id.clearButton);
        applyButton = view.findViewById(R.id.applyButton);

        updateSelectionStyle();

	// Each control updates the selection, the actual query waits
	// until Apply so users can make choices before running it
        chooseDateButton.setOnClickListener(v -> showDatePicker());
        dateRangeButton.setOnClickListener(v -> showDateRangePicker());

        dateTimeButton.setOnClickListener(v -> {
            selectedSort = SortOption.CHRONOLOGICAL;
            updateSelectionStyle();
        });

        eventNameButton.setOnClickListener(v -> {
            selectedSort = SortOption.ALPHABETICAL;
            updateSelectionStyle();
        });

        ascendingButton.setOnClickListener(v -> {
            ascending = true;
            updateSelectionStyle();
        });

        descendingButton.setOnClickListener(v -> {
            ascending = false;
            updateSelectionStyle();
        });

        clearButton.setOnClickListener(v -> clearFilters());
        applyButton.setOnClickListener(v -> applyFilters());
    }

    // Updates the color of the button depending on user choice
    private void updateSelectionStyle() {
        setButtonSelected(
                dateTimeButton,
                selectedSort == SortOption.CHRONOLOGICAL
        );

        setButtonSelected(
            eventNameButton,
                selectedSort == SortOption.ALPHABETICAL
        );

        setButtonSelected(ascendingButton, ascending);

        setButtonSelected(descendingButton, !ascending);
    }

    // Set button's color if selected, if not, remain default color
    private void setButtonSelected(Button button, boolean selected) {
       int color = Color.parseColor(
               selected ? SELECTED_COLOR : DEFAULT_COLOR
       );

       button.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    // Show specific date picker
    private void showDatePicker() {
        LocalDate initialDate = selectedDate != null ? selectedDate : LocalDate.now();

        // Show date picker dialog box
        DatePickerDialog dialog = new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
	    // DatePicker reports months from 0 to 11, while LocalDate expects a greater amount, so plus one
            selectedDate = LocalDate.of(year, month + 1, day);

            // Clear existing date ranges. Keep the date-filter modes seperate
	    // so applying cannot combine single date with a range
            rangeStart = null;
            rangeEnd = null;

            dateRangeButton.setText(R.string.start_to_end);

            chooseDateButton.setText(selectedDate.format(DATE_FORMAT));
        },

        initialDate.getYear(),
        initialDate.getMonthValue() - 1,
        initialDate.getDayOfMonth()
    );

    dialog.show();
    }

    // Show date range picker
    private void showDateRangePicker() {
        LocalDate initialDate = rangeStart != null ? rangeStart : LocalDate.now();

        // Opens dialog box for letting a user pick the date range
        DatePickerDialog dialog = new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            LocalDate start = LocalDate.of(year, month + 1, day);

	    // Choosing a range replaces any single-date selection and resets
	    // the previous range before a user chooses a new end date
            selectedDate = null;
            rangeStart = null;
            rangeEnd = null;

            chooseDateButton.setText(R.string.choose_date);

            showDateRangeEndPicker(start);
        },
                initialDate.getYear(),
                initialDate.getMonthValue() - 1,
                initialDate.getDayOfMonth()
        );

        dialog.show();
    }

    // Show the end of date range picker
    private void showDateRangeEndPicker(LocalDate start) {
        // Opens dialog box for letting a user pick the date range
        DatePickerDialog dialog = new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            LocalDate end = LocalDate.of(year, month + 1, day);

            rangeStart = start;
            rangeEnd = end;

            dateRangeButton.setText(start.format(DATE_FORMAT) + " - " + end.format(DATE_FORMAT));
        },
          start.getYear(),
          start.getMonthValue() - 1,
          start.getDayOfMonth()
        );

        // Minimum date for date range
        long minDate = start.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();

	// Restrict the end-date picker to selected start date or later,
	// stopping inverted ranges from being selected
        dialog.getDatePicker().setMinDate(minDate);

        // Clear date range when user exits
        dialog.setOnCancelListener(d -> {
            rangeStart = null;
            rangeEnd = null;
            dateRangeButton.setText(R.string.start_to_end);
        });

        dialog.show();
    }

    // Clear filters when user presses button
    private void clearFilters() {
	// Clear query without submitting a search
        searchView.setQuery("", false);

        selectedDate = null;
        rangeStart = null;
        rangeEnd = null;

        chooseDateButton.setText(R.string.choose_date);
        dateRangeButton.setText(R.string.start_to_end);

        selectedSort = SortOption.CHRONOLOGICAL;
        ascending = true;

        updateSelectionStyle();

        Toast.makeText(
                requireContext(),
                "Search and filters cleared. Tap Apply to return to all events",
                Toast.LENGTH_SHORT
        ).show();
    }

    // Apply filters and return to dashboard
    private void applyFilters() {
        // Capture selections before using the worker thread. Keep every
	// selection before using the worker thread, Android views should
	// be read on the main thread and not from executor task
        String query = searchView.getQuery().toString().trim();

        LocalDate dateFilter = selectedDate;
        LocalDate startFilter = rangeStart;
        LocalDate endFilter = rangeEnd;

        SortOption sortOption = selectedSort;
        boolean sortAscending = ascending;

        applyButton.setEnabled(false);

        executor.execute(() -> {
            try {
                // Retrieve events from Room database
                List<Event> databaseEvents = eventDAO.getEvents();
		// Work on a seperate list so filtering and in-place quicksort do
		// not reorder or remove items from the results. 
                List<Event> results = new ArrayList<>(databaseEvents);

                // Apply specific date filtering
                if (dateFilter != null) {
                    results = EventAlgorithms.filterByDate(results, dateFilter.toString());
                } else if (startFilter != null && endFilter != null) {
                    results = EventAlgorithms.filterByDateRange(results, startFilter, endFilter);
                }

                // Search for an event name (must be exact). Binary search expects
		// alphabetical order, so sort the current date-filtered subset
                if (!query.isEmpty()) {
                    if (results.size() > 1) {
                        EventAlgorithms.quickSortAlphabetical(results, 0, results.size() - 1);
                    }

                    results = EventAlgorithms.binarySearch(results, query);
                }

                // Quicksort by chronological or alphabetical order. Apply the selected ordering
		// after filtering and searching so dashboard receives only matching events in the order chosen
                if (results.size() > 1) {
                    if (sortOption == SortOption.CHRONOLOGICAL) {
                        EventAlgorithms.quickSortChronological(results, 0, results.size() - 1);
                    } else {
                        EventAlgorithms.quickSortAlphabetical(results, 0, results.size() - 1);
                    }
                }

                // Reverse the results to get descending order
                if (!sortAscending) {
                    Collections.reverse(results);
                }

                // Return event IDs in resulting order. Send primary keys back to
		// the dashboard, which reeloads the event objects while keeping
		// the order
                ArrayList<Integer> eventIds = new ArrayList<>();

                for (Event event : results) {
                    eventIds.add(event.getId());
                }

                Activity activity = getActivity();

                if (activity != null) {
                    // Return searched or sorted event results
                    activity.runOnUiThread(() -> {
			// Ignore the result if user has already left the fragment,
			// because the view/navigation may no longer exist
                        if (!isAdded()) {
                            return;
                        }

                        Bundle resultBundle = new Bundle();

                        resultBundle.putIntegerArrayList(RESULT_EVENT_IDS, eventIds);

                        getParentFragmentManager().setFragmentResult(RESULT_REQUEST_KEY, resultBundle);

                        NavHostFragment.findNavController(SearchFilterFragment.this).popBackStack();
                    });
                }
            } catch (Exception exception) {
                Activity activity = getActivity();

                if (activity != null) {
                    activity.runOnUiThread(() -> {
                        if (!isAdded()) {
                            return;
                        }

                        applyButton.setEnabled(true);

                        Toast.makeText(requireContext(),
                                "Error applying search or filters",
                                Toast.LENGTH_SHORT
                        ).show();
                    });
                }
            }
        });
    }


    @Override
    public void onDestroy() {
	// Stop fragment from accepting more background tasks after
	// it has been destroyed, this executor only belongs to the instance
        super.onDestroy();
        executor.shutdown();
    }
}