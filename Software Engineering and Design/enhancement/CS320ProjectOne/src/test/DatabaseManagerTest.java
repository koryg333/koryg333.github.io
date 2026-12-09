package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.DatabaseManager;

class DatabaseManagerTest {
    private static final String DB_FILE = "test_database_manager.db";
    private DatabaseManager databaseManager;

    // Setup a database manager before the tests
    @BeforeEach
    void setUpDatabaseManager() {
        deleteTestDatabase();
        databaseManager = new DatabaseManager("jdbc:sqlite:" + DB_FILE);
    }

    // Delete the database after each tests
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

    // Test the connection to the database manager
    @Test
    void testConnectionSuccess() throws SQLException {
        try (Connection connection = databaseManager.getConnection()) {
            assertNotNull(connection);
            assertTrue(connection.isValid(1));
        }
    }

    // Test initializing the tables 
    @Test
    void testInitializeTables() throws SQLException {
        databaseManager.initializeTables();
        databaseManager.initializeTables(); // Confirm initialization can safely be repeated.

        String sql = "SELECT COUNT(*) FROM sqlite_master "
                   + "WHERE type = 'table' AND name IN ('Contacts', 'Tasks', 'Appointments')";

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            assertTrue(resultSet.next());
            assertEquals(3, resultSet.getInt(1));
        }
    }
}
