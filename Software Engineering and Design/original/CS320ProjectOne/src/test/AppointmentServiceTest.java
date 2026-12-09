package test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Appointment;
import main.AppointmentService;

class AppointmentServiceTest {
	
	private static AppointmentService appointmentService;
	
	@BeforeEach
	void createAppointmentService() {
		appointmentService = new AppointmentService();
		AppointmentService.appointmentList.clear();
	}
	
	@Test
	void testAddAppointmentSuccess() {
	    Date date = new Date();
		appointmentService.addAppointment("Test Description", date);

		assertEquals(1, AppointmentService.appointmentList.size());
		assertEquals("Test Description", AppointmentService.appointmentList.get(0).getDescription());
		assertEquals(date, AppointmentService.appointmentList.get(0).getDate());
	}
	
	@Test
	void testAddAppointmentInvalidDescription() {
	    Date date = new Date();
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			 Appointment appointment = new Appointment("Description longer than fifty characters results in an exception", date); // Test if description too long
			 appointmentService.addAppointment(appointment);
		    });
		}
	
	@Test
	void testAddAppointmentNull() {
	    Date date = new Date();
		Appointment appointment = new Appointment("Test Description", date); 
		appointmentService.addAppointment(appointment);
		assertThrows(IllegalArgumentException.class, () -> {
	        appointment.setDescription(null);
	    });
		}
	
	@Test
	void testDeleteAppointmentSuccess() {
		Date date = new Date();
		Appointment appointment = new Appointment("Test Description", date); 
	    appointmentService.addAppointment(appointment);
	    appointmentService.deleteAppointment(appointment.getAppointmentId());
	    Assertions.assertFalse(AppointmentService.appointmentList.contains(appointment));

	}
}