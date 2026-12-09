package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Contact;

class ContactTest {
	private static Contact contact;
	
	@BeforeEach
	void resetContact() {
		contact = new Contact();
	}
	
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
	
	@Test
	void testSetFirstName() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			contact.setFirstName("Christopher");
		});
	}
	
	@Test
	void testSetLastName() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			contact.setLastName("Bartholomew");
		});
	}
	
	@Test
	void testSetPhone() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			contact.setPhone("55501295800");
		});
	}
	
	@Test
	void testSetAddress() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			contact.setAddress("123456 Northwest Commercial Street, Suite 200");
		});
	}
	
	@Test
	void testContactCreationNull() {
		   assertThrows(IllegalArgumentException.class, () -> {
		        new Contact("John", null, "1112223333", "123 Test Street");
		        //Contact(String firstName, String lastName, String phone, String address)
		    });
	}
	
	@Test
	void testContactCreationNameFieldTooLong() {
		   assertThrows(IllegalArgumentException.class, () -> {
			   new Contact("Name longer than ten characters", "Smith", "1112223333", "123 Test Street");
		    });
	}
	@Test
	void testContactCreationAddressFieldTooLong() {
		   assertThrows(IllegalArgumentException.class, () -> {
			   new Contact("John", "Smith", "1112223333", "123456 Too Long Address Drive");
		    });
	}
}