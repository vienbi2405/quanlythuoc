package Model;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Thuoc {
    private int maThuoc;
    private String tenThuoc;
    private String donViTinh;
    private BigDecimal giaBan;
    private int soLuongTon;
    private String xuatXu;
    private LocalDate ngaySanXuat;
    private LocalDate hanSuDung;

    public Thuoc() {
    }

    public Thuoc(int maThuoc, String tenThuoc, String donViTinh, BigDecimal giaBan,
                 int soLuongTon, String xuatXu, LocalDate ngaySanXuat, LocalDate hanSuDung) {
        this.maThuoc = maThuoc;
        this.tenThuoc = tenThuoc;
        this.donViTinh = donViTinh;
        this.giaBan = giaBan;
        this.soLuongTon = soLuongTon;
        this.xuatXu = xuatXu;
        this.ngaySanXuat = ngaySanXuat;
        this.hanSuDung = hanSuDung;
    }

    public int getMaThuoc() { return maThuoc; }
    public void setMaThuoc(int maThuoc) { this.maThuoc = maThuoc; }

    public String getTenThuoc() { return tenThuoc; }
    public void setTenThuoc(String tenThuoc) { this.tenThuoc = tenThuoc; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public BigDecimal getGiaBan() { return giaBan; }
    public void setGiaBan(BigDecimal giaBan) { this.giaBan = giaBan; }

    public int getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(int soLuongTon) { this.soLuongTon = soLuongTon; }

    public String getXuatXu() { return xuatXu; }
    public void setXuatXu(String xuatXu) { this.xuatXu = xuatXu; }

    public LocalDate getNgaySanXuat() { return ngaySanXuat; }
    public void setNgaySanXuat(LocalDate ngaySanXuat) { this.ngaySanXuat = ngaySanXuat; }

    public LocalDate getHanSuDung() { return hanSuDung; }
    public void setHanSuDung(LocalDate hanSuDung) { this.hanSuDung = hanSuDung; }

    @Override
    public String toString() {
        return maThuoc + " - " + tenThuoc + " (" + donViTinh + ") | Tồn: " + soLuongTon;
    }
}