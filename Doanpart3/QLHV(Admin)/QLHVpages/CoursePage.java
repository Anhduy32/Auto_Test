package QLHVpages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CoursePage extends BasePage {

    // Nhóm Locators Điều hướng & Danh sách
    private By menuCourseManagement = By.xpath("/html/body/div/div/div/nav/div[1]/div[2]/a[3]"); 
    private By btnAddNew = By.xpath("/html/body/div/div/div/main/div/div/div/div[1]/header/div/a");
    private By inputSearch = By.xpath("/html/body/div/div/div/main/div/div/div/div[1]/header/div/div[3]/div/div/div[1]/input"); 
    private By firstRowName = By.xpath("//table/tbody/tr[1]/td[2]"); 

    // Nhóm Locators Form Thêm Mới
    private By inputCourseName = By.xpath("/html/body/div/div/div/main/div/div/div/div/form/div/div[2]/div/div[2]/div[2]/div/div[1]/div[1]/input"); 
    private By inputCourseDesc = By.xpath("/html/body/div/div/div/main/div/div/div/div/form/div/div[2]/div/div[2]/div[3]/div/div[1]/div[1]/textarea"); 
    private By btnSave = By.xpath("/html/body/div/div/div/main/div/div/div/div/form/header/div/button"); 
    private By inputFileUpload = By.xpath("//input[@type='file']"); 
    
    // Nhóm Locators Thông báo 
    private By msgSuccess = By.className("alert-success"); 
    private By popupMessage = By.id("swal2-html-container"); 
    private By btnOkPopup = By.cssSelector("button.swal2-confirm"); 

    // ==========================================
    // Nhóm Locators Thêm Học Viên
    // ==========================================
    private By btnEditCourse = By.xpath("//tbody/tr[1]//td[2]//a | //tbody/tr[1]//a[contains(@href, '/quan-tri-vien/khoa-hoc')]"); 
    private By btnAddStudentToCourse = By.xpath("//*[@id='v-main-app']/div/div/div/div[2]/div/div/div/div[1]/header/div/button[1]");
    private By inputStudentCode = By.xpath("//div[contains(@class, 'v-dialog--active') or @role='document']//input | //input[@placeholder='Nhập email hoặc mã học viên']"); 
    
    // ĐÃ CẬP NHẬT XPATH NÚT "THÊM" THEO Ý BẠN (Thêm fallback click vào button nếu span không ăn)
    private By btnSubmitAddStudent = By.xpath("//*[@id='app']/div[3]/div/div/form/div[2]/button[2]/span | //*[@id='app']/div[3]/div/div/form/div[2]/button[2]"); 

    public CoursePage(WebDriver driver) {
        super(driver);
    }

    // Hàm nghỉ dùng chung
    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { e.printStackTrace(); }
    }

    // CÁC HÀM ĐIỀU HƯỚNG 

    public void navigateToCoursePage() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, 10); 
            WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(menuCourseManagement));
            menu.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(menuCourseManagement));
        }
        sleep(2000);
    }

    public void openCreateForm() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, 10);
            WebElement btnAdd = wait.until(ExpectedConditions.elementToBeClickable(btnAddNew));
            btnAdd.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(btnAddNew));
        }
        sleep(2000);
    }

    // CÁC HÀM THAO TÁC FORM

    public void enterCourseInfo(String name, String description, String absoluteImagePath) {
        WebDriverWait wait = new WebDriverWait(driver, 10);
        
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputCourseName)).sendKeys(name);
        sleep(1000);
        
        driver.findElement(inputCourseDesc).sendKeys(description);
        sleep(1000);
        
        System.out.println("📸 Đang đính kèm ảnh: " + absoluteImagePath);
        driver.findElement(inputFileUpload).sendKeys(absoluteImagePath);
        sleep(2000); 
        
        driver.findElement(btnSave).click();
        sleep(2000); 
    }

    // HÀM KIỂM TRA & TÌM KIẾM 

    public String getSuccessMessage() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, 10);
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
        sleep(2000); 
    }

    public String getFirstCourseName() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, 10);
            return wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowName)).getText();
        } catch (Exception e) {
            return "BẢNG_TRỐNG";
        }
    }

    public void clickOkOnPopup() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, 10);
            WebElement btnOk = wait.until(ExpectedConditions.elementToBeClickable(btnOkPopup));
            sleep(1000); 
            btnOk.click();
            System.out.println("Đã đóng popup bằng nút OK.");
        } catch (Exception e) {
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(btnOkPopup));
                System.out.println("Đã đóng popup bằng Javascript.");
            } catch (Exception ex) {
                System.out.println("Không tìm thấy nút OK để bấm.");
            }
        }
        sleep(2000); 
    }


    // CÁC HÀM XỬ LÝ THÊM HỌC VIÊN

    public void openCourseDetail() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, 10);
            WebElement btnEdit = wait.until(ExpectedConditions.elementToBeClickable(btnEditCourse));
            btnEdit.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(btnEditCourse));
        }
        sleep(2000);
    }

    public void assignStudentToCourse(String studentCode) {
        WebDriverWait wait = new WebDriverWait(driver, 10);
        
        try {
            // Bấm nút "THÊM HỌC VIÊN" để mở Popup 
            WebElement btnAdd = wait.until(ExpectedConditions.presenceOfElementLocated(btnAddStudentToCourse));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnAdd);
            sleep(1000); 

            //Click vào ô input và nhập mã sinh viên/email
            WebElement inputCode = wait.until(ExpectedConditions.visibilityOfElementLocated(inputStudentCode));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", inputCode);
            inputCode.sendKeys(Keys.chord(Keys.CONTROL, "a")); 
            inputCode.sendKeys(Keys.BACK_SPACE);
            inputCode.sendKeys(studentCode);
            sleep(1000); 

            //Bấm nút THÊM 
            WebElement btnSubmit = wait.until(ExpectedConditions.presenceOfElementLocated(btnSubmitAddStudent));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnSubmit);
            System.out.println("Đã bấm nút THÊM cho học viên: " + studentCode);
            
            sleep(2000); 
            
        } catch (Exception e) {
            System.err.println("Lỗi khi tương tác với popup thêm học viên: " + e.getMessage());
        }
    }
}