package main;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// ContactDAO is the data-access layer for Contacts. It puts
// Contact objects into SQL operations and creates Contact objects
// from database results. Parameterized operations use PreparedStatement
// to bind values separately from SQL. JDBC resources
// use try-with-resources so connections, statements, and result sets
// are closed automatically.
public class ContactDAO {
	private final DatabaseManager dbManager;
	
	// Constructor for ContactDAO
	public ContactDAO(DatabaseManager dbManager) {
		this.dbManager = dbManager;
	    syncIdFromDB();
	}
	
	// Sync the next available contact ID from the database
	public void syncIdFromDB() {
		// Contact IDs are stored as text, so they are cast as integers
		// before calculating the maximum. Text ordering can produce
		// an incorrect result for IDs with different digits
		String sql = "SELECT MAX(CAST(contactID AS INTEGER)) AS maxId FROM Contacts";
		
		try (Connection con = dbManager.getConnection();
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery(sql)) {
			if (rs.next()) {
				long maxId = rs.getLong("maxId");
				if (!rs.wasNull()) {
					// Max returns null when the table has no contact IDs.
					// Sync the counter when a maximum ID was returned.
					// Add one so the next ID follows the highest ID.
					Contact.syncIdCounter(maxId + 1);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to sync Contact ID counter", e);
		}
	}
	
	//  Insert a contact's ID and fields into the Contacts table
	public void insert(Contact contact) {
		// Use placeholders so Contact values are parameters rather than
		// directly placed into SQL, seperating values from query
		String sql = "INSERT INTO Contacts (contactID, firstName, lastName, phone, address) VALUES (?, ?, ?, ?, ?)";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Combine each Contact value to the matching placeholder
			// in the same order as listed in the INSERT statement.								ps.setString(1, contact.getContactID());
			ps.setString(2, contact.getFirstName());
			ps.setString(3, contact.getLastName());
			ps.setString(4, contact.getPhone());
			ps.setString(5, contact.getAddress());
			ps.executeUpdate();
		} catch (SQLException e) {
			// When primary-key/unique-constraint violation appears, throw an
			// exception stating that the contact ID is already taken
			if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
				throw new IllegalArgumentException("Contact ID already exists");
			}
			throw new RuntimeException("Database error inserting contact", e);
		}
	}
	
	// Read contact by ID
	public Contact findById(String contactID) {
		// Use parameter placeholders for the requested ID so the value is
		// kept away from the SELECT statement.
		String sql = "SELECT contactID, firstName, lastName, phone, address FROM Contacts WHERE contactId = ?"; 
		
		try (Connection con = dbManager.getConnection(); 
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, contactID);
			try (ResultSet rs = ps.executeQuery()) {
				// Return contact details
				if (rs.next()) {
					// Create the Contact from the stored  values. Passing
					// the existing ID uses the ID constructor instead of
					// generating a new ID for a record that already exists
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
		
		// Null indicates that the query was completed but no contact
		// matched the ID
		return null;
	}
	
	// Retrieve all the contacts
	public List<Contact> findAll() {
		List<Contact> contacts = new ArrayList<>();
		String sql = "SELECT contactID, firstName, lastName, phone, address FROM Contacts";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			
			// Convert each returned row into a Contact object and
			// add to the collection that will be returned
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
	
	// Update the stored fields for the contact by its ID
	public void update(Contact contact) {
		// Bind the updated values and then the contact ID. The ID
		// in WHERE clause identifies which database row is changed
		String sql = "UPDATE Contacts SET firstName = ?, lastName = ?, phone = ?, address = ? WHERE contactID = ?";
		
		try (Connection con = dbManager.getConnection(); 
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Update contact details based on fields
			ps.setString(1, contact.getFirstName());
			ps.setString(2, contact.getLastName());
			ps.setString(3, contact.getPhone());
			ps.setString(4, contact.getAddress());
			ps.setString(5, contact.getContactID());
			// Returns the number of affected rows. 0 means
			// no contact matched the ID, so nothing to update
			if (ps.executeUpdate() == 0) {
				throw new IllegalArgumentException("Contact ID not found");
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error updating contact");
		}
	}
	
	// Delete the contact by the contact ID.
	public void delete(String contactID) {
		String sql = "DELETE FROM Contacts WHERE contactID = ?";
		
		// Bind the ID to the DELETE statement instead of putting it
		// into the SQL query
		try (Connection con = dbManager.getConnection(); 
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, contactID);
			// Treat zero affected rows as a missing ID rather than
			// reporting a deletion when no record was deleted
			if (ps.executeUpdate() == 0) {
				throw new IllegalArgumentException("Contact ID not found");
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error deleting contact", e);
		}
	}
}