package QLBTJSONUtils;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import QLBTmodels.*;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class QLBTJSONUtils {
    public static List<QLBTBaiTapModels> loadBaiTapData(String filePath) {
        List<QLBTBaiTapModels> dsBaiTap = new ArrayList<>();
        JSONParser parser = new JSONParser();
        try (FileReader reader = new FileReader(filePath)) {
            JSONArray baiTapArray = (JSONArray) parser.parse(reader);
            for (Object btObj : baiTapArray) {
                JSONObject jsonBT = (JSONObject) btObj;
                QLBTBaiTapModels btModel = new QLBTBaiTapModels();
                btModel.setTenBaiTap((String) jsonBT.get("tenBaiTap"));
                btModel.setHinhAnh((String) jsonBT.get("hinhAnh"));
                JSONArray cauHoiArray = (JSONArray) jsonBT.get("danhSachCauHoi");
                List<QLBTCauHoiModels> dsCH = new ArrayList<>();
                if (cauHoiArray != null) {
                    for (Object chObj : cauHoiArray) {
                        JSONObject jsonCH = (JSONObject) chObj;
                        QLBTCauHoiModels chModel = new QLBTCauHoiModels();
                        chModel.setNoiDung((String) jsonCH.get("noiDung"));
                        Object viTriObj = jsonCH.get("viTriDapAnDung");
                        if (viTriObj != null) {
                            chModel.setViTriDapAnDung(((Long) viTriObj).intValue());
                        }
                        JSONArray daArray = (JSONArray) jsonCH.get("cacDapAn");
                        List<String> dsDA = new ArrayList<>();
                        if (daArray != null) {
                            for (Object da : daArray) {
                                dsDA.add((String) da);
                            }
                        }
                        chModel.setCacDapAn(dsDA);
                        dsCH.add(chModel);
                    }
                }
                btModel.setDanhSachCauHoi(dsCH);
                dsBaiTap.add(btModel);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return dsBaiTap;
    }
}