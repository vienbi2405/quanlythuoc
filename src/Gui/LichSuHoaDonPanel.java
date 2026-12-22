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
    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // --- PHÍA TRÊN (NORTH): Thanh tìm kiếm và các nút ---
    JPanel pnlNorth = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
    pnlNorth.add(new JLabel("Tìm kiếm (Mã HĐ / Khách hàng):"));

    // TODO: nếu các biến này đã được `new` và có `final` ở đầu file thì bỏ phần `= new ...` đi
    txtTimKiem = new JTextField(20);
    btnTimKiem = new JButton("Tìm kiếm");
    btnLamMoi = new JButton("Làm mới");
    btnXoaHoaDon = new JButton("Xóa hóa đơn");

    pnlNorth.add(txtTimKiem);
    pnlNorth.add(btnTimKiem);
    pnlNorth.add(btnLamMoi);
    pnlNorth.add(btnXoaHoaDon);
    add(pnlNorth, BorderLayout.NORTH);

    // --- Ở GIỮA (CENTER): JSplitPane dọc chia 2 bảng ---
    String[] colsHoaDon = {"Mã HĐ", "Ngày Lập", "Khách Hàng", "Tổng Tiền"};
    modelHoaDon = new DefaultTableModel(colsHoaDon, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // Khóa không cho người dùng sửa trực tiếp trên ô bảng
        }
    };
    tableHoaDon = new JTable(modelHoaDon);
    tableHoaDon.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    JScrollPane spHoaDon = new JScrollPane(tableHoaDon);
    spHoaDon.setBorder(BorderFactory.createTitledBorder("Danh sách hóa đơn"));

    String[] colsChiTiet = {"Mã Thuốc", "Tên Thuốc", "ĐVT", "Số Lượng", "Đơn Giá", "Thành Tiền"};
    modelChiTiet = new DefaultTableModel(colsChiTiet, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    tableChiTiet = new JTable(modelChiTiet);
    JScrollPane spChiTiet = new JScrollPane(tableChiTiet);
    spChiTiet.setBorder(BorderFactory.createTitledBorder("Chi tiết hóa đơn"));

    JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, spHoaDon, spChiTiet);
    splitPane.setResizeWeight(0.5); // Chia đều không gian trên/dưới khi mở hoặc phóng to cửa sổ
    add(splitPane, BorderLayout.CENTER);
}

private void dangKySuKien() {
    // 1. Nút Tìm kiếm và nhấn phím Enter ngay trong ô txtTimKiem
    btnTimKiem.addActionListener(e -> taiDanhSachHoaDon(txtTimKiem.getText().trim()));
    txtTimKiem.addActionListener(e -> taiDanhSachHoaDon(txtTimKiem.getText().trim()));

    // 2. Nút Làm mới: xóa ô tìm kiếm và tải lại toàn bộ
    btnLamMoi.addActionListener(e -> {
        txtTimKiem.setText("");
        taiDanhSachHoaDon("");
    });

    // 3. Nút Xóa hóa đơn
    btnXoaHoaDon.addActionListener(e -> xoaHoaDonDangChon());

    // 4. Chọn dòng trên bảng hóa đơn (nhận cả click chuột lẫn phím mũi tên)
    tableHoaDon.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            int row = tableHoaDon.getSelectedRow();
            if (row >= 0) {
                int maHD = Integer.parseInt(tableHoaDon.getValueAt(row, 0).toString());
                taiChiTietHoaDon(maHD);
            } else {
                modelChiTiet.setRowCount(0);
            }
        }
    });
}

public void taiDanhSachHoaDon(String keyword) {
    modelHoaDon.setRowCount(0);
    modelChiTiet.setRowCount(0);

    List<HoaDon> danhSach = hoaDonDAO.layDanhSachHoaDon(keyword);
    for (HoaDon hd : danhSach) {
        // TODO: kiểm tra tên getter, định dạng ngày (nếu đầu file có sdf/DateTimeFormatter),
        // và nếu getTongTien() trả về double (không phải BigDecimal) thì bỏ check `!= null`
        modelHoaDon.addRow(new Object[]{
            hd.getMaHD(), // Giữ int ở cột 0 để lấy thẳng mã khi chọn/xóa
            hd.getNgayLap(),
            hd.getTenKhachHang(),
            hd.getTongTien() != null ? dfTien.format(hd.getTongTien()) : "0"
        });
    }
}

private void taiChiTietHoaDon(int maHD) {
    modelChiTiet.setRowCount(0);

    List<ChiTietHoaDon> danhSach = hoaDonDAO.layChiTietHoaDon(maHD);
    for (ChiTietHoaDon ct : danhSach) {
        // TODO: kiểm tra getter trong ChiTietHoaDon.java (getThanhTien() hay tự nhân donGia * soLuong);
        // nếu trả về kiểu double nguyên thủy thì bỏ check `!= null`
        modelChiTiet.addRow(new Object[]{
            ct.getMaThuoc(),
            ct.getTenThuoc(),
            ct.getDonViTinh(),
            ct.getSoLuong(),
            ct.getDonGia() != null ? dfTien.format(ct.getDonGia()) : "0",
            ct.getThanhTien() != null ? dfTien.format(ct.getThanhTien()) : "0"
        });
    }
}

private void xoaHoaDonDangChon() {
    // 1. Kiểm tra đã chọn dòng chưa và lấy int maHD ở cột 0
    int row = tableHoaDon.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Vui lòng chọn một hóa đơn trên bảng để xóa!",
            "Thông báo",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }
    int maHD = Integer.parseInt(tableHoaDon.getValueAt(row, 0).toString());

    // 2. Xác nhận trước khi xóa (nhắc rõ hoàn trả tồn kho)
    int confirm = JOptionPane.showConfirmDialog(
        this,
        "Bạn có chắc chắn muốn xóa hóa đơn #" + maHD + "?\n"
        + "Số lượng thuốc trong hóa đơn này sẽ được hoàn trả lại kho.",
        "Xác nhận xóa hóa đơn",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE
    );
    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    // 3. Gọi hoaDonDAO.xoaHoaDon(maHD) trong try-catch SQLException
    try {
        boolean ok = hoaDonDAO.xoaHoaDon(maHD);
        if (ok) {
            // 4. Thông báo, tải lại bảng hóa đơn và kích hoạt callback đồng bộ 2 tab kia
            JOptionPane.showMessageDialog(this, "Đã xóa hóa đơn #" + maHD + " và hoàn trả tồn kho!");
            taiDanhSachHoaDon(txtTimKiem.getText().trim());
            if (onHoaDonDeleted != null) {
                onHoaDonDeleted.run();
            }
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Không thể xóa hóa đơn (có thể hóa đơn không còn tồn tại).",
                "Thông báo",
                JOptionPane.WARNING_MESSAGE
            );
        }
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
            this,
            "Lỗi SQL khi xóa hóa đơn: " + e.getMessage(),
            "Lỗi",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
