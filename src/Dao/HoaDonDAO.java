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
        // TODO: [Khánh] SELECT MaHD, NgayLap, ISNULL(TenKhachHang, N'Khách lẻ'), TongTien FROM HoaDon
        // Lọc theo CAST(MaHD AS NVARCHAR(20)) hoặc ISNULL(TenKhachHang, N'Khách lẻ')
        // ORDER BY NgayLap DESC, MaHD DESC
        return list;
    }

    public List<ChiTietHoaDon> layChiTietHoaDon(int maHD) {
        List<ChiTietHoaDon> list = new ArrayList<>();
        // TODO: [Khánh] JOIN ChiTietHoaDon với Thuoc theo MaThuoc để lấy thêm TenThuoc, DonViTinh
        // WHERE ct.MaHD = ? ORDER BY ct.MaThuoc
        return list;
    }

    /**
     * Xóa hóa đơn trong 1 Transaction:
     * Hoàn trả tồn kho -> xóa ChiTietHoaDon -> xóa HoaDon.
     */
    public boolean xoaHoaDon(int maHD) throws SQLException {
        // TODO: [Khánh]
        // 1. Dùng layKetNoi(), tắt autoCommit: conn.setAutoCommit(false)
        // 2. SELECT MaThuoc, SoLuong FROM ChiTietHoaDon WHERE MaHD = ? -> lưu tạm vào List<int[]>
        // 3. Với từng dòng: UPDATE Thuoc SET SoLuongTon = SoLuongTon + ? WHERE MaThuoc = ?
        // 4. DELETE FROM ChiTietHoaDon WHERE MaHD = ? (xóa bảng con trước để tránh lỗi khóa ngoại)
        // 5. DELETE FROM HoaDon WHERE MaHD = ? -> kiểm tra affected > 0 thì commit() và return true; ngược lại rollback() và return false
        // 6. catch thì rollback() và throw lại; finally trả lại autoCommit(true) và close()
        return false;
    }
}