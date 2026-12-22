package Dao;

import Config.DatabaseConnection;
import Model.Thuoc;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ThuocDAO {

    // ================= PHẦN CỦA VIỆT =================
    private Connection layKetNoi() throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            throw new SQLException("Không thể kết nối đến cơ sở dữ liệu.");
        }
        return conn;
    }

    private void ganNgay(PreparedStatement ps, int index, LocalDate date) throws SQLException {
        if (date == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(date));
        }
    }

    public boolean themThuoc(Thuoc thuoc) {
       String sql = "INSERT INTO Thuoc (MaThuoc, TenThuoc, DonViTinh, GiaBan, SoLuongTon, XuatXu, NgaySanXuat, HanSuDung) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, thuoc.getMaThuoc());
            ps.setString(2, thuoc.getTenThuoc());
            ps.setString(3, thuoc.getDonViTinh());
            ps.setBigDecimal(4, thuoc.getGiaBan());
            ps.setInt(5, thuoc.getSoLuongTon());
            if (thuoc.getXuatXu() == null || thuoc.getXuatXu().trim().isEmpty()) {
                ps.setNull(6, Types.NVARCHAR);
            } else {
                ps.setString(6, thuoc.getXuatXu().trim());
            }
            ganNgay(ps, 7, thuoc.getNgaySanXuat());
            ganNgay(ps, 8, thuoc.getHanSuDung());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean suaThuoc(Thuoc thuoc) {
       String sql = "UPDATE Thuoc SET TenThuoc = ?, DonViTinh = ?, GiaBan = ?, "
                   + "SoLuongTon = ?, XuatXu = ?, NgaySanXuat = ?, HanSuDung = ? "
                   + "WHERE MaThuoc = ?";
        try (Connection conn = layKetNoi();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, thuoc.getTenThuoc());
            ps.setString(2, thuoc.getDonViTinh());
            ps.setBigDecimal(3, thuoc.getGiaBan());
            ps.setInt(4, thuoc.getSoLuongTon());
            if (thuoc.getXuatXu() == null || thuoc.getXuatXu().trim().isEmpty()) {
                ps.setNull(5, Types.NVARCHAR);
            } else {
                ps.setString(5, thuoc.getXuatXu().trim());
            }
            ganNgay(ps, 6, thuoc.getNgaySanXuat());
            ganNgay(ps, 7, thuoc.getHanSuDung());
            ps.setInt(8, thuoc.getMaThuoc());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

   // ================= PHẦN CỦA KHÁNH =================
public List<Thuoc> timKiemThuoc(String keyword) {
    List<Thuoc> list = new ArrayList<>();
    // TODO: kiểm tra đúng tên & thứ tự 8 cột theo SQL của nhóm
    String sql = "SELECT MaThuoc, TenThuoc, DonViTinh, GiaBan, SoLuongTon, XuatXu, NgaySanXuat, HanSuDung "
               + "FROM Thuoc "
               + "WHERE CAST(MaThuoc AS NVARCHAR(20)) LIKE ? "
               + "   OR TenThuoc LIKE ? "
               + "   OR ISNULL(XuatXu, N'') LIKE ? "
               + "ORDER BY MaThuoc";

    try (Connection conn = layKetNoi()) {
        if (conn == null) return list;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setNString(1, kw);
            ps.setNString(2, kw);
            ps.setNString(3, kw);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int maThuoc = rs.getInt("MaThuoc");
                    String tenThuoc = rs.getString("TenThuoc");
                    String donViTinh = rs.getString("DonViTinh");

                    // Kiểm tra null cho GiaBan (nếu Thuoc.java dùng BigDecimal; nếu dùng double thì đổi lại)
                    BigDecimal giaBan = rs.getBigDecimal("GiaBan");
                    if (giaBan == null) {
                        giaBan = BigDecimal.ZERO;
                    }

                    int soLuongTon = rs.getInt("SoLuongTon");
                    String xuatXu = rs.getString("XuatXu");

                    // Kiểm tra null trước khi chuyển kiểu ngày để tránh NullPointerException
                    // TODO: nếu Thuoc.java dùng java.sql.Date / java.util.Date thì truyền thẳng nsxSql, hsdSql
                    java.sql.Date nsxSql = rs.getDate("NgaySanXuat");
                    java.time.LocalDate ngaySanXuat = (nsxSql != null) ? nsxSql.toLocalDate() : null;

                    java.sql.Date hsdSql = rs.getDate("HanSuDung");
                    java.time.LocalDate hanSuDung = (hsdSql != null) ? hsdSql.toLocalDate() : null;

                    // TODO: chỉnh lại thứ tự tham số cho khớp constructor trong file Thuoc.java
                    list.add(new Thuoc(
                            maThuoc, tenThuoc, donViTinh, giaBan,
                            soLuongTon, xuatXu, ngaySanXuat, hanSuDung
                    ));
                }
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}

public boolean xoaThuoc(int maThuoc) {
    String sql = "DELETE FROM Thuoc WHERE MaThuoc = ?";

    try (Connection conn = layKetNoi()) {
        if (conn == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maThuoc);
            return ps.executeUpdate() > 0;
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}
