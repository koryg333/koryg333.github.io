package main;

import java.util.ArrayList;
import java.util.List;
import java.util.Date;


public class AppointmentService {
	// Appointment List
	public static List<Appointment> appointmentList = new ArrayList<Appointment>();
	
	public void addAppointment(String description, Date date) {
		Appointment appointment = new Appointment(description, date);
		appointmentList.add(appointment);
	}
	
	public void addAppointment(Appointment appointment) {
		appointmentList.add(appointment);
	}
	
	public void deleteAppointment(String appointmentId) {
		for (int i = 0; i < appointmentList.size(); i++) {
			Appointment c = appointmentList.get(i);
			if (c.getAppointmentId().equals(appointmentId)) {
					appointmentList.remove(i);
					return;
			}
		}
	}
}