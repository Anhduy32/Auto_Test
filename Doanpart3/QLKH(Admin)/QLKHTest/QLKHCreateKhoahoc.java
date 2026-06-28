package QLKHTest;

import QLKHmodels.QLKHAddCourse; 
import QLKHpages.AdminLoginPage;
import QLKHpages.QLKHAddCoursePage;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class QLKHCreateKhoahoc {

    private static WebDriver driver;
    private static String baseUrl = "https://elearning.plt.pro.vn/dang-nhap?redirect=%2Fquan-tri-vien%2Ftrang-chu";
    private static String jsonPath = "D:\\KTTD\\Doanpart3\\course_data.json";

    public static void main(String[] args) {
        List<QLKHAddCourse> dataList = loadCourseDataFromJson(jsonPath);
        
        if (dataList.isEmpty()) {
            System.err.println("❌ Không tìm thấy dữ liệu trong file JSON!");
            return;
        }

        System.setProperty("webdriver.chrome.driver", "C:\\chromedriver.exe");
        
        for (QLKHAddCourse data : dataList) {
            System.out.println("\n🚀 Bắt đầu test: " + data.getCourseName());
            
            try {
                driver = new ChromeDriver();
                driver.manage().window().maximize();
                driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);

                AdminLoginPage loginPage = new AdminLoginPage(driver);
                loginPage.login(baseUrl, "test.pltsolutions@gmail.com", "plt@intern_051224");

                runTestFlow(data);

                System.out.println("✅ Hoàn thành lượt test cho: " + data.getCourseName());
            } catch (Exception e) {
                System.err.println("❌ Thất bại [" + data.getCourseName() + "]: " + e.getMessage());
            } finally {
                try {
                    if (driver != null) {
                        // Dùng close() để tránh lỗi InaccessibleObjectException của Java 21 với Selenium cũ
                        driver.close(); 
                    }
                } catch (Exception ex) {
                    System.out.println("⚠️ Lưu ý: Browser đã đóng hoặc gặp xung đột phiên bản Java.");
                }
            }
        }
    }

    private static void runTestFlow(QLKHAddCourse data) throws Exception {
        QLKHAddCoursePage coursePage = new QLKHAddCoursePage(driver);

        // 1. Điều hướng và mở form
        coursePage.navigateToCoursePage();
        coursePage.openCreateForm();

        // 2. Xử lý đường dẫn ảnh (Dùng thư mục pic để đồng nhất)
        File imageFile = new File("D:\\KTTD\\Doanpart3\\" + data.getImageFile());
        if (!imageFile.exists()) {
            throw new Exception("Không tìm thấy file ảnh tại: " + imageFile.getAbsolutePath());
        }

        String absoluteImagePath = imageFile.getAbsolutePath();
        System.out.println("📸 Đang đính kèm ảnh: " + absoluteImagePath);
        
        // 3. Nhập liệu khóa học
        coursePage.enterCourseInfo(data.getCourseName(), data.getCourseDescription(), absoluteImagePath);

        // 4. KIỂM TRA THÔNG BÁO TỪ POPUP (Xử lý cả thành công và thất bại)
        String actualMsg = coursePage.getSuccessMessage();
        
        if (actualMsg.contains(data.getExpectedMessage())) {
            System.out.println("✔️ Kết quả: Khớp mong đợi (Thành công).");
            coursePage.clickOkOnPopup();
        } 
        else if (actualMsg.contains("không thành công") || actualMsg.contains("MSG_ERROR")) {
            // Trường hợp lỗi như trong ảnh của bạn
            System.err.println("❌ Lỗi hệ thống: " + actualMsg);
            
            // Bấm OK để đóng popup lỗi
            coursePage.clickOkOnPopup();
            
            // Quay về trang danh sách để làm sạch môi trường cho lần test tiếp theo
            System.out.println("🔄 Đang quay lại trang Quản lý khóa học...");
            coursePage.navigateToCoursePage();
        } 
        else {
            System.err.println("⚠️ Thông báo lạ: [" + actualMsg + "]");
            coursePage.clickOkOnPopup();
        }
    }

    private static List<QLKHAddCourse> loadCourseDataFromJson(String filePath) {
        List<QLKHAddCourse> list = new ArrayList<>();
        JSONParser parser = new JSONParser();
        try (FileReader reader = new FileReader(filePath)) {
            JSONArray arr = (JSONArray) parser.parse(reader);
            for (Object o : arr) {
                JSONObject obj = (JSONObject) o;
                QLKHAddCourse cd = new QLKHAddCourse();
                cd.setCourseName((String) obj.get("courseName"));
                cd.setCourseDescription((String) obj.get("courseDescription"));
                cd.setImageFile((String) obj.get("imageFile"));
                cd.setExpectedMessage((String) obj.get("expectedMessage"));
                list.add(cd);
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi đọc JSON tại " + filePath + ": " + e.getMessage());
        }
        return list;
    }
}