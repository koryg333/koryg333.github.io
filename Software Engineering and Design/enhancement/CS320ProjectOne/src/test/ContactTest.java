package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Contact;

class ContactTest {
	private static Contact contact;
	
	// Create a new contact before each test
	@BeforeEach
	void resetContact() {
		contact = new Contact();
	}
	
	// Test creating a new contact
	@Test
	void testNewContact() {
		Contact newContact = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
		Assertions.assertTrue(newContact.getFirstName().equals("Dave"));
		Assertions.assertTrue(newContact.getLastName().equals("Philips"));
		Assertions.assertTrue(newContact.getPhone().equals("5550129580"));
		Assertions.assertTrue(newContact.getAddress().equals("200 Oak Drive"));
		
		assertThrows(IllegalArgumentException.class, () ->
		new Contact("Dave","Philips", "55501295800","200 Oak Drive"));

	}
	
	// Test if setting first name works
	@Test
	void testSetFirstName() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			contact.setFirstName("Christopher");
		});
	}
	
	// Test if setting last name works
	@Test
	void testSetLastName() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			contact.setLastName("Bartholomew");
		});
	}
	
	// Test if setting a new phone number works
	@Test
	void testSetPhone() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			contact.setPhone("55501295800");
		});
	}
	
	// Test if setting a new address works
	@Test
	void testSetAddress() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			contact.setAddress("123456 Northwest Commercial Street, Suite 200");
		});
	}
	
	// Test creating contacts with null details
	@Test
	void testContactCreationNull() {
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Contact("John", null, "1112223333", "123 Test Street");
		        //Contact(String firstName, String lastName, String phone, String address)
		    });
	}
	
	// Test creating a contact with a name too long
	@Test
	void testContactCreationNameFieldTooLong() {
		   assertThrows(IllegalArgumentException.class, () -> {
			   new Contact("Name longer than ten characters", "Smith", "1112223333", "123 Test Street");
		    });
	}
	
	// Test creating a contact with a address too long
	@Test
	void testContactCreationAddressFieldTooLong() {
	    assertThrows(IllegalArgumentException.class, () -> {
	        new Contact("John", "Smith", "1112223333",
	            "123456 Too Long Address Drive Road");
	    });
	}
}