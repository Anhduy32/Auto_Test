package QLKHpages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class QLKHCoursePage {
    private WebDriver driver;
    private WebDriverWait wait;

    @FindBy(xpath = "//button//span[contains(text(),'Thêm chương')]")
    private WebElement addChapterBtn;
    
    @FindBy(xpath = "//button[contains(.,'Lưu')]")
    private WebElement saveBtn;
    
    @FindBy(xpath = "//button[contains(@class,'swal2-confirm')]")
    private WebElement successPopup;

    // =========================================================
    // LOCATORS CHO PHẦN DIỄN ĐÀN THẢO LUẬN
    // =========================================================
    private final By tabDienDan = By.xpath("//*[@id=\"v-main-app\"]/div/div/div/div[1]/div/div[2]/div/div[4]");
    private final By btnThemDienDan = By.xpath("//*[@id=\"v-main-app\"]/div/div/div/div[2]/div/div[2]/div/div[1]/header/div/button[1]/span");
    
    private final By inputForumName = By.xpath("//div[contains(@class, 'v-dialog')]//input[@type='text']");
    private final By textareaDescription = By.xpath("//div[contains(@class, 'v-dialog')]//textarea");
    private final By inputFileUpload = By.xpath("//div[contains(@class, 'v-dialog')]//input[@type='file']"); 
    private final By btnSubmitForum = By.xpath("//div[contains(@class, 'v-dialog')]//button[contains(., 'Thêm')]");

    public QLKHCoursePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, 5);
        PageFactory.initElements(driver, this);
    }

    public void clickAddChapter() {
        wait.until(ExpectedConditions.elementToBeClickable(addChapterBtn)).click();
    }

    public String fillChapterInfo(String title, String desc) {
        WebElement header = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("(//button[contains(@class,'v-expansion-panel-header')])[last()]")));
        header.click();
        
        WebElement panel = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("(//div[contains(@class,'v-expansion-panel-content') and not(contains(@style,'display: none'))])[last()]")));
        
        WebElement titleInput = panel.findElement(By.xpath(".//label[contains(text(),'Tiêu đề chương')]/following::input[1]"));
        titleInput.clear(); 
        titleInput.sendKeys(title);
        
        panel.findElement(By.xpath(".//label[contains(text(),'Mô tả về chương học')]/following::textarea[1]")).sendKeys(desc);
        return header.getText().trim();
    }

    public String addLesson(String title, String desc) {
        WebElement addLessonBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("(//button//span[contains(text(),'Thêm bài học')])[last()]")));
        
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", addLessonBtn);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addLessonBtn);

        WebElement lessonHeader = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("(//div[contains(@class,'v-expansion-panel-content')]//button[contains(@class,'v-expansion-panel-header')])[last()]")));
        lessonHeader.click();
        
        WebElement lessonPanel = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("(//div[contains(@class,'v-expansion-panel-content') and not(contains(@style,'display: none'))])[last()]")));

        lessonPanel.findElement(By.xpath(".//label[contains(text(),'Tiêu đề bài học')]/following::input[1]")).sendKeys(title);
        lessonPanel.findElement(By.xpath(".//label[contains(text(),'Mô tả về bài học')]/following::textarea[1]")).sendKeys(desc);
        
        return lessonHeader.getText().trim();
    }

    public void save() {
        saveBtn.click();
    }

    public boolean isPopupShown() {
        return wait.until(ExpectedConditions.visibilityOf(successPopup)).isDisplayed();
    }
    
    // ================== HÀM KIỂM TRA CHƯƠNG ==================
    public boolean kiemTraDuLieuChuong(int chapterIndex, String expectedTitle, String expectedDesc) {
        try {
            Thread.sleep(1000);
            // BƯỚC 1: Tìm Thẻ Header của Chương (Tuyệt đối bỏ qua các thẻ con nằm trong Content)
            String xpathTitle = "(//button[contains(@class, 'v-expansion-panel-header') and not(ancestor::div[contains(@class, 'v-expansion-panel-content')])])[" + (chapterIndex + 1) + "]";
            
            WebElement headerElement = driver.findElement(By.xpath(xpathTitle));
            
            // Cuộn chuột tới phần tử để chắc chắn lấy được Text
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", headerElement);
            String fullTitle = headerElement.getText().trim();
            
            // BƯỚC 2: Tách lấy chữ sau dấu ":"
            String actualTitle = fullTitle;
            if (fullTitle.contains(":")) {
                actualTitle = fullTitle.split(":", 2)[1].trim(); 
            }
            System.out.println("      🔍 [Debug] Lấy từ Web: '" + actualTitle + "' | JSON mong đợi: '" + expectedTitle.trim() + "'");
            
            return actualTitle.equals(expectedTitle.trim());
        } catch (Exception e) {
            System.out.println("      ❌ Lỗi kiểm tra Chương: Không tìm thấy phần tử.");
            return false;
        }
    }

    // ================== HÀM KIỂM TRA BÀI HỌC ==================
    public boolean kiemTraDuLieuBaiHoc(int chapterIndex, int lessonIndex, String expectedTitle, String expectedDesc) {
        try {
            // BƯỚC 1: Tìm chính xác Header của Chương đó để mở ra
            String chapterHeaderXpath = "(//button[contains(@class, 'v-expansion-panel-header') and not(ancestor::div[contains(@class, 'v-expansion-panel-content')])])[" + (chapterIndex + 1) + "]";
            WebElement chapterHeader = driver.findElement(By.xpath(chapterHeaderXpath));
            
            // Mở chương nếu đang bị đóng
            if (!"true".equals(chapterHeader.getAttribute("aria-expanded"))) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", chapterHeader);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", chapterHeader);
                Thread.sleep(800); 
            }

            // BƯỚC 2: Tìm Bài Học (Chỉ lấy Bài Học nằm TRONG KHỐI CONTENT của đúng Chương đó)
            // Cấu trúc XPath: Thẻ Header Chương -> Thẻ Content liền kề -> Các Header Bài Học bên trong
            String xpathLessonTitle = "(" + chapterHeaderXpath + "/following-sibling::div[contains(@class, 'v-expansion-panel-content')]//button[contains(@class, 'v-expansion-panel-header')])[" + (lessonIndex + 1) + "]";
            
            WebElement lessonHeader = driver.findElement(By.xpath(xpathLessonTitle));
            
            // Cuộn tới Bài học
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", lessonHeader);
            String fullTitle = lessonHeader.getText().trim();
            
            // BƯỚC 3: Tách lấy chữ sau dấu ":"
            String actualTitle = fullTitle;
            if (fullTitle.contains(":")) {
                actualTitle = fullTitle.split(":", 2)[1].trim(); 
            }
            System.out.println("      🔍 [Debug] Lấy từ Web: '" + actualTitle + "' | JSON mong đợi: '" + expectedTitle.trim() + "'");
            
            return actualTitle.equals(expectedTitle.trim());
            
        } catch (Exception e) {
            System.out.println("      ❌ Lỗi kiểm tra Bài học: Không tìm thấy phần tử.");
            return false;
        }
    }

    // =========================================================
    // HÀM XỬ LÝ DIỄN ĐÀN THẢO LUẬN
    // =========================================================
    public void switchToFileDienDanTab() {
        System.out.println("   -> Đang chuyển sang tab DIỄN ĐÀN THẢO LUẬN...");
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(tabDienDan));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
        
        // --- CẢI TIẾN: Đợi cho đến khi nút THÊM xuất hiện mới được đi tiếp ---
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(btnThemDienDan));
            System.out.println("   -> Đã thấy nút 'THÊM DIỄN ĐÀN MỚI'. Tab đã load xong!");
        } catch (Exception e) {
            System.err.println("   ⚠️ Tab chuyển hơi chậm, đang thử cuộn chuột để tìm nút...");
            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);"); // Cuộn lên đầu trang
            wait.until(ExpectedConditions.visibilityOfElementLocated(btnThemDienDan));
        }
    }

    public void addForum(String name, String description, String imagePath) {
        // 1. Mở popup thêm mới bằng JS Click
        WebElement btnAdd = wait.until(ExpectedConditions.elementToBeClickable(btnThemDienDan));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnAdd);
        
        // Chờ popup thực sự hiện ra (ô nhập liệu xuất hiện)
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputForumName));

        // 2. Nhập Tên
        WebElement txtName = driver.findElement(inputForumName);
        txtName.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        txtName.sendKeys(name);

        // 3. Nhập Mô tả
        WebElement txtDesc = driver.findElement(textareaDescription);
        txtDesc.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        txtDesc.sendKeys(description);

        // 4. UPLOAD ẢNH BÌA 
        if (imagePath != null && !imagePath.trim().isEmpty()) {
            System.out.println("   -> Đang đẩy đường dẫn ảnh: " + imagePath);
            
            // Robot sẽ đi tìm thẻ <input type='file'> ẩn bên dưới
            // Tuyệt đối KHÔNG click vào icon máy ảnh, vì click là nó hiện cái bảng Open của Windows
            WebElement fileInput = driver.findElement(By.xpath("//input[@type='file']"));
            
            // "Bắn" đường dẫn từ JSON vào đây
            fileInput.sendKeys(imagePath); 
            
            try { Thread.sleep(1500); } catch (Exception e) {} // Chờ 2s để web nó load ảnh lên preview
        }

        // 5. Bấm nút THÊM trong popup
        WebElement btnSubmit = driver.findElement(btnSubmitForum);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnSubmit);

        // 6. Xử lý popup thông báo thành công (SweetAlert)
        try {
            By xpathOkSwal = By.xpath("//button[contains(@class, 'swal2-confirm')] | //button[text()='OK']");
            WebElement btnOk = wait.until(ExpectedConditions.elementToBeClickable(xpathOkSwal));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnOk);
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[contains(@class, 'swal2-container')]")));
        } catch (Exception e) {
            System.err.println("   ⚠️ Không thấy popup thông báo thành công.");
        }
    }
    // =========================================================
    // LOCATORS & HÀM ĐIỀU HƯỚNG TÌM KIẾM KHÓA HỌC
    // =========================================================
    private final By menuCourse = By.xpath("//div[contains(text(),'Quản lý khoá học')]");
    private final By txtSearch = By.xpath("//div[contains(@class,'v-toolbar__content')]//input");
    private final By swalContainer = By.xpath("//div[contains(@class, 'swal2-container')]");

    public void navigateToCoursePage() {
        WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(menuCourse));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", menu);
    }

    public void searchCourse(String keyword) {
        // Chờ các popup thông báo cũ biến mất nếu có
        try { wait.until(ExpectedConditions.invisibilityOfElementLocated(swalContainer)); } catch (Exception e) {}
        
        WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(txtSearch));
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = '';", searchInput);
        searchInput.sendKeys(keyword);
        searchInput.sendKeys(Keys.ENTER); // Thêm lệnh nhấn Enter để chắc chắn việc tìm kiếm được thực thi
        try { Thread.sleep(1000); } catch (Exception e) {} // Chờ bảng load kết quả
    }

    // Đã cập nhật lại hàm này để click chính xác vào tên khóa học
    public void openCourseDetail(String courseName) throws Exception {
        // XPath nhắm thẳng vào thẻ <a> chứa tên môn học trong bảng
        String xpathLink = "//table//tbody//a[contains(., '" + courseName + "')]";
        
        try {
            System.out.println("   -> [THỬ NGHIỆM] Đang dùng chuột thật để click vào: " + courseName);
            
            // 1. Đợi phần tử hiện diện
            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(xpathLink)));
            
            // 2. Cuộn chuột tới phần tử
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
            Thread.sleep(1000);

            // 3. DÙNG ACTIONS (Mô phỏng chuột di chuyển đến và Click)
            org.openqa.selenium.interactions.Actions actions = new org.openqa.selenium.interactions.Actions(driver);
            actions.moveToElement(element).click().build().perform();
            
            System.out.println("   -> Đã thực hiện Action Click. Chờ chuyển trang...");

            // 4. CHỐT CHẶN: Đợi cho đến khi Tab "Nội dung" xuất hiện
            // Nếu dùng XPath này vẫn hụt, ta sẽ thử click vào ô <td> bọc ngoài nó
            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(@class, 'v-tab') and (contains(., 'NỘI DUNG') or contains(., 'Nội dung'))]")));
            } catch (Exception e) {
                System.out.println("   -> Click vào link hụt, đang thử click vào ô chứa link...");
                WebElement cell = driver.findElement(By.xpath(xpathLink + "/parent::td"));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cell);
                
                // Đợi lại lần nữa
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(@class, 'v-tab') and (contains(., 'NỘI DUNG') or contains(., 'Nội dung'))]")));
            }

            System.out.println("   ✅ THÀNH CÔNG: Đã vào được bên trong khóa học.");

        } catch (Exception e) {
            System.err.println("   ❌ LỖI: Robot vẫn không thể bấm vào khóa học.");
            // Nếu vẫn không được, phương án cuối cùng là dùng URL trực tiếp (Dành cho trường hợp khẩn cấp)
            // String currentUrl = driver.getCurrentUrl();
            // if (currentUrl.contains("/khoa-hoc")) {
            //    System.out.println("   -> Đang thử dùng JS để ép chuyển trang...");
            //    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(By.xpath(xpathLink)));
            // }
            throw e;
        }
    }
    
    // =========================================================
    // LOCATORS CHO VIỆC KIỂM TRA (EDIT & VERIFY)
    // =========================================================
    // XPath này sẽ tìm nút có chữ HUỶ (viết hoa) hoặc Hủy (viết thường)
    private final By btnHuyDienDan = By.xpath("//div[contains(@class, 'v-dialog')]//button[contains(., 'HUỶ') or contains(., 'Hủy')]");

    // Hàm click vào nút bút chì dựa theo vị trí dòng (1, 2, 3...)
    public void clickEditForum(int index) throws Exception {
        System.out.println("   -> [HÀNH ĐỘNG] Đang mở popup sửa dòng số: " + index);
        
        // XPath mới: Tìm button mà bên trong nó có thẻ <i> chứa class 'mdi-pencil'
        // Cách này sẽ nhắm chính xác vào cái bút chì mà không bị nhầm sang cái thùng rác bên cạnh
        String xpathEdit = "(//button[.//i[contains(@class, 'mdi-pencil')]])[" + index + "]";
        
        try {
            // Đợi phần tử xuất hiện trong DOM
            WebElement btnEdit = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(xpathEdit)));
            
            // Cuộn chuột tới icon để đảm bảo nó nằm trong tầm nhìn
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", btnEdit);
            Thread.sleep(500);
            
            // Dùng JavaScript Click để "ép" trình duyệt phải mở popup, tránh lỗi bị che khuất (overlay)
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnEdit);
            
            System.out.println("   -> Đã bấm icon bút chì. Đang chờ popup hiện ra...");
            
            // Chờ cho đến khi ô nhập liệu của popup xuất hiện
            wait.until(ExpectedConditions.visibilityOfElementLocated(inputForumName));
            
        } catch (Exception e) {
            System.err.println("   ❌ LỖI: Không tìm thấy hoặc không thể bấm vào icon bút chì ở dòng " + index);
            throw e;
        }
    }
    
    // Hàm lấy giá trị thực tế từ các ô nhập liệu
    public String getForumNameValue() {
        return driver.findElement(inputForumName).getAttribute("value");
    }

    public String getForumDescriptionValue() {
        return driver.findElement(textareaDescription).getAttribute("value");
    }

    // Hàm bấm nút HUỶ
    public void clickCancelEdit() {
        System.out.println("   -> Đang bấm nút HUỶ để đóng popup...");
        try {
            // Đợi nút Huỷ xuất hiện
            WebElement btnHuy = wait.until(ExpectedConditions.visibilityOfElementLocated(btnHuyDienDan));
            
            // Dùng JS Click cho chắc chắn
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnHuy);
            
            // Đợi cho đến khi cái khung popup (v-dialog) biến mất hoàn toàn mới xong hàm này
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[contains(@class, 'v-dialog')]")));
            Thread.sleep(1500); // Nghỉ 0.5s để giao diện ổn định
        } catch (Exception e) {
            System.err.println("   ⚠️ Lỗi khi đóng popup: " + e.getMessage());
        }
    }
    
    // =========================================================
    // LOCATORS CHO VIDEO CONFERENCE
    // =========================================================
    private final By tabVideoConf = By.xpath("//*[contains(@class, 'v-tab') and contains(., 'VIDEO CONFERENCE')]");
    private final By btnThemVideo = By.xpath("//button[contains(., 'THÊM VIDEO CONFERENCE MỚI')]");
    
    // Trong popup Video Conference
    private final By inputVideoName = By.xpath("//div[contains(@class, 'v-dialog')]//input[1]");
    private final By textareaVideoDesc = By.xpath("//div[contains(@class, 'v-dialog')]//textarea");
    private final By inputVideoLink = By.xpath("//div[contains(@class, 'v-dialog')]//input[2]");
    private final By btnSubmitVideo = By.xpath("//div[contains(@class, 'v-dialog')]//button[contains(., 'THÊM')]");

    // --- HÀM XỬ LÝ VIDEO CONFERENCE ---
    public void switchToVideoConferenceTab() {
        System.out.println("   -> Đang chuyển sang tab VIDEO CONFERENCE...");
        // Đợi tab sẵn sàng và click
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(tabVideoConf));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
        
        // Đợi nút "THÊM MỚI" hiện ra mới coi là chuyển tab thành công
        wait.until(ExpectedConditions.visibilityOfElementLocated(btnThemVideo));
        System.out.println("   -> Đã vào tab Video Conference.");
    }

    public void addVideoConference(String name, String desc, String link) {
        // 1. Click nút Thêm mới
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnThemVideo));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);

        System.out.println("   -> Đang đợi Popup xuất hiện...");

        // 2. Đợi ô nhập liệu đầu tiên hiển thị (Smart Wait thay cho sleep)
        WebElement txtName = wait.until(ExpectedConditions.visibilityOfElementLocated(inputVideoName));
        
        txtName.clear();
        txtName.sendKeys(name);

        // Nhập các trường còn lại (thường sẽ sẵn sàng cùng lúc với ô Name)
        driver.findElement(textareaVideoDesc).sendKeys(desc);
        driver.findElement(inputVideoLink).sendKeys(link);

        // 3. Đợi nút THÊM trong popup sẵn sàng và click
        WebElement btnSubmit = wait.until(ExpectedConditions.elementToBeClickable(btnSubmitVideo));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnSubmit);

        // 4. Xử lý đóng thông báo thành công (Hàm đã được fix lỗi)
        closeSuccessPopup();
    }

    // --- HÀM ĐÓNG POPUP THÀNH CÔNG (FIXED) ---
    private void closeSuccessPopup() {
        System.out.println("   -> Đang xử lý thông báo thành công...");
        try {
            // Đợi container của SweetAlert hiện ra
            By swalContainer = By.xpath("//div[contains(@class, 'swal2-container')]");
            wait.until(ExpectedConditions.visibilityOfElementLocated(swalContainer));

            // Đợi nút OK sẵn sàng
            By okBtnXpath = By.xpath("//button[contains(@class, 'swal2-confirm')] | //button[text()='OK']");
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(okBtnXpath));

            // Ép click bằng JS và đợi nó BIẾN MẤT hoàn toàn
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            wait.until(ExpectedConditions.invisibilityOfElementLocated(swalContainer));
            
            System.out.println("   -> Đã đóng thông báo.");
        } catch (Exception e) {
            System.err.println("   ⚠️ Không tìm thấy hoặc lỗi khi đóng popup thành công.");
        }
    }

    // --- CÁC HÀM LẤY GIÁ TRỊ VERIFY ---
    public String getVideoNameValue() { return driver.findElement(inputVideoName).getAttribute("value"); }
    public String getVideoDescValue() { return driver.findElement(textareaVideoDesc).getAttribute("value"); }
    public String getVideoLinkValue() { return driver.findElement(inputVideoLink).getAttribute("value"); }
}