package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Date;


import main.Appointment;

class AppointmentTest {
	private static Appointment appointment;
	
	// Reset appointments before each test
	@BeforeEach
	void resetAppointment() {
	    Date date = new Date();
		appointment = new Appointment(date, "Test Description");
	}
	
	// Test adding new appointments and input validation
	@Test 
	void testNewAppointment() {
	    Date date = new Date();
		Appointment newAppointment = new Appointment(date, "Test Description");
		Assertions.assertTrue(newAppointment.getDate().equals(date));
		Assertions.assertTrue(newAppointment.getDescription().equals("Test Description"));
		
		assertThrows(IllegalArgumentException.class, () ->
		new Appointment(date, "Description which is definitely longer than fifty characters"));
	}
	
	// Test if descriptions too long
	@Test
	void testDescriptionTooLong() {
		assertThrows(IllegalArgumentException.class, () -> {
			appointment.setDescription("Description which is definitely longer than fifty characters.");
			});
	}
	
	// Test if description is null
	@Test
	void testDescriptionNull() {
		assertThrows(IllegalArgumentException.class, () -> {
	        appointment.setDescription(null);
	    	});
	}
	
	// Test if creating a appointment with a date in the past fails
	@Test
	void testPastDateFailure() {
		Date pastDate = new Date(System.currentTimeMillis() - 10000);
		assertThrows(IllegalArgumentException.class, () -> {
            new Appointment(pastDate, "Description");
        	});
	}
	
	// Test if appointment does not allow null dates
	@Test
	void testDateNotNull() {
		assertThrows(IllegalArgumentException.class, () -> {
            new Appointment(null, "Valid Description");
			});
	}
		
	// Test if appointment does not accept null description
	@Test
	void testAppointmentCreationNullDescription() {
		Date date = new Date();
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Appointment(date, null);
		   });
	}
	
	// Test if appointment does not accept long description
	@Test
	void testAppointmentCreationDescriptionTooLong() {
		Date date = new Date();
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Appointment(date, "Description definitely longer than fifty characters");
		   });
	}
}