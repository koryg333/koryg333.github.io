package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Appointment;
import main.AppointmentDAO;
import main.AppointmentService;
import main.DatabaseManager;

class AppointmentServiceTest {
	private static AppointmentService appointmentService;
	private static final String DB_FILE = "test_appointments.db";

	// Create database, appointment service, and DAO before each test
	@BeforeEach
	void createAppointmentService() {
		deleteTestDatabase();
		DatabaseManager testDatabase = new DatabaseManager("jdbc:sqlite:" + DB_FILE);
		testDatabase.initializeTables();
		AppointmentDAO testDAO = new AppointmentDAO(testDatabase);
		appointmentService = new AppointmentService(testDAO);
	}
	
	// Clean up database after each test
	@AfterEach
	void cleanUpDatabase() {
		deleteTestDatabase();
	}
	
	// Delete existing database helper
	private void deleteTestDatabase() {
        new File(DB_FILE).delete();
        new File(DB_FILE + "-wal").delete();
        new File(DB_FILE + "-shm").delete();
	}
	
	// Future date
	private Date futureDate() {
		return new Date(System.currentTimeMillis() + 86_400_000L);
	}
 	
	// Test adding appointments
	@Test
	void testAddAppointmentSuccess() {
	    Date date = futureDate();
		Appointment appointment = new Appointment(date, "Test Description");
		appointmentService.addAppointment(appointment);

        Appointment savedAppointment = appointmentService.getAppointment(appointment.getAppointmentId());
        assertNotNull(savedAppointment);
        assertEquals(appointment.getAppointmentId(), savedAppointment.getAppointmentId());
        assertEquals("Test Description", savedAppointment.getDescription());
        assertEquals(date, savedAppointment.getDate());
	}
	
	// Test invalid descriptions
    @Test
    void testAddAppointmentInvalidDescription() {
        Date date = futureDate();
        assertThrows(IllegalArgumentException.class, () -> {
        	// Test if description too long
            Appointment appointment = new Appointment(date,
                "Description longer than fifty characters results in an exception"); 
            appointmentService.addAppointment(appointment);
        });
    }
	
    // Test null appointments
    @Test
    void testAddAppointmentNull() {
        Date date = futureDate();
        Appointment appointment = new Appointment(date, "Test Description");
        appointmentService.addAppointment(appointment);
        assertThrows(IllegalArgumentException.class, () -> appointment.setDescription(null));
    }
	
    // Test and verify deleting appointments
	@Test
	void testDeleteAppointmentSuccess() {
		Date date = futureDate();
		Appointment appointment = new Appointment(date, "Test Description"); 
	    appointmentService.addAppointment(appointment);
	    appointmentService.deleteAppointment(appointment.getAppointmentId());
        assertNull(appointmentService.getAppointment(appointment.getAppointmentId()));
	}
	
	// Test updating the description
	@Test
	void testUpdateAppointmentDescription() {
		Date date = futureDate();
		Appointment appointment = new Appointment(date, "Test Description");
	    appointmentService.addAppointment(appointment);
	    appointmentService.updateDescription(appointment.getAppointmentId(), "Updated Description");
	    
	    assertEquals("Updated Description", appointmentService.getAppointment(appointment.getAppointmentId()).getDescription());
	}
	
	// Test updating the date
	@Test
	void testUpdateAppointmentDate() {
	    Date date = futureDate();
	    Appointment appointment = new Appointment(date, "Test Description");

	    appointmentService.addAppointment(appointment);

	    Date updatedDate = new Date(System.currentTimeMillis() + 172_800_000L);

	    appointmentService.updateDate(appointment.getAppointmentId(), updatedDate);

	    assertEquals(updatedDate,
	        appointmentService.getAppointment(appointment.getAppointmentId()).getDate());
	}
	
	// Test retrieving all appointments in the database
	@Test
	void testGetAllAppointments() {
		Appointment first = new Appointment(futureDate(), "First appointment");
		Appointment second = new Appointment(futureDate(), "Second appointment");
		appointmentService.addAppointment(first);
		appointmentService.addAppointment(second);

		List<Appointment> appointments = appointmentService.getAllAppointments();
		assertEquals(2, appointments.size());
		assertTrue(appointments.stream().anyMatch(a -> a.getAppointmentId().equals(first.getAppointmentId())));
		assertTrue(appointments.stream().anyMatch(a -> a.getAppointmentId().equals(second.getAppointmentId())));
	}

	// Test if adding a duplicate ID fails
	@Test
	void testAddAppointmentDuplicateID() {
		String duplicateId = "dupA01";
		appointmentService.addAppointment(
		new Appointment(duplicateId, futureDate(), "First appointment", true));

		assertThrows(IllegalArgumentException.class, () ->
			appointmentService.addAppointment(
				new Appointment(duplicateId, futureDate(), "Second appointment", true))
		);
	}

	// Test if appointments persist after a duplicate database is created
	@Test
	void testAppointmentPersistence() {
	    Date date = futureDate();
		Appointment appointment = new Appointment(date, "Persistent appointment");
		appointmentService.addAppointment(appointment);

		DatabaseManager reopenedDatabase = new DatabaseManager("jdbc:sqlite:" + DB_FILE);
		reopenedDatabase.initializeTables();
		AppointmentService appointmentService = new AppointmentService(new AppointmentDAO(reopenedDatabase));

		Appointment getAppointment = appointmentService.getAppointment(appointment.getAppointmentId());
		assertNotNull(getAppointment);
		assertEquals(appointment.getAppointmentId(), getAppointment.getAppointmentId());
		assertEquals("Persistent appointment", getAppointment.getDescription());
		assertEquals(date, getAppointment.getDate());
	}
}