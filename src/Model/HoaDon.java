package Model;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class HoaDon {
    private int maHD;
    private LocalDateTime ngayLap;
    private String tenKhachHang;
    private BigDecimal tongTien;

    public HoaDon() {
    }

    public HoaDon(int maHD, LocalDateTime ngayLap, String tenKhachHang, BigDecimal tongTien) {
        this.maHD = maHD;
        this.ngayLap = ngayLap;
        this.tenKhachHang = tenKhachHang;
        this.tongTien = tongTien;
    }

    public int getMaHD() { return maHD; }
    public void setMaHD(int maHD) { this.maHD = maHD; }

    public LocalDateTime getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDateTime ngayLap) { this.ngayLap = ngayLap; }

    public String getTenKhachHang() { return tenKhachHang; }
    public void setTenKhachHang(String tenKhachHang) { this.tenKhachHang = tenKhachHang; }

    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }
}