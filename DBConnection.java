package chatapppack;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class DBConnection {
    private static final String URL =
            "jdbc:oracle:thin:@localhost:1521:ORCL";
    private static final String USER = "system";
    private static final String PASSWORD = "dbms123";
    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            con = DriverManager.getConnection(URL, USER, PASSWORD);
          
        }
        catch (ClassNotFoundException e) {
            System.out.println("Oracle JDBC Driver not found.");
            //e.printStackTrace();
        }
        catch (SQLException e) {
            System.out.println("Database Connection Failed.");
            //e.printStackTrace();
        }

        return con;
    }
    
}