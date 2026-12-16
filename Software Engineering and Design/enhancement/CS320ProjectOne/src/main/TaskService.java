package main;

import java.util.List;

// The service coordinates operations and leaves
// persistence to TaskDAO. This separates operations
// from the SQL statements and JDBC details used for the database.
public class TaskService {
	// Store the TaskDAO used by this service to access task records
	private final TaskDAO taskDAO;
	
	// Initialize the database schema, create the TaskDAO, and
	// sync task IDs with records in the database
	public TaskService() {
		DatabaseManager dbManager = new DatabaseManager();
		dbManager.initializeTables();
		this.taskDAO = new TaskDAO(dbManager);
		taskDAO.syncIdFromDB();
	}
	
	// Create TaskService using an existing TaskDAO. This allows
	// callers to use configured database dependency.
	public TaskService(TaskDAO taskDAO) {
		this.taskDAO = taskDAO;
	}
	
	// Create and insert a task using its name and description, then
	// return the object so the generated ID is accessible.
	public Task addTask(String name, String description) {
		Task task = new Task(name, description);
		taskDAO.insert(task);
		return  task;
	}
	
	// Add and save a task using a given ID and its
	// name and description. The Task constructor validates these. 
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
	
	// Return the task matching this ID, or null when no matching
	// database record is found
	public Task getTask(String taskId) {
		return taskDAO.findById(taskId);
	}
	
	// Return a list of all tasks
	public List<Task> getAllTasks() {
		return taskDAO.findAll();
	}
	
	// Get the task before an update and throw an exception if
	// the ID does not have a matching record. This prevents
	// methods from attempting to edit a task that is not stored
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
	
	// Get the existing task, change its name
	// through the setter, then update task through the DAO.
	public void updateName(String taskId, String name) {
		Task task = getExistingTask(taskId);
		task.setName(name);
		taskDAO.update(task);
	}
		
	// Get the existing task, change its description
	// through the setter, then update task through the DAO.
	public void updateDescription(String taskId, String description) {
		Task task = getExistingTask(taskId);
		task.setDescription(description);
		taskDAO.update(task);
	}


}