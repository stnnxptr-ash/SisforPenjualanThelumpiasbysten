package sistempenjualan;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {
    private static final String URL = "jdbc:mysql://localhost:3306/db_penjualan";

    public static Connection buka() throws SQLException {
        return DriverManager.getConnection(URL, "root", "");
    }
}

