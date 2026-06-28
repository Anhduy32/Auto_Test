package QLBTpages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class QLBTBaiTapPages{
    private WebDriver driver;

    private By btnThemMoi=By.xpath("//button[contains(.,'THÊM MỚI')]");

    public QLBTBaiTapPages(WebDriver driver){
        this.driver=driver;
    }

    public void navigateToPage(){
        driver.get("https://elearning.plt.pro.vn/quan-tri-vien/bai-tap");
    }

    public void clickThemMoi(){
        for(int i=0;i<11;i++){
            try{
                WebElement btn=driver.findElement(btnThemMoi);
                if(btn.isDisplayed()&&btn.isEnabled()){
                    btn.click();
                    break;
                }
            }catch(Exception e){
                try{Thread.sleep(500);}catch(Exception ex){}
            }
        }
    }
}