package UserPages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class CoursePage extends UserPage {
    private WebDriverWait wait;

    public CoursePage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, 10);
    }

    // --- Locators ---

    @FindBy(xpath = "//a[contains(@href,'khoa-hoc')]")
    private WebElement menuKhoaHoc;

    @FindBy(xpath = "//div[contains(text(),'Kiểm thử phần mềm 1')] | //span[contains(text(),'Kiểm thử phần mềm 1')]")
    private WebElement monHoc;

    // Lấy button chứa text "CHƯƠNG 2"
    @FindBy(xpath = "//button[contains(.,'CHƯƠNG 2')]")
    private WebElement chuong2;

    // Lấy bài số 1 bên trong chương
    @FindBy(xpath = "//button[contains(.,'Bài số 1')] | //div[contains(text(),'Bài số 1')]")
    private WebElement bai1;

    @FindBy(xpath = "//div[contains(text(),'Diễn đàn')]")
    private WebElement dienDan;

    @FindBy(xpath = "//div[contains(text(),'Video')]")
    private WebElement video;

    @FindBy(xpath = "//span[contains(text(),'Tham gia')]")
    private WebElement thamGia;

    // --- Actions ---

    // 1. Vào môn học
    public void openContent() {
        wait.until(ExpectedConditions.elementToBeClickable(menuKhoaHoc)).click();
        wait.until(ExpectedConditions.elementToBeClickable(monHoc)).click();
    }

    // 2. Click Chương 2 và trả về text để check
    public String getChuong2TextAndClick() {
        WebElement el = wait.until(ExpectedConditions.visibilityOf(chuong2));
        String text = el.getText().trim();
        el.click(); 
        return text;
    }

    // 3. Click Bài 1 và trả về text để check
    public String getBai1TextAndClick() {
        WebElement el = wait.until(ExpectedConditions.visibilityOf(bai1));
        String text = el.getText().trim();
        el.click();
        return text;
    }

    // 4. Các thao tác phụ trợ
    public void openForumAndVideo() {
        wait.until(ExpectedConditions.elementToBeClickable(dienDan)).click();
        wait.until(ExpectedConditions.elementToBeClickable(video)).click();
        wait.until(ExpectedConditions.elementToBeClickable(thamGia)).click();

        // Quay lại trang trước đó
        driver.navigate().back();
        driver.navigate().back();
    }
}