package QLHVTestCase;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert; 
import QLHVtests.BaseTest; 
import QLHVmodels.StudentData;
import QLHVpages.StudentPage;
import QLHVutils.JsonUtils;
import java.util.List;

public class TestCase extends BaseTest {

    @Test
    public void testSearchAndVerifyAllStudents() {
        // Khởi tạo SoftAssert để gom lỗi lại cuối cùng mới báo
        SoftAssert softAssert = new SoftAssert();

        // 1. CHỈ LẤY DANH SÁCH TỪ JSON (Không cần đọc file TXT nữa vì JSON đã có sẵn studentId)
        String path = "D:\\KTTD\\Doanpart3\\data_students.json";
        List<StudentData> listSV = JsonUtils.getStudentData(path);
        
        Assert.assertFalse(listSV.isEmpty(), "LỖI: File JSON đang trống hoặc không đọc được!");

        StudentPage studentPage = new StudentPage(driver);
        studentPage.goToStudentMenu();

        // ========================================================
        // VÒNG LẶP KIỂM TRA TẤT CẢ HỌC VIÊN
        // ========================================================
        for (int i = 0; i < listSV.size(); i++) {
            StudentData expectedStudent = listSV.get(i);
            String currentCode = expectedStudent.getStudentId(); // Lấy trực tiếp mã từ JSON
            
            // Xử lý chuỗi Email cho khớp với lúc Create
            String expectedEmail = expectedStudent.getEmailPrefix() + "_" + currentCode.toLowerCase() + "@gmail.com";

            System.out.println(">>> Đang kiểm tra: " + currentCode + " (" + expectedStudent.getFullName() + ")");

            try {
                // Tìm kiếm mã sinh viên
                studentPage.searchStudent(currentCode);
                
                // Kiểm tra sự tồn tại trên bảng
                if (!studentPage.isStudentDisplayed(currentCode)) {
                    softAssert.fail("❌ LỖI: Không tìm thấy học viên có mã [" + currentCode + "] trên bảng!");
                    System.out.println("    -> Bỏ qua người này do không thấy trên UI.");
                    continue; 
                }

                // ========================================================
                // LẤY DỮ LIỆU THỰC TẾ TỪ UI 
                // ========================================================
                String actualCode    = studentPage.getFirstRowColumnData(1); 
                String actualHoDem   = studentPage.getFirstRowColumnData(2); 
                String actualTen     = studentPage.getFirstRowColumnData(3); 
                String actualPhone   = studentPage.getFirstRowColumnData(4); 
                String actualEmail   = studentPage.getFirstRowColumnData(5); 
                
                // THÊM: Lấy dữ liệu Giới Tính (Lưu ý: Bạn tự chỉnh số 6 thành cột chứa Giới tính trên Web của bạn nhé)
                String actualSex     = studentPage.getFirstRowColumnData(6); 
                
                String actualAddress = studentPage.getFirstRowColumnData(8); 

                String actualName = (actualHoDem + " " + actualTen).trim();

                // ========================================================
                // SO SÁNH DỮ LIỆU
                // ========================================================
                
                // 1. Kiểm tra Mã SV
                if (!actualCode.equals(currentCode)) {
                    softAssert.fail("Mã SV [" + currentCode + "] -> Thực tế: [" + actualCode + "] | Mong đợi: [" + currentCode + "]");
                } else {
                    System.out.println("    [OK] Mã SV khớp.");
                }
                
                // 2. Kiểm tra Họ Tên
                if (!actualName.equals(expectedStudent.getFullName())) {
                    softAssert.fail("Tên của [" + currentCode + "] -> Thực tế: [" + actualName + "] | Mong đợi: [" + expectedStudent.getFullName() + "]");
                } else {
                    System.out.println("    [OK] Tên khớp.");
                }
                
                // 3. Kiểm tra Email
                if (!actualEmail.equals(expectedEmail)) {
                    softAssert.fail("Email của [" + currentCode + "] -> Thực tế: [" + actualEmail + "] | Mong đợi: [" + expectedEmail + "]");
                } else {
                    System.out.println("    [OK] Email khớp.");
                }
                
                // 4. Kiểm tra Số điện thoại
                if (!actualPhone.equals(expectedStudent.getPhone())) {
                    softAssert.fail("SĐT của [" + currentCode + "] -> Thực tế: [" + actualPhone + "] | Mong đợi: [" + expectedStudent.getPhone() + "]");
                } else {
                    System.out.println("    [OK] SĐT khớp.");
                }

                // 5. Kiểm tra Giới Tính (THÊM MỚI)
                if (!actualSex.equals(expectedStudent.getSex())) {
                    softAssert.fail("Giới tính của [" + currentCode + "] -> Thực tế: [" + actualSex + "] | Mong đợi: [" + expectedStudent.getSex() + "]");
                } else {
                    System.out.println("    [OK] Giới tính khớp.");
                }
                
                // 6. Kiểm tra Địa chỉ
                if (!actualAddress.equals(expectedStudent.getAddress())) {
                    softAssert.fail("Địa chỉ của [" + currentCode + "] -> Thực tế: [" + actualAddress + "] | Mong đợi: [" + expectedStudent.getAddress() + "]");
                } else {
                    System.out.println("    [OK] Địa chỉ khớp.");
                }
                
            } catch (Exception e) {
                softAssert.fail("❌ Lỗi hệ thống khi thao tác với mã " + currentCode + ": " + e.getMessage());
                System.out.println("    -> Gặp lỗi ngoại lệ, chuyển sang người tiếp theo.");
            }
            
            System.out.println("---------------------------------------------------");
        }

        System.out.println("ĐÃ QUÉT XONG TOÀN BỘ DANH SÁCH! Đang tổng hợp lỗi...");

        // Chốt kết quả cuối cùng
        softAssert.assertAll();
        
        System.out.println("=> KẾT LUẬN: Test Case hoàn thành.");
    }
}