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
        // TODO: [Việt] Gọi DatabaseConnection.getConnection(), nếu null thì throw SQLException
        return null;
    }

    private void ganNgay(PreparedStatement ps, int index, LocalDate date) throws SQLException {
        // TODO: [Việt] Nếu date == null -> ps.setNull(index, Types.DATE), ngược lại ps.setDate(index, Date.valueOf(date))
    }

    public boolean themThuoc(Thuoc thuoc) {
        // TODO: [Việt] INSERT 8 cột (MaThuoc, TenThuoc, DonViTinh, GiaBan, SoLuongTon, XuatXu, NgaySanXuat, HanSuDung)
        // Lưu ý: bỏ MaThuoc nếu DB để IDENTITY; dùng ps.setBigDecimal cho GiaBan và ganNgay() cho 2 cột ngày
        return false;
    }

    public boolean suaThuoc(Thuoc thuoc) {
        // TODO: [Việt] UPDATE 7 cột, WHERE MaThuoc = ? (tham số thứ 8)
        // Dùng ps.setBigDecimal cho GiaBan, ganNgay() cho ngày, ps.setInt(8, thuoc.getMaThuoc())
        return false;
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