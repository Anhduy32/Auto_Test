package QLBTmodels;
import java.util.List;

public class QLBTCauHoiModels {

    private String noiDung;
    private List<String> cacDapAn;
    private int viTriDapAnDung;

    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String n) { this.noiDung = n; }

    public List<String> getCacDapAn() { return cacDapAn; }
    public void setCacDapAn(List<String> c) { this.cacDapAn = c; }

    public int getViTriDapAnDung() { return viTriDapAnDung; }
    public void setViTriDapAnDung(int v) { this.viTriDapAnDung = v; }
}