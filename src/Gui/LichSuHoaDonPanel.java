package Gui;

import Dao.HoaDonDAO;
import Model.ChiTietHoaDon;
import Model.HoaDon;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LichSuHoaDonPanel extends JPanel {

    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final Runnable onHoaDonDeleted;
    private final DecimalFormat dfTien = new DecimalFormat("#,##0");
    private final DateTimeFormatter dtfNgayGio = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private JTextField txtTimKiem;
    private JButton btnTimKiem, btnLamMoi, btnXoaHoaDon;
    private JTable tableHoaDon, tableChiTiet;
    private DefaultTableModel modelHoaDon, modelChiTiet;

    public LichSuHoaDonPanel(Runnable onHoaDonDeleted) {
        this.onHoaDonDeleted = onHoaDonDeleted;
        khoiTaoGiaoDien();
        dangKySuKien();
        taiDanhSachHoaDon("");
    }

    private void khoiTaoGiaoDien() {
        // TODO: [Khánh] Dựng BorderLayout:
        // - NORTH: txtTimKiem (Mã HĐ / Khách hàng), btnTimKiem, btnLamMoi, btnXoaHoaDon ("Xóa hóa đơn")
        // - CENTER: JSplitPane dọc chia 2 bảng:
        //   + Trên: tableHoaDon (Mã HĐ, Ngày Lập, Khách Hàng, Tổng Tiền)
        //   + Dưới: tableChiTiet (Mã Thuốc, Tên Thuốc, ĐVT, Số Lượng, Đơn Giá, Thành Tiền)
    }

    private void dangKySuKien() {
        // TODO: [Khánh]
        // - btnTimKiem & Enter txtTimKiem -> taiDanhSachHoaDon(txtTimKiem.getText().trim())
        // - btnLamMoi -> xóa ô tìm kiếm, gọi taiDanhSachHoaDon("")
        // - btnXoaHoaDon -> xoaHoaDonDangChon()
        // - SelectionListener / MouseListener trên tableHoaDon -> lấy maHD (int) -> gọi taiChiTietHoaDon(maHD)
    }

    public void taiDanhSachHoaDon(String keyword) {
        // TODO: [Khánh] Gọi hoaDonDAO.layDanhSachHoaDon(keyword), đổ vào modelHoaDon và xóa trắng modelChiTiet
        // Gợi ý: giữ nguyên maHD kiểu int trong cột 0 (hoặc lưu List<HoaDon> riêng nếu muốn hiển thị "HD001")
    }

    private void taiChiTietHoaDon(int maHD) {
        // TODO: [Khánh] Gọi hoaDonDAO.layChiTietHoaDon(maHD), đổ vào modelChiTiet (dfTien.format cho DonGia và ThanhTien)
    }

    private void xoaHoaDonDangChon() {
        // TODO: [Khánh]
        // 1. Kiểm tra dòng đang chọn trên tableHoaDon; lấy int maHD
        // 2. Xác nhận JOptionPane (nhắc rõ tồn kho sẽ được hoàn trả lại kho)
        // 3. Gọi hoaDonDAO.xoaHoaDon(maHD) trong try-catch SQLException
        // 4. Thành công: thông báo, gọi taiDanhSachHoaDon(txtTimKiem.getText().trim()),
        //    và gọi if (onHoaDonDeleted != null) onHoaDonDeleted.run() để đồng bộ 2 tab kia
    }
}