package main;

import java.util.List;

public class TaskService {
	// Instantiate the task DAO
	private final TaskDAO taskDAO;
	
	// Task service constructor
	public TaskService() {
		DatabaseManager dbManager = new DatabaseManager();
		dbManager.initializeTables();
		this.taskDAO = new TaskDAO(dbManager);
		taskDAO.syncIdFromDB();
	}
	
	// Create Contact service object with DAO
	public TaskService(TaskDAO taskDAO) {
		this.taskDAO = taskDAO;
	}
	
	// Add contact with name and description
	public Task addTask(String name, String description) {
		Task task = new Task(name, description);
		taskDAO.insert(task);
		return  task;
	}
	
	// Add contact with ID and details 
	public void addTask(String taskId, String name, String description) {
		Task task = new Task(taskId, name, description);
		taskDAO.insert(task);
	}
	
	// Add task with pre-created task object
	public void addTask(Task task) {
	    if (task == null) {
	    	throw new IllegalArgumentException("Task cannot be null");
	    }
	    taskDAO.insert(task);
	}
	
	// Return contact
	public Task getTask(String taskId) {
		return taskDAO.findById(taskId);
	}
	
	// Return a list of all tasks
	public List<Task> getAllTasks() {
		return taskDAO.findAll();
	}
	
	// Return and validate existing task
	private Task getExistingTask(String taskId) {
		Task task = taskDAO.findById(taskId);
		if (task == null) {
			throw new IllegalArgumentException("Task ID not found");
		}
		return task;
	}
	
	// Delete task if they match the given task ID
	public void deleteTask(String taskId) {
		taskDAO.delete(taskId);
	}
	
	// Update task's name given the task ID
	public void updateName(String taskId, String name) {
		Task task = getExistingTask(taskId);
		task.setName(name);
		taskDAO.update(task);
	}
		
	// Update task's description given the task ID
	public void updateDescription(String taskId, String description) {
		Task task = getExistingTask(taskId);
		task.setDescription(description);
		taskDAO.update(task);
	}


}