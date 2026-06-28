package QLHVpages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import QLHVmodels.StudentData; // Nhớ import model

public class StudentPage extends BasePage {
    // 1. Locators
    private final By menuStudent = By.xpath("//div[contains(text(),'Quản lý học viên')]");
    private final By btnOpenCreate = By.xpath("//header//button[1]");
    private final By btnSave = By.xpath("//div[contains(@class,'v-card__actions')]//button[contains(.,'Lưu') or contains(.,'Thêm')]");
    private final By btnConfirmSwal = By.xpath("//button[contains(@class,'swal2-confirm')]");
    private final By txtSearch = By.xpath("//div[contains(@class,'v-toolbar__content')]//input");
    private final By btnEditFirstRow = By.xpath("//tbody/tr[1]//button[1]");
    private final By btnDeleteFirstRow = By.xpath("//tbody/tr[1]//button[2]");
    private final By swalContainer = By.xpath("//div[contains(@class, 'swal2-container')]");

    public StudentPage(WebDriver driver) { super(driver); }

    public void goToStudentMenu() { click(menuStudent); }

    public void openCreateForm() { 
        click(btnOpenCreate); 
        try { Thread.sleep(1000); } catch (InterruptedException e) {} 
    }

    public void fillStudentForm(String name, String code, String email, String phone, String dob, String addr, String sex) {
        sendKeys(By.xpath("//input[@name='full_name']"), name);
        sendKeys(By.xpath("//input[@name='student_code']"), code);
        sendKeys(By.xpath("//input[@name='email']"), email);
        sendKeys(By.xpath("//input[@name='phone']"), phone);
        sendKeys(By.xpath("//input[@type='date']"), dob);
        sendKeys(By.xpath("//input[@name='address']"), addr);
        
        String genderXpath = "//label[contains(text(),'" + sex + "')]";
        click(By.xpath(genderXpath));
        
        click(btnSave);
        click(btnConfirmSwal);
        
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(swalContainer));
            Thread.sleep(500); 
        } catch (Exception e) {}
    }

    public void searchStudent(String keyword) {
        try { wait.until(ExpectedConditions.invisibilityOfElementLocated(swalContainer)); } catch (Exception e) {}

        WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(txtSearch));
        js.executeScript("arguments[0].click();", searchInput);
        js.executeScript("arguments[0].value = '';", searchInput); 
        
        searchInput.sendKeys(keyword);
        
        try { Thread.sleep(1500); } catch (InterruptedException e) {}
    }

    public boolean isStudentDisplayed(String code) {
        try {
            By rowSelector = By.xpath("//tbody/tr[1]//td[contains(text(),'" + code + "')]");
            return driver.findElements(rowSelector).size() > 0;
        } catch (Exception e) { return false; }
    }

    public String getFirstRowData() {
        try {
            WebElement firstRow = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//tbody/tr[1]")));
            return firstRow.getText();
        } catch (Exception e) { return ""; }
    }

    public String getFirstRowColumnData(int columnIndex) {
        try {
            By cellSelector = By.xpath("//tbody/tr[1]/td[" + columnIndex + "]");
            WebElement cell = wait.until(ExpectedConditions.presenceOfElementLocated(cellSelector));
            return cell.getText().trim();
        } catch (Exception e) { return ""; }
    }
    
    public void deleteStudent(String studentCode) {
        // 1. Tìm kiếm học viên
        searchStudent(studentCode);
        
        // 2. Bấm nút thùng rác (nút thứ 2)
        // Đợi nút bấm được rồi mới click
        WebElement btnDelete = wait.until(ExpectedConditions.elementToBeClickable(btnDeleteFirstRow));
        js.executeScript("arguments[0].click();", btnDelete);
        
        // 3. Xử lý Dialog xác nhận
        try {
            // XPath cực mạnh: Tìm nút nào có chứa chữ 'XOÁ' hoặc 'Xóa' (không phân biệt hoa thường)
            String xpathConfirm = "//button[contains(translate(., 'xoá', 'XOÁ'), 'XOÁ')]";
            
            // Đợi Dialog hiện ra hoàn toàn (tầm 1-2 giây)
            WebElement btnConfirm = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpathConfirm)));
            
            // Ép nhấn bằng JavaScript để bỏ qua mọi lớp phủ (overlay) mờ mờ
            js.executeScript("arguments[0].click();", btnConfirm);
            System.out.println("      -> Đã nhấn nút xác nhận XOÁ trên Dialog.");

            // 4. Bấm OK trên popup SweetAlert báo "Thành công"
            // (Nút này thường xuất hiện sau khi Dialog biến mất)
            By xpathOkSwal = By.xpath("/html/body/div[2]/div/div[6]/button[1] | //button[contains(text(),'OK')]");
            WebElement btnOk = wait.until(ExpectedConditions.elementToBeClickable(xpathOkSwal));
            js.executeScript("arguments[0].click();", btnOk);
            
            // Đợi lớp nền biến mất hẳn
            wait.until(ExpectedConditions.invisibilityOfElementLocated(swalContainer));
            
        } catch (Exception e) {
            System.err.println("❌ Lỗi: Không tương tác được với nút xác nhận xóa: " + e.getMessage());
        }
    }

    // =========================================================
    // SMART UPDATE - CHỈ SỬA NHỮNG TRƯỜNG BỊ SAI
    // =========================================================
    private boolean checkAndUpdateField(By locator, String expectedValue) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        String currentValue = input.getAttribute("value"); 
        if (currentValue == null) currentValue = "";

        if (!currentValue.equals(expectedValue)) {
            js.executeScript("arguments[0].click();", input);
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            input.sendKeys(Keys.BACK_SPACE);
            input.sendKeys(expectedValue);
            return true; 
        }
        return false; 
    }

    public void smartUpdateStudent(StudentData sv, String expectedEmail) {
        searchStudent(sv.getStudentId());
        click(btnEditFirstRow);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@name='full_name']")));

        System.out.println("   🔍 Đang đối chiếu form...");
        boolean isChanged = false; 

        if (checkAndUpdateField(By.xpath("//input[@name='full_name']"), sv.getFullName())) isChanged = true;
        if (checkAndUpdateField(By.xpath("//input[@name='email']"), expectedEmail)) isChanged = true;
        if (checkAndUpdateField(By.xpath("//input[@name='phone']"), sv.getPhone())) isChanged = true;
        if (checkAndUpdateField(By.xpath("//input[@name='address']"), sv.getAddress())) isChanged = true;

        String genderXpath = "//label[contains(text(),'" + sv.getSex() + "')]";
        click(By.xpath(genderXpath));

        if (isChanged) {
            System.out.println("   -> Phát hiện sai lệch. Đang lưu thông tin mới...");
            try {
                WebElement saveBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id='app']//form//button[2]")));
                js.executeScript("arguments[0].click();", saveBtn);
            } catch (Exception e) {
                WebElement backupBtn = driver.findElement(By.xpath("//button[contains(.,'SỬA')]"));
                js.executeScript("arguments[0].click();", backupBtn);
            }

            try {
                WebElement btnOk = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("/html/body/div[2]/div/div[6]/button[1]")));
                js.executeScript("arguments[0].click();", btnOk);
                wait.until(ExpectedConditions.invisibilityOfElementLocated(swalContainer));
                Thread.sleep(500); 
            } catch (Exception e) {}
            
        } else {
            System.out.println("   ✅ Dữ liệu hoàn toàn khớp. Hủy đóng form.");
            try {
                WebElement cancelBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id='app']//form//button[1]")));
                js.executeScript("arguments[0].click();", cancelBtn);
            } catch (Exception e) {}
        }
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
    }
}