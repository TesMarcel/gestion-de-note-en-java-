import java.io.*;
import java.nio.file.*;
import java.sql.*;

public class test_db {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:postgresql://localhost:5432/uny_notes";
        String user = "postgres";
        String pass = "ninhovvs1";
        
        System.out.println("Connecting to database...");
        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            System.out.println("Connected!");
            String sql = Files.readString(Paths.get("src/main/resources/cm/uny/notes/db/schema.sql"));
            System.out.println("Schema read, length: " + sql.length());
            
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
                System.out.println("Schema executed successfully!");
            } catch (SQLException e) {
                System.out.println("Error executing schema:");
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
