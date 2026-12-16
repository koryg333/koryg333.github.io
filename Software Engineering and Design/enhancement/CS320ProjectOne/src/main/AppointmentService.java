package main;

import java.util.List;
import java.util.Date;

// Service layer coordinates appointment operations and makes
// the DAO responsible for database storage and retrieval. This
// keeps operations seperate from the SQL implementation.
public class AppointmentService {
	// Instantiate the appointment DAO so appointment records can be accessed.
	private final AppointmentDAO appointmentDAO;
	
	// Constructor which creates the database manager, ensures the tables
	// exist, initializes the DAO, and synchronizes generated IDs
	// with IDs already stored in the database
	public AppointmentService() {
		DatabaseManager dbManager = new DatabaseManager();
		dbManager.initializeTables();
		this.appointmentDAO = new AppointmentDAO(dbManager);
		appointmentDAO.syncIdFromDB();
	}
	
	// Create Appointment service object with DAO so callers can
	// supply database dependency, including DAO connected to database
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
		// Reject null object before passing it to DAO
		if (appointment == null) {
			throw new IllegalArgumentException("Appointment cannot be null");
		}
		appointmentDAO.insert(appointment);
	}
	
	// Retrieve the appointment before updates and throw exception
	// when its ID does not identify an existing database record. This stops
	// update operations from proceeding on a missing appointment.
	private Appointment getExistingAppointment(String appointmentId) {
		Appointment appointment = appointmentDAO.findById(appointmentId);
		if (appointment == null) {
			throw new IllegalArgumentException("Appointment ID not found");
		}
		return appointment;
	}
	
	
	// Return the appointment matching ID, or null when no
	// matching appointment is found by the DAO
	public Appointment getAppointment(String appointmentId) {
		return appointmentDAO.findById(appointmentId);
	}
	
	// Return a list of all appointments
	public List<Appointment> getAllAppointments() {
		return appointmentDAO.findAll();
	}
	
	// Get the existing appointment, change its date through the
	// validation logic, and update object through the DAO.
	public void updateDate(String appointmentId, Date date) {
		Appointment appointment = getExistingAppointment(appointmentId);
		appointment.setDate(date);
		appointmentDAO.update(appointment);
	}

	// Get the existing appointment, change its
	// description, and save the updated object through the DAO.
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