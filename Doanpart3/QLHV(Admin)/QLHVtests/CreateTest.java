package QLHVtests;

import org.testng.Assert;
import org.testng.annotations.Test;
import QLHVmodels.StudentData;
import QLHVpages.StudentPage;
import QLHVutils.JsonUtils;
import java.util.List;

public class CreateTest extends BaseTest {
    
    @Test
    public void testAddAllStudentsFromJSON() {
        System.out.println("\n--- BẮT ĐẦU TEST: THÊM HỌC VIÊN ---");
        
        // Đường dẫn tuyệt đối đến file JSON của bạn
        String path = "D:\\KTTD\\Doanpart3\\data_students.json";
        List<StudentData> listSV = JsonUtils.getStudentData(path);
        
        StudentPage studentPage = new StudentPage(driver);
        studentPage.goToStudentMenu();

        for (StudentData sv : listSV) {
            String fixedCode = sv.getStudentId(); 
            String email = sv.getEmailPrefix() + "_" + fixedCode.toLowerCase() + "@gmail.com";

            System.out.println("\n🔍 Kiểm tra học viên: " + sv.getFullName() + " [" + fixedCode + "]");

            // --- BƯỚC 1: KIỂM TRA TRÙNG LẶP ---
            studentPage.searchStudent(fixedCode);
            if (studentPage.isStudentDisplayed(fixedCode)) {
                System.out.println("   ⏩ THÔNG BÁO: Đã thêm vào rồi. Skip sang người tiếp theo!");
                continue; 
            }

            // --- BƯỚC 2: THÊM MỚI NẾU CHƯA CÓ ---
            studentPage.openCreateForm();
            studentPage.fillStudentForm(
                sv.getFullName(), 
                fixedCode, 
                email, 
                sv.getPhone(), 
                sv.getDob(), 
                sv.getAddress(), 
                sv.getSex() // Truyền giới tính từ JSON
            );
            
            // --- BƯỚC 3: XÁC NHẬN ---
            studentPage.searchStudent(fixedCode);
            boolean isDisplayed = studentPage.isStudentDisplayed(fixedCode);
            Assert.assertTrue(isDisplayed, "FAIL: Không tìm thấy mã " + fixedCode + " sau khi thêm!");

            String actualData = studentPage.getFirstRowData();
            if (actualData.contains(sv.getFullName()) && actualData.contains(sv.getSex())) {
                System.out.println("   ==> PASS: Thêm mới thành công giới tính " + sv.getSex());
            } else {
                Assert.fail("FAIL: Dữ liệu hiển thị không khớp!");
            }
        }
        System.out.println("\n🎉 HOÀN TẤT QUY TRÌNH!");
    }
}