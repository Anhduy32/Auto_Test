package QLKHpages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class QLKHDashboardPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // --- Locators cơ bản để vào khóa học ---
    @FindBy(xpath = "//a[contains(@href, 'quan-tri-vien/khoa-hoc')]")
    private WebElement menuCourseBtn;

    @FindBy(xpath = "//div[contains(text(),'Nội dung môn học')]")
    private WebElement editTabBtn;

    public QLKHDashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, 15);
        PageFactory.initElements(driver, this);
    }

 // =========================================================
    // HÀM 1: KIỂM TRA ĐIỀU KIỆN (Có tồn tại khóa học không?)
    // =========================================================
    public boolean kiemTraTonTaiNhomKhoaHoc(String tenNhom) {
        try {
            // Bước bắt buộc: Phải click vào menu Quản lý khóa học để mở danh sách ra trước
            wait.until(ExpectedConditions.elementToBeClickable(menuCourseBtn)).click();
            Thread.sleep(1000); // Chờ 1 giây để danh sách load lên

            // Đặt thời gian chờ ngắn (3s) để tìm tên nhóm. Không thấy là báo FAILED luôn
            WebDriverWait shortWait = new WebDriverWait(driver, 3);
            
            // Tìm chính xác thẻ chứa tên nhóm (Dùng normalize-space() giống cách bạn viết rất chuẩn)
            String xpathNhom = "//a[normalize-space()='" + tenNhom + "']"; 
            
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpathNhom)));
            return true; // Có tồn tại
        } catch (Exception e) {
            return false; // Không tồn tại
        }
    }

    // =========================================================
    // HÀM 2: VÀO THẲNG KHÓA HỌC ĐỂ EDIT (Chạy sau khi đã Pass kiểm tra)
    // =========================================================
    public void goToCourseContent(String tenNhom) {
        // Vì ở hàm kiemTraTonTai... robot đã click mở menu rồi, nên ở đây ta tìm và click tên nhóm luôn
        String xpathNhom = "//a[normalize-space()='" + tenNhom + "']";
        WebElement specificCourseLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpathNhom)));
        
        // Dùng JS Click cho an toàn (phòng trường hợp tên nhóm bị trượt xuống dưới màn hình)
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", specificCourseLink);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", specificCourseLink);

        // Click vào tab "NỘI DUNG MÔN HỌC"
        wait.until(ExpectedConditions.elementToBeClickable(editTabBtn)).click();
    }
}