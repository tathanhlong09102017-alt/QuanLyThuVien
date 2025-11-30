import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KetNoiSql {

    // --- THÔNG TIN CỦA BẠN (ĐÃ CẬP NHẬT) ---
    private static final String DATABASE_NAME = "QLTV";
    private static final String USERNAME = "sa";
    private static final String PASSWORD = "Admin-jqk"; // Mật khẩu của bạn
    // ---------------------------------------------

    private static final String SERVER_NAME = "DESKTOP-K3BGNF1"; // Tên máy của bạn
    private static final String PORT = "1433";
    private static final String DB_URL = "jdbc:sqlserver://" + SERVER_NAME + ":" + PORT + ";"
            + "databaseName=" + DATABASE_NAME + ";"
            + "encrypt=true;"
            + "trustServerCertificate=true;";

    /**
     * Hàm này để các Form khác gọi và lấy kết nối CSDL
     */
    public static Connection getConnection() {
        try {
            // Nạp driver
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            // Tạo kết nối
            return DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Kết nối CSDL thất bại: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Hàm main này CHỈ DÙNG ĐỂ CHẠY THỬ KIỂM TRA KẾT NỐI
     * Sau này chúng ta sẽ chạy Form, không chạy file này nữa.
     */
    public static void main(String[] args) {
        Connection conn = KetNoiSql.getConnection();

        if (conn != null) {
            System.out.println("Chúc mừng! Kết nối CSDL thành công!");
            try {
                // Đóng kết nối ngay sau khi thử
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            System.err.println("Kiểm tra thất bại! Hãy xem lại các lỗi bên trên.");
        }
    }
}