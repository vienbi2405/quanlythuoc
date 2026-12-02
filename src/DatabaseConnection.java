import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlserver://localhost:1433;"
            + "databaseName=QuanLyThuoc;"
            + "encrypt=true;"
            + "trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASSWORD = "24052008"; 

    public static Connection getConnection() {
       // việt viết code kết nối SQL Server tại đây
        return null;
    }
}