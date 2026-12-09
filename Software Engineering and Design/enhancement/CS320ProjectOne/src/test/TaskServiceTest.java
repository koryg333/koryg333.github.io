package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.List;


import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.DatabaseManager;
import main.Task;
import main.TaskDAO;
import main.TaskService;

class TaskServiceTest {
	private static TaskService taskService;
	private static final String DB_FILE = "test_tasks.db";

	// Clean up database, and create the task service and DAO
	@BeforeEach
	void createTaskService() {
		deleteTestDatabase();
		DatabaseManager testDatabase = new DatabaseManager("jdbc:sqlite:" + DB_FILE);
		testDatabase.initializeTables();
		TaskDAO testDAO = new TaskDAO(testDatabase);
		taskService = new TaskService(testDAO);
	}
	
	// Delete the test database after each test
	@AfterEach
	void cleanUpDatabase() {
		deleteTestDatabase();
	}
	
	// Delete database helper
	private void deleteTestDatabase() {
		File dbFile = new File(DB_FILE);
		if (dbFile.exists()) {
			dbFile.delete();
		}
	}
	
	// Test adding tasks
	@Test
	void testAddTaskSuccess() {
		Task task = taskService.addTask("Test Task", "Placeholder");
		

	    Task savedTask = taskService.getTask(task.getTaskId());

	    assertNotNull(savedTask);
	    assertEquals("Test Task", savedTask.getName());
	    assertEquals("Placeholder", savedTask.getDescription());

	}
	
	// Test adding invalid tasks
	@Test
	void testAddTaskInvalidName() {
		 Assertions.assertThrows(IllegalArgumentException.class, () -> {
			 Task task = new Task("Test Test Test Test Test Test", "Placeholder"); // Test if name too long
			 taskService.addTask(task);
		    });
	}
	
	// Test adding null tasks
	@Test
	void testAddTaskNull() {
		Task task = new Task("Test Task", "Placeholder");
		taskService.addTask(task);
		assertThrows(IllegalArgumentException.class, () -> {
	        task.setDescription(null);
	    });
	}
	
	// Test if deleting tasks work
	@Test
	void testDeleteTaskSuccess() {
	    Task task = new Task("Task Test", "Placeholder");

	    taskService.addTask(task);
	    taskService.deleteTask(task.getTaskId());

	    Assertions.assertNull(taskService.getTask(task.getTaskId()));
	}
	
	// Test successful update of name
	@Test
	void testUpdateNameSuccess() {
	    Task task = new Task("Task Test", "Placeholder");

	    taskService.addTask(task);
	    taskService.updateName(task.getTaskId(), "Task");

	    assertEquals("Task",
	        taskService.getTask(task.getTaskId()).getName());
	}
	
	// Test name update failure
	@Test
	void testUpdateNameFailure() {
		Task task = new Task("Task Test", "Placeholder");
	    taskService.addTask(task);
	    assertThrows(IllegalArgumentException.class, () -> {
	        taskService.updateName(task.getTaskId(), null);
	    });
	}
	
	// Test successful update of description
	@Test
	void testUpdateDescriptionSuccess() {
	    Task task = new Task("Task Test", "Placeholder");

	    taskService.addTask(task);
	    taskService.updateDescription(task.getTaskId(), "Task Description");

	    assertEquals("Task Description",
	        taskService.getTask(task.getTaskId()).getDescription());
	}
	
	// Test if updating description with one too long fails
	@Test
	void testUpdateDescriptionFailure() {
		Task task = new Task("Test Task", "Placeholder"); // Test if name too long
	    taskService.addTask(task);
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			 taskService.updateDescription(task.getTaskId(), "Test Test Test Test Test Test Test Test Test Test Test Test ");
		    });
	}
	
	// Test retrieving all tasks
    @Test
    void testGetAllTasks() {
        Task first = new Task("First Task", "First description");
        Task second = new Task("Second Task", "Second description");
        taskService.addTask(first);
        taskService.addTask(second);

        List<Task> tasks = taskService.getAllTasks();
        assertEquals(2, tasks.size());
        assertTrue(tasks.stream().anyMatch(t -> t.getTaskId().equals(first.getTaskId())));
        assertTrue(tasks.stream().anyMatch(t -> t.getTaskId().equals(second.getTaskId())));
    }

	// Test adding tasks with duplicate IDs
    @Test
    void testAddTaskDuplicateID() {
        taskService.addTask("dupT01", "First Task", "First description");

        assertThrows(IllegalArgumentException.class, () ->
            taskService.addTask("dupT01", "Second Task", "Second description")
        );
    }

	// Test if tasks persist after a duplicate database is created
    @Test
    void testTaskPersistence() {
        Task task = new Task("Test Task", "Persistent description");
        taskService.addTask(task);

        DatabaseManager reopenedDatabase = new DatabaseManager("jdbc:sqlite:" + DB_FILE);
        reopenedDatabase.initializeTables();
        TaskService taskService = new TaskService(new TaskDAO(reopenedDatabase));

        Task getTask = taskService.getTask(task.getTaskId());
        assertNotNull(getTask);
        assertEquals(task.getTaskId(), getTask.getTaskId());
        assertEquals("Test Task", getTask.getName());
        assertEquals("Persistent description", getTask.getDescription());
    }
}