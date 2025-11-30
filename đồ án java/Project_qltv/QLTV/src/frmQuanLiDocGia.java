import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Tên class của bạn (chữ Li)
public class frmQuanLiDocGia {

    // --- CÁC LINH KIỆN ĐÃ ĐƯỢC ĐẶT TÊN CHÍNH XÁC ---
    // (Hãy đảm bảo tên fieldName trong file .form của bạn khớp với các tên này)
    private JPanel mainPanel;
    private JTextField txtMaDocGia;
    private JTextField txtHoTen;
    private JTextField txtSoDienThoai;
    private JTextField txtEmail;
    private JButton btnThem;
    private JButton btnSua;
    private JButton btnXoa;
    private JTable tblDocGia;

    // Biến để quản lý dữ liệu cho bảng
    private DefaultTableModel tableModel;

    // --- HÀM MAIN ĐỂ CHẠY THỬ FORM NÀY ---
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        JFrame frame = new JFrame("Form Quản Lý Độc Giả"); // Sửa tiêu đề
        frame.setContentPane(new frmQuanLiDocGia().mainPanel); // Sửa tên class
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // --- HÀM KHỞI TẠO (CONSTRUCTOR) ---
    public frmQuanLiDocGia() { // Sửa tên class

        // 1. Tải dữ liệu lên bảng
        loadDataToTable();

        // 2. Gán sự kiện cho NÚT THÊM (btnThem)
        btnThem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Sửa câu lệnh INSERT cho bảng DOCGIA
                try (Connection conn = KetNoiSql.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement("INSERT INTO DOCGIA(MaDocGia, HoTen, SoDienThoai, Email) VALUES (?, ?, ?, ?)")) {

                    pstmt.setString(1, txtMaDocGia.getText());
                    pstmt.setString(2, txtHoTen.getText());
                    pstmt.setString(3, txtSoDienThoai.getText());
                    pstmt.setString(4, txtEmail.getText());

                    pstmt.executeUpdate();
                    JOptionPane.showMessageDialog(mainPanel, "Thêm độc giả thành công!");
                    loadDataToTable(); // Tải lại bảng

                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(mainPanel, "Lỗi khi thêm: " + ex.getMessage());
                }
            }
        });

        // 3. Gán sự kiện cho NÚT SỬA (btnSua)
        btnSua.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Sửa câu lệnh UPDATE cho bảng DOCGIA
                try (Connection conn = KetNoiSql.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement("UPDATE DOCGIA SET HoTen=?, SoDienThoai=?, Email=? WHERE MaDocGia=?")) {

                    pstmt.setString(1, txtHoTen.getText());
                    pstmt.setString(2, txtSoDienThoai.getText());
                    pstmt.setString(3, txtEmail.getText());
                    pstmt.setString(4, txtMaDocGia.getText()); // WHERE MaDocGia = ?

                    int rowsUpdated = pstmt.executeUpdate();
                    if (rowsUpdated > 0) {
                        JOptionPane.showMessageDialog(mainPanel, "Cập nhật thành công!");
                        loadDataToTable(); // Tải lại bảng
                    } else {
                        JOptionPane.showMessageDialog(mainPanel, "Không tìm thấy Mã Độc Giả để cập nhật.");
                    }

                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(mainPanel, "Lỗi khi cập nhật: " + ex.getMessage());
                }
            }
        });

        // 4. Gán sự kiện cho NÚT XÓA (btnXoa)
        btnXoa.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int option = JOptionPane.showConfirmDialog(mainPanel, "Bạn có chắc muốn xóa độc giả này?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);

                if (option == JOptionPane.YES_OPTION) {
                    // Sửa câu lệnh DELETE cho bảng DOCGIA
                    try (Connection conn = KetNoiSql.getConnection();
                         PreparedStatement pstmt = conn.prepareStatement("DELETE FROM DOCGIA WHERE MaDocGia=?")) {

                        pstmt.setString(1, txtMaDocGia.getText()); // WHERE MaDocGia = ?

                        int rowsDeleted = pstmt.executeUpdate();
                        if (rowsDeleted > 0) {
                            JOptionPane.showMessageDialog(mainPanel, "Xóa thành công!");
                            loadDataToTable(); // Tải lại bảng
                        } else {
                            JOptionPane.showMessageDialog(mainPanel, "Không tìm thấy Mã Độc Giả.");
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(mainPanel, "Lỗi khi xóa (độc giả có thể đang mượn sách): " + ex.getMessage());
                    }
                }
            }
        });

        // 5. Gán sự kiện "CLICK CHUỘT VÀO BẢNG" (tblDocGia)
        tblDocGia.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = tblDocGia.getSelectedRow();
                if (selectedRow >= 0) {
                    // Sửa lại theo đúng thứ tự cột
                    txtMaDocGia.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    txtHoTen.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    txtSoDienThoai.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    txtEmail.setText(tableModel.getValueAt(selectedRow, 3).toString());
                }
            }
        });
    }

    // --- HÀM TẢI DỮ LIỆU (SELECT) ---
    private void loadDataToTable() {
        // Sửa lại tên cột
        String[] columnNames = {"Mã Độc Giả", "Họ Tên", "Số Điện Thoại", "Email"};
        tableModel = new DefaultTableModel(columnNames, 0);

        // Sửa câu lệnh SELECT
        try (Connection conn = KetNoiSql.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MaDocGia, HoTen, SoDienThoai, Email FROM DOCGIA")) {

            while (rs.next()) {
                // Sửa lại các cột
                Object[] row = {
                        rs.getString("MaDocGia"),
                        rs.getString("HoTen"),
                        rs.getString("SoDienThoai"),
                        rs.getString("Email")
                };
                tableModel.addRow(row);
            }
            tblDocGia.setModel(tableModel); // Gán model cho tblDocGia

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainPanel, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
}