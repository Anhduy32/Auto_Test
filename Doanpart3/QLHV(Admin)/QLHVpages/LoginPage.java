package QLHVpages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private final By emailField = By.id("input-10");
    private final By passwordField = By.id("input-13");
    private final By loginBtn = By.xpath("//button[contains(.,'Đăng nhập')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void login(String email, String password) {
        sendKeys(emailField, email);
        sendKeys(passwordField, password);
        click(loginBtn);
    }
}