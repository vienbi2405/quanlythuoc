package Gui;

import Dao.HoaDonDAO;
import Dao.ThuocDAO;
import Model.ChiTietHoaDon;
import Model.Thuoc;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LapHoaDonPanel extends JPanel {

    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final ThuocDAO thuocDAO = new ThuocDAO();
    private final Runnable onHoaDonSaved;
    private final List<ChiTietHoaDon> dsGioHang = new ArrayList<>();

    private final DecimalFormat dfTien = new DecimalFormat("#,##0");
    private final DateTimeFormatter dtfHienThi = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JTextField txtTenKhachHang;
    private JComboBox<Thuoc> cboThuoc;
    private JLabel lblThongTinThuoc;
    private JTextField txtSoLuongMua;
    private JLabel lblThanhTienTam;
    private JButton btnThemVaoHD, btnSuaDong, btnXoaDong, btnLamMoi, btnThanhToan;
    private JTable tableGioHang;
    private DefaultTableModel tableModel;
    private JLabel lblTongTien;

    public LapHoaDonPanel(Runnable onHoaDonSaved) {
        this.onHoaDonSaved = onHoaDonSaved;
        khoiTaoGiaoDien();
        dangKySuKien();
        taiDanhSachThuoc();
    }

    private void khoiTaoGiaoDien() {
        // TODO: [Vy] Dựng BorderLayout:
        // - NORTH: tên khách, JComboBox<Thuoc>, lblThongTinThuoc, ô số lượng, lblThanhTienTam, btnThemVaoHD
        // - CENTER: JScrollPane chứa tableGioHang (Mã Thuốc, Tên Thuốc, ĐVT, Đơn Giá, Số Lượng, Thành Tiền)
        // - SOUTH: lblTongTien và các nút btnSuaDong ("Sửa SL"), btnXoaDong, btnLamMoi, btnThanhToan
    }

    private void dangKySuKien() {
        // TODO: [Vy]
        // - cboThuoc listener -> capNhatThongTinThuocDangChon()
        // - txtSoLuongMua.getDocument().addDocumentListener(...) -> capNhatThanhTienTam()
        // - MouseListener click tableGioHang -> gọi chonThuocTrongComboBox(ct.getMaThuoc()) và đổ soLuong lên txtSoLuongMua
        // - Gắn sự kiện cho btnThemVaoHD, btnSuaDong -> suaDongDangChon(), btnXoaDong, btnLamMoi, btnThanhToan
    }

    public void taiDanhSachThuoc() {
        // TODO: [Vy] Lấy thuocDAO.timKiemThuoc(""), nạp lại vào cboThuoc (giữ lại thuốc đang chọn nếu còn) rồi gọi capNhatThongTinThuocDangChon()
    }

    private void chonThuocTrongComboBox(int maThuoc) {
        // TODO: [Vy] Duyệt cboThuoc, tìm item có t.getMaThuoc() == maThuoc và setSelectedIndex(i)
    }

    private Thuoc timThuocTrongComboBox(int maThuoc) {
        // TODO: [Vy] Duyệt cboThuoc, trả về Thuoc có t.getMaThuoc() == maThuoc (hoặc null nếu không thấy)
        return null;
    }

    private void capNhatThongTinThuocDangChon() {
        // TODO: [Vy] Hiện đơn giá (dfTien), tồn kho, xuất xứ, HSD (tô đỏ nếu hết hạn hoặc hết hàng) và gọi capNhatThanhTienTam()
    }

    private void capNhatThanhTienTam() {
        // TODO: [Vy] Tính BigDecimal thanhTien = t.getGiaBan().multiply(BigDecimal.valueOf(soLuong))
        // Cập nhật lblThanhTienTam bằng dfTien.format(thanhTien) + " đ"
    }

    private void themVaoHoaDon() {
        // TODO: [Vy] Chặn thuốc hết hạn / hết hàng / số lượng <= 0 / vượt tồn kho
        // Trùng mã (ct.getMaThuoc() == thuocChon.getMaThuoc()) thì cộng dồn số lượng và tính lại thanhTien;
        // chưa có thì add new ChiTietHoaDon(0, ...); sau đó gọi capNhatBangGioHang()
    }

    private void suaDongDangChon() {
        // TODO: [Vy]
        // 1. Kiểm tra dòng đang chọn trên tableGioHang
        // 2. Parse int soLuongMoi > 0 từ txtSoLuongMua (bắt NumberFormatException)
        // 3. Lấy tồn kho hiện tại bằng timThuocTrongComboBox(ct.getMaThuoc()); chặn nếu soLuongMoi > soLuongTon
        // 4. Cập nhật ct.setSoLuong(soLuongMoi), ct.setThanhTien(ct.getDonGia().multiply(BigDecimal.valueOf(soLuongMoi)))
        // 5. Gọi capNhatBangGioHang(), giữ lại selection dòng đó và thông báo thành công
    }

    private void xoaDongDangChon() {
        // TODO: [Vy] Xóa dòng đang chọn khỏi dsGioHang rồi gọi capNhatBangGioHang()
    }

    private void lamMoiHoaDon() {
        // TODO: [Vy] Xóa trắng tên khách, đặt txtSoLuongMua về "1", clear dsGioHang, gọi capNhatBangGioHang() và capNhatThanhTienTam()
    }

    private void capNhatBangGioHang() {
        // TODO: [Vy] Đổ dsGioHang vào tableModel; cộng tổng bằng BigDecimal.ZERO.add(...) hiển thị lên lblTongTien
    }

    private void thanhToan() {
        // TODO: [Vy]
        // 1. Kiểm tra dsGioHang không rỗng, xác nhận JOptionPane
        // 2. Gọi int maHD = hoaDonDAO.lapHoaDon(tenKH, dsGioHang) trong try-catch SQLException
        // 3. Thông báo mã HĐ (có thể format "#" + maHD hoặc String.format("HD%03d", maHD))
        // 4. Gọi lamMoiHoaDon(), taiDanhSachThuoc(), và if (onHoaDonSaved != null) onHoaDonSaved.run()
    }
}