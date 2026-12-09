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
	
	// 2-argument Task constructor
	public Task(String name, String description) {
		// Increment ID before continuing to next constructor
		this(String.valueOf(Id.getAndIncrement()), name, description);
	}
	
	// 3-argument Task constructor
	public Task(String taskId, String name, String description) {
	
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
	
	// Sync ID counter to DAO
	public static void syncIdCounter(long nextId) {
		Id.updateAndGet(current -> Math.max(current, nextId));
	}
	
	
	// Setters 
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