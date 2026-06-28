package UserPages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;

public class UserPage {

    protected WebDriver driver;

    public UserPage(WebDriver driver){
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }
}