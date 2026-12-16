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
		// Cast the appointment ID to INTEGER to compare IDs numerically
		// instead of alphabetically when determining highest existing ID.
		String sql = "SELECT MAX(CAST(appointmentId AS INTEGER)) AS maxId FROM Appointments";
		
		try (Connection con = dbManager.getConnection();
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery(sql)) {
			if (rs.next()) {
				long maxId = rs.getLong("maxId");
				// MAX will return NULL if the table contains no appointments.
				// Use wasNull() before updating the counter so an empty table
				// does not allow the counter to be synced using an invalid value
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
		
		// Use placeholders in a PreparedStatement to safely use
		// appointment values without putting user data into SQL.
		// This also helps stop SQL injection and keeps values away from the query.
		String sql = "INSERT INTO Appointments (appointmentId, appointmentDate, description) VALUES (?, ?, ?)";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Set appointment details to corresponding parameters
			ps.setString(1, appointment.getAppointmentId());
			// Convert the date into milliseconds because
			// the database stores appointment dates as a numeric timestamp.
			ps.setLong(2, appointment.getDate().getTime());
			ps.setString(3, appointment.getDescription());
			ps.executeUpdate();
		} catch (SQLException e) {
			// Any database UNIQUE constraint violation will throw an exception
			// exception so duplicate IDs can be handled by the service
			if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
				throw new IllegalArgumentException("Appointment ID already exists");
			}
			// Any CHECK constraint violations will throw exceptions
			// so invalid appointment data is reported outside the database layer
			if (e.getMessage() != null && e.getMessage().contains("CHECK constraint failed")) {
				throw new IllegalArgumentException("Appointment data failed constraint checks");
			}
			throw new RuntimeException("Database error inserting appointment", e);
		}
	}
	
	// Read appointment by ID
	public Appointment findById(String appointmentId) {
		// Use parameterized query to locate appointments using unique ID
		String sql = "SELECT appointmentId, appointmentDate, description FROM Appointments WHERE appointmentId = ?";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, appointmentId);
			try (ResultSet rs = ps.executeQuery()) {
				
				// Return appointment details when matching database records are found
				if (rs.next()) {
					return new Appointment(
							rs.getString("appointmentId"),
							// Convert the stored timestamp back into
							// a Date object so it can use the original date
							new Date(rs.getLong("appointmentDate")),
							rs.getString("description")
					);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException ("Database error finding appointment", e);
		}
		
		// Return null when no matching appointments exist so that the service knows
		// the requested record was not found
		return null;
	}
	
	// Retrieve all the appointments
	public List<Appointment> findAll() {
		List<Appointment> appointments = new ArrayList<>();
		String sql = "SELECT appointmentId, appointmentDate, description FROM Appointments";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			
			// Retrieve each appointment and add it to the collection
			while (rs.next()) {
				appointments.add(new Appointment(
						rs.getString("appointmentId"),
						// Convert each timestamp into a  Date object
						// when recreating the appointment from its database record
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
		
		// Use placeholders to provide updated appointment values
		// and identify the existing record through its appointment ID
		String sql = "UPDATE Appointments SET appointmentDate = ?, description = ? WHERE appointmentId = ?";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Update details based on corresponding parameters
			ps.setLong(1, appointment.getDate().getTime());
			ps.setString(2, appointment.getDescription());
			ps.setString(3, appointment.getAppointmentId());

			// Returns the number of database rows affected.
			// 0 means no appointment matched the given ID,
			// so the update could not be done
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
		
		// Delete the appointment matching the ID using parameterized query
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, appointmentId);
			// Check number of affected rows to figure out whether appointment with the
			// provided ID was actually deleted
			if (ps.executeUpdate() == 0) {
				throw new IllegalArgumentException("Appointment ID not found");
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error deleting appointment", e);
		}
	}
}