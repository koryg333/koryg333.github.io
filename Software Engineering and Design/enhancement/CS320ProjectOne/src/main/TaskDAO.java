package main;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Data-access layer for Tasks. It puts Task objects into
// SQL operations and creates Task objects from query results.
// Parameterized operations use PreparedStatement to
// bind values separately from SQL. try-with-resources will close JDBC
// connections, statements, and result sets when each operation finishes
public class TaskDAO {
	private final DatabaseManager dbManager;
	
	// Constructor for TaskDAO
	public TaskDAO(DatabaseManager dbManager) {
		this.dbManager = dbManager;
		syncIdFromDB();
	}
	
	// Sync the next available task ID from the database
	public void syncIdFromDB() {
		// IDs are stored as text, so they are casted to integers before
		// calculating the  maximum. Text ordering could produce an
		// incorrect result when IDs contain differing digits.
		String sql = "SELECT MAX(CAST(taskId AS INTEGER)) AS maxId FROM Tasks";
		
		try (Connection con = dbManager.getConnection();
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery(sql)) {
			if (rs.next()) {
				long maxId = rs.getLong("maxId");
				if (!rs.wasNull()) {
					// Max returns NULL when the Tasks table has no IDs.
					// Sync only when a maximum exists, and add one so
					// the next task ID follows the highest ID.
					Task.syncIdCounter(maxId + 1);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to sync Task ID", e);
		}
	}
	
	// Insert a ID, name, and description into the Tasks table
	public void insert(Task task) {
		if (task == null) {
			throw new IllegalArgumentException("Task cannot be null");
		}
		
		// Parameter placeholders keep task values separate from the SQL
		// query and allow the JDBC to bind each value safely.
		String sql = "INSERT INTO Tasks (taskId, name, description) VALUES (?, ?, ?)";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Bind the task ID, name, and description to the SQL
			// placeholders in the same order as the INSERT columns
			ps.setString(1, task.getTaskId());
			ps.setString(2, task.getName());
			ps.setString(3, task.getDescription());
			ps.executeUpdate();
		} catch (SQLException e) {
			// When there is a primary-key/unique-constraint violation, throw
			// an exception indicating that the task ID is taken
			if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
				throw new IllegalArgumentException("Task ID already exists");
			}
			
			throw new RuntimeException("Database error creating task", e);
		}
	}
	
	// Read task by ID
	public Task findById(String taskId) {
	    // Reject a null or empty ID before querying the database, this
	    // method uses null to show that no task can be returned
	    if (taskId == null || taskId.trim().isEmpty()) {
	        return null;
	    }

	    String sql = "SELECT taskId, name, description FROM Tasks WHERE taskId = ?";

	    try (Connection con = dbManager.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql)) {
	        ps.setString(1, taskId);
	        try (ResultSet rs = ps.executeQuery()) {
				// Create the Task with the ID and values from here.
				// Using the stored ID prevents generating a different ID when
				// recreating an object that already exists
	            if (rs.next()) {
	                return new Task(
	                    rs.getString("taskId"),
	                    rs.getString("name"),
	                    rs.getString("description")
	                );
	            }
	        }
	    } catch (SQLException e) {
	        throw new RuntimeException("Database error finding task", e);
	    }
		
	    // Return null when the query finishes without finding a task
	    // with the given ID.
	    return null;
	}
	
	// Get all the tasks from the database and convert each
	// record into a Task object for the returned list
	public List<Task> findAll() {
		List<Task> tasks = new ArrayList<>();
		String sql = "SELECT taskId, name, description FROM Tasks";
			
		try (Connection con = dbManager.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ResultSet rs = ps.executeQuery()) {
				
			// Turn each returned row into a Task object and
			// add it to the collection that will be returned
			while (rs.next()) {
				tasks.add(new Task(
					rs.getString("taskId"),
					rs.getString("name"),
					rs.getString("description")
				));
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error retrieving all contacts", e);
		}
		return tasks;
	}
		
	// Update the name and description for the task by its ID.
	public void update(Task task) {
		if (task == null) {
			throw new IllegalArgumentException("Task cannot be null");
		}
		
		String sql = "UPDATE Tasks SET name = ?, description = ? WHERE taskId = ?";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Bind the updated name and description first, and then by
			// the task ID used to identify the row in the WHERE statement
			ps.setString(1, task.getName());
			ps.setString(2, task.getDescription());
			ps.setString(3, task.getTaskId());
			// executeUpdate returns the number of changed rows. Zero means
			// no task matched the ID, so the update did not occur
			if (ps.executeUpdate() == 0) {
				throw new IllegalArgumentException("Task ID not found");
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error updating task", e);
		}
	}
	
	// Delete task identified by the task ID
	public void delete(String taskId) {
		String sql = "DELETE FROM Tasks WHERE taskId = ?";
		
		// Bind the ID to the DELETE statement to identify the
		// task record to delete
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, taskId);
			// Treat no updates as a missing task ID rather than
			// reporting a successful deletion when no task was deleted
			if (ps.executeUpdate() == 0) {
				throw new IllegalArgumentException("Task ID not found");
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error deleting task", e);
		}
	}
}