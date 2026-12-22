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
       Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            throw new SQLException("Không thể kết nối đến cơ sở dữ liệu.");
        }
        return conn;
    }

    public int lapHoaDon(String tenKhachHang, List<ChiTietHoaDon> dsChiTiet) throws SQLException {
      if (dsChiTiet == null || dsChiTiet.isEmpty()) {
            throw new SQLException("Danh sách thuốc trong hóa đơn đang trống.");
        }

        String sqlInsertHD = "INSERT INTO HoaDon (NgayLap, TenKhachHang, TongTien) VALUES (GETDATE(), ?, ?)";
        String sqlTruKho = "UPDATE Thuoc SET SoLuongTon = SoLuongTon - ? WHERE MaThuoc = ? AND SoLuongTon >= ?";
        String sqlInsertCT = "INSERT INTO ChiTietHoaDon (MaHD, MaThuoc, SoLuong, DonGia, ThanhTien) VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = layKetNoi();
            conn.setAutoCommit(false);

            BigDecimal tongTien = BigDecimal.ZERO;
            for (ChiTietHoaDon ct : dsChiTiet) {
                if (ct.getSoLuong() <= 0) {
                    throw new SQLException("Số lượng mua của thuốc mã " + ct.getMaThuoc() + " phải lớn hơn 0.");
                }
                if (ct.getDonGia() == null || ct.getDonGia().compareTo(BigDecimal.ZERO) < 0) {
                    throw new SQLException("Đơn giá của thuốc mã " + ct.getMaThuoc() + " không hợp lệ.");
                }
                tongTien = tongTien.add(ct.getDonGia().multiply(BigDecimal.valueOf(ct.getSoLuong())));
            }

            int maHD;
            try (PreparedStatement psHD = conn.prepareStatement(sqlInsertHD, Statement.RETURN_GENERATED_KEYS)) {
                String tenKH = (tenKhachHang == null) ? "" : tenKhachHang.trim();
                if (tenKH.isEmpty()) {
                    psHD.setNull(1, Types.NVARCHAR);
                } else {
                    psHD.setString(1, tenKH);
                }
                psHD.setBigDecimal(2, tongTien);
                psHD.executeUpdate();

                try (ResultSet rsKey = psHD.getGeneratedKeys()) {
                    if (rsKey.next()) {
                        maHD = rsKey.getInt(1);
                    } else {
                        throw new SQLException("Không lấy được mã hóa đơn vừa tạo.");
                    }
                }
            }

            try (PreparedStatement psTruKho = conn.prepareStatement(sqlTruKho);
                 PreparedStatement psCT = conn.prepareStatement(sqlInsertCT)) {

                for (ChiTietHoaDon ct : dsChiTiet) {
                    psTruKho.setInt(1, ct.getSoLuong());
                    psTruKho.setInt(2, ct.getMaThuoc());
                    psTruKho.setInt(3, ct.getSoLuong());
                    int updated = psTruKho.executeUpdate();
                    if (updated == 0) {
                        throw new SQLException("Không đủ tồn kho hoặc không tìm thấy thuốc: "
                                + ct.getTenThuoc() + " (Mã: " + ct.getMaThuoc() + ").");
                    }

                    BigDecimal thanhTien = ct.getDonGia().multiply(BigDecimal.valueOf(ct.getSoLuong()));
                    psCT.setInt(1, maHD);
                    psCT.setInt(2, ct.getMaThuoc());
                    psCT.setInt(3, ct.getSoLuong());
                    psCT.setBigDecimal(4, ct.getDonGia());
                    psCT.setBigDecimal(5, thanhTien);
                    psCT.executeUpdate();
                }
            }

            conn.commit();
            return maHD;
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
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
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
}
