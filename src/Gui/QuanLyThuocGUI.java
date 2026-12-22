package Gui;

import Dao.ThuocDAO;
import Model.Thuoc;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

public class QuanLyThuocGUI extends JFrame {

    // ================= BIẾN DÙNG CHUNG (VY KHAI BÁO) =================
    private final ThuocDAO thuocDAO = new ThuocDAO();
    private List<Thuoc> danhSachHienTai = new ArrayList<>();

    private final DecimalFormat dfTien = new DecimalFormat("#,##0");
    private final DateTimeFormatter dtfHienThi = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter dtfNhapLieu = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private JTabbedPane tabbedPane;
    private LapHoaDonPanel lapHoaDonPanel;
    private LichSuHoaDonPanel lichSuHoaDonPanel;

    private JTextField txtMaThuoc, txtTenThuoc, txtDonViTinh, txtGiaBan;
    private JTextField txtSoLuongTon, txtXuatXu, txtNgaySX, txtHanSD;
    private JTextField txtTimKiem;

    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTimKiem;
    private JTable tableThuoc;
    private DefaultTableModel tableModel;

    // ================= PHẦN CỦA VY (KHUNG GIAO DIỆN & SỰ KIỆN) =================
    public QuanLyThuocGUI() {
        // Callback đồng bộ dữ liệu giữa 3 tab khi lập hoặc xóa hóa đơn
        lichSuHoaDonPanel = new LichSuHoaDonPanel(() -> {
            loadData("");
            if (lapHoaDonPanel != null) {
                lapHoaDonPanel.taiDanhSachThuoc();
            }
        });
        lapHoaDonPanel = new LapHoaDonPanel(() -> {
            loadData("");
            if (lichSuHoaDonPanel != null) {
                lichSuHoaDonPanel.taiDanhSachHoaDon("");
            }
        });

        // TODO: [Vy]
        // 1. Set tiêu đề, size (1060, 640), locationRelativeTo(null), EXIT_ON_CLOSE
        // 2. Tạo tabbedPane gồm 3 tab: "Quản lý thuốc" -> taoTabQuanLyThuoc(),
        //    "Lập hóa đơn" -> lapHoaDonPanel, "Lịch sử hóa đơn" -> lichSuHoaDonPanel
        // 3. add(tabbedPane), gọi dangKySuKien() và loadData("")
    }

    private JPanel taoTabQuanLyThuoc() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        // TODO: [Vy] Ghép taoFormPanel(), taoActionPanel(), taoTablePanel() vào panel
        return panel;
    }

    private JPanel taoFormPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 4, 15, 8));
        // TODO: [Vy] Thêm 8 cặp Label + JTextField (Mã, Tên, ĐVT, Giá bán, SL tồn, Xuất xứ, Ngày SX, Hạn SD)
        // Gợi ý: setToolTipText("Định dạng: dd/MM/yyyy") cho txtNgaySX và txtHanSD
        return panel;
    }

    private JPanel taoActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        // TODO: [Vy] Thêm btnThem, btnSua, btnXoa, btnLamMoi, txtTimKiem, btnTimKiem
        return panel;
    }

    private JPanel taoTablePanel() {
        String[] columns = {"Mã Thuốc", "Tên Thuốc", "ĐVT", "Giá Bán", "Tồn Kho", "Xuất Xứ", "Ngày SX", "Hạn SD"};
        tableModel = new DefaultTableModel(columns, 0);
        tableThuoc = new JTable(tableModel);
        JPanel panel = new JPanel(new BorderLayout());
        // TODO: [Vy] Tắt isCellEditable nếu muốn, đặt tableThuoc vào JScrollPane rồi add vào panel
        return panel;
    }

    private void dangKySuKien() {
        // TODO: [Vy]
        // 1. ActionListener cho btnThem, btnSua, btnXoa, btnLamMoi, btnTimKiem (và Enter trên txtTimKiem)
        // 2. MouseListener click tableThuoc -> lấy Thuoc t = danhSachHienTai.get(row)
        //    Hiển thị mã: String.valueOf(t.getMaThuoc()), giá: t.getGiaBan().stripTrailingZeros().toPlainString()
        // 3. tabbedPane.addChangeListener(...) để tự tải lại dữ liệu khi chuyển tab
    }

    private void lamMoiForm() {
        // TODO: [Vy] Xóa trắng cả 8 ô nhập, clearSelection() trên bảng và focus vào txtMaThuoc
    }

    // ================= PHẦN CỦA VIỆT (ĐỌC FORM, THÊM, SỬA) =================
    private Thuoc docThuocTuForm() {
        // TODO: [Việt]
        // 1. Đọc 8 ô nhập, kiểm tra bỏ trống 5 trường bắt buộc (Mã, Tên, ĐVT, Giá bán, SL tồn)
        // 2. Parse int maThuoc > 0 (bắt NumberFormatException)
        // 3. Parse BigDecimal giaBan > 0 (bắt NumberFormatException)
        // 4. Parse int soLuongTon >= 0 (bắt NumberFormatException)
        // 5. Parse ngaySX, hanSD bằng dtfNhapLieu (STRICT), kiểm tra hanSD.isAfter(ngaySX)
        // 6. Hợp lệ thì return new Thuoc(...), sai thì JOptionPane cảnh báo và return null
        return null;
    }

    private void themThuoc() {
        // TODO: [Việt] Gọi docThuocTuForm(), khác null thì thuocDAO.themThuoc(t), loadData(""), lamMoiForm(), lapHoaDonPanel.taiDanhSachThuoc()
    }

    private void suaThuoc() {
        // TODO: [Việt] Gọi docThuocTuForm(), khác null thì thuocDAO.suaThuoc(t), loadData(...), lapHoaDonPanel.taiDanhSachThuoc()
    }

    // ================= PHẦN CỦA KHÁNH (HIỂN THỊ & XÓA) =================
    public void loadData(String keyword) {
        // TODO: [Khánh]
        // 1. danhSachHienTai = thuocDAO.timKiemThuoc(keyword)
        // 2. tableModel.setRowCount(0)
        // 3. Duyệt danhSachHienTai, format giá bán bằng dfTien.format(t.getGiaBan()), ngày bằng dtfHienThi, addRow đủ 8 cột
    }

    private void xoaThuoc() {
        // TODO: [Khánh] Parse int maThuoc từ txtMaThuoc, xác nhận JOptionPane -> gọi thuocDAO.xoaThuoc(maThuoc),
        // thành công thì loadData(""), lamMoiForm(), lapHoaDonPanel.taiDanhSachThuoc()
    }
}