package Dao;

import Config.DatabaseConnection;
import Model.ChiTietHoaDon;
import Model.HoaDon;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {

    // ================= PHẦN CỦA VIỆT =================
    private Connection layKetNoi() throws SQLException {
        // TODO: [Việt] Gọi DatabaseConnection.getConnection(), nếu null thì throw SQLException
        return null;
    }

    /**
     * Lưu hóa đơn, trừ tồn kho và thêm chi tiết trong 1 Transaction.
     * Trả về MaHD tự tăng vừa sinh ra nếu thành công.
     */
    public int lapHoaDon(String tenKhachHang, List<ChiTietHoaDon> dsChiTiet) throws SQLException {
        // TODO: [Việt]
        // 1. Dùng layKetNoi(), tắt autoCommit: conn.setAutoCommit(false)
        // 2. Kiểm tra dsChiTiet không rỗng; tính tongTien bằng BigDecimal.ZERO.add(donGia.multiply(BigDecimal.valueOf(soLuong)))
        // 3. INSERT INTO HoaDon (NgayLap, TenKhachHang, TongTien) với Statement.RETURN_GENERATED_KEYS để lấy maHD tự tăng
        //    (nếu tên khách rỗng -> ps.setNull(1, Types.NVARCHAR))
        // 4. Với mỗi dòng ct trong dsChiTiet:
        //    - UPDATE Thuoc SET SoLuongTon = SoLuongTon - ? WHERE MaThuoc = ? AND SoLuongTon >= ?
        //      (nếu executeUpdate() == 0 thì throw SQLException("Không đủ tồn kho..."))
        //    - INSERT INTO ChiTietHoaDon (MaHD, MaThuoc, SoLuong, DonGia, ThanhTien)
        // 5. conn.commit(); catch thì conn.rollback() rồi throw lại; finally trả lại autoCommit(true) và close()
        return -1;
    }

   // ================= PHẦN CỦA KHÁNH =================

public List<HoaDon> layDanhSachHoaDon(String keyword) {
    List<HoaDon> list = new ArrayList<>();
    String sql = "SELECT MaHD, NgayLap, ISNULL(TenKhachHang, N'Khách lẻ') AS TenKhachHang, TongTien "
               + "FROM HoaDon "
               + "WHERE CAST(MaHD AS NVARCHAR(20)) LIKE ? "
               + "   OR ISNULL(TenKhachHang, N'Khách lẻ') LIKE ? "
               + "ORDER BY NgayLap DESC, MaHD DESC";

    try (Connection conn = layKetNoi()) {
        if (conn == null) return list;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setNString(1, kw);
            ps.setNString(2, kw);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // TODO: chỉnh lại constructor/kiểu dữ liệu cho khớp file HoaDon.java
                    HoaDon hd = new HoaDon(
                            rs.getInt("MaHD"),
                            rs.getTimestamp("NgayLap"),
                            rs.getString("TenKhachHang"),
                            rs.getBigDecimal("TongTien")
                    );
                    list.add(hd);
                }
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}

public List<ChiTietHoaDon> layChiTietHoaDon(int maHD) {
    List<ChiTietHoaDon> list = new ArrayList<>();
    // TODO: chỉnh thêm/bớt cột (VD: ct.DonGia, ct.ThanhTien) cho khớp bảng ChiTietHoaDon
    String sql = "SELECT ct.MaHD, ct.MaThuoc, t.TenThuoc, t.DonViTinh, ct.SoLuong, ct.DonGia "
               + "FROM ChiTietHoaDon ct "
               + "JOIN Thuoc t ON ct.MaThuoc = t.MaThuoc "
               + "WHERE ct.MaHD = ? "
               + "ORDER BY ct.MaThuoc";

    try (Connection conn = layKetNoi()) {
        if (conn == null) return list;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // TODO: chỉnh lại constructor cho khớp file ChiTietHoaDon.java
                    ChiTietHoaDon ct = new ChiTietHoaDon(
                            rs.getInt("MaHD"),
                            rs.getInt("MaThuoc"),
                            rs.getString("TenThuoc"),
                            rs.getString("DonViTinh"),
                            rs.getInt("SoLuong"),
                            rs.getBigDecimal("DonGia")
                    );
                    list.add(ct);
                }
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}

/**
 * Xóa hóa đơn trong 1 Transaction:
 * Hoàn trả tồn kho -> xóa ChiTietHoaDon -> xóa HoaDon.
 */
public boolean xoaHoaDon(int maHD) throws SQLException {
    Connection conn = null;
    try {
        conn = layKetNoi();
        if (conn == null) {
            throw new SQLException("Không thể kết nối cơ sở dữ liệu.");
        }

        // 1. Tắt autoCommit để gom tất cả thao tác vào 1 Transaction
        conn.setAutoCommit(false);

        // 2. Lấy tạm danh sách (MaThuoc, SoLuong) trong ChiTietHoaDon
        List<int[]> items = new ArrayList<>();
        String sqlSelect = "SELECT MaThuoc, SoLuong FROM ChiTietHoaDon WHERE MaHD = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlSelect)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new int[]{ rs.getInt("MaThuoc"), rs.getInt("SoLuong") });
                }
            }
        }

        // 3. Hoàn trả tồn kho cho từng loại thuốc
        String sqlUpdateThuoc = "UPDATE Thuoc SET SoLuongTon = SoLuongTon + ? WHERE MaThuoc = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlUpdateThuoc)) {
            for (int[] item : items) {
                ps.setInt(1, item[1]); // SoLuong
                ps.setInt(2, item[0]); // MaThuoc
                ps.executeUpdate();
            }
        }

        // 4. Xóa bảng con ChiTietHoaDon trước để tránh lỗi khóa ngoại
        String sqlDeleteCT = "DELETE FROM ChiTietHoaDon WHERE MaHD = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlDeleteCT)) {
            ps.setInt(1, maHD);
            ps.executeUpdate();
        }

        // 5. Xóa bảng cha HoaDon
        String sqlDeleteHD = "DELETE FROM HoaDon WHERE MaHD = ?";
        int affected;
        try (PreparedStatement ps = conn.prepareStatement(sqlDeleteHD)) {
            ps.setInt(1, maHD);
            affected = ps.executeUpdate();
        }

        if (affected > 0) {
            conn.commit();
            return true;
        } else {
            conn.rollback();
            return false;
        }
    } catch (SQLException e) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                e.addSuppressed(ex);
            }
        }
        throw e;
    } finally {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
