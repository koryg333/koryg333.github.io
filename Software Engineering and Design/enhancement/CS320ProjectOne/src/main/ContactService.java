package main;

import java.util.List;

public class ContactService {
	// Instantiate the contact DAO
	public final ContactDAO contactDAO;
	
	// Contact Service constructor
	public ContactService() {
		DatabaseManager dbManager = new DatabaseManager();
		dbManager.initializeTables();
		this.contactDAO = new ContactDAO(dbManager);
		contactDAO.syncIdFromDB();
	}
	
	// Create Contact service object with DAO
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
	    if (contact == null) {
	    	throw new IllegalArgumentException("Contact cannot be null");
	    }
		contactDAO.insert(contact);
	}
	
	// Return a list of all contacts
	public List<Contact> getAllContacts() {
		return contactDAO.findAll();
	}
	
	// Return and validate existing contact
	private Contact getExistingContact(String contactID) {
		Contact contact = contactDAO.findById(contactID);
		if (contact == null) {
			throw new IllegalArgumentException("Contact ID not found");
		}
		return contact;
	}
	
	// Return contact
	public Contact getContact(String contactID) {
		return contactDAO.findById(contactID);
	}
	
	// Update contact's first name given the contact ID
	public void updateFirstName(String contactID, String firstName) {
		Contact contact = getExistingContact(contactID);
		contact.setFirstName(firstName);
		contactDAO.update(contact);
	}
	
	// Update contact's last name given the contact ID
	public void updateLastName(String contactID, String lastName) {
		Contact contact = getExistingContact(contactID);
		contact.setLastName(lastName);
		contactDAO.update(contact);
	}
	
	// Update contact's phone number given the contact ID
	public void updatePhone(String contactID, String phone) {
		Contact contact = getExistingContact(contactID);
		contact.setPhone(phone);
		contactDAO.update(contact);
	}
	
	// Update contact's address given the contact ID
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