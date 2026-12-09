package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Date;


import main.Appointment;

class AppointmentTest {
	private static Appointment appointment;
	
	@BeforeEach
	void resetAppointment() {
	    Date date = new Date();
		appointment = new Appointment("Test Description", date);
	}
	
	@Test 
	void testNewAppointment() {
	    Date date = new Date();
		Appointment newAppointment = new Appointment("Test Description", date);
		Assertions.assertTrue(newAppointment.getDate().equals(date));
		Assertions.assertTrue(newAppointment.getDescription().equals("Test Description"));
		
		assertThrows(IllegalArgumentException.class, () ->
		new Appointment("Description which is definitely longer than fifty characters", date));

	}
	
	@Test
	void testDescriptionTooLong() {
		assertThrows(IllegalArgumentException.class, () -> {
			appointment.setDescription("Description which is definitely longer than fifty characters.");
		});
	}
	
	@Test
	void testDescriptionNotNull() {
		assertThrows(IllegalArgumentException.class, () -> {
	        appointment.setDescription(null);
	    });
	}
	
	@Test
	void testPastDateFailure() {
		Date pastDate = new Date(System.currentTimeMillis() - 10000);
		assertThrows(IllegalArgumentException.class, () -> {
            new Appointment("Description", pastDate);
        });
	}
	
	@Test
	void testDateNotNull() {
		assertThrows(IllegalArgumentException.class, () -> {
            new Appointment("Valid Description", null);
        });
	}
		
	@Test
	void testAppointmentCreationNullDescription() {
		Date date = new Date();
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Appointment(null, date);
		    });
	}
	
	@Test
	void testAppointmentCreationDescriptionTooLong() {
		Date date = new Date();
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Appointment("Description definitely longer than fifty characters", date);
		    });
	}
}