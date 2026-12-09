package main;

import java.util.List;
import java.util.Date;

public class AppointmentService {
	// Instantiate the appointment DAO
	private final AppointmentDAO appointmentDAO;
	
	// Appointment Service constructor
	public AppointmentService() {
		DatabaseManager dbManager = new DatabaseManager();
		dbManager.initializeTables();
		this.appointmentDAO = new AppointmentDAO(dbManager);
		appointmentDAO.syncIdFromDB();
	}
	
	// Create Appointment service object with DAO
	public AppointmentService(AppointmentDAO appointmentDAO) {
		this.appointmentDAO = appointmentDAO;
	}
	
	// Add appointment with date and description
	public Appointment addAppointment(Date date, String description) {
		Appointment appointment = new Appointment(date, description);
		appointmentDAO.insert(appointment);
		return appointment;
	}
	
	// Add appointment with appointment ID, description, and date
	public void addAppointment(String appointmentId, String description, Date date) {
		Appointment appointment = new Appointment(appointmentId, date, description, true);
		appointmentDAO.insert(appointment);
	}
	
	// Add appointment with pre-created appointment object
	public void addAppointment(Appointment appointment) {
		if (appointment == null) {
			throw new IllegalArgumentException("Appointment cannot be null");
		}
		appointmentDAO.insert(appointment);
	}
	
	// Return and validate existing appointment
	private Appointment getExistingAppointment(String appointmentId) {
		Appointment appointment = appointmentDAO.findById(appointmentId);
		if (appointment == null) {
			throw new IllegalArgumentException("Appointment ID not found");
		}
		return appointment;
	}
	
	// Return appointment
	public Appointment getAppointment(String appointmentId) {
		return appointmentDAO.findById(appointmentId);
	}
	
	// Return a list of all appointments
	public List<Appointment> getAllAppointments() {
		return appointmentDAO.findAll();
	}
	
	// Update date given the appointment ID and date
	public void updateDate(String appointmentId, Date date) {
		Appointment appointment = getExistingAppointment(appointmentId);
		appointment.setDate(date);
		appointmentDAO.update(appointment);
	}

	// Update description given appointment ID and description
	public void updateDescription(String appointmentId, String description) {
		Appointment appointment = getExistingAppointment(appointmentId);
		appointment.setDescription(description);
		appointmentDAO.update(appointment);
	}

	// Delete appointment given appointment ID
	public void deleteAppointment(String appointmentId) {
		appointmentDAO.delete(appointmentId);
	}
}