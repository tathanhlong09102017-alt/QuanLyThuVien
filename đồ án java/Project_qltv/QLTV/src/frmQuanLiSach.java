import javax.swing.*;
import javax.swing.table.DefaultTableModel; // Thư viện cho JTable
import java.sql.*;                         // Thư viện cho SQL
import java.awt.event.ActionEvent;       // Thư viện cho sự kiện nút bấm
import java.awt.event.ActionListener;    // Thư viện cho sự kiện nút bấm
import java.awt.event.MouseAdapter;      // Thư viện cho sự kiện click chuột
import java.awt.event.MouseEvent;        // Thư viện cho sự kiện click chuột

// Tên class của bạn (chữ Li)
public class frmQuanLiSach {

    // --- CÁC LINH KIỆN ĐÃ ĐƯỢC SỬA TÊN CHÍNH XÁC ---
    // (Hãy đảm bảo tên fieldName trong file .form của bạn khớp với các tên này)
    private JPanel mainPanel;
    private JTextField txtMaSach;
    private JTextField txtTenSach;
    private JTextField txtTacGia;
    private JTextField txtNXB;
    private JTextField txtNamXB;
    private JTextField txtTheLoai;
    private JTextField txtSoLuong;
    private JButton btnThem;
    private JButton btnSua;
    private JButton btnXoa;
    private JTable tblSach;

    // Biến để quản lý dữ liệu cho bảng
    private DefaultTableModel tableModel;

    // --- HÀM MAIN ĐỂ CHẠY THỬ FORM NÀY ---
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        JFrame frame = new JFrame("Form Quản Lý Sách");
        frame.setContentPane(new frmQuanLiSach().mainPanel); // Tên class của bạn
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // --- HÀM KHỞI TẠO (CONSTRUCTOR) ---
    public frmQuanLiSach() { // Tên class của bạn

        // 1. Tải dữ liệu lên bảng
        loadDataToTable();

        // 2. Gán sự kiện cho NÚT THÊM (btnThem)
        btnThem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try (Connection conn = KetNoiSql.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement("INSERT INTO SACH(MaSach, TenSach, TacGia, NhaXuatBan, NamXuatBan, TheLoai, SoLuongTon) VALUES (?, ?, ?, ?, ?, ?, ?)")) {

                    pstmt.setString(1, txtMaSach.getText());
                    pstmt.setString(2, txtTenSach.getText());
                    pstmt.setString(3, txtTacGia.getText());
                    pstmt.setString(4, txtNXB.getText());
                    pstmt.setInt(5, Integer.parseInt(txtNamXB.getText()));
                    pstmt.setString(6, txtTheLoai.getText());
                    pstmt.setInt(7, Integer.parseInt(txtSoLuong.getText()));

                    pstmt.executeUpdate();
                    JOptionPane.showMessageDialog(mainPanel, "Thêm sách thành công!");
                    loadDataToTable();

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
                try (Connection conn = KetNoiSql.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement("UPDATE SACH SET TenSach=?, TacGia=?, NhaXuatBan=?, NamXuatBan=?, TheLoai=?, SoLuongTon=? WHERE MaSach=?")) {

                    pstmt.setString(1, txtTenSach.getText());
                    pstmt.setString(2, txtTacGia.getText());
                    pstmt.setString(3, txtNXB.getText());
                    pstmt.setInt(4, Integer.parseInt(txtNamXB.getText()));
                    pstmt.setString(5, txtTheLoai.getText());
                    pstmt.setInt(6, Integer.parseInt(txtSoLuong.getText()));
                    pstmt.setString(7, txtMaSach.getText()); // WHERE MaSach = ?

                    int rowsUpdated = pstmt.executeUpdate();
                    if (rowsUpdated > 0) {
                        JOptionPane.showMessageDialog(mainPanel, "Cập nhật thành công!");
                        loadDataToTable();
                    } else {
                        JOptionPane.showMessageDialog(mainPanel, "Không tìm thấy Mã Sách để cập nhật.");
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
                int option = JOptionPane.showConfirmDialog(mainPanel, "Bạn có chắc muốn xóa sách này?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);

                if (option == JOptionPane.YES_OPTION) {
                    try (Connection conn = KetNoiSql.getConnection();
                         PreparedStatement pstmt = conn.prepareStatement("DELETE FROM SACH WHERE MaSach=?")) {

                        pstmt.setString(1, txtMaSach.getText()); // WHERE MaSach = ?

                        int rowsDeleted = pstmt.executeUpdate();
                        if (rowsDeleted > 0) {
                            JOptionPane.showMessageDialog(mainPanel, "Xóa thành công!");
                            loadDataToTable();
                        } else {
                            JOptionPane.showMessageDialog(mainPanel, "Không tìm thấy Mã Sách.");
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(mainPanel, "Lỗi khi xóa (sách có thể đang được mượn): " + ex.getMessage());
                    }
                }
            }
        });

        // 5. Gán sự kiện "CLICK CHUỘT VÀO BẢNG" (tblSach)
        tblSach.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = tblSach.getSelectedRow();
                if (selectedRow >= 0) {
                    txtMaSach.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    txtTenSach.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    txtTacGia.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    txtNXB.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    txtNamXB.setText(tableModel.getValueAt(selectedRow, 4).toString());
                    txtTheLoai.setText(tableModel.getValueAt(selectedRow, 5).toString());
                    txtSoLuong.setText(tableModel.getValueAt(selectedRow, 6).toString());
                }
            }
        });
    }

    // --- HÀM TẢI DỮ LIỆU (SELECT) ---
    private void loadDataToTable() {
        String[] columnNames = {"Mã Sách", "Tên Sách", "Tác Gỉả", "NXB", "Năm XB", "Thể Loại", "SL Tồn"};
        tableModel = new DefaultTableModel(columnNames, 0);

        try (Connection conn = KetNoiSql.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MaSach, TenSach, TacGia, NhaXuatBan, NamXuatBan, TheLoai, SoLuongTon FROM SACH")) {

            while (rs.next()) {
                Object[] row = {
                        rs.getString("MaSach"),
                        rs.getString("TenSach"),
                        rs.getString("TacGia"),
                        rs.getString("NhaXuatBan"),
                        rs.getInt("NamXuatBan"),
                        rs.getString("TheLoai"),
                        rs.getInt("SoLuongTon")
                };
                tableModel.addRow(row);
            }
            tblSach.setModel(tableModel); // Gán model cho tblSach

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainPanel, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
}