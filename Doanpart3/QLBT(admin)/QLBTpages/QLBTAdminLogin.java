package QLBTpages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class QLBTAdminLogin {
    WebDriver driver;
    WebDriverWait wait;

    By emailInput = By.id("input-10");
    By passwordInput = By.id("input-13");
    By loginBtn = By.xpath("//button[contains(.,'Đăng nhập')]");

    public QLBTAdminLogin(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, 15);
    }

    public void login(String url, String email, String pass) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput)).sendKeys(email);
        driver.findElement(passwordInput).sendKeys(pass);
        driver.findElement(loginBtn).click();
    }
    
    public void clickQuanLyBaiTap() {
        By menuQuanLyBaiTap = By.xpath("/html/body/div/div/div/nav/div[1]/div[2]/a[4]/div[2]");
        driver.findElement(menuQuanLyBaiTap).click();
    }
}