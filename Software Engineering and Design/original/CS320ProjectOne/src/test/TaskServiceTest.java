package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Task;
import main.TaskService;


class TaskServiceTest {
	
	private static TaskService taskService;
	
	@BeforeEach
	void createTaskService() {
		taskService = new TaskService();
		TaskService.taskList.clear();
	}
	
	@Test
	void testAddTaskSuccess() {
		taskService.addTask("Test Task", "Placeholder");
		
		assertEquals(1, TaskService.taskList.size());
		assertEquals("Test Task", TaskService.taskList.get(0).getName());
		assertEquals("Placeholder", TaskService.taskList.get(0).getDescription());
	}

	
	@Test
	void testAddTaskInvalidName() {
		 Assertions.assertThrows(IllegalArgumentException.class, () -> {
			 Task task = new Task("Test Test Test Test Test Test", "Placeholder"); // Test if name too long
			 taskService.addTask(task);
		    });
		}
	
	@Test
	void testAddTaskNull() {
		Task task = new Task("Test Task", "Placeholder");
		taskService.addTask(task);
		assertThrows(IllegalArgumentException.class, () -> {
	        task.setDescription(null);
	    });
		}
	
	@Test
	void testDeleteTaskSuccess() {
		Task task = new Task("Task Test", "Placeholder");
	    taskService.addTask(task);
	    taskService.deleteTask(task.getTaskId());
	    Assertions.assertFalse(TaskService.taskList.contains(task));

	}
	
	
	@Test
	void testUpdateNameSuccess() {
		Task task = new Task("Task Test", "Placeholder");
	    taskService.addTask(task);
	    taskService.updateName(task.getTaskId(), "Task");
	    assertTrue(task.getName().equals("Task"));

	}
	
	@Test
	void testUpdateNameFailure() {
		Task task = new Task("Task Test", "Placeholder");
	    taskService.addTask(task);
	    assertThrows(IllegalArgumentException.class, () -> {
	        taskService.updateName(task.getTaskId(), null);
	    });
	}
	
	@Test
	void testUpdateDescriptionSuccess() {
		Task task = new Task("Task Test", "Placeholder");
	    taskService.addTask(task);
	    taskService.updateDescription(task.getTaskId(), "Task Description");
	    assertTrue(task.getDescription().equals("Task Description"));

	}
	
	@Test
	void testUpdateDescriptionFailure() {
		Task task = new Task("Test Task", "Placeholder"); // Test if name too long
	    taskService.addTask(task);
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			 taskService.updateDescription(task.getTaskId(), "Test Test Test Test Test Test Test Test Test Test Test Test ");
		    });
	}
}