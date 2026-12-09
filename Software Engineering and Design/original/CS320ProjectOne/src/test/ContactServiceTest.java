package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.ContactService;
import main.Contact;

class ContactServiceTest {
	private static ContactService contactService;
	
	@BeforeEach
	void createContactService() {
		contactService = new ContactService();
		ContactService.contactList.clear();
	}
	
	@Test
	void testAddContact() {
		Contact contact = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
		
		contactService.addContact(contact);
		
		assertTrue(ContactService.contactList.contains(contact));
	}
	
	@Test
	void testAddContactFailure() {
		 Assertions.assertThrows(IllegalArgumentException.class, () -> {
		        contactService.addContact("Dave", "Test", "55501295800", "200 Oak Drive"); // invalid phone
		    });
		}
	
	@Test
	void testDeleteContact() {
		Contact contact = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
	    contactService.addContact(contact);
	    contactService.deleteContact(contact.getContactID());
	    Assertions.assertFalse(ContactService.contactList.contains(contact));

	}
	
	@Test
	void testUpdateFirstName() {
		Contact contact = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
	    contactService.addContact(contact);
	    contactService.updateFirstName(contact.getContactID(), "Andrew");
	    assertTrue(contact.getFirstName().equals("Andrew"));

	}
	
	@Test
	void testUpdateLastName() {
		Contact contact = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
	    contactService.addContact(contact);
	    contactService.updateLastName(contact.getContactID(), "Smith");
	    assertTrue(contact.getLastName().equals("Smith"));

	}
	
	@Test
	void testUpdatePhone() {
		Contact contact = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
	    contactService.addContact(contact);
	    contactService.updatePhone(contact.getContactID(), "9999999999");
	    assertTrue(contact.getPhone().equals("9999999999"));
	}
	
	@Test
	void testUpdateAddress() {
		Contact contact = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
	    contactService.addContact(contact);
	    contactService.updateAddress(contact.getContactID(), "302 Maple Street");
	    assertTrue(contact.getAddress().equals("302 Maple Street"));

	}
}