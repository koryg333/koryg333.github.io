package com.example.korycs360projecttwo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DashboardGridAdapter extends RecyclerView.Adapter<DashboardGridAdapter.EventViewHolder>{
    // Event list
    private final List<Event> eventList;

    // Action listener for events
    private final OnEventActionListener actionListener;

    // Adapter constructor
    public DashboardGridAdapter(List<Event> eventList, OnEventActionListener actionListener) {
        this.eventList = eventList;
        this.actionListener = actionListener;
    }

    // Show events within the grid layout
    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
	// Inflate a single row only when it needs a new holder. Existing holders are reused
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int pos) {
        Event curItem = eventList.get(pos);

        // Convert date and time objects to readable strings. The Event
	// model stores typed LocalDate/LocaltTime values, while TextView
	// displays strings, so convert when presenting them.
        String dateString = TypeConversion.fromLocalDate(curItem.getDate());
        String timeString = TypeConversion.fromLocalTime(curItem.getTime());

        // Set the text for event details
        holder.textEventName.setText(curItem.getEventName());
        holder.textEventDate.setText(dateString != null ? dateString : "");
        holder.textEventTime.setText(timeString != null ? timeString : "");

        // Handle edit button tap. Delegate actions to fragment rather than placing database
	// or navigation logic in the adapter
        holder.editButton.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onEditTap(curItem, holder.getAdapterPosition(), v);
            }
        });

        // Handle delete button click
        holder.deleteButton.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onDeleteTap(curItem, holder.getAdapterPosition());
            }
        });

        // Handle view button click
        holder.viewButton.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onViewClick(curItem, holder.getAdapterPosition());
            }
        });
    }

    // Interface to communicate user actions to the fragment
    public interface OnEventActionListener {
        void onEditTap(Event event, int pos, View view);
        void onDeleteTap(Event event, int pos);
        void onViewClick(Event event, int pos);
    }

    // Hold and cache views for each grid item.
    // Cache each row's child views once, binding can then update existing references
    public static class EventViewHolder extends RecyclerView.ViewHolder {
        public final TextView textEventName;
        public final TextView textEventDate;
        public final TextView textEventTime;
        public final ImageButton editButton;
        public final ImageButton deleteButton;
        public final ImageButton viewButton;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            textEventName = itemView.findViewById(R.id.eventName);
            textEventDate = itemView.findViewById(R.id.eventDate);
            textEventTime = itemView.findViewById(R.id.eventTime);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            viewButton =  itemView.findViewById(R.id.viewButton);
        }
    }

    // Return total number of items in the event list
    @Override
    public int getItemCount() {
	// Returning zero for missing lists prevents RecyclerView from trying to bind items
	// when there is no source
        return eventList != null ? eventList.size() : 0;
    }
}
