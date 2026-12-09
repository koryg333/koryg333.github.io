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
    public static final String RESULT_EVENT_IDS = "eventIds";

    private static final String SELECTED_COLOR = "#03A9F4";
    private static final String DEFAULT_COLOR = "#626262";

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

        chooseDateButton = view.findViewById(R.id.chooseDateButton);
        dateRangeButton = view.findViewById(R.id.dateRangeButton);

        dateTimeButton = view.findViewById(R.id.dateTimeButton);
        eventNameButton = view.findViewById(R.id.eventNameButton);

        ascendingButton = view.findViewById(R.id.ascendingButton);
        descendingButton = view.findViewById(R.id.descendingButton);

        clearButton = view.findViewById(R.id.clearButton);
        applyButton = view.findViewById(R.id.applyButton);

        updateSelectionStyle();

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
            selectedDate = LocalDate.of(year, month + 1, day);

            // Clear existing date ranges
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
        // Capture selections before starting the operations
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
                List<Event> results = new ArrayList<>(databaseEvents);

                // Apply specific date filtering
                if (dateFilter != null) {
                    results = EventAlgorithms.filterByDate(results, dateFilter.toString());
                } else if (startFilter != null && endFilter != null) {
                    results = EventAlgorithms.filterByDateRange(results, startFilter, endFilter);
                }

                // Search for an event name (must be exact)
                if (!query.isEmpty()) {
                    if (results.size() > 1) {
                        EventAlgorithms.quickSortAlphabetical(results, 0, results.size() - 1);
                    }

                    results = EventAlgorithms.binarySearch(results, query);
                }

                // Quicksort by chronological or alphabetical order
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

                // Return event IDs in resulting order
                ArrayList<Integer> eventIds = new ArrayList<>();

                for (Event event : results) {
                    eventIds.add(event.getId());
                }

                Activity activity = getActivity();

                if (activity != null) {
                    // Return searched or sorted event results
                    activity.runOnUiThread(() -> {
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
        super.onDestroy();
        executor.shutdown();
    }
}