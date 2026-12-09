package main;

import java.util.ArrayList;
import java.util.List;

public class TaskService {
	//Task List
	public static List<Task> taskList = new ArrayList<Task>();

	
	public void addTask(String name, String description) {
		Task task = new Task(name, description);
		taskList.add(task);
	}
	
	public void addTask(Task task) {
	    taskList.add(task);
	}
	
	// Delete task if they match the given task ID
	public void deleteTask(String taskId) {
		for (int i = 0; i < taskList.size(); i++) {
			Task c = taskList.get(i);
			if (c.getTaskId().equals(taskId)) {
					taskList.remove(i);
			}
		}
	}
	
	// Update task's name given the task ID
	public void updateName(String taskId, String name) {
		for (int i = 0; i < taskList.size(); i++) {
			Task c = taskList.get(i);
			if (taskId.equals(c.getTaskId())) {
				c.setName(name);
			}
		}
	}
		
	// Update task's description given the task ID
	public void updateDescription(String taskId, String description) {
		for (int i = 0; i < taskList.size(); i++) {
			Task c = taskList.get(i);
			if (taskId.equals(c.getTaskId())) {
				c.setDescription(description);
			}
		}
	}

}