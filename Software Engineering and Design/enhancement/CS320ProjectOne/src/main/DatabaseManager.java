package main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
	// JDBC connection string
	private final String dbUrl;
	
	// Application constructor
	public DatabaseManager() {
		this("jdbc:sqlite:application.db");
	}
	
	// Overloaded constructor for custom database URL
	public DatabaseManager(String dbUrl) {
		this.dbUrl = dbUrl;
	}
	
	// Open and return a JDBC connection to the SQLite database
	public Connection getConnection() throws SQLException {
		return DriverManager.getConnection(dbUrl);
	}
	
	// Initialize the database schema by creating the three tables if not already present.
	// Use CREATE TABLE IF NOT EXISTS so initialization does not replace existing data.
	public void initializeTables() {
		// Define the Contacts table and enforce field-length
		// restrictions used by the Contact model. The primary key
		// prevents multiple contacts from having the same ID
		String createContactsTable = """
				CREATE TABLE IF NOT EXISTS Contacts (
					contactID TEXT PRIMARY KEY NOT NULL CHECK(length(contactId) <= 10),
					firstName TEXT NOT NULL CHECK(length(firstName) <= 10),
					lastName TEXT NOT NULL CHECK(length(lastName) <= 10),
					phone TEXT NOT NULL CHECK(length(phone) = 10),
					address TEXT NOT NULL CHECK(length(address) <= 30)
				);
				""";

		// Define the Tasks table and enforce field-length
		// restrictions used by the Task model (such as name,
		// description, or ID). The primary key prevents
		// multiple tasks from having the same ID
		String createTasksTable = """
				CREATE TABLE IF NOT EXISTS Tasks (
				taskId TEXT PRIMARY KEY NOT NULL CHECK(length(taskId) <= 10),
				name TEXT NOT NULL CHECK(length(name) <= 20),
				description TEXT NOT NULL CHECK(length(description) <= 50)
				);
				""";

		// Define the Appointments table and enforce field-length
		// restrictions used by the Appointment model. The primary key
		// prevents multiple tasks from having the same ID. Appointment
		// date is stored as an integer due to SQLite lacking date storage.
		// This allows Java Date objects to be converted to and from an integer.
		String createAppointmentsTable = """
				CREATE TABLE IF NOT EXISTS Appointments (
					appointmentId TEXT PRIMARY KEY NOT NULL CHECK(length(appointmentId) <= 10),
					appointmentDate INTEGER NOT NULL,
					description TEXT NOT NULL CHECK(length(description) <= 50)
				);
				""";
		
		// Enable SQLite foreign keys and create the Contact, Task, and Appointment tables.
		// Closing database connections afterwards prevents memory leaks and locked DB files.
		try (Connection conn = getConnection();
				Statement st = conn.createStatement()) {
			st.execute("PRAGMA foreign_keys = ON;");
			st.execute(createContactsTable);
			st.execute(createTasksTable);
			st.execute(createAppointmentsTable);
		} catch (SQLException e) {
			throw new RuntimeException("Failed to initialize database tables", e);
		}
	}
}