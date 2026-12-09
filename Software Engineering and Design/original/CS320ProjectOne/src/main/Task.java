package main;

import java.util.concurrent.atomic.AtomicLong;

public class Task {
	final String taskId;
	String name;
	String description;
	
	private static final AtomicLong Id = new AtomicLong();
	
	// Default constructor
	public Task() {
		this.taskId = "";
	}
	
	// Task class constructor
	public Task(String name, String description) {
		// Generate unique IDs per task 
		this.taskId = String.valueOf(Id.getAndIncrement());
		
		if (taskId == null || taskId.length() > 10) {
			throw new IllegalArgumentException("Invalid contact ID");
		}
		
		// Name
		if (name == null || name.isEmpty() || name.length() > 20) {
			throw new IllegalArgumentException("Invalid name");
		}
		else {
			this.name = name;
		}
		
		
		// Description
		if (description == null || description.isEmpty() || description.length() > 50) {
			throw new IllegalArgumentException("Invalid descritpion");
		}
		else {
			this.description = description;
		}
	}
	
	// Setters 
	public void setName(String name) {
		if (name == null || name.isEmpty() || name.length() > 20) {
			throw new IllegalArgumentException("Invalid name");
		}
		else {
			this.name = name;
		}
	}
		
	public void setDescription(String description) {
		if (description == null || description.isEmpty() || description.length() > 50) {
			throw new IllegalArgumentException("Invalid description");
		}
		else {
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