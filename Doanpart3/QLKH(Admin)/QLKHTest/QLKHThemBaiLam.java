package QLKHTest;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;
import QLKHmodels.*;
import QLKHpages.*;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class QLKHThemBaiLam {

    private WebDriver driver;
    private String baseUrl = "https://elearning.plt.pro.vn/dang-nhap?redirect=%2Fquan-tri-vien%2Ftrang-chu";
    private String lessonJsonPath = "D:\\KTTD\\Doanpart3\\data_Lessons.json";
    private QLKHCoursePage course;

    @BeforeClass
    public void setUp() {
        System.setProperty("webdriver.http.factory", "jdk-http-client");
        System.setProperty("webdriver.chrome.driver", "C:\\chromedriver.exe");
        
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);

        // 1. LOGIN
        AdminLoginPage loginPage = new AdminLoginPage(driver);
        loginPage.login(baseUrl, "test.pltsolutions@gmail.com", "plt@intern_051224");

        // 2. KIỂM TRA ĐIỀU KIỆN & VÀO KHÓA HỌC
        QLKHDashboardPage dashboard = new QLKHDashboardPage(driver);
        String tenNhomCanTim = "Nhom02"; 
        boolean tonTaiNhom = dashboard.kiemTraTonTaiNhomKhoaHoc(tenNhomCanTim);
        
        Assert.assertTrue(tonTaiNhom, "❌ FAIL NGHIÊM TRỌNG: Không tìm thấy nhóm khóa học [" + tenNhomCanTim + "] trên hệ thống.");
        
        dashboard.goToCourseContent(tenNhomCanTim);
        course = new QLKHCoursePage(driver);
    }

    @Test
    public void testThemVaKiemTraNoiDungKhoaHoc() throws InterruptedException {
        System.out.println("\n--- 🚀 BẮT ĐẦU TEST: THÊM & KIỂM TRA KHÓA HỌC ---");
        
        List<QLKHChapterData> chapters = loadData(lessonJsonPath);
        Assert.assertFalse(chapters.isEmpty(), "❌ FAIL: Không đọc được dữ liệu từ file JSON!");

        // ==========================================
        // PHASE 1: NHẬP TOÀN BỘ DỮ LIỆU VÀO HỆ THỐNG
        // ==========================================
        System.out.println("\n[PHASE 1] ĐANG NHẬP DỮ LIỆU TỪ JSON VÀO HỆ THỐNG...");
        for (int i = 0; i < chapters.size(); i++) {
            QLKHChapterData ch = chapters.get(i);
            System.out.println("📦 Đang thêm Chương: " + ch.title);
            course.clickAddChapter();
            course.fillChapterInfo(ch.title, ch.desc);
            
            for (int j = 0; j < ch.lessons.size(); j++) {
                QLKHLessonData lesson = ch.lessons.get(j);
                System.out.println("   📄 Đang thêm Bài học: " + lesson.title);
                course.addLesson(lesson.title, lesson.desc);
            }
            Thread.sleep(500); // Tạm dừng nhẹ để ổn định UI trước khi sang chương mới
        }

        // ==========================================
        // PHASE 2: KIỂM TRA LẠI DỮ LIỆU ĐÃ NHẬP
        // ==========================================
        System.out.println("\n[PHASE 2] ĐANG KIỂM TRA LẠI DỮ LIỆU ĐÃ HIỂN THỊ...");
        int passCount = 0;
        int failCount = 0;

        for (int i = 0; i < chapters.size(); i++) {
            QLKHChapterData ch = chapters.get(i);
            System.out.println("\n🔍 Đang kiểm tra Chương: " + ch.title);
            
            if (course.kiemTraDuLieuChuong(i, ch.title, ch.desc)) {
                System.out.println("   ✅ PASS: Tên Chương khớp.");
                passCount++;
            } else {
                System.err.println("   ❌ FAIL: Sai tên Chương! (Mong đợi: " + ch.title + ")");
                failCount++;
            }
            
            for (int j = 0; j < ch.lessons.size(); j++) {
                QLKHLessonData lesson = ch.lessons.get(j);
                if (course.kiemTraDuLieuBaiHoc(i, j, lesson.title, lesson.desc)) {
                    System.out.println("      ✅ PASS: Tên Bài học khớp.");
                    passCount++;
                } else {
                    System.err.println("      ❌ FAIL: Sai tên Bài học! (Mong đợi: " + lesson.title + ")");
                    failCount++;
                }
            }
        }
        
        // Lưu lại dữ liệu lên server sau khi đã verify xong
        System.out.println("\n💾 Đang bấm lưu dữ liệu...");
        course.save();
        
        System.out.println("\n📊 TỔNG KẾT TEST CASE:");
        System.out.println("✔️ Số lượng PASS: " + passCount);
        System.out.println("✖️ Số lượng FAIL: " + failCount);
        
        Assert.assertEquals(failCount, 0, "⚠️ CÓ TEST CASE FAIL. Vui lòng kiểm tra lại hệ thống!");
        System.out.println("🎉 TẤT CẢ TEST CASE ĐỀU PASS. Cập nhật thành công!");
    }

    @AfterClass
    public void tearDown() {
        System.out.println("\n🚪 Đóng trình duyệt...");
        if (driver != null) {
            try { driver.quit(); } catch (Exception e) {}
        }
    }

    // =========================================================
    // Hàm đọc JSON
    // =========================================================
    public static List<QLKHChapterData> loadData(String jsonPath) {
        List<QLKHChapterData> list = new ArrayList<>();
        JSONParser parser = new JSONParser();
        try (FileReader reader = new FileReader(jsonPath)) {
            JSONArray arr = (JSONArray) parser.parse(reader);
            for (Object o : arr) {
                JSONObject obj = (JSONObject) o;
                QLKHChapterData ch = new QLKHChapterData();
                ch.title = (String) obj.get("chapterTitle");
                ch.desc = (String) obj.get("chapterDesc");
                ch.lessons = new ArrayList<>();
                JSONArray lessonsArr = (JSONArray) obj.get("lessons");
                if (lessonsArr != null) {
                    for (Object l : lessonsArr) {
                        JSONObject lObj = (JSONObject) l;
                        QLKHLessonData ld = new QLKHLessonData();
                        ld.title = (String) lObj.get("title");
                        ld.desc = (String) lObj.get("desc");
                        ch.lessons.add(ld);
                    }
                }
                list.add(ch);
            }
        } catch (Exception e) {
            System.out.println("Lỗi đọc JSON Lesson: " + e.getMessage());
        }
        return list;
    }
}