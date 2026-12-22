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
        // TODO: [Khánh] SELECT đủ 8 cột, lọc theo CAST(MaThuoc AS NVARCHAR(20)), TenThuoc, ISNULL(XuatXu, N'')
        // ORDER BY MaThuoc; kiểm tra null cho GiaBan, NgaySanXuat, HanSuDung rồi add new Thuoc(...) vào list
        return list;
    }

    public boolean xoaThuoc(int maThuoc) {
        // TODO: [Khánh] DELETE FROM Thuoc WHERE MaThuoc = ? (dùng ps.setInt và layKetNoi())
        return false;
    }
}