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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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

  
    // 1. DỰNG GIAO DIỆN (3 VÙNG: NORTH - CENTER - SOUTH)
    private void khoiTaoGiaoDien() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Tạo lề cho đẹp

        // --- VÙNG TRÊN (NORTH): Nhập khách, chọn thuốc, xem thông tin & thêm vào giỏ ---
        JPanel pnlTren = new JPanel(new GridLayout(4, 1, 5, 5));
        pnlTren.setBorder(BorderFactory.createTitledBorder("Thông tin hóa đơn & chọn thuốc"));

        // Dòng 1: Tên khách hàng
        JPanel dong1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        dong1.add(new JLabel("Tên khách hàng:"));
        txtTenKhachHang = new JTextField(25);
        dong1.add(txtTenKhachHang);

        // Dòng 2: Chọn thuốc (ComboBox)
        JPanel dong2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        dong2.add(new JLabel("Chọn thuốc:"));
        cboThuoc = new JComboBox<>();
        cboThuoc.setPreferredSize(new Dimension(350, 25));
        dong2.add(cboThuoc);

        // Dòng 3: Hiển thị thông tin thuốc (đơn giá, tồn kho, xuất xứ, HSD)
        JPanel dong3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        lblThongTinThuoc = new JLabel("Chọn thuốc để xem thông tin");
        dong3.add(lblThongTinThuoc);

        // Dòng 4: Số lượng mua, thành tiền tạm và nút Thêm vào hóa đơn
        JPanel dong4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        dong4.add(new JLabel("Số lượng mua:"));
        txtSoLuongMua = new JTextField("1", 8); // Mặc định là 1
        dong4.add(txtSoLuongMua);

        dong4.add(new JLabel("Thành tiền tạm:"));
        lblThanhTienTam = new JLabel("0 đ");
        lblThanhTienTam.setFont(new Font("Arial", Font.BOLD, 13));
        dong4.add(lblThanhTienTam);

        btnThemVaoHD = new JButton("Thêm vào hóa đơn");
        dong4.add(btnThemVaoHD);

        pnlTren.add(dong1);
        pnlTren.add(dong2);
        pnlTren.add(dong3);
        pnlTren.add(dong4);

        // --- VÙNG GIỮA (CENTER): Bảng giỏ hàng ---
        String[] tenCot = {"Mã Thuốc", "Tên Thuốc", "ĐVT", "Đơn Giá", "Số Lượng", "Thành Tiền"};
        tableModel = new DefaultTableModel(tenCot, 0);
        tableGioHang = new JTable(tableModel);
        tableGioHang.setDefaultEditor(Object.class, null); // Khóa không cho sửa trực tiếp trên bảng
        tableGioHang.setRowHeight(25);
        tableGioHang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Chỉ chọn 1 dòng mỗi lần

        JScrollPane scrollPane = new JScrollPane(tableGioHang);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Giỏ hàng hiện tại"));

        // --- VÙNG DƯỚI (SOUTH): Tổng tiền và 4 nút chức năng ---
        JPanel pnlDuoi = new JPanel(new BorderLayout(10, 5));

        lblTongTien = new JLabel("Tổng tiền: 0 đ");
        lblTongTien.setFont(new Font("Arial", Font.BOLD, 16));
        lblTongTien.setForeground(Color.RED);

        JPanel pnlNutDuoi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        btnSuaDong = new JButton("Sửa SL");
        btnXoaDong = new JButton("Xóa dòng");
        btnLamMoi = new JButton("Làm mới");
        btnThanhToan = new JButton("Thanh toán");

        pnlNutDuoi.add(btnSuaDong);
        pnlNutDuoi.add(btnXoaDong);
        pnlNutDuoi.add(btnLamMoi);
        pnlNutDuoi.add(btnThanhToan);

        pnlDuoi.add(lblTongTien, BorderLayout.WEST);
        pnlDuoi.add(pnlNutDuoi, BorderLayout.EAST);

        // Gắn 3 vùng vào LapHoaDonPanel
        add(pnlTren, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(pnlDuoi, BorderLayout.SOUTH);
    }

    // 2. ĐĂNG KÝ TẤT CẢ SỰ KIỆN
    // =========================================================================
    private void dangKySuKien() {
        // Khi đổi lựa chọn thuốc trong ComboBox -> cập nhật thông tin thuốc
        cboThuoc.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                capNhatThongTinThuocDangChon();
            }
        });

        // Khi gõ, xóa hoặc sửa chữ trong ô Số lượng -> tự tính lại thành tiền tạm
        txtSoLuongMua.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                capNhatThanhTienTam();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                capNhatThanhTienTam();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                capNhatThanhTienTam();
            }
        });

        // Khi click vào 1 dòng trong bảng giỏ hàng -> chọn lại thuốc đó và đổ số lượng lên ô nhập
        tableGioHang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int dongChon = tableGioHang.getSelectedRow();
                if (dongChon != -1) {
                    ChiTietHoaDon ct = dsGioHang.get(dongChon);
                    chonThuocTrongComboBox(ct.getMaThuoc());
                    txtSoLuongMua.setText(String.valueOf(ct.getSoLuong()));
                }
            }
        });

        // Gắn sự kiện cho 5 nút bấm
        btnThemVaoHD.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                themVaoHoaDon();
            }
        });

        btnSuaDong.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                suaDongDangChon();
            }
        });

        btnXoaDong.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xoaDongDangChon();
            }
        });

        btnLamMoi.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lamMoiHoaDon();
            }
        });

        btnThanhToan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                thanhToan();
            }
        });
    }

    
    // =========================================================================
    public void taiDanhSachThuoc() {
        // Nhớ lại mã thuốc đang chọn trước khi nạp lại
        Thuoc thuocCu = (Thuoc) cboThuoc.getSelectedItem();
        int maThuocCu = -1;
        if (thuocCu != null) {
            maThuocCu = thuocCu.getMaThuoc();
        }

        try {
            List<Thuoc> dsThuoc = thuocDAO.timKiemThuoc("");
            cboThuoc.removeAllItems();

            for (Thuoc t : dsThuoc) {
                cboThuoc.addItem(t);
            }

            // Nếu trước đó có chọn thuốc thì chọn lại thuốc đó (nếu còn trong danh sách)
            if (maThuocCu != -1) {
                chonThuocTrongComboBox(maThuocCu);
            }

            capNhatThongTinThuocDangChon();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải danh sách thuốc: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Tìm và chọn thuốc trong ComboBox theo mã
    private void chonThuocTrongComboBox(int maThuoc) {
        for (int i = 0; i < cboThuoc.getItemCount(); i++) {
            Thuoc t = cboThuoc.getItemAt(i);
            if (t != null && t.getMaThuoc() == maThuoc) {
                cboThuoc.setSelectedIndex(i);
                return;
            }
        }
    }

    // Tìm và trả về đối tượng Thuoc trong ComboBox theo mã (trả về null nếu không thấy)
    private Thuoc timThuocTrongComboBox(int maThuoc) {
        for (int i = 0; i < cboThuoc.getItemCount(); i++) {
            Thuoc t = cboThuoc.getItemAt(i);
            if (t != null && t.getMaThuoc() == maThuoc) {
                return t;
            }
        }
        return null;
    }


    // 4. HIỂN THỊ THÔNG TIN THUỐC & TÍNH THÀNH TIỀN TẠM
    // =========================================================================
    private void capNhatThongTinThuocDangChon() {
        Thuoc t = (Thuoc) cboThuoc.getSelectedItem();
        if (t == null) {
            lblThongTinThuoc.setText("Chưa có thuốc nào");
            lblThongTinThuoc.setForeground(Color.BLACK);
            capNhatThanhTienTam();
            return;
        }

        // NOTE: Kiểm tra tên 3 hàm getSoLuongTon(), getXuatXu(), getHanSuDung() trong Model/Thuoc.java
        String gia = (t.getGiaBan() != null) ? dfTien.format(t.getGiaBan()) : "0";
        int tonKho = t.getSoLuongTon();
        String xuatXu = (t.getXuatXu() != null) ? t.getXuatXu() : "Không rõ";
        LocalDate hsd = t.getHanSuDung();
        String chuoiHSD = (hsd != null) ? hsd.format(dtfHienThi) : "Không rõ";

        boolean hetHan = (hsd != null && hsd.isBefore(LocalDate.now()));
        boolean hetHang = (tonKho <= 0);

        String thongTin = "Đơn giá: " + gia + " đ | Tồn kho: " + tonKho
                + " | Xuất xứ: " + xuatXu + " | HSD: " + chuoiHSD;

        if (hetHan) {
            thongTin = thongTin + " (ĐÃ HẾT HẠN)";
        }
        if (hetHang) {
            thongTin = thongTin + " (HẾT HÀNG)";
        }

        lblThongTinThuoc.setText(thongTin);

        // Tô đỏ nếu hết hạn hoặc hết hàng, còn bình thường tô xanh đậm
        if (hetHan || hetHang) {
            lblThongTinThuoc.setForeground(Color.RED);
        } else {
            lblThongTinThuoc.setForeground(new Color(0, 102, 0));
        }

        capNhatThanhTienTam();
    }

    private void capNhatThanhTienTam() {
        Thuoc t = (Thuoc) cboThuoc.getSelectedItem();
        if (t == null || t.getGiaBan() == null) {
            lblThanhTienTam.setText("0 đ");
            return;
        }

        String chuoiSoLuong = txtSoLuongMua.getText().trim();
        if (chuoiSoLuong.isEmpty()) {
            lblThanhTienTam.setText("0 đ");
            return;
        }

        try {
            int soLuong = Integer.parseInt(chuoiSoLuong);
            if (soLuong <= 0) {
                lblThanhTienTam.setText("0 đ");
                return;
            }
            BigDecimal thanhTien = t.getGiaBan().multiply(BigDecimal.valueOf(soLuong));
            lblThanhTienTam.setText(dfTien.format(thanhTien) + " đ");
        } catch (NumberFormatException e) {
            // Người dùng đang gõ chữ không phải số -> hiện tạm 0 đ, không báo lỗi làm phiền
            lblThanhTienTam.setText("0 đ");
        }
    }

    // =========================================================================
    // 5. THÊM, SỬA SL, XÓA DÒNG TRONG GIỎ HÀNG
    // =========================================================================
    private void themVaoHoaDon() {
        Thuoc thuocChon = (Thuoc) cboThuoc.getSelectedItem();
        if (thuocChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn thuốc!");
            return;
        }

        // Chặn thuốc hết hạn
        if (thuocChon.getHanSuDung() != null && thuocChon.getHanSuDung().isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Thuốc này đã hết hạn sử dụng, không thể bán!",
                    "Cảnh báo",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Chặn thuốc hết hàng
        if (thuocChon.getSoLuongTon() <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Thuốc này đã hết hàng trong kho!",
                    "Cảnh báo",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Kiểm tra số lượng mua có phải số nguyên > 0 không
        int soLuong;
        try {
            soLuong = Integer.parseInt(txtSoLuongMua.getText().trim());
            if (soLuong <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng mua phải lớn hơn 0!");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng mua phải là số nguyên!");
            return;
        }

        // Tìm xem thuốc này đã có trong giỏ hàng chưa
        ChiTietHoaDon dongTrung = null;
        for (ChiTietHoaDon ct : dsGioHang) {
            if (ct.getMaThuoc() == thuocChon.getMaThuoc()) {
                dongTrung = ct;
                break;
            }
        }

        if (dongTrung != null) {
            // Đã có trong giỏ -> cộng dồn số lượng và kiểm tra tồn kho
            int tongSoLuong = dongTrung.getSoLuong() + soLuong;
            if (tongSoLuong > thuocChon.getSoLuongTon()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Số lượng vượt quá tồn kho! (Trong kho còn " + thuocChon.getSoLuongTon()
                                + ", trong giỏ đã có " + dongTrung.getSoLuong() + ")"
                );
                return;
            }
            dongTrung.setSoLuong(tongSoLuong);
            dongTrung.setThanhTien(dongTrung.getDonGia().multiply(BigDecimal.valueOf(tongSoLuong)));
        } else {
            // Chưa có trong giỏ -> kiểm tra tồn kho rồi thêm dòng mới
            if (soLuong > thuocChon.getSoLuongTon()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Số lượng vượt quá tồn kho! Hiện còn: " + thuocChon.getSoLuongTon()
                );
                return;
            }
            BigDecimal thanhTien = thuocChon.getGiaBan().multiply(BigDecimal.valueOf(soLuong));

            // NOTE: Kiểm tra lại thứ tự tham số trong constructor của Model/ChiTietHoaDon.java
            ChiTietHoaDon ctMoi = new ChiTietHoaDon(
                    0,
                    thuocChon.getMaThuoc(),
                    thuocChon.getTenThuoc(),
                    thuocChon.getDonViTinh(),
                    thuocChon.getGiaBan(),
                    soLuong,
                    thanhTien
            );
            dsGioHang.add(ctMoi);
        }

        capNhatBangGioHang();
        txtSoLuongMua.setText("1"); // Đưa ô số lượng về 1 cho tiện thêm món tiếp theo
    }

    private void suaDongDangChon() {
        // 1. Kiểm tra đã chọn dòng nào trên bảng chưa
        int dongChon = tableGioHang.getSelectedRow();
        if (dongChon == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng trong giỏ hàng để sửa số lượng!");
            return;
        }

        // 2. Lấy số lượng mới từ ô txtSoLuongMua
        int soLuongMoi;
        try {
            soLuongMoi = Integer.parseInt(txtSoLuongMua.getText().trim());
            if (soLuongMoi <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0!");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên!");
            return;
        }

        // 3. Lấy tồn kho hiện tại và chặn nếu vượt quá
        ChiTietHoaDon ct = dsGioHang.get(dongChon);
        Thuoc thuoc = timThuocTrongComboBox(ct.getMaThuoc());
        if (thuoc == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy thuốc này trong danh sách!");
            return;
        }
        int soLuongTon = thuoc.getSoLuongTon();
        if (soLuongMoi > soLuongTon) {
            JOptionPane.showMessageDialog(this, "Số lượng vượt quá tồn kho! Hiện còn: " + soLuongTon);
            return;
        }

        // 4. Cập nhật số lượng và thành tiền
        ct.setSoLuong(soLuongMoi);
        ct.setThanhTien(ct.getDonGia().multiply(BigDecimal.valueOf(soLuongMoi)));

        // 5. Cập nhật lại bảng, giữ nguyên dòng đang chọn và báo thành công
        capNhatBangGioHang();
        if (dongChon < tableGioHang.getRowCount()) {
            tableGioHang.setRowSelectionInterval(dongChon, dongChon);
        }
        JOptionPane.showMessageDialog(this, "Đã cập nhật số lượng thành công!");
    }

    private void xoaDongDangChon() {
        int dongChon = tableGioHang.getSelectedRow();
        if (dongChon == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng trong giỏ hàng để xóa!");
            return;
        }

        dsGioHang.remove(dongChon);
        capNhatBangGioHang();
    }

    // =========================================================================
    // 6. LÀM MỚI, CẬP NHẬT BẢNG & THANH TOÁN
    // =========================================================================
    private void lamMoiHoaDon() {
        txtTenKhachHang.setText("");
        txtSoLuongMua.setText("1");
        dsGioHang.clear();
        tableGioHang.clearSelection();
        capNhatBangGioHang();
        capNhatThanhTienTam();
    }

    private void capNhatBangGioHang() {
        tableModel.setRowCount(0); // Xóa hết dòng cũ trên bảng rồi đổ lại
        BigDecimal tongTien = BigDecimal.ZERO;

        for (ChiTietHoaDon ct : dsGioHang) {
            tableModel.addRow(new Object[]{
                ct.getMaThuoc(),
                ct.getTenThuoc(),
                ct.getDonViTinh(),
                dfTien.format(ct.getDonGia()) + " đ",
                ct.getSoLuong(),
                dfTien.format(ct.getThanhTien()) + " đ"
            });
            tongTien = tongTien.add(ct.getThanhTien());
        }

        lblTongTien.setText("Tổng tiền: " + dfTien.format(tongTien) + " đ");
    }

    private void thanhToan() {
        // 1. Kiểm tra giỏ hàng rỗng
        if (dsGioHang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng đang trống! Vui lòng thêm thuốc trước khi thanh toán.");
            return;
        }

        // Nếu không nhập tên khách thì để mặc định "Khách lẻ"
        String tenKH = txtTenKhachHang.getText().trim();
        if (tenKH.isEmpty()) {
            tenKH = "Khách lẻ";
        }

        // Hộp thoại xác nhận Có / Không
        int xacNhan = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn thanh toán hóa đơn này?",
                "Xác nhận thanh toán",
                JOptionPane.YES_NO_OPTION
        );
        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        // 2. Gọi DAO lưu hóa đơn
        try {
            int maHD = hoaDonDAO.lapHoaDon(tenKH, dsGioHang);

            // 3. Thông báo mã hóa đơn (dạng HD001, HD002...)
            JOptionPane.showMessageDialog(
                    this,
                    "Thanh toán thành công! Mã hóa đơn: " + String.format("HD%03d", maHD)
            );

            // 4. Làm mới giỏ hàng, tải lại tồn kho và gọi callback cập nhật màn hình khác
            lamMoiHoaDon();
            taiDanhSachThuoc();
            if (onHoaDonSaved != null) {
                onHoaDonSaved.run();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi khi thanh toán: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
