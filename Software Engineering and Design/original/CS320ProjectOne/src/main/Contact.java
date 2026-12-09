package main;
import java.util.concurrent.atomic.AtomicLong;

public class Contact {
	private final String contactID;
	private String firstName;
	private String lastName;
	private String phone;
	private String address;
	
	private static final AtomicLong Id = new AtomicLong();
	
	// Empty constructor
	public Contact() {
		this.contactID = "";
	}
	
	// Contact class constructor
	
	public Contact(String firstName, String lastName, String phone, String address) {
		// Generate unique IDs per contact 
		this.contactID = String.valueOf(Id.getAndIncrement());
		
		if (contactID == null || contactID.length() > 10) {
			throw new IllegalArgumentException("Invalid contact ID");
		}

		
		// First name 
		if (firstName == null || firstName.isEmpty() || firstName.length() > 10) {
			throw new IllegalArgumentException("Invalid first name");
		}
		else {
			this.firstName = firstName;
		}
		
		
		// Last name
		if (lastName == null || lastName.isEmpty() || lastName.length() > 10) {
			throw new IllegalArgumentException("Invalid last name");
		}
		else {
			this.lastName = lastName;
		}
		
		// Phone
		if (phone == null || phone.isEmpty() || phone.length() != 10 ) {
			throw new IllegalArgumentException("Invalid phone number");		}
		else {
			this.phone = phone;
		}

		
		// Address
		if (address == null || address.isEmpty() || address.length() > 30) {
			throw new IllegalArgumentException("Invalid address");
		}
		else {
			this.address = address;
		}
	}
	
	// Setters 
	public void setFirstName(String firstName) {
		if (firstName == null || firstName.isEmpty() || firstName.length() > 10) {
			throw new IllegalArgumentException("Invalid first name");
		}
		else {
			this.firstName = firstName;
		}
	}
	
	public void setLastName(String lastName) {
		if (lastName == null || lastName.isEmpty() || lastName.length() > 10) {
			throw new IllegalArgumentException("Invalid last name");
		}
		else {
			this.lastName = lastName;
		}
	}
	
	public void setPhone(String phone) {
		if (phone == null || phone.isEmpty() || phone.length() != 10 ) {
			throw new IllegalArgumentException("Invalid phone number");		}
		else {
			this.phone = phone;
		}
	}
	
	public void setAddress(String address) {
		if (address == null || address.isEmpty() || address.length() > 30) {
			throw new IllegalArgumentException("Invalid address");
		}
		else {
			this.address = address;
		}
	}
	
	// Getters
	public String getContactID() {
		return contactID;
	}
	public String getFirstName() {
		return firstName;
	}
	public String getLastName() {
		return lastName;
	}
	public String getPhone() {
		return phone;
	}
	public String getAddress() {
		return address;
	}
}