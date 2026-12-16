package main;

import java.util.List;

// The service layer coordinates operations and leaves
// persistence to ContactDAO. This separates operations
// from the SQL statements and JDBC details used with the database
public class ContactService {
	// Store the DAO to access contact records
	public final ContactDAO contactDAO;
	
	// Initialize the database schema, create the ContactDAO, and
	// sync contact IDs with records already in the database
	public ContactService() {
		DatabaseManager dbManager = new DatabaseManager();
		dbManager.initializeTables();
		this.contactDAO = new ContactDAO(dbManager);
		contactDAO.syncIdFromDB();
	}

	
	// Accept an existing ContactDAO so the service can use a database dependency
	public ContactService(ContactDAO contactDAO) {
		this.contactDAO = contactDAO;
	}
	
	// Add contact with details
	public Contact addContact(String firstName, String lastName, String phone, String address) {
		Contact contact = new Contact(firstName, lastName, phone, address);
		contactDAO.insert(contact);
		return contact;
	}
	
	// Add contact with ID and details 
	public void addContact(String firstName, String lastName, String phone, String address, String contactID) {
		Contact contact = new Contact(firstName, lastName, phone, address, contactID);
		contactDAO.insert(contact);
	}
	
	// Add contact with pre-created contact object
	public void addContact(Contact contact) {
		// Reject a null object before asking the DAO to insert a contact
	    if (contact == null) {
	    	throw new IllegalArgumentException("Contact cannot be null");
	    }
		contactDAO.insert(contact);
	}
	
	// Return a list of all contacts
	public List<Contact> getAllContacts() {
		return contactDAO.findAll();
	}
	
	// Get the contact before an update and throw an exception
	// when the ID does not match a record. This prevents update
	// methods from modifying a contact that is not stored
	private Contact getExistingContact(String contactID) {
		Contact contact = contactDAO.findById(contactID);
		if (contact == null) {
			throw new IllegalArgumentException("Contact ID not found");
		}
		return contact;
	}
	
	// Return the contact matching this ID, or null if DAO
	// does not find a matching database record
	public Contact getContact(String contactID) {
		return contactDAO.findById(contactID);
	}
	
	// Get the existing contact, change its first name
	// through the setter, and then update contact via DAO.
	public void updateFirstName(String contactID, String firstName) {
		Contact contact = getExistingContact(contactID);
		contact.setFirstName(firstName);
		contactDAO.update(contact);
	}
	
	// Get the existing contact, change its last name
	// through the setter, and then update contact via DAO.
	public void updateLastName(String contactID, String lastName) {
		Contact contact = getExistingContact(contactID);
		contact.setLastName(lastName);
		contactDAO.update(contact);
	}
	
	// Get the existing contact, change its number
	// through the setter, and then update contact via DAO.
	public void updatePhone(String contactID, String phone) {
		Contact contact = getExistingContact(contactID);
		contact.setPhone(phone);
		contactDAO.update(contact);
	}
	
	// Get the existing contact, change its address
	// through the setter, and then update contact via DAO.
	public void updateAddress(String contactID, String address) {
		Contact contact = getExistingContact(contactID);
		contact.setAddress(address);
		contactDAO.update(contact);
	}
	
	// Delete contacts if they match the given contact ID
	public void deleteContact(String contactID) {
		contactDAO.delete(contactID);
	}
	
	// Return a contact's ID
	public String getID(Contact contact) {
		return contact.getContactID();	
	}
}