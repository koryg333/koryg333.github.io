package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.Date;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Appointment;
import main.AppointmentDAO;
import main.DatabaseManager;

class AppointmentDAOTest {
    private static final String DB_FILE = "test_appointment_dao.db";
    private AppointmentDAO appointmentDAO;

    // Create clean database and DAO before each test
    @BeforeEach
    void setUpDAO() {
        deleteTestDatabase();
        DatabaseManager databaseManager = new DatabaseManager("jdbc:sqlite:" + DB_FILE);
        databaseManager.initializeTables();
        appointmentDAO = new AppointmentDAO(databaseManager);
    }

    // Remove test database after each test
    @AfterEach
    void cleanUpDatabase() {
        deleteTestDatabase();
    }

    // Delete database before running tests
    private void deleteTestDatabase() {
        new File(DB_FILE).delete();
        new File(DB_FILE + "-wal").delete();
        new File(DB_FILE + "-shm").delete();
    }

    // Set future date
    private Date futureDate() {
        return new Date(System.currentTimeMillis() + 86_400_000L);
    }

    // Test CRUD functionality of AppointmentDAO
    @Test
    void testDaoCrud() {
    	// Create
        Date originalDate = futureDate();
        Appointment appointment = new Appointment(originalDate, "Original description");
        appointmentDAO.insert(appointment);

        // Read
        Appointment saved = appointmentDAO.findById(appointment.getAppointmentId());
        assertNotNull(saved);
        assertEquals("Original description", saved.getDescription());
        assertEquals(originalDate, saved.getDate());
        assertEquals(1, appointmentDAO.findAll().size());

        // Update
        Date updatedDate = new Date(System.currentTimeMillis() + 172_800_000L);
        saved.setDate(updatedDate);
        saved.setDescription("Updated description");
        appointmentDAO.update(saved);

        // Test update
        Appointment updated = appointmentDAO.findById(appointment.getAppointmentId());
        assertEquals("Updated description", updated.getDescription());
        assertEquals(updatedDate, updated.getDate());

        // Delete
        appointmentDAO.delete(appointment.getAppointmentId());
        assertNull(appointmentDAO.findById(appointment.getAppointmentId()));
        assertTrue(appointmentDAO.findAll().isEmpty());
    }
}
