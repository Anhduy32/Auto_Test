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

public class UpdateTest extends BaseTest {

    @Test(description = "Đối chiếu và Cập nhật dữ liệu thông minh từ JSON")
    public void testSmartUpdateAllStudents() {
        System.out.println("\n--- BẮT ĐẦU TEST: KIỂM TRA & ĐỒNG BỘ DỮ LIỆU ---");
        
        StudentPage studentPage = new StudentPage(driver);
        studentPage.goToStudentMenu();

        String path = "D:\\KTTD\\Doanpart3\\data_students.json";
        List<StudentData> listSV = JsonUtils.getStudentData(path);
        Assert.assertFalse(listSV.isEmpty(), "LỖI: Không đọc được dữ liệu từ file JSON!");

        System.out.println(">>> Tổng số SV cần quét: " + listSV.size());

        for (int i = 0; i < listSV.size(); i++) {
            StudentData sv = listSV.get(i);
            String code = sv.getStudentId(); 
            String expectedEmail = sv.getEmailPrefix() + "_" + code.toLowerCase() + "@gmail.com";

            try {
                System.out.println("\nĐang xử lý người " + (i + 1) + ": " + code + " - " + sv.getFullName());
                
                // Gọi hàm Smart Update (Tự quét form, sai chỗ nào sửa chỗ đó)
                studentPage.smartUpdateStudent(sv, expectedEmail);
                
            } catch (Exception e) {
                System.err.println("❌ Lỗi hệ thống tại mã " + code + ". Đang reset lại luồng...");
                
                try {
                    JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
                    WebElement menu = driver.findElement(By.xpath("//div[contains(text(),'Quản lý học viên')]"));
                    jsExecutor.executeScript("arguments[0].click();", menu);
                    Thread.sleep(2000);
                } catch (Exception ex) {
                    driver.navigate().refresh();
                    try { Thread.sleep(2000); } catch (InterruptedException ie) {}
                }
            }
        }
        System.out.println("\n>>> HOÀN TẤT QUÁ TRÌNH KIỂM TRA ĐỒNG BỘ.");
    }
}