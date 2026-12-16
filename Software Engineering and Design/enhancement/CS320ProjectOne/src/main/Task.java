package main;

import java.util.concurrent.atomic.AtomicLong;

public class Task {
	final String taskId;
	String name;
	String description;
	
	// Generate sequential task IDs so each value is
	// obtained through a thread-safe increment operation.
	private static final AtomicLong Id = new AtomicLong();
	
	// Default constructor
	public Task() {
		this.taskId = "";
	}
	
	// 2-argument Task constructor
	public Task(String name, String description) {
		// Increment ID before continuing to next constructor
		this(String.valueOf(Id.getAndIncrement()), name, description);
	}
	
	// 3-argument Task constructor
	public Task(String taskId, String name, String description) {
		// Validate the ID, name, and description before using them.
		// IDs can contain up to 10 characters, names must be not null and no
		// longer than 20 characters, and descriptions must be not null and no
		// longer than 50 characters
	
		if (taskId == null || taskId.length() > 10) {
			throw new IllegalArgumentException("Invalid contact ID");
		}
		this.taskId = taskId;
		
		if (name == null || name.isEmpty() || name.length() > 20) {
			throw new IllegalArgumentException("Invalid name");
		} else {
			this.name = name;
		}
		
		if (description == null || description.isEmpty() || description.length() > 50) {
			throw new IllegalArgumentException("Invalid descritpion");
		} else {
			this.description = description;
		}
	}
	
	// Increase the counter to the next available
	// database ID. Math.max prevents itself from moving the counter
	// backward when it has already moved beyond the stored records
	public static void syncIdCounter(long nextId) {
		Id.updateAndGet(current -> Math.max(current, nextId));
	}
	
	
	// Setters (repeats the constructor's validation rules so later changes
	// cannot violate rules)
	public void setName(String name) {
		if (name == null || name.isEmpty() || name.length() > 20) {
			throw new IllegalArgumentException("Invalid name");
		} else {
			this.name = name;
		}
	}
		
	public void setDescription(String description) {
		if (description == null || description.isEmpty() || description.length() > 50) {
			throw new IllegalArgumentException("Invalid description");
		} else {
			this.description = description;
		}
	}
		
	// Getters
	public String getTaskId() {
		return taskId;
	}
	public String getName() {
		return name;
	}
	
	public String getDescription() {
		return description;
	}
}