package QLHVutils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType; //
import QLHVmodels.StudentData;
import java.io.*;
import java.util.*;

public class JsonUtils {
    
    public static List<StudentData> getStudentData(String filePath) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(new File(filePath), new TypeReference<List<StudentData>>() {});
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    // Ghi toàn bộ danh sách mã vào file 
    public static void saveAllCodes(List<String> codes) {
        try (java.io.PrintWriter out = new java.io.PrintWriter("all_codes.txt")) {
            for (String code : codes) {
                out.println(code);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Đọc toàn bộ mã để Sửa/Xóa
    public static List<String> loadAllCodes() {
        try {
            return java.nio.file.Files.readAllLines(java.nio.file.Paths.get("all_codes.txt"));
        } catch (Exception e) { return new java.util.ArrayList<>(); }
    }

    // HÀM MỚI THÊM ĐỂ CUNG CẤP DATA CHO TESTNG 
    // Dùng chung được cho cả CourseData và các Model khác
    public static <T> Object[][] getJsonData(String filePath, Class<T> clazz) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            
            // Xây dựng kiểu List<T> động dựa trên class truyền vào (VD: CourseData.class)
            CollectionType listType = mapper.getTypeFactory().constructCollectionType(List.class, clazz);
            
            // Đọc file JSON và map vào List
            List<T> dataList = mapper.readValue(new File(filePath), listType);
            
            // Chuyển từ List sang mảng Object[][] 2 chiều để TestNG @DataProvider đọc được
            Object[][] dataArray = new Object[dataList.size()][1];
            for (int i = 0; i < dataList.size(); i++) {
                dataArray[i][0] = dataList.get(i);
            }
            return dataArray;
            
        } catch (Exception e) {
            // ĐÃ SỬA CHỖ SAI: Ném lỗi ra ngoài làm sập TestNG để lộ nguyên nhân thật, không trả về mảng rỗng nữa
            throw new RuntimeException("\n❌ LỖI ĐỌC FILE JSON TẠI ĐƯỜNG DẪN:\n" + filePath + "\nChi tiết lỗi thực sự: " + e.getMessage(), e);
        }
    }
}