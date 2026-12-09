package main;

import java.util.List;
import java.util.ArrayList;


public class ContactService {
	// Contact list
	public static List<Contact> contactList = new ArrayList<Contact>();
	
	// Add contacts
	public void addContact(String firstName, String lastName, String phone, String address) {
		Contact contact = new Contact(firstName, lastName, phone, address);
		contactList.add(contact);
	}
	
	public void addContact(Contact contact) {
	    contactList.add(contact);
	}
	
	// Delete contacts if they match the given contact ID
	public void deleteContact(String contactID) {
		for (int i = 0; i < contactList.size(); i++) {
			Contact c = contactList.get(i);
			if (c.getContactID().equals(contactID)) {
				contactList.remove(i);
			}
		}
	}
	
	// Update contact's first name given the contact ID
	public void updateFirstName(String contactID, String firstName) {
		for (int i = 0; i < contactList.size(); i++) {
			Contact c = contactList.get(i);
			if (contactID.equals(c.getContactID())) {
				c.setFirstName(firstName);
			}
		}
	}
	
	// Update contact's last name given the contact ID
	public void updateLastName(String contactID, String lastName) {
		for (int i = 0; i < contactList.size(); i++) {
			Contact c = contactList.get(i);
			if (contactID.equals(c.getContactID())) {
				c.setLastName(lastName);
			}
		}
	}
	
	// Update contact's phone number given the contact ID
	public void updatePhone(String contactID, String phone) {
		for (int i = 0; i < contactList.size(); i++) {
			Contact c = contactList.get(i);
			if (contactID.equals(c.getContactID())) {
				c.setPhone(phone);
			}
		}
	}
	
	// Update contact's address given the contact ID
	public void updateAddress(String contactID, String address) {
		for (int i = 0; i < contactList.size(); i++) {
			Contact c = contactList.get(i);
			if (contactID.equals(c.getContactID())) {
				c.setAddress(address);
			}
		}
	}
	
	public String getID(Contact contact) {
		return contact.getContactID();	
	}

}