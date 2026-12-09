package main;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ContactDAO {
	private final DatabaseManager dbManager;
	
	// Constructor for ContactDAO
	public ContactDAO(DatabaseManager dbManager) {
		this.dbManager = dbManager;
	    syncIdFromDB();
	}
	
	// Sync the next available contact ID from the database
	public void syncIdFromDB() {
		// Cast string ID to integer so max ID can be found
		String sql = "SELECT MAX(CAST(contactID AS INTEGER)) AS maxId FROM Contacts";
		
		try (Connection con = dbManager.getConnection();
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery(sql)) {
			if (rs.next()) {
				long maxId = rs.getLong("maxId");
				if (!rs.wasNull()) {
					// Update counter as long as table is not empty
					Contact.syncIdCounter(maxId + 1);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to sync Contact ID counter", e);
		}
	}
	
	// Create contact
	public void insert(Contact contact) {
		String sql = "INSERT INTO Contacts (contactID, firstName, lastName, phone, address) VALUES (?, ?, ?, ?, ?)";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Set contact details to given fields
			ps.setString(1, contact.getContactID());
			ps.setString(2, contact.getFirstName());
			ps.setString(3, contact.getLastName());
			ps.setString(4, contact.getPhone());
			ps.setString(5, contact.getAddress());
			ps.executeUpdate();
		} catch (SQLException e) {
			if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
				throw new IllegalArgumentException("Contact ID already exists");
			}
			throw new RuntimeException("Database error inserting contact", e);
		}
	}
	
	// Read contact by ID
	public Contact findById(String contactID) {
		String sql = "SELECT contactID, firstName, lastName, phone, address FROM Contacts WHERE contactId = ?"; 
		
		try (Connection con = dbManager.getConnection(); 
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, contactID);
			try (ResultSet rs = ps.executeQuery()) {
				// Return contact details
				if (rs.next()) {
					return new Contact(
						rs.getString("firstName"),
						rs.getString("lastName"),
						rs.getString("phone"),
						rs.getString("address"),
						rs.getString("contactID")
					);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error finding contact", e);
		}
		
		return null;
	}
	
	// Retrieve all the contacts
	public List<Contact> findAll() {
		List<Contact> contacts = new ArrayList<>();
		String sql = "SELECT contactID, firstName, lastName, phone, address FROM Contacts";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			
			// Retrieve the contact's details
			while (rs.next()) {
				contacts.add(new Contact(
						rs.getString("firstName"),
						rs.getString("lastName"),
						rs.getString("phone"),
						rs.getString("address"),
						rs.getString("contactID")
				));
			}
		} catch (SQLException e) {
				throw new RuntimeException("Database error retrieving all contacts", e);
		}
		
		return contacts;
	}
	
	// Update contact
	public void update(Contact contact) {
		String sql = "UPDATE Contacts SET firstName = ?, lastName = ?, phone = ?, address = ? WHERE contactID = ?";
		
		try (Connection con = dbManager.getConnection(); 
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Update contact details based on fields
			ps.setString(1, contact.getFirstName());
			ps.setString(2, contact.getLastName());
			ps.setString(3, contact.getPhone());
			ps.setString(4, contact.getAddress());
			ps.setString(5, contact.getContactID());
			if (ps.executeUpdate() == 0) {
				throw new IllegalArgumentException("Contact ID not found");
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error updating contact");
		}
	}
	
	// Delete contact
	public void delete(String contactID) {
		String sql = "DELETE FROM Contacts WHERE contactID = ?";
		
		// Delete the contact matching the ID
		try (Connection con = dbManager.getConnection(); 
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, contactID);
			if (ps.executeUpdate() == 0) {
				throw new IllegalArgumentException("Contact ID not found");
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error deleting contact", e);
		}
	}
}