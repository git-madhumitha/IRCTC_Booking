package com.example;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;



/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args ) throws Exception
    {
        //Sample Work I have done
        WebDriver driver=new EdgeDriver();
        driver.manage().window().maximize();
        driver.get("https://www.irctc.co.in ");

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));


        //VERIFYING WHETHER THE CORRECT PAGE IS OPENED
        String expected_url="https://www.irctc.co.in/nget/train-search";
        String current_url=driver.getCurrentUrl();
        System.out.println("CURRENT URL : "+current_url);

        //return currentUrl != null && currentUrl.startsWith(this.url);
        if(current_url.startsWith(expected_url))
        {
            System.out.println("Yes");
        }
        else{
            System.out.println("No");
        }

        //DISMISSING THE ALERT
        WebDriverWait wait=new WebDriverWait(driver,Duration.ofSeconds(10));
       
        By dialog_box1_loc=By.xpath("//button[text()='OK']");
        WebElement dialog_box1=wait.until(ExpectedConditions.presenceOfElementLocated(dialog_box1_loc));
        dialog_box1.click();

        By dialog_box2_loc=By.xpath("//button[text()='Later']");
        WebElement dialog_box2=wait.until(ExpectedConditions.presenceOfElementLocated(dialog_box2_loc));
        dialog_box2.click();

        

        //SELECTING “From city” FIELDS
        By search_from_loc=By.xpath("//input[@role='searchbox' and contains(@aria-label,'From')]");
        By auto_search_results_loc=By.cssSelector("#pr_id_1_list li");
       
        WebElement search_from=driver.findElement(search_from_loc);
        search_from.sendKeys("Hyd");

        Thread.sleep(5000);

        List<WebElement> auto_search_results=driver.findElements(auto_search_results_loc);

        for(WebElement search_result:auto_search_results)
        {
            if(search_result.getText().contains("HYDERABAD DECAN - HYB (SECUNDERABAD)"))
            {
                search_result.click();
                break;
            }
        }


        //SELECTING “To city” FIELDS
        By search_to_loc=By.xpath("//input[@role='searchbox' and contains(@aria-label,'To')]");
        auto_search_results_loc=By.cssSelector("#pr_id_2_list li");

        WebElement search_to=driver.findElement(search_to_loc);
        search_to.sendKeys("Pune");

        Thread.sleep(8000);

        auto_search_results.clear();
        auto_search_results=driver.findElements(auto_search_results_loc);
    
        for(WebElement search_result:auto_search_results)
        {
            if(search_result.getText().contains("PUNE JN - PUNE"))
            {
                System.out.println("-----"+search_result.getText());
                search_result.click();
                break;
            }
        }

        System.out.println("The value is "+search_to.getAttribute("value")); 

        //CHOOSING SLEEPER CLASS
        driver.findElement(By.xpath("//span[contains(@class,'ui-dropdown-label')]")).click();

        Thread.sleep(5000);

        By travel_class_loc=By.xpath("//p-dropdownitem/li");
        List<WebElement> travel_class=driver.findElements(travel_class_loc);

        for(WebElement element:travel_class)
        {
            if(element.getText().contains("Sleeper (SL)"))
            {
                System.out.println(element.getText());
                element.click();
            }
        }


        //CLICKING PERSON WITH DISABILITY CONCESSION
        By concession_checkbox_loc=By.id("concessionBooking");
        WebElement concession_checkbox=driver.findElement(concession_checkbox_loc);
        ((JavascriptExecutor)driver).executeScript("arguments[0].click()", concession_checkbox);

        By confirmation_btn_loc=By.xpath("//div[contains(@class,'ui-dialog-footer')]/button[contains(@class,ui-confirmdialog-acceptbutton)]");
        WebElement confirmation_btn=driver.findElement(confirmation_btn_loc);
        confirmation_btn.click();

        //CHOOSING JOURNEY DATE
        DateTimeFormatter time_format=DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String fourth_day=LocalDate.now().plusDays(4).format(time_format);
        System.out.println(fourth_day);
        
        By calendar_loc=By.xpath("//span[contains(@class,'ui-calendar')]/input");
        WebElement calendar=driver.findElement(calendar_loc);

        Actions actions=new Actions(driver);
        actions.moveToElement(calendar).click()
                .keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL) // select all
                .sendKeys(Keys.DELETE)                                   // clear old value
                .sendKeys(fourth_day)                                       // type new date
                .sendKeys(Keys.TAB)                                      // blur: trigger validation/bindings
                .build().perform();
        
        JavascriptExecutor jsexecutor=(JavascriptExecutor) driver;
        jsexecutor.executeScript("arguments[0].value=arguments[1];", calendar,fourth_day);


        driver.findElement(By.xpath("//button[text()='Search']")).click();

        //CHECKING THE RESULTS
        By result_label_loc=By.xpath("//*[contains(text(),'Results for')]");
        WebElement result_label=driver.findElement(result_label_loc);

        String result_count=result_label.getText().split(" ")[0];

        By result_container_loc=By.xpath("//div[contains(@class,'form-group') and contains(@class,'bull-back') and contains(@class,'border-all')]//div[contains(@class,'train-heading')]/strong");
        List<WebElement> results=driver.findElements(result_container_loc);

        if(result_count.equalsIgnoreCase(String.valueOf(results.size())))
        {
            System.out.println("Trains count matched");
            System.out.println("Total no of trains : "+result_count);

            for(WebElement trains:results)
            {
                System.out.println(trains.getText());
            }
            
        }

        //CHECKING THE INPUT 

        By from_input_loc=By.xpath("//input[@aria-controls='pr_id_5_list']");
        WebElement from_input=driver.findElement(from_input_loc);
        System.out.println("From : "+from_input.getAttribute("value"));

        By to_input_loc=By.xpath("//input[@aria-controls='pr_id_6_list']");
        WebElement to_input=driver.findElement(to_input_loc);
        System.out.println("To : "+to_input.getAttribute("value"));

        By date_input_loc=By.xpath("//input[@placeholder='DD/MM/YYYY *']");
        WebElement date_input=driver.findElement(date_input_loc);
        System.out.println("Date : "+date_input.getAttribute("value"));

        By class_input_loc=By.xpath("(//div[contains(@class,'ui-dropdown-label-container')]/span)[1]");
        WebElement class_input=driver.findElement(class_input_loc);
        System.out.println("Class : "+class_input.getText());

        By concession_input_loc=By.id("concessionBooking");
        WebElement concession_input=driver.findElement(concession_input_loc);
        System.out.println("Concession checked? : "+concession_input.isSelected());



    }
}
