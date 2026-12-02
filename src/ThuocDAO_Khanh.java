import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ThuocDAO_Khanh {

    // 1. Tìm kiếm thuốc theo tên
    public List<Thuoc> timKiemThuoc(String tuKhoa) {
        List<Thuoc> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM Thuoc WHERE tenThuoc LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return danhSach;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                String key = (tuKhoa == null) ? "" : tuKhoa.trim();
                pstmt.setString(1, "%" + key + "%");

                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        int maThuoc = rs.getInt("maThuoc");
                        String tenThuoc = rs.getString("tenThuoc");
                        String donViTinh = rs.getString("donViTinh");
                        BigDecimal giaBan = rs.getBigDecimal("giaBan");

                        Thuoc thuoc = new Thuoc(maThuoc, tenThuoc, donViTinh, giaBan);
                        danhSach.add(thuoc);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // 2. Xóa thuốc theo mã thuốc
    public boolean xoaThuoc(int maThuoc) {
        String sql = "DELETE FROM Thuoc WHERE maThuoc = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, maThuoc);
                int soDongBiXoa = pstmt.executeUpdate();
                return soDongBiXoa > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
