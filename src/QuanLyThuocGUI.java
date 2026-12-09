import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class QuanLyThuocGUI extends JFrame {

    private JTextField maThuoc, tenThuoc, giaBan, timKiem;
    private JComboBox<String> donVi;
    private JButton nutThem, nutSua, nutXoa, nutLamMoi, nutTimKiem;
    private JTable bang;
    private DefaultTableModel duLieu;
    private ThuocDAO thuocDAO = new ThuocDAO();

    public QuanLyThuocGUI() {
        //CÀI ĐẶT CỬA SỔ CHÍNH (JFrame)
        setTitle("Quản Lý Danh Mục Thuốc");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); //Căn giữa màn hình
        setLayout(new BorderLayout(10, 10));

        //VÙNG 1 - KHUNG NHẬP "THÔNG TIN THUỐC" (2 hàng, mỗi hàng 2 cặp Nhãn + Ô nhập)
        JPanel khungNhap = new JPanel(new GridLayout(2, 4, 10, 10));
        khungNhap.setBorder(BorderFactory.createTitledBorder("Thông tin thuốc"));

        khungNhap.add(new JLabel("Mã thuốc (*):"));
        maThuoc = new JTextField();
        maThuoc.setToolTipText("Nhập mã thuốc được in trên bao bì sản phẩm");
        khungNhap.add(maThuoc);

        khungNhap.add(new JLabel("Tên thuốc (*):"));
        tenThuoc = new JTextField();
        khungNhap.add(tenThuoc);

        khungNhap.add(new JLabel("Đơn vị tính (*):"));
        String[] danhSachDonVi = {"Viên", "Vỉ", "Hộp", "Chai", "Lọ", "Tuýp"};
        donVi = new JComboBox<>(danhSachDonVi);
        khungNhap.add(donVi);

        khungNhap.add(new JLabel("Giá bán (VNĐ) (*):"));
        giaBan = new JTextField();
        khungNhap.add(giaBan);

        //VÙNG 2 - HÀNG NÚT CHỨC NĂNG VÀ Ô TÌM KIẾM
        JPanel hangNut = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        nutThem = new JButton("Thêm");
        nutSua = new JButton("Sửa");
        nutXoa = new JButton("Xóa");
        nutLamMoi = new JButton("Làm mới");
        timKiem = new JTextField(15); //Ô tìm kiếm rộng 
        nutTimKiem = new JButton("Tìm kiếm");

        hangNut.add(nutThem);
        hangNut.add(nutSua);
        hangNut.add(nutXoa);
        hangNut.add(nutLamMoi);
        hangNut.add(new JLabel("Tên thuốc:"));
        hangNut.add(timKiem);
        hangNut.add(nutTimKiem);

        // Gom Vùng 1 và Vùng 2 vào chung 1 khay để đặt lên trên cùng cửa sổ
        JPanel khungTren = new JPanel(new BorderLayout(5, 5));
        khungTren.add(khungNhap, BorderLayout.CENTER);
        khungTren.add(hangNut, BorderLayout.SOUTH);

        //VÙNG 3 - BẢNG DANH SÁCH THUỐC BÊN DƯỚI
        String[] tenCot = {"Mã thuốc", "Tên thuốc", "Đơn vị tính", "Giá bán (VNĐ)"};
        duLieu = new DefaultTableModel(tenCot, 0);
        bang = new JTable(duLieu);
        bang.setDefaultEditor(Object.class, null); //Khóa không cho gõ sửa trực tiếp vào ô trên bảng
        bang.setRowHeight(25); //Chiều cao mỗi dòng cho dễ nhìn

        JScrollPane thanhCuon = new JScrollPane(bang); // Bọc thanh cuộn cho bảng

        // Đưa tất cả lên cửa sổ chính
        add(khungTren, BorderLayout.NORTH);
        add(thanhCuon, BorderLayout.CENTER);

        bang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int dong = bang.getSelectedRow(); 

                if (dong != -1) { 
                    maThuoc.setText(duLieu.getValueAt(dong, 0).toString());
                    tenThuoc.setText(duLieu.getValueAt(dong, 1).toString());
                    donVi.setSelectedItem(duLieu.getValueAt(dong, 2).toString());
                    giaBan.setText(duLieu.getValueAt(dong, 3).toString());
                }
            }
        }
            );

        nutLamMoi.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lamMoiForm();
            }
        }
            );

        // ...
        nutThem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xuLyThem();
            }
        }
            );

        nutSua.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xuLySua();
            }
        }
            );

        nutXoa.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xuLyXoa();
            }
        }
            );

        nutTimKiem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                
            }
        }
            );

        // DỮ LIỆU MẪU ĐỂ CHẠY THỬ GIAO DIỆN
        duLieu.addRow(new Object[]{1, "Paracetamol 500mg", "Vỉ", "15000"});
        duLieu.addRow(new Object[]{2, "Vitamin C", "Hộp", "45000"});
    }

   
    private void lamMoiForm() {
        maThuoc.setText("");          
        tenThuoc.setText("");        
        donVi.setSelectedIndex(0);    //Đưa hộp đơn vị tính về mục đầu tiên ("Viên")
        giaBan.setText("");           //Xóa trắng ô giá bán
        timKiem.setText("");          //Xóa trắng ô tìm kiếm
        bang.clearSelection();        //Bỏ bôi xanh dòng đang chọn trên bảng
        loadData();                   //Tải lại toàn bộ danh sách từ cơ sở dữ liệu
    }

  
    private void xuLyThem() {
        String maStr = maThuoc.getText().trim();
        String ten = tenThuoc.getText().trim();
        String dvt = donVi.getSelectedItem().toString();
        String giaStr = giaBan.getText().trim();

        if (maStr.isEmpty() || ten.isEmpty() || giaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Mã thuốc, Tên thuốc và Giá bán!");
            return;
        }

        try {
            Thuoc t = new Thuoc(Integer.parseInt(maStr), ten, dvt, new BigDecimal(giaStr));
            thuocDAO.themThuoc(t);

            JOptionPane.showMessageDialog(this, "Thêm thuốc thành công!");
            lamMoiForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Mã thuốc và Giá bán phải là số hợp lệ!");
        } catch (SQLException e) {
            if (e.getMessage().contains("PRIMARY KEY")) {
                JOptionPane.showMessageDialog(this, "Mã thuốc này đã tồn tại, vui lòng nhập mã khác!");
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi thêm thuốc: " + e.getMessage());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống: " + e.getMessage());
        }
    }


    private void xuLySua() {
        if (maThuoc.getText().isEmpty() || maThuoc.isEditable()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một thuốc trên bảng để sửa!");
            return;
        }

        String ten = tenThuoc.getText().trim();
        String dvt = donVi.getSelectedItem().toString();
        String giaStr = giaBan.getText().trim();

        if (ten.isEmpty() || giaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không được để trống thông tin!");
            return;
        }

        try {
            Thuoc t = new Thuoc(Integer.parseInt(maThuoc.getText()), ten, dvt, new BigDecimal(giaStr));
            thuocDAO.suaThuoc(t);

            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            lamMoiForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá bán phải là số hợp lệ!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật: " + e.getMessage());
        }

    }

    private void xuLyXoa() {
         // 1. Xóa sạch các dòng cũ đang hiện trên bảng để tránh bị trùng lặp
    tableModel.setRowCount(0);

    // 2. Lấy chữ trong ô tìm kiếm (nếu ô trống thì tuKhoa là "" -> lấy tất cả thuốc)
    String tuKhoa = txtTimKiem.getText();

    // 3. Gọi hàm timKiemThuoc của mày bên ThuocDAO để lấy danh sách từ SQL
    List<Thuoc> danhSach = thuocDAO.timKiemThuoc(tuKhoa);

    // 4. Duyệt từng thuốc và nhét vào từng dòng của bảng trên giao diện
    for (Thuoc t : danhSach) {
        tableModel.addRow(new Object[]{
            t.getMaThuoc(),
            t.getTenThuoc(),
            t.getDonViTinh(),
            t.getGiaBan()
        });
    }
    }

    private void loadData() {
         // 1. Kiểm tra xem người dùng đã bấm chọn dòng nào trên bảng chưa
    int selectedRow = tblThuoc.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một loại thuốc trên bảng để xóa!");
        return;
    }

    // 2. Lấy mã thuốc ở cột đầu tiên (cột 0) của dòng đang chọn
    int maThuoc = Integer.parseInt(tblThuoc.getValueAt(selectedRow, 0).toString());
    String tenThuoc = tblThuoc.getValueAt(selectedRow, 1).toString();

    // 3. Hỏi xác nhận trước khi xóa để tránh bấm nhầm
    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa thuốc: " + tenThuoc + "?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
    );

    // 4. Nếu bấm Yes thì gọi hàm xoaThuoc bên ThuocDAO
    if (confirm == JOptionPane.YES_OPTION) {
        if (thuocDAO.xoaThuoc(maThuoc)) {
            JOptionPane.showMessageDialog(this, "Xóa thuốc thành công!");
            loadData();      // Tải lại bảng để mất dòng vừa xóa
            lamMoiForm();    // Gọi hàm của Vy để xóa trắng các ô nhập liệu
        } else {
            JOptionPane.showMessageDialog(this, "Xóa thất bại! Vui lòng thử lại.");
          }
    }
 }
}
