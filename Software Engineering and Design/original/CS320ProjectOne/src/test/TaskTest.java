package test;

import static org.junit.jupiter.api.Assertions.*;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Task;

class TaskTest {
	private static Task task;
	
	@BeforeEach
	void resetTask() {
		task = new Task("Task One", "Test Task");
	}
	
	@Test 
	void testNewTask() {
		Task newTask = new Task("Task One", "Test Task");
		Assertions.assertTrue(newTask.getName().equals("Task One"));
		Assertions.assertTrue(newTask.getDescription().equals("Test Task"));
		
		assertThrows(IllegalArgumentException.class, () ->
		new Task("Task0000000000000", "Test Test Test Test Test Test Test Test Test Test Test"));

	}
	
	@Test
	void testNameTooLong() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			task.setName("Task000000000000000000000");
		});
	}
	
	@Test
	void testNameNotNull() {
		assertThrows(IllegalArgumentException.class, () -> {
	        task.setName(null);
	    });
	}
	
	@Test
	void testDescriptionTooLong() {
		assertThrows(IllegalArgumentException.class, () -> {
			task.setDescription("Description longer than fifty characters results in an error.");
		});
	}
	
	@Test
	void testDescriptionNotNull() {
		assertThrows(IllegalArgumentException.class, () -> {
	        task.setDescription(null);
	    });
	}
	
	@Test
	void testTaskCreationNullName() {
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Task(null, "Test Description");
		    });
	}
	
	@Test
	void testTaskCreationNullDescription() {
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Task("Task Test", null);
		    });
	}
	
	@Test
	void testTaskCreationNameTooLong() {
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Task("Name definitely longer than maximum characters", "Test");
		    });
	}
	
	@Test
	void testTaskCreationDescriptionTooLong() {
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Task("Test Name", "Descriptions that are too long will result in an exception");
		    });
	}
}