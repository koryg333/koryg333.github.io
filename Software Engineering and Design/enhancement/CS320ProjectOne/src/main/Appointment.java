package main;

import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

public class Appointment {
	final String appointmentId;
	Date appointmentDate;
	String description;
	
	private static final AtomicLong Id = new AtomicLong();

	// Default constructor
	public Appointment() {
		this.appointmentId = "";
	}
	
	// 2-argument Appointment constructor 
	public Appointment(Date date, String description) {
		// Increment ID before continuing to next constructor
		this(String.valueOf(Id.getAndIncrement()), date, description, true);
	}
	
	// 3-argument Appointment constructor
	public Appointment(String appointmentId, Date date, String description) {
		this(appointmentId, date, description, false);
	}
	
	// 4-argument Appointment constructor
	public Appointment(String appointmentId, Date date, String description, boolean futureDate) { 
		if (appointmentId == null || appointmentId.length() > 10) {
			throw new IllegalArgumentException("Invalid appointment ID");
		} 
		this.appointmentId = appointmentId;
			
		if (description == null || description.isEmpty() || description.length() > 50) {
			throw new IllegalArgumentException("Invalid description");
		} else {
			this.description = description;
		}
			
		if (date == null || (futureDate && date.before(new Date()))) {
			throw new IllegalArgumentException("Invalid appointment date");
		} else {
			this.appointmentDate = date;
		}
	}
			
	// Sync ID counter to DAO
	public static void syncIdCounter(long nextId) {
		Id.updateAndGet(current -> Math.max(current, nextId));
	}
	
	// Setters
	public void setDate(Date date) {
		if (date == null || date.before(new Date())) {
			throw new IllegalArgumentException("Invalid appointment date");
		} else {
			this.appointmentDate = date;
		}
	}
		
	public void setDescription(String description) {
		if (description == null || description.isEmpty() || description.length() > 50) {
			throw new IllegalArgumentException("Invalid description");
		} else {
			this.description = description;
		}
	}
				
	// Getters
	public String getAppointmentId() {
		return appointmentId;
	}
	
	public Date getDate() {
		return appointmentDate;
	}
	
	public String getDescription() {
		return description;
	}
			
}
