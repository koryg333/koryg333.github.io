package main;
import java.util.concurrent.atomic.AtomicLong;

public class Contact {
	private final String contactID;
	private String firstName;
	private String lastName;
	private String phone;
	private String address;
	
	// Generate sequential contact IDs so each generated value 
	// is obtained through a thread-safe increment operation
	private static final AtomicLong Id = new AtomicLong();
	
	// Empty constructor
	public Contact() {
		this.contactID = "";
	}
	
	// 4-argument Contact constructor
	public Contact(String firstName, String lastName, String phone, String address) {
		// Obtain next generated ID, then leave field assignment
		// and validation to constructor that accepts contact ID
		this(firstName, lastName, phone, address, String.valueOf(Id.getAndIncrement()));
	}
	
	// 5-argument Contact constructor
	public Contact(String firstName, String lastName, String phone, String address, String contactID) {
		// Validate the ID and contact info before storing them.
		// IDs may contain up to 10 characters, names must be not null
		// and shorter than 10 characters, phone numbers must be exactly
		// 10 characters, and addresses must be not null and no longer than
		// 30 characters.
		if (contactID == null || contactID.length() > 10) {
			throw new IllegalArgumentException("Invalid contact ID");
		}
		
		// Store the given contact ID. The generated ID constructor
		// gives a sequential value, while the primary key ensures uniqueness
		this.contactID = contactID;

		if (firstName == null || firstName.isEmpty() || firstName.length() > 10) {
			throw new IllegalArgumentException("Invalid first name");
		} else {
			this.firstName = firstName;
		}
				
		if (lastName == null || lastName.isEmpty() || lastName.length() > 10) {
			throw new IllegalArgumentException("Invalid last name");
		} else {
			this.lastName = lastName;
		}
		
		if (phone == null || phone.isEmpty() || phone.length() != 10 ) {
			throw new IllegalArgumentException("Invalid phone number");		
		} else {
			this.phone = phone;
		}
		
		if (address == null || address.isEmpty() || address.length() > 30) {
			throw new IllegalArgumentException("Invalid address");
		} else {
			this.address = address;
		}
	}
	
	// Increase the counter to the next available
	// database ID. Math.max prevents itself from moving the counter
	// backward when it has already moved beyond the stored records.	
	public static void syncIdCounter(long nextId) {
		Id.updateAndGet(current -> Math.max(current, nextId));
	}
	
	// Setters (repeat the constructor validation rules so changes cannot assign invalid information)
	public void setFirstName(String firstName) {
		if (firstName == null || firstName.isEmpty() || firstName.length() > 10) {
			throw new IllegalArgumentException("Invalid first name");
		} else {
			this.firstName = firstName;
		}
	}
	
	public void setLastName(String lastName) {
		if (lastName == null || lastName.isEmpty() || lastName.length() > 10) {
			throw new IllegalArgumentException("Invalid last name");
		} else {
			this.lastName = lastName;
		}
	}
	
	public void setPhone(String phone) {
		if (phone == null || phone.isEmpty() || phone.length() != 10 ) {
			throw new IllegalArgumentException("Invalid phone number");	
		} else {
			this.phone = phone;
		}
	}
	
	public void setAddress(String address) {
		if (address == null || address.isEmpty() || address.length() > 30) {
			throw new IllegalArgumentException("Invalid address");
		} else {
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