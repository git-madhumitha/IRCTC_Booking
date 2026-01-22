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
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
public class TrainSearch{
    private WebDriver driver=null;
    private WebDriverWait wait=null;
    private final String url="https://www.irctc.co.in/nget/train-search";

    private By dialog_box1_loc=By.xpath("//button[text()='OK']");
    private By dialog_box2_loc=By.xpath("//button[text()='Later']");

    private By search_from_loc=By.xpath("//input[@role='searchbox' and contains(@aria-label,'From')]");
    private By auto_search_results_fromloc=By.cssSelector("#pr_id_1_list li");

    private By search_to_loc=By.xpath("//input[@role='searchbox' and contains(@aria-label,'To')]");
    private By auto_search_results_toloc=By.cssSelector("#pr_id_2_list li");

    private By travelclass_dropdown_loc=By.xpath("(//span[contains(@class,'ui-dropdown-label')])[1]");
    private By travelclass_auto_search_loc=By.xpath("//p-dropdownitem/li");

    private By concession_checkbox_loc=By.id("concessionBooking");
    private By confirmation_btn_loc=By.xpath("//div[contains(@class,'ui-dialog-footer')]/button[contains(@class,ui-confirmdialog-acceptbutton)]");

    private By calendar_loc=By.xpath("//span[contains(@class,'ui-calendar')]/input");

    private By search_btn_loc=By.xpath("//button[text()='Search']");

    private By result_label_loc=By.xpath("//*[contains(text(),'Results for')]");
    private By result_container_loc=By.xpath("//div[contains(@class,'form-group') and contains(@class,'bull-back') and contains(@class,'border-all')]//div[contains(@class,'train-heading')]/strong");

    private By from_input_loc=By.xpath("//input[@aria-controls='pr_id_5_list']");
    private By to_input_loc=By.xpath("//input[@aria-controls='pr_id_6_list']");
    private By date_input_loc=By.xpath("//input[@placeholder='DD/MM/YYYY *']");
    private By class_input_loc=By.xpath("(//div[contains(@class,'ui-dropdown-label-container')]/span)[1]");
    private By concession_input_loc=By.id("concessionBooking");


    public TrainSearch(WebDriver driver)
    {
        this.driver=driver;
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        this.wait=new WebDriverWait(driver,Duration.ofSeconds(10));
    }

    public void navigate_to()
    {
        if (!driver.getCurrentUrl().equals(url)) {
            driver.get(url);
        }
    }

    public boolean is_at()
    {
        String current_url=driver.getCurrentUrl();

        return current_url.startsWith(this.url);
    }

    public void dismiss_all_alerts()
    {
        WebElement dialog_box1=wait.until(ExpectedConditions.presenceOfElementLocated(this.dialog_box1_loc));
        dialog_box1.click();

        WebElement dialog_box2=wait.until(ExpectedConditions.presenceOfElementLocated(this.dialog_box2_loc));
        dialog_box2.click();
    }

    public void choose_origin(String from_hint,String from_location) throws Exception
    {
        WebElement search_from=driver.findElement(this.search_from_loc);
        search_from.sendKeys(from_hint);

        Thread.sleep(5000);

        List<WebElement> auto_search_results=driver.findElements(this.auto_search_results_fromloc);

        for(WebElement search_result:auto_search_results)
        {
            if(search_result.getText().contains(from_location))
            {
                search_result.click();
                break;
            }
        }
    }

    public String getOrigin()
    {
        WebElement search_from=driver.findElement(this.search_from_loc);
        return search_from.getAttribute("value");
    }

    public void choose_destination(String to_hint,String to_location) throws Exception
    {
        WebElement search_to=driver.findElement(this.search_to_loc);
        search_to.sendKeys(to_hint);

        Thread.sleep(8000);

        List<WebElement> auto_search_results=driver.findElements(this.auto_search_results_toloc);
    
        for(WebElement search_result:auto_search_results)
        {
            if(search_result.getText().contains(to_location))
            {
                search_result.click();
                break;
            }
        }
    }

    public String getDestination()
    {
        WebElement search_to=driver.findElement(this.search_to_loc);
        return search_to.getAttribute("value");
    }

    public void choose_class(String travelclass) throws Exception
    {
        driver.findElement(this.travelclass_dropdown_loc).click();

        Thread.sleep(5000);

        List<WebElement> travel_class=driver.findElements(this.travelclass_auto_search_loc);

        for(WebElement element:travel_class)
        {
            if(element.getText().contains(travelclass))
            {
                element.click();
            }
        }
    }

    public String get_class()
    {
        return driver.findElement(this.travelclass_dropdown_loc).getText();
    }

    public void check_personWithDisabilityConcession()
    {
        WebElement concession_checkbox=driver.findElement(this.concession_checkbox_loc);
        ((JavascriptExecutor)driver).executeScript("arguments[0].click()", concession_checkbox);

        WebElement confirmation_btn=driver.findElement(this.confirmation_btn_loc);
        confirmation_btn.click();
    }

    public boolean is_personWithDisabilityConcession_checked()
    {
        WebElement concession_checkbox=driver.findElement(this.concession_checkbox_loc);
        return concession_checkbox.isSelected();
    }

    public void choose_journey_date(int howManyDays)
    {
        DateTimeFormatter time_format=DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String day=LocalDate.now().plusDays(howManyDays).format(time_format);
        
        WebElement calendar=driver.findElement(this.calendar_loc);
        calendar.clear();

        Actions actions=new Actions(driver);
        actions.moveToElement(calendar).click()
                .keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL) // select all
                .sendKeys(Keys.DELETE)                                   // clear old value
                .sendKeys(day)                                       // type new date
                .sendKeys(Keys.TAB)                                      // blur: trigger validation/bindings
                .build().perform();
    }

    public String get_travel_date()
    {
        WebElement calendar=driver.findElement(this.calendar_loc);
        return calendar.getAttribute("value");
    }

    public void click_search_btn()
    {

        driver.findElement(By.xpath("//button[text()='Search']")).click();
    }

    public int get_result_count()
    {
        WebElement result_label=driver.findElement(this.result_label_loc);
        String result_count=result_label.getText().split(" ")[0];
        return Integer.parseInt(result_count);
    }

    public int get_results()
    {
        List<WebElement> results=driver.findElements(this.result_container_loc);
        return results.size();
    }

    public String getInputOrigin()
    {
        WebElement from_input=driver.findElement(from_input_loc);
        //System.out.println("From : "+from_input.getAttribute("value"));
        return from_input.getAttribute("value");
    }

    public String getInputDestination()
    {
        WebElement to_input=driver.findElement(this.to_input_loc);
        //System.out.println("To : "+to_input.getAttribute("value"));
        return to_input.getAttribute("value");
    }

    public String getInputTravelDate()
    {
        WebElement date_input=driver.findElement(date_input_loc);
        //System.out.println("Date : "+date_input.getAttribute("value"));
        return date_input.getAttribute("value");
    }

    public String getInputTravelClass()
    {
        WebElement class_input=driver.findElement(class_input_loc);
        //System.out.println("Class : "+class_input.getText());
        return class_input.getText();
    }

    public boolean isInputConcessionChecked()
    {
        WebElement concession_input=driver.findElement(concession_input_loc);
        //System.out.println("Concession checked? : "+concession_input.isSelected());
        return concession_input.isSelected();
    }

}