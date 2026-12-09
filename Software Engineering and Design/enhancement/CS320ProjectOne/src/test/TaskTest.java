package test;

import static org.junit.jupiter.api.Assertions.*;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Task;

class TaskTest {
	private static Task task;
	
	// Create a new task before each test
	@BeforeEach
	void resetTask() {
		task = new Task("Task One", "Test Task");
	}
	
	// Test adding new tasks
	@Test 
	void testNewTask() {
		Task newTask = new Task("Task One", "Test Task");
		Assertions.assertTrue(newTask.getName().equals("Task One"));
		Assertions.assertTrue(newTask.getDescription().equals("Test Task"));
		
		assertThrows(IllegalArgumentException.class, () ->
		new Task("Task0000000000000", "Test Test Test Test Test Test Test Test Test Test Test"));

	}
	
	// Test setting a name too long
	@Test
	void testNameTooLong() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			task.setName("Task000000000000000000000");
		});
	}
	
	// Test setting a null name
	@Test
	void testNameNotNull() {
		assertThrows(IllegalArgumentException.class, () -> {
	        task.setName(null);
	    });
	}
	
	// Test setting a description that is too long
	@Test
	void testDescriptionTooLong() {
		assertThrows(IllegalArgumentException.class, () -> {
			task.setDescription("Description longer than fifty characters results in an error.");
		});
	}
	
	// Test adding a task with a null description
	@Test
	void testDescriptionNotNull() {
		assertThrows(IllegalArgumentException.class, () -> {
	        task.setDescription(null);
	    });
	}
	
	// Test adding a task with a null name
	@Test
	void testTaskCreationNullName() {
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Task(null, "Test Description");
		    });
	}
	
	// Test adding a task with a null description
	@Test
	void testTaskCreationNullDescription() {
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Task("Task Test", null);
		    });
	}
	
	// Test adding a task with a name too long
	@Test
	void testTaskCreationNameTooLong() {
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Task("Name definitely longer than maximum characters", "Test");
		    });
	}
	
	// Test adding a task with a description too long
	@Test
	void testTaskCreationDescriptionTooLong() {
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Task("Test Name", "Descriptions that are too long will result in an exception");
		    });
	}
}