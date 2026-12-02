import java.math.BigDecimal;

public class Thuoc {
    private int maThuoc;
    private String tenThuoc;
    private String donViTinh;
    private BigDecimal giaBan;

    public Thuoc() {
    }
// tất cả dựa theo các biến trong file này để  làm cho mấy file khác hoạt động đúng, ví dụ QuanLyThuocGUI.java, ThuocDAO.java
    public Thuoc(int maThuoc, String tenThuoc, String donViTinh, BigDecimal giaBan) {
        this.maThuoc = maThuoc;
        this.tenThuoc = tenThuoc;
        this.donViTinh = donViTinh;
        this.giaBan = giaBan;
    }

    public int getMaThuoc() { return maThuoc; }
    public void setMaThuoc(int maThuoc) { this.maThuoc = maThuoc; }

    public String getTenThuoc() { return tenThuoc; }
    public void setTenThuoc(String tenThuoc) { this.tenThuoc = tenThuoc; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public BigDecimal getGiaBan() { return giaBan; }
    public void setGiaBan(BigDecimal giaBan) { this.giaBan = giaBan; }
}