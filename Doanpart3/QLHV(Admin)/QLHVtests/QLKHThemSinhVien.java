package QLHVtests;

import QLHVmodels.CourseData;
import QLHVmodels.StudentData; 
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import QLHVpages.CoursePage;
import QLHVutils.JsonUtils;
import java.util.ArrayList;
import java.util.List;

public class QLKHThemSinhVien extends BaseTest {

    private List<StudentData> listStudents = new ArrayList<>();

    @BeforeClass
    public void setUpData() {
        try {
            // Đọc toàn bộ danh sách học viên từ JSON
            String path = "D:\\KTTD\\Doanpart3\\data_students.json";
            listStudents = JsonUtils.getStudentData(path);
            System.out.println("📂 [SETUP] Đã tải " + listStudents.size() + " học viên để sẵn sàng gán vào môn học.");
        } catch (Exception e) {
            Assert.fail("⚠️ Không thể đọc file JSON dữ liệu học viên!");
        }
    }

    @DataProvider(name = "courseDataFromJson")
    public Object[][] getCourseData() {
        return JsonUtils.getJsonData("D:\\KTTD\\Doanpart3\\course_data.json", CourseData.class);
    }

    @Test(dataProvider = "courseDataFromJson", description = "Duyệt hết danh sách JSON để gán vào môn học")
    public void testAssignAllStudentsToCourse(CourseData data) throws Exception {
        
        CoursePage coursePage = new CoursePage(driver);
        System.out.println("\n========= BẮT ĐẦU XỬ LÝ MÔN HỌC: " + data.getCourseName().toUpperCase() + " =========");
        
        driver.get("https://elearning.plt.pro.vn/quan-tri-vien/trang-chu");
        Thread.sleep(2000);

        try {
            coursePage.navigateToCoursePage();
            coursePage.searchCourse(data.getCourseName()); 
            coursePage.openCourseDetail(); 

            // VÒNG LẶP XỬ LÝ TOÀN BỘ DANH SÁCH MÃ TRONG JSON
            for (StudentData sv : listStudents) {
                String maSV = sv.getStudentId();
                String email = sv.getEmailPrefix() + "_" + maSV.toLowerCase() + "@gmail.com";
                
                System.out.println("\n👉 Đang gán: " + sv.getFullName() + " [" + maSV + "]");

                try {
                    // --- BƯỚC 1: THỬ BẰNG MÃ SINH VIÊN ---
                    System.out.println("   [P1] Thử với Mã SV...");
                    coursePage.assignStudentToCourse(maSV);
                    
                    String msg = coursePage.getSuccessMessage();
                    coursePage.clickOkOnPopup();

                    if (msg.toLowerCase().contains("không thành công") || msg.toLowerCase().contains("lỗi")) {
                        throw new Exception("Mã SV không khả dụng.");
                    }
                    System.out.println("   ✅ Thành công bằng Mã SV.");

                } catch (Exception e1) {
                    // --- BƯỚC 2: THỬ DỰ PHÒNG BẰNG EMAIL ---
                    System.out.println("   ⚠️ Thử Mã SV thất bại. Đang thử bằng Email: " + email);
                    
                    try {
                        // Refresh nhẹ form hoặc thao tác lại để nhập Email
                        driver.navigate().refresh(); 
                        Thread.sleep(2000);
                        coursePage.assignStudentToCourse(email);
                        
                        String msg = coursePage.getSuccessMessage();
                        coursePage.clickOkOnPopup();

                        if (msg.toLowerCase().contains("không thành công") || msg.toLowerCase().contains("lỗi")) {
                            throw new Exception("Email cũng không khả dụng.");
                        }
                        System.out.println("   ✅ Thành công bằng Email.");

                    } catch (Exception e2) {
                        // --- BƯỚC 3: SKIP (BỎ QUA) ĐỂ SANG MÃ TIẾP THEO ---
                        System.err.println("   ❌ THẤT BẠI: Học viên " + maSV + " không thể thêm vào lớp này.");
                        System.out.println("   ⏩ SKIP... Chuyển sang mã tiếp theo trong JSON.");
                        
                        // Quay lại trang chi tiết để đảm bảo form sạch cho người sau
                        driver.navigate().refresh();
                        Thread.sleep(2000);
                        
                        continue; // QUAN TRỌNG: Nhảy thẳng sang học viên kế tiếp trong vòng lặp 'for'
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Lỗi nghiêm trọng khi truy cập môn học: " + e.getMessage());
        }
        
        System.out.println("\n========= HOÀN TẤT MÔN HỌC: " + data.getCourseName() + " =========");
    }
}