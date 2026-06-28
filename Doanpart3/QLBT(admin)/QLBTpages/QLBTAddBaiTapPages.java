package QLBTpages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import QLBTmodels.QLBTCauHoiModels;
import java.util.List;

public class QLBTAddBaiTapPages {

    private WebDriver driver;
    private WebDriverWait wait;

    // Locators XPath
    private By btnAddNew = By.xpath("//button[contains(.,'THÊM MỚI')] | //a[contains(@href,'them-moi')]");
    private By inputBTName = By.xpath("//div[contains(@class, 'v-input')]//input[@type='text']");
    private By btnAddQuestion = By.xpath("//button[contains(.,'Thêm câu hỏi')]");
    private By btnSaveMain = By.xpath("//*[@id='formUpdateAddNew']//button[contains(.,'Lưu') or contains(.,'HOÀN TẤT')]");

    public QLBTAddBaiTapPages(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, 25);
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) {}
    }

    public void clickNutThemMoi() {
        WebElement e = wait.until(ExpectedConditions.elementToBeClickable(btnAddNew));
        clickJS(e);
        sleep(1000); 
    }

    public void nhapThongTinChung(String ten, String pathAnh) {
        WebElement inputName = wait.until(ExpectedConditions.visibilityOfElementLocated(inputBTName));
        clearJS(inputName);
        inputName.sendKeys(ten);
        
        if (pathAnh != null && !pathAnh.isEmpty()) {
            try {
                driver.findElement(By.xpath("//input[@type='file']")).sendKeys(pathAnh);
            } catch (Exception e) { System.out.println("⚠️ Không tìm thấy ô upload ảnh."); }
        }
        sleep(500);
    }

    public void bamThemCauHoiMoi() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnAddQuestion));
        scrollTo(btn);
        clickJS(btn);
        sleep(3000); // Đợi UI tạo khung câu hỏi mới
    }

    public void dienThongTinCauHoi(int index, QLBTCauHoiModels data) {
        int webIndex = index + 1;
        System.out.println("   👉 Đang xử lý: Câu hỏi số " + webIndex);

        try {
            String panelXpath = "//div[contains(@class, 'v-expansion-panel')][descendant::*[contains(text(), 'Câu hỏi số " + webIndex + "')]]";
            WebElement currentPanel = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(panelXpath)));

            WebElement header = currentPanel.findElement(By.xpath(".//button[contains(@class, 'v-expansion-panel-header')]"));
            if (!"true".equals(header.getAttribute("aria-expanded"))) {
                clickJS(header);
                sleep(1500);
            }

            // Tìm ô nhập nội dung (Rich Text hoặc Textarea)
            WebElement txtND = null;
            try {
                String rtfXpath = panelXpath + "//*[self::textarea or @contenteditable='true' or contains(@class, 'ProseMirror') or contains(@class, 'ql-editor')]";
                txtND = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(rtfXpath)));
            } catch (Exception e) {
                String fallbackXpath = "(" + panelXpath + "//input[@type='text'])[1]";
                txtND = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(fallbackXpath)));
            }

            clearJS(txtND);
            try {
                txtND.sendKeys(data.getNoiDung());
            } catch (Exception ex) {
                ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].innerText = arguments[1];" +
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", 
                    txtND, data.getNoiDung()
                );
            }
            sleep(500);

            // Điền 4 đáp án
            List<WebElement> inputs = currentPanel.findElements(By.xpath(".//input[@type='text']"));
            int total = inputs.size();
            for (int i = 0; i < 4; i++) {
                WebElement opt = inputs.get(total - 4 + i);
                clearJS(opt);
                try {
                    opt.sendKeys(data.getCacDapAn().get(i));
                } catch (Exception ex) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", opt, data.getCacDapAn().get(i));
                }
            }

            // Chọn đáp án đúng
            List<WebElement> radios = currentPanel.findElements(By.xpath(".//input[@type='radio' or @type='checkbox'] | .//div[contains(@class, 'v-selection-control')]//input"));
            if (radios.size() > data.getViTriDapAnDung()) {
                clickJS(radios.get(data.getViTriDapAnDung()));
            }

            System.out.println("   ✅ Hoàn thành điền câu " + webIndex);
        } catch (Exception e) {
            System.err.println("❌ Lỗi tại câu " + webIndex);
        }
    }

    // --- HÀM KIỂM TRA ĐỐI CHIẾU ---
    public boolean kiemTraDuLieuDaNhap(int index, QLBTCauHoiModels data) {
        int webIndex = index + 1;
        System.out.println("   🔍 Đang đối chiếu câu số " + webIndex + "...");
        try {
            String panelXpath = "//div[contains(@class, 'v-expansion-panel')][descendant::*[contains(text(), 'Câu hỏi số " + webIndex + "')]]";
            WebElement panel = driver.findElement(By.xpath(panelXpath));

            // 1. Kiểm tra nội dung
            WebElement txtND = panel.findElement(By.xpath(".//*[self::textarea or @contenteditable='true' or contains(@class, 'ProseMirror')]"));
            String actualND = (txtND.getAttribute("value") != null && !txtND.getAttribute("value").isEmpty()) ? txtND.getAttribute("value") : txtND.getText();
            
            if (!actualND.trim().contains(data.getNoiDung().trim())) {
                System.err.println("      ❌ Nội dung sai lệch!");
                return false;
            }

            // 2. Kiểm tra đáp án đúng (Radio)
            List<WebElement> radios = panel.findElements(By.xpath(".//input[@type='radio' or @type='checkbox'] | .//div[contains(@class, 'v-selection-control')]//input"));
            if (!radios.get(data.getViTriDapAnDung()).isSelected()) {
                System.err.println("      ❌ Đáp án đúng chưa được chọn!");
                return false;
            }

            System.out.println("      ⭐ Khớp dữ liệu JSON.");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void thuGonCauHoi(int index) {
        try {
            int webIndex = index + 1;
            String headerXpath = "//div[contains(@class, 'v-expansion-panel')][descendant::*[contains(text(), 'Câu hỏi số " + webIndex + "')]]//button";
            WebElement header = driver.findElement(By.xpath(headerXpath));
            if ("true".equals(header.getAttribute("aria-expanded"))) {
                clickJS(header);
                sleep(800);
            }
        } catch (Exception e) {}
    }

    public void bamLuu() {
        System.out.println("   💾 Đang lưu bài tập...");
        try {
            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
            sleep(1500);
            // Dùng selector bạn đã cung cấp
            By xpathBtnLuu = By.xpath("//*[@id=\"formUpdateAddNew\"]/div/div[2]/button/span");
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(xpathBtnLuu));
            clickJS(btn);
            sleep(3000);
        } catch (Exception e) {
            System.err.println("❌ Lỗi: Không thể nhấn nút Lưu.");
        }
    }

    private void clearJS(WebElement e) { ((JavascriptExecutor) driver).executeScript("arguments[0].value = '';", e); }
    private void clickJS(WebElement e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", e); }
    private void scrollTo(WebElement e) { ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", e); }
}