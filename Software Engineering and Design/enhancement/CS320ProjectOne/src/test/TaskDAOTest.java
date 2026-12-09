package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.DatabaseManager;
import main.Task;
import main.TaskDAO;

class TaskDAOTest {
    private static final String DB_FILE = "test_task_dao.db";
    private TaskDAO taskDAO;

    // Set up the Task DAO, database manager, and database before each test
    @BeforeEach
    void setUpDAO() {
        deleteTestDatabase();
        DatabaseManager databaseManager = new DatabaseManager("jdbc:sqlite:" + DB_FILE);
        databaseManager.initializeTables();
        taskDAO = new TaskDAO(databaseManager);
    }

    // Delete the test database after each test
    @AfterEach
    void cleanUpDatabase() {
        deleteTestDatabase();
    }

    // Delete database helper
    private void deleteTestDatabase() {
        new File(DB_FILE).delete();
        new File(DB_FILE + "-wal").delete();
        new File(DB_FILE + "-shm").delete();
    }

    // Test the CRUD functionality of the Task DAO
    @Test
    void testDaoCrud() {
        Task task = new Task("Task Test", "Original description");
        taskDAO.insert(task);

        Task saved = taskDAO.findById(task.getTaskId());
        assertNotNull(saved);
        assertEquals("Task Test", saved.getName());
        assertEquals("Original description", saved.getDescription());
        assertEquals(1, taskDAO.findAll().size());

        saved.setName("Updated Task");
        saved.setDescription("Updated description");
        taskDAO.update(saved);

        Task updated = taskDAO.findById(task.getTaskId());
        assertEquals("Updated Task", updated.getName());
        assertEquals("Updated description", updated.getDescription());

        taskDAO.delete(task.getTaskId());
        assertNull(taskDAO.findById(task.getTaskId()));
        assertTrue(taskDAO.findAll().isEmpty());
    }
}
