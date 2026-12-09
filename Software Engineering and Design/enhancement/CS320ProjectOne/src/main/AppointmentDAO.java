package main;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AppointmentDAO {
	private final DatabaseManager dbManager;
	
	// Appointment DAO constructor
	public AppointmentDAO(DatabaseManager dbManager) {
		this.dbManager = dbManager;
		syncIdFromDB();
	}
	
	// Sync the next available appointment ID from the database
	public void syncIdFromDB() {
		// Cast string ID to integer so max ID can be found
		String sql = "SELECT MAX(CAST(appointmentId AS INTEGER)) AS maxId FROM Appointments";
		
		try (Connection con = dbManager.getConnection();
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery(sql)) {
			if (rs.next()) {
				long maxId = rs.getLong("maxId");
				if (!rs.wasNull()) {
					// Update counter as long as table is not empty
					Appointment.syncIdCounter(maxId + 1);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to sync Appointment ID counter", e);
		}
	}
	
	// Create appointment
	public void insert(Appointment appointment) {
		if (appointment == null) {
			throw new IllegalArgumentException("Appointment cannot be null");
		}
		
		String sql = "INSERT INTO Appointments (appointmentId, appointmentDate, description) VALUES (?, ?, ?)";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Set appointment details to given fields
			ps.setString(1, appointment.getAppointmentId());
			ps.setLong(2, appointment.getDate().getTime());
			ps.setString(3, appointment.getDescription());
			ps.executeUpdate();
		} catch (SQLException e) {
			if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
				throw new IllegalArgumentException("Appointment ID already exists");
			}
			if (e.getMessage() != null && e.getMessage().contains("CHECK constraint failed")) {
				throw new IllegalArgumentException("Appointment data failed constraint checks");
			}
			throw new RuntimeException("Database error inserting appointment", e);
		}
	}
	
	// Read appointment by ID
	public Appointment findById(String appointmentId) {
		String sql = "SELECT appointmentId, appointmentDate, description FROM Appointments WHERE appointmentId = ?";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, appointmentId);
			try (ResultSet rs = ps.executeQuery()) {
				
				// Return appointment details
				if (rs.next()) {
					return new Appointment(
							rs.getString("appointmentId"),
							new Date(rs.getLong("appointmentDate")),
							rs.getString("description")
					);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException ("Database error finding appointment", e);
		}
		
		return null;
	}
	
	// Retrieve all the appointments
	public List<Appointment> findAll() {
		List<Appointment> appointments = new ArrayList<>();
		String sql = "SELECT appointmentId, appointmentDate, description FROM Appointments";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			
			// Retrieve the appointment's details
			while (rs.next()) {
				appointments.add(new Appointment(
						rs.getString("appointmentId"),
						new Date(rs.getLong("appointmentDate")),
						rs.getString("description")
						));
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error retrieving all contacts", e);
		}
		return appointments;
	}
	
	// Update appointment
	public void update(Appointment appointment) {
		if (appointment == null) {
			throw new IllegalArgumentException("Appointment cannot be null");
		}
		
		String sql = "UPDATE Appointments SET appointmentDate = ?, description = ? WHERE appointmentId = ?";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Update details based on fields
			ps.setLong(1, appointment.getDate().getTime());
			ps.setString(2, appointment.getDescription());
			ps.setString(3, appointment.getAppointmentId());
			if (ps.executeUpdate() == 0) {
				throw new IllegalArgumentException("Appointment ID not found");
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error updating appointment", e);
		}
	}
	
	// Delete appointment
	public void delete(String appointmentId) {
		String sql = "DELETE FROM Appointments WHERE appointmentId = ?";
		
		// Delete the appointment matching the ID
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, appointmentId);
			if (ps.executeUpdate() == 0) {
				throw new IllegalArgumentException("Appointment ID not found");
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error deleting appointment", e);
		}
	}
}