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
	
	// Appointment class constructor
	public Appointment(String description, Date date) {
		// Generate unique IDs per appointment 
		this.appointmentId = String.valueOf(Id.getAndIncrement());
		
		if (appointmentId == null || appointmentId.length() > 10) {
			throw new IllegalArgumentException("Invalid appointment ID");
		}
			
			// Description
		if (description == null || description.isEmpty() || description.length() > 50) {
			throw new IllegalArgumentException("Invalid description");
		}
		else {
			this.description = description;
		}
			
		// Date
		if (date == null || date.before(new Date())) {
			throw new IllegalArgumentException("Invalid appointment date");
		}
		else {
			this.appointmentDate = date;
		}
	}
			
	// Setters
	public void setDate(Date date) {
		if (date == null || date.before(new Date())) {
			throw new IllegalArgumentException("Invalid appointment date");
		}
		else {
			this.appointmentDate = date;
		}
	}
		
	public void setDescription(String description) {
		if (description == null || description.isEmpty() || description.length() > 50) {
			throw new IllegalArgumentException("Invalid description");
		}
		else {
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
