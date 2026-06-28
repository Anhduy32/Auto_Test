package QLBTmodels;
import java.util.List;

public class QLBTBaiTapModels {

    private String tenBaiTap;
    private String hinhAnh;
    private List<QLBTCauHoiModels> danhSachCauHoi;

    public String getTenBaiTap() { return tenBaiTap; }
    public void setTenBaiTap(String t) { this.tenBaiTap = t; }

    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String h) { this.hinhAnh = h; }

    public List<QLBTCauHoiModels> getDanhSachCauHoi() { return danhSachCauHoi; }
    public void setDanhSachCauHoi(List<QLBTCauHoiModels> ds) { this.danhSachCauHoi = ds; }
}