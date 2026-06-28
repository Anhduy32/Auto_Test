package UserPages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage extends UserPage {
    public LoginPage(WebDriver driver) {
        super(driver);
    }
    @FindBy(id="input-10")
    WebElement txtEmail;
    @FindBy(id="input-13")
    WebElement txtPassword;
    @FindBy(xpath="//button//span[contains(text(),'Đăng nhập')]")
    WebElement btnLogin;

    public void openLogin(){
        driver.get("https://elearning.plt.pro.vn/dang-nhap?redirect=%2Fho-so");
    }

    public void login(String email,String pass){
        txtEmail.sendKeys(email);
        txtPassword.sendKeys(pass);
        btnLogin.click();
    }
}