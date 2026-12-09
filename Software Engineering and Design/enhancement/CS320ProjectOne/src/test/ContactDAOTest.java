package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Contact;
import main.ContactDAO;
import main.DatabaseManager;

class ContactDAOTest {
    private static final String DB_FILE = "test_contact_dao.db";
    private ContactDAO contactDAO;

    // Setup database and DAO before each test
    @BeforeEach
    void setUpDAO() {
        deleteTestDatabase();
        DatabaseManager databaseManager = new DatabaseManager("jdbc:sqlite:" + DB_FILE);
        databaseManager.initializeTables();
        contactDAO = new ContactDAO(databaseManager);
    }

    // Clean up database after each test
    @AfterEach
    void cleanUpDatabase() {
        deleteTestDatabase();
    }

    // Delete database helper
    private void deleteTestDatabase() {
        new File(DB_FILE).delete();
        new File(DB_FILE + "-wal").delete();
        new File(DB_FILE + "-shm").delete();
    }

    // Test CRUD functionality of contact class
    @Test
    void testDaoCrud() {
    	// Create
        Contact contact = new Contact("Dave", "Philips", "5550129580", "200 Oak Drive");
        contactDAO.insert(contact);

        // Retrieve
        Contact saved = contactDAO.findById(contact.getContactID());
        assertNotNull(saved);
        assertEquals("Dave", saved.getFirstName());
        assertEquals("Philips", saved.getLastName());
        assertEquals("5550129580", saved.getPhone());
        assertEquals("200 Oak Drive", saved.getAddress());
        assertEquals(1, contactDAO.findAll().size());

        // Update
        saved.setFirstName("Andrew");
        saved.setLastName("Smith");
        saved.setPhone("9999999999");
        saved.setAddress("302 Maple Street");
        contactDAO.update(saved);

        // Test update functionality
        Contact updated = contactDAO.findById(contact.getContactID());
        assertEquals("Andrew", updated.getFirstName());
        assertEquals("Smith", updated.getLastName());
        assertEquals("9999999999", updated.getPhone());
        assertEquals("302 Maple Street", updated.getAddress());

        // Delete
        contactDAO.delete(contact.getContactID());
        assertNull(contactDAO.findById(contact.getContactID()));
        assertTrue(contactDAO.findAll().isEmpty());
    }
}
