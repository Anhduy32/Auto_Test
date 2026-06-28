package QLKHpages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class QLKHAddCoursePage extends DriverBasePage {

	// 1. Nhóm Locators Điều hướng & Danh sách
    private By menuCourseManagement = By.xpath("/html/body/div/div/div/nav/div[1]/div[2]/a[3]"); 
    private By btnAddNew = By.xpath("/html/body/div/div/div/main/div/div/div/div[1]/header/div/a");
    private By inputSearch = By.xpath("/html/body/div/div/div/main/div/div/div/div[1]/header/div/div[3]/div/div/div[1]/input"); 
    private By firstRowName = By.xpath("//table/tbody/tr[1]/td[2]"); 

    // 2. Nhóm Locators Form Thêm Mới (Dùng Full XPath Duy cung cấp)
    private By inputCourseName = By.xpath("/html/body/div/div/div/main/div/div/div/div/form/div/div[2]/div/div[2]/div[2]/div/div[1]/div[1]/input"); 
    private By inputCourseDesc = By.xpath("/html/body/div/div/div/main/div/div/div/div/form/div/div[2]/div/div[2]/div[3]/div/div[1]/div[1]/textarea"); 
    private By btnSave = By.xpath("/html/body/div/div/div/main/div/div/div/div/form/header/div/button"); 
    private By inputFileUpload = By.xpath("//input[@type='file']"); 
    
    // 3. Nhóm Locators Thông báo & Popup SweetAlert2
    private By msgSuccess = By.className("alert-success"); 
    private By popupMessage = By.id("swal2-html-container"); // Lấy text trực tiếp trên popup nếu cần
    private By btnOkPopup = By.cssSelector("button.swal2-confirm"); // Đặc trị nút OK trong ảnh của Duy

    public QLKHAddCoursePage(WebDriver driver) {
        super(driver);
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { e.printStackTrace(); }
    }

    // --- CÁC HÀM ĐIỀU HƯỚNG ---

    public void navigateToCoursePage() {
        WebDriverWait wait = new WebDriverWait(driver, 10);
        try {
            WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(menuCourseManagement));
            menu.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(menuCourseManagement));
        }
        sleep(1500);
    }

    public void openCreateForm() {
        WebDriverWait wait = new WebDriverWait(driver, 10);
        try {
            WebElement btnAdd = wait.until(ExpectedConditions.elementToBeClickable(btnAddNew));
            btnAdd.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(btnAddNew));
        }
        sleep(2000);
    }

    // --- CÁC HÀM THAO TÁC FORM ---

    public void enterCourseInfo(String name, String description, String absoluteImagePath) {
        WebDriverWait wait = new WebDriverWait(driver, 10);
        
        // Nhập Tên: Click trước khi nhập để tránh lỗi Interactable
        WebElement nameEl = wait.until(ExpectedConditions.visibilityOfElementLocated(inputCourseName));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", nameEl);
        nameEl.clear();
        nameEl.sendKeys(name);
        
        // Nhập mô tả
        WebElement descEl = driver.findElement(inputCourseDesc);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", descEl);
        descEl.clear();
        descEl.sendKeys(description);
        
        // Upload ảnh (Sử dụng sendKeys trực tiếp vào input type='file')
        if (absoluteImagePath != null && !absoluteImagePath.isEmpty()) {
            System.out.println("📸 Đang đính kèm ảnh: " + absoluteImagePath);
            driver.findElement(inputFileUpload).sendKeys(absoluteImagePath);
            sleep(2000); 
        }
        
        // Lưu
        driver.findElement(btnSave).click();
        sleep(2000); 
    }

    // --- CÁC HÀM KIỂM TRA & TÌM KIẾM ---

    public String getSuccessMessage() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, 5);
            if (driver.findElements(msgSuccess).size() > 0) {
                return driver.findElement(msgSuccess).getText();
            }
            return wait.until(ExpectedConditions.visibilityOfElementLocated(popupMessage)).getText();
        } catch (Exception e) {
            return "KHÔNG_XÁC_ĐỊNH_THÔNG_BÁO";
        }
    }

    public void searchCourse(String name) {
        WebDriverWait wait = new WebDriverWait(driver, 10);
        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(inputSearch));
        searchBox.clear();
        searchBox.sendKeys(name);
        searchBox.sendKeys(Keys.ENTER); // Thêm Enter để kích hoạt tìm kiếm
        sleep(2000); 
    }

    public String getFirstCourseName() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, 5);
            return wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowName)).getText();
        } catch (Exception e) {
            return "BẢNG_TRỐNG";
        }
    }

    public void clickOkOnPopup() {
        WebDriverWait wait = new WebDriverWait(driver, 10);
        try {
            WebElement btnOk = wait.until(ExpectedConditions.elementToBeClickable(btnOkPopup));
            sleep(500); // Đợi popup ổn định
            btnOk.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(btnOkPopup));
        }
        sleep(1500); 
    }
}