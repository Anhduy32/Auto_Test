package QLBTtest;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.*;
import QLBTmodels.*;
import QLBTpages.*;
import QLBTJSONUtils.QLBTJSONUtils;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class QLBTCreateBaiTap {
    private WebDriver driver;
    private String jsonPath = "D:\\KTTD\\Doanpart3\\data_baitap.json";

    @BeforeClass
    public void setUp() {
        System.setProperty("webdriver.http.factory", "jdk-http-client");
        System.setProperty("webdriver.chrome.driver", "C:\\chromedriver.exe");
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(15, TimeUnit.SECONDS);
    }

    @Test
    public void testCreateMultipleQuizzes() throws InterruptedException {
        QLBTAdminLogin loginPage = new QLBTAdminLogin(driver);
        loginPage.login("https://elearning.plt.pro.vn/dang-nhap", "test.pltsolutions@gmail.com", "plt@intern_051224");
        loginPage.clickQuanLyBaiTap();
        Thread.sleep(2000);

        List<QLBTBaiTapModels> dataList = QLBTJSONUtils.loadBaiTapData(jsonPath);
        if (dataList != null) {
            QLBTAddBaiTapPages addPage = new QLBTAddBaiTapPages(driver);
            for (QLBTBaiTapModels baiTap : dataList) {
                addPage.clickNutThemMoi();
                addPage.nhapThongTinChung(baiTap.getTenBaiTap(), "D:\\KTTD\\Doanpart3\\" + baiTap.getHinhAnh());
                
                List<QLBTCauHoiModels> dsCH = baiTap.getDanhSachCauHoi();
                for (int i = 0; i < dsCH.size(); i++) {
                    // 1. Thêm câu hỏi mới
                    addPage.bamThemCauHoiMoi();
                    
                    // 2. Điền thông tin (hàm này sẽ click mở panel số i)
                    addPage.dienThongTinCauHoi(i, dsCH.get(i));
                    
                    // 3. Kiểm chứng & Nhập lại nếu lỗi
                    if(!addPage.kiemTraDuLieuDaNhap(i, dsCH.get(i))) {
                        addPage.dienThongTinCauHoi(i, dsCH.get(i)); 
                    }
                    
                    // 4. THU GỌN sau khi điền xong để làm câu tiếp theo
                    addPage.thuGonCauHoi(i);
                    Thread.sleep(500);
                }
                addPage.bamLuu();
            }
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}