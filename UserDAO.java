import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {
    
    public boolean registerUser(String username, String password) {
        String query = "INSERT INTO Users (username, password) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error saving user. They might already exist.");
            return false;
        }
    }

    public boolean loginUser(String username, String password) {
        String query = "SELECT * FROM Users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            return rs.next(); 
        } catch (SQLException e) {
            System.out.println("Database error during login.");
            return false;
        }
    }

    public void saveInterviewResult(String username, String role, String question, String answer, String feedback) {
        String query = "INSERT INTO InterviewHistory (username, job_role, question, user_answer, ai_feedback) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, role);
            stmt.setString(3, question);
            stmt.setString(4, answer);
            stmt.setString(5, feedback);
            stmt.executeUpdate();
            System.out.println(">>> [SYSTEM]: Interview history successfully saved to database!");
        } catch (SQLException e) {
            System.out.println(">>> [ERROR]: Could not save interview result.");
            e.printStackTrace();
        }
    }
}