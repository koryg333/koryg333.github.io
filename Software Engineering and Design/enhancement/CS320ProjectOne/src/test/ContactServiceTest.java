package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.util.List;

import main.ContactService;
import main.Contact;
import main.ContactDAO;
import main.DatabaseManager;

class ContactServiceTest {
	private static ContactService contactService;
	private static final String DB_FILE = "test_contacts.db";

	// Create database, appointment service, and DAO before each test
	@BeforeEach
	void createContactService() {
		deleteTestDatabase();
		DatabaseManager testDatabase = new DatabaseManager("jdbc:sqlite:" + DB_FILE);
		testDatabase.initializeTables();
		ContactDAO testDAO = new ContactDAO(testDatabase);
		contactService = new ContactService(testDAO);
	}
	
	// Clean up database after each test
	@AfterEach
	void cleanUpDatabase() {
		deleteTestDatabase();
	}
	
	// Delete existing database helper
	private void deleteTestDatabase() {
		File dbFile = new File(DB_FILE);
		if (dbFile.exists()) {
			dbFile.delete();
		}
	}
	
	// Test adding a new contact
	@Test
	void testAddContact() {
		Contact contact = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
		
		contactService.addContact(contact);
		
	    assertNotNull(contactService.getContact(contact.getContactID()));
	}
	
	// Test if adding a new contact fails
	@Test
	void testAddContactFailure() {
		 Assertions.assertThrows(IllegalArgumentException.class, () -> {
		        contactService.addContact("Dave", "Test", "55501295800", "200 Oak Drive"); // Invalid phone
		    });
		}
	
	// Test if deleting a contact works
	@Test
	void testDeleteContact() {
		Contact contact = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
	    contactService.addContact(contact);
	    contactService.deleteContact(contact.getContactID());
	    assertNull(contactService.getContact(contact.getContactID()));
	}
	
	// Test if updating first name works
	@Test
	void testUpdateFirstName() {
	    Contact contact = new Contact("Dave", "Philips",
	        "5550129580", "200 Oak Drive");

	    contactService.addContact(contact);
	    contactService.updateFirstName(contact.getContactID(), "Andrew");

	    assertEquals("Andrew",
	        contactService.getContact(contact.getContactID()).getFirstName());
	}
	
	// Test if updating last name works
	@Test
	void testUpdateLastName() {
	    Contact contact = new Contact("Dave", "Philips",
	        "5550129580", "200 Oak Drive");

	    contactService.addContact(contact);
	    contactService.updateLastName(contact.getContactID(), "Smith");

	    assertEquals("Smith",
	        contactService.getContact(contact.getContactID()).getLastName());
	}
	
	// Test if updating a phone works
	@Test
	void testUpdatePhone() {
	    Contact contact = new Contact("Dave", "Philips",
	        "5550129580", "200 Oak Drive");

	    contactService.addContact(contact);
	    contactService.updatePhone(contact.getContactID(), "9999999999");

	    assertEquals("9999999999",
	        contactService.getContact(contact.getContactID()).getPhone());
	}
	
	// Test if updating address works
	@Test
	void testUpdateAddress() {
	    Contact contact = new Contact("Dave", "Philips",
	        "5550129580", "200 Oak Drive");

	    contactService.addContact(contact);
	    contactService.updateAddress(contact.getContactID(), "302 Maple Street");

	    assertEquals("302 Maple Street",
	        contactService.getContact(contact.getContactID()).getAddress());
	}
		
	// Test retrieving all the contacts in the database
	@Test
    void testGetAllContacts() {
        Contact first = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
        Contact second = new Contact("Alice", "Brown", "5550129581", "302 Maple Street");
        contactService.addContact(first);
        contactService.addContact(second);

        List<Contact> contacts = contactService.getAllContacts();
        assertEquals(2, contacts.size());
        assertTrue(contacts.stream().anyMatch(c -> c.getContactID().equals(first.getContactID())));
        assertTrue(contacts.stream().anyMatch(c -> c.getContactID().equals(second.getContactID())));
    }

	// Test if adding a duplicate ID fails
    @Test
    void testAddContactDuplicateID() {
        contactService.addContact("Dave", "Philips", "5550129580", "200 Oak Drive", "dupC01");

        assertThrows(IllegalArgumentException.class, () ->
            contactService.addContact("Alice", "Brown", "5550129581", "302 Maple Street", "dupC01")
        );
    }

    // Test if appointments persist after a duplicate database is created
    @Test
    void testContactPersistence() {
        Contact contact = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
        contactService.addContact(contact);

        DatabaseManager reopenedDatabase = new DatabaseManager("jdbc:sqlite:" + DB_FILE);
        reopenedDatabase.initializeTables();
        ContactService contactService = new ContactService(new ContactDAO(reopenedDatabase));

        Contact getContact = contactService.getContact(contact.getContactID());
        assertNotNull(getContact);
        assertEquals(contact.getContactID(), getContact.getContactID());
        assertEquals("Dave", getContact.getFirstName());
        assertEquals("Philips", getContact.getLastName());
    }

}