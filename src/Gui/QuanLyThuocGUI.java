package Gui;

import Dao.ThuocDAO;
import Model.Thuoc;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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

        // 1. Cài đặt cửa sổ chính
        setTitle("Quản Lý Thuốc");
        setSize(1060, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 2. Tạo 3 tab
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Quản lý thuốc", taoTabQuanLyThuoc());
        tabbedPane.addTab("Lập hóa đơn", lapHoaDonPanel);
        tabbedPane.addTab("Lịch sử hóa đơn", lichSuHoaDonPanel);

        // 3. Gắn tabbedPane vào cửa sổ, đăng ký sự kiện và tải dữ liệu ban đầu
        add(tabbedPane);
        dangKySuKien();
        loadData("");
    }

    private JPanel taoTabQuanLyThuoc() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Gom Form nhập và hàng nút bấm lên phía trên
        JPanel pnlTren = new JPanel(new BorderLayout(5, 5));
        pnlTren.add(taoFormPanel(), BorderLayout.CENTER);
        pnlTren.add(taoActionPanel(), BorderLayout.SOUTH);

        panel.add(pnlTren, BorderLayout.NORTH);
        panel.add(taoTablePanel(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel taoFormPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 4, 15, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Thông tin thuốc"));

        // Hàng 1: Mã thuốc & Tên thuốc
        panel.add(new JLabel("Mã thuốc (*):"));
        txtMaThuoc = new JTextField();
        panel.add(txtMaThuoc);

        panel.add(new JLabel("Tên thuốc (*):"));
        txtTenThuoc = new JTextField();
        panel.add(txtTenThuoc);

        // Hàng 2: Đơn vị tính & Giá bán
        panel.add(new JLabel("Đơn vị tính (*):"));
        txtDonViTinh = new JTextField();
        panel.add(txtDonViTinh);

        panel.add(new JLabel("Giá bán (VNĐ) (*):"));
        txtGiaBan = new JTextField();
        panel.add(txtGiaBan);

        // Hàng 3: Số lượng tồn & Xuất xứ
        panel.add(new JLabel("Số lượng tồn (*):"));
        txtSoLuongTon = new JTextField();
        panel.add(txtSoLuongTon);

        panel.add(new JLabel("Xuất xứ:"));
        txtXuatXu = new JTextField();
        panel.add(txtXuatXu);

        // Hàng 4: Ngày sản xuất & Hạn sử dụng
        panel.add(new JLabel("Ngày SX (dd/MM/yyyy):"));
        txtNgaySX = new JTextField();
        txtNgaySX.setToolTipText("Định dạng: dd/MM/yyyy");
        panel.add(txtNgaySX);

        panel.add(new JLabel("Hạn SD (dd/MM/yyyy):"));
        txtHanSD = new JTextField();
        txtHanSD.setToolTipText("Định dạng: dd/MM/yyyy");
        panel.add(txtHanSD);

        return panel;
    }

    private JPanel taoActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");
        txtTimKiem = new JTextField(18);
        btnTimKiem = new JButton("Tìm kiếm");

        panel.add(btnThem);
        panel.add(btnSua);
        panel.add(btnXoa);
        panel.add(btnLamMoi);
        panel.add(new JLabel("Tên thuốc:"));
        panel.add(txtTimKiem);
        panel.add(btnTimKiem);

        return panel;
    }

    private JPanel taoTablePanel() {
        String[] columns = {"Mã Thuốc", "Tên Thuốc", "ĐVT", "Giá Bán", "Tồn Kho", "Xuất Xứ", "Ngày SX", "Hạn SD"};
        tableModel = new DefaultTableModel(columns, 0);
        tableThuoc = new JTable(tableModel);
        JPanel panel = new JPanel(new BorderLayout());

        tableThuoc.setDefaultEditor(Object.class, null); // Khóa không cho sửa trực tiếp trên bảng
        tableThuoc.setRowHeight(25);
        tableThuoc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tableThuoc);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Danh sách thuốc"));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void dangKySuKien() {
        // 1. Sự kiện cho các nút chức năng và nhấn Enter trên ô tìm kiếm
        btnThem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                themThuoc();
            }
        });

        btnSua.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                suaThuoc();
            }
        });

        btnXoa.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xoaThuoc();
            }
        });

        btnLamMoi.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lamMoiForm();
                txtTimKiem.setText("");
                loadData("");
            }
        });

        btnTimKiem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadData(txtTimKiem.getText().trim());
            }
        });

        // Nhấn Enter trong ô tìm kiếm cũng tự tìm luôn
        txtTimKiem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadData(txtTimKiem.getText().trim());
            }
        });

        // 2. Click vào một dòng trên bảng -> lấy dữ liệu từ danhSachHienTai đổ lên 8 ô nhập
        tableThuoc.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tableThuoc.getSelectedRow();
                if (row != -1 && row < danhSachHienTai.size()) {
                    Thuoc t = danhSachHienTai.get(row);

                    txtMaThuoc.setText(String.valueOf(t.getMaThuoc()));

                    if (t.getTenThuoc() != null) {
                        txtTenThuoc.setText(t.getTenThuoc());
                    } else {
                        txtTenThuoc.setText("");
                    }

                    if (t.getDonViTinh() != null) {
                        txtDonViTinh.setText(t.getDonViTinh());
                    } else {
                        txtDonViTinh.setText("");
                    }

                    if (t.getGiaBan() != null) {
                        txtGiaBan.setText(t.getGiaBan().stripTrailingZeros().toPlainString());
                    } else {
                        txtGiaBan.setText("");
                    }

                    txtSoLuongTon.setText(String.valueOf(t.getSoLuongTon()));

                    if (t.getXuatXu() != null) {
                        txtXuatXu.setText(t.getXuatXu());
                    } else {
                        txtXuatXu.setText("");
                    }

                    // NOTE: Kiểm tra lại tên hàm getNgaySanXuat() và getHanSuDung() trong Model/Thuoc.java
                    if (t.getNgaySanXuat() != null) {
                        txtNgaySX.setText(t.getNgaySanXuat().format(dtfHienThi));
                    } else {
                        txtNgaySX.setText("");
                    }

                    if (t.getHanSuDung() != null) {
                        txtHanSD.setText(t.getHanSuDung().format(dtfHienThi));
                    } else {
                        txtHanSD.setText("");
                    }
                }
            }
        });

        // 3. Tự tải lại dữ liệu khi chuyển qua lại giữa 3 tab
        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int index = tabbedPane.getSelectedIndex();
                if (index == 0) {
                    loadData(txtTimKiem.getText().trim());
                } else if (index == 1 && lapHoaDonPanel != null) {
                    lapHoaDonPanel.taiDanhSachThuoc();
                } else if (index == 2 && lichSuHoaDonPanel != null) {
                    lichSuHoaDonPanel.taiDanhSachHoaDon("");
                }
            }
        });
    }

    private void lamMoiForm() {
        txtMaThuoc.setText("");
        txtTenThuoc.setText("");
        txtDonViTinh.setText("");
        txtGiaBan.setText("");
        txtSoLuongTon.setText("");
        txtXuatXu.setText("");
        txtNgaySX.setText("");
        txtHanSD.setText("");

        tableThuoc.clearSelection();
        txtMaThuoc.requestFocus();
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
