package com.example;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.io.FileHandler;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Unit test for simple App.
 */
public class AppTest 
{
    WebDriver driver=null;
    TrainSearch train_search=null;

    String expected_origin,expected_destination,expected_class,expected_date;
    boolean expected_statusOfConcessionBox;

    @BeforeClass
    public void setup()
    {
        this.driver=new EdgeDriver();
        train_search=new TrainSearch(driver);
        this.train_search.navigate_to();
        this.train_search.dismiss_all_alerts();
    }

    @Test(priority = 1)
    public void testValidPage()
    {
        System.out.println(train_search.is_at());
        Assert.assertTrue(train_search.is_at(),"UnExpected URL encountered...");
    }

    @Test(priority = 2,dependsOnMethods = "testValidPage")
    public void testOriginAndDestination() throws Exception
    {
        train_search.choose_origin("Hyd", "HYDERABAD DECAN - HYB (SECUNDERABAD)");
        train_search.choose_destination("Pune", "PUNE JN - PUNE");

        String origin = train_search.getOrigin();
        String destination = train_search.getDestination();

        Assert.assertTrue(origin.toUpperCase().contains("HYDERABAD DECAN - HYB (SECUNDERABAD)"),
                "Origin input mismatch. Actual: " + origin);
        Assert.assertTrue(destination.toUpperCase().contains("PUNE JN - PUNE"),
                "Destination input mismatch. Actual: " + destination);

        this.expected_origin=origin;
        this.expected_destination=destination;
    }

    @Test(priority = 3,dependsOnMethods = "testOriginAndDestination")
    public void testTravelClass() throws Exception
    {
        train_search.choose_class("Sleeper (SL)");
        Thread.sleep(2000);
        //System.out.println(train_search.get_class());
        Assert.assertEquals(train_search.get_class(), "Sleeper (SL)","Travel class input mismatch. Actual: "+train_search.get_class());
        this.expected_class="Sleeper (SL)";
    }

    @Test(priority = 5,dependsOnMethods = "testTravelDate")
    public void testDisabilityConcessionChecked() throws Exception
    {
        train_search.check_personWithDisabilityConcession();
        Assert.assertTrue(train_search.is_personWithDisabilityConcession_checked(),"Person with disability checkbox is not selected");
        this.expected_statusOfConcessionBox=train_search.is_personWithDisabilityConcession_checked();
    }

    @Test(priority = 4,dependsOnMethods = "testTravelClass")
    public void testTravelDate()    {
        train_search.choose_journey_date(4);

        DateTimeFormatter time_format=DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String day= LocalDate.now().plusDays(4).format(time_format);
        Assert.assertEquals(train_search.get_travel_date(),day,"Travel date input mismatch. Actual: "+train_search.get_travel_date());

        this.expected_date=day;
    }

    @Test(priority = 6,dependsOnMethods ={
            "testOriginAndDestination",
            "testTravelClass",
            "testDisabilityConcessionChecked",
            "testTravelDate"
    })
    public void testSearchBtnClick() throws Exception
    {
        File search_ss_src=((TakesScreenshot)driver).getScreenshotAs(OutputType.FILE);
        File search_ss_dest=new File("./snaps/train-search.png");
        FileHandler.copy(search_ss_src,search_ss_dest);

        train_search.click_search_btn();
    }

    @Test(priority = 7,dependsOnMethods = "testSearchBtnClick")
    public void validateResultCount()
    {
        int result_count=train_search.get_result_count();
        int result_size=train_search.get_results();

        Assert.assertEquals(result_count,result_size,"Result count doesn't match with number of results fount. Result count: "+result_count+" Results found: "+result_size);
    }

    @Test(priority = 8,dependsOnMethods = {"testSearchBtnClick","testOriginAndDestination"})
    public void validateOriginInput()
    {
        String origin_actual=train_search.getInputOrigin();

        Assert.assertEquals(origin_actual,this.expected_origin,"Actual and Expected origin mismatched");
    }

    @Test(priority = 9,dependsOnMethods = {"testSearchBtnClick","testOriginAndDestination"})
    public void validateDestinationInput()
    {
        String destination_actual=train_search.getInputDestination();

        Assert.assertEquals(destination_actual,this.expected_destination,"Actual and Expected destination mismatched");
    }

    @Test(priority = 10,dependsOnMethods = {"testSearchBtnClick","testTravelDate"})
    public void validateDateInput()
    {
        String date_actual=train_search.getInputTravelDate();
        String date_expected=train_search.get_travel_date();

        Assert.assertEquals(date_actual,this.expected_date,"Actual and Expected date mismatched");
    }

    @Test(priority = 11,dependsOnMethods = {"testSearchBtnClick","testTravelClass"})
    public void validateCLassInput()
    {
        String class_actual=train_search.getInputTravelClass();
        String class_expected=train_search.get_class();

        Assert.assertEquals(class_actual,this.expected_class,"Actual and Expected class mismatched");
    }

    @Test(priority = 12,dependsOnMethods = {"testSearchBtnClick","testDisabilityConcessionChecked"})
    public void validateDisabilityConcessionChecked()
    {
        boolean class_actual=train_search.isInputConcessionChecked();
        boolean class_expected=train_search.is_personWithDisabilityConcession_checked();

        Assert.assertEquals(class_actual,this.expected_statusOfConcessionBox,"Actual and Expected status of the concession box mismatched");
    }

    @AfterClass
    public void tearDown() throws Exception
    {
        File search_ss_src=((TakesScreenshot)driver).getScreenshotAs(OutputType.FILE);
        File search_ss_dest=new File("./snaps/train-list.png");
        FileHandler.copy(search_ss_src,search_ss_dest);
    }
}
