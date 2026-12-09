package main;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {
	private final DatabaseManager dbManager;
	
	// Constructor for TaskDAO
	public TaskDAO(DatabaseManager dbManager) {
		this.dbManager = dbManager;
		syncIdFromDB();
	}
	
	// Sync the next available task ID from the database
	public void syncIdFromDB() {
		// Cast string ID to integer so max ID can be found
		String sql = "SELECT MAX(CAST(taskId AS INTEGER)) AS maxId FROM Tasks";
		
		try (Connection con = dbManager.getConnection();
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery(sql)) {
			if (rs.next()) {
				long maxId = rs.getLong("maxId");
				if (!rs.wasNull()) {
					// Update counter as long as table is not empty
					Task.syncIdCounter(maxId + 1);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to sync Task ID", e);
		}
	}
	
	// Create task
	public void insert(Task task) {
		if (task == null) {
			throw new IllegalArgumentException("Task cannot be null");
		}
		
		String sql = "INSERT INTO Tasks (taskId, name, description) VALUES (?, ?, ?)";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Set task details to given fields
			ps.setString(1, task.getTaskId());
			ps.setString(2, task.getName());
			ps.setString(3, task.getDescription());
			ps.executeUpdate();
		} catch (SQLException e) {
			if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
				throw new IllegalArgumentException("Task ID already exists");
			}
			
			throw new RuntimeException("Database error creating task", e);
		}
	}
	
	// Read task by ID
	public Task findById(String taskId) {
	    if (taskId == null || taskId.trim().isEmpty()) {
	        return null;
	    }

	    String sql = "SELECT taskId, name, description FROM Tasks WHERE taskId = ?";

	    try (Connection con = dbManager.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql)) {
	        ps.setString(1, taskId);
	        try (ResultSet rs = ps.executeQuery()) {
				// Return task details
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

	    return null;
	}
	
	// Retrieve all the contacts
	public List<Task> findAll() {
		List<Task> tasks = new ArrayList<>();
		String sql = "SELECT taskId, name, description FROM Tasks";
			
		try (Connection con = dbManager.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ResultSet rs = ps.executeQuery()) {
				
			// Retrieve the task's details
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
		
	// Update task
	public void update(Task task) {
		if (task == null) {
			throw new IllegalArgumentException("Task cannot be null");
		}
		
		String sql = "UPDATE Tasks SET name = ?, description = ? WHERE taskId = ?";
		
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			// Update task details based on fields
			ps.setString(1, task.getName());
			ps.setString(2, task.getDescription());
			ps.setString(3, task.getTaskId());
			if (ps.executeUpdate() == 0) {
				throw new IllegalArgumentException("Task ID not found");
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error updating task", e);
		}
	}
	
	// Delete task
	public void delete(String taskId) {
		String sql = "DELETE FROM Tasks WHERE taskId = ?";
		
		// Delete the contact matching the ID
		try (Connection con = dbManager.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, taskId);
			if (ps.executeUpdate() == 0) {
				throw new IllegalArgumentException("Task ID not found");
			}
		} catch (SQLException e) {
			throw new RuntimeException("Database error deleting task", e);
		}
	}
}