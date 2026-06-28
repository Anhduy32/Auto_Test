package QLHVtests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;
import QLHVmodels.StudentData;
import QLHVpages.StudentPage;
import QLHVutils.JsonUtils;
import java.util.List;

public class DeleteTest extends BaseTest {

    @Test(description = "Xóa chậm học viên từ JSON - Chế độ quan sát 5-10s")
    public void testDeleteAllStudentsFromJSON() {
        System.out.println("\n--- BẮT ĐẦU TEST: XÓA HỌC VIÊN (CHẾ ĐỘ QUAN SÁT) ---");

        StudentPage studentPage = new StudentPage(driver);
        studentPage.goToStudentMenu();

        // 1. Đọc dữ liệu từ file JSON (Nhớ kiểm tra đúng đường dẫn này)
        String path = "D:\\KTTD\\Doanpart3\\data_students.json";
        List<StudentData> listSV = JsonUtils.getStudentData(path);

        Assert.assertFalse(listSV.isEmpty(), "LỖI: File JSON không có dữ liệu!");

        // 2. Vòng lặp xóa từng người trong JSON
        for (int i = 0; i < listSV.size(); i++) {
            StudentData sv = listSV.get(i);
            String currentId = sv.getStudentId(); // Lấy đúng studentId (SV000001, SV000002...)
            
            System.out.println("\n[" + (i + 1) + "/" + listSV.size() + "] Đang xử lý: " + sv.getFullName());

            try {
                // Bước A: Tìm kiếm
                studentPage.searchStudent(currentId);
                Thread.sleep(2000); 

                if (studentPage.isStudentDisplayed(currentId)) {
                    // Bước B: KHOANH ĐỎ dòng sắp xóa (Làm màu demo đồ án)
                    WebElement row = driver.findElement(By.xpath("//tbody/tr[1]"));
                    ((JavascriptExecutor) driver).executeScript("arguments[0].style.border='3px solid red'", row);
                    
                    System.out.println("   => Đã thấy đối tượng. Đợi 2 giây để quan sát...");
                    Thread.sleep(2000); // Dừng lại cho người xem kịp nhìn

                    // Bước C: Thực hiện hành động xóa
                    System.out.println("   => Tiến hành nhấn nút xóa và xác nhận...");
                    studentPage.deleteStudent(currentId);
                    
                    // Bước D: Kiểm tra lại (Search mã đó, không thấy là PASS)
                    Thread.sleep(1500);
                    studentPage.searchStudent(currentId);
                    if (!studentPage.isStudentDisplayed(currentId)) {
                        System.out.println("   ✅ PASS: Đã xóa thành công mã " + currentId);
                    } else {
                        Assert.fail("❌ FAIL: Học viên vẫn còn tồn tại sau khi xóa!");
                    }
                } else {
                    System.out.println("   ⏩ SKIP: Mã " + currentId + " không tồn tại trên hệ thống.");
                }

                Thread.sleep(2000); // Nghỉ một chút trước khi sang người tiếp theo

            } catch (Exception e) {
                System.err.println("❌ Lỗi hệ thống khi xử lý mã " + currentId + ": " + e.getMessage());
                // Tự cứu: Refresh nếu bị kẹt
                driver.navigate().refresh();
                try { Thread.sleep(3000); } catch (InterruptedException ie) {}
                studentPage.goToStudentMenu();
            }
        }
        System.out.println("\n🎉 HOÀN TẤT DỌN DẸP DỮ LIỆU HỌC VIÊN!");
    }
}