import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    
    private static final String DB_URL = "jdbc:sqlite:database.db";
    
    public DatabaseManager() {
        initDatabase();
    }
    
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
    
    private void initDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS students ("
                   + " id TEXT PRIMARY KEY,"
                   + " name TEXT NOT NULL,"
                   + " email TEXT NOT NULL,"
                   + " course TEXT NOT NULL,"
                   + " stream TEXT NOT NULL,"
                   + " marks INTEGER NOT NULL,"
                   + " result TEXT NOT NULL,"
                   + " progress INTEGER NOT NULL"
                   + ");";
                   
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("SQLite database initialized successfully with expanded schema.");
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }
    
    public void addStudent(Student student) {
        String sql = "INSERT INTO students(id, name, email, course, stream, marks, result, progress) VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getId());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getEmail());
            pstmt.setString(4, student.getCourse());
            pstmt.setString(5, student.getStream());
            pstmt.setInt(6, student.getMarks());
            pstmt.setString(7, student.getResult());
            pstmt.setInt(8, student.getProgress());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error adding student: " + e.getMessage());
        }
    }
    
    public List<Student> getAllStudents() {
        String sql = "SELECT id, name, email, course, stream, marks, result, progress FROM students";
        List<Student> students = new ArrayList<>();
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Student student = new Student(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("course"),
                    rs.getString("stream"),
                    rs.getInt("marks"),
                    rs.getString("result"),
                    rs.getInt("progress")
                );
                students.add(student);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching students: " + e.getMessage());
        }
        
        return students;
    }
}
