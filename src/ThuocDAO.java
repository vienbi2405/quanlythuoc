import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ThuocDAO {

    // ==========================================
    // PHẦN CỦA KHÁNH: TÌM KIẾM & XÓA THUỐC
    // ==========================================

    public List<Thuoc> timKiemThuoc(String tuKhoa) {
        List<Thuoc> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM Thuoc WHERE CAST(maThuoc AS VARCHAR(20)) LIKE ? OR tenThuoc LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return danhSach;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                String key = (tuKhoa == null) ? "" : tuKhoa.trim();
                pstmt.setString(1, "%" + key + "%");
                pstmt.setString(2, "%" + key + "%");

                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        int maThuoc = rs.getInt("maThuoc");
                        String tenThuoc = rs.getString("tenThuoc");
                        String donViTinh = rs.getString("donViTinh");
                        BigDecimal giaBan = rs.getBigDecimal("giaBan");

                        danhSach.add(new Thuoc(maThuoc, tenThuoc, donViTinh, giaBan));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    public boolean xoaThuoc(int maThuoc) {
        String sql = "DELETE FROM Thuoc WHERE maThuoc = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, maThuoc);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ==========================================
    // PHẦN CỦA VIỆT: THÊM & SỬA THUỐC
    // (Việt viết themThuoc() và suaThuoc() ở dưới đây)
    // ==========================================
    public void themThuoc( Thuoc t ) throws Exception {
        String sql = "INSERT INTO Thuoc (MaThuoc, tenThuoc, donViTinh, giaBan) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, t.getMaThuoc());
                ps.setString(2, t.getTenThuoc());
                ps.setString(3, t.getDonViTinh());
                ps.setBigDecimal(4, t.getGiaBan());
                ps.executeUpdate();
                }
    }
    public void suaThuoc( Thuoc t,int maThuocCu ) throws Exception {
        String sql = "UPDATE Thuoc SET maThuoc = ?, tenThuoc = ?, donViTinh = ?, giaBan = ? WHERE maThuoc = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, t.getMaThuoc());
            ps.setString(2, t.getTenThuoc());
            ps.setString(3, t.getDonViTinh());
            ps.setBigDecimal(4, t.getGiaBan());
            ps.setInt(5, maThuocCu);
            ps.executeUpdate();
        }
    }
}