package com.example;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.*;

public class CarWashService {
    public static void main(String args[]) throws Exception
    {
        WebDriver driver = new EdgeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
        driver.get("https://www.justdial.com/");
 
        //driver.findElement(By.xpath("//a[@aria-label='May be later']")).click();
       
        WebElement search = driver.findElement(By.id("main-auto"));
        search.sendKeys("car wash services");
 
        Thread.sleep(5000);
        driver.findElement(By.xpath("//a[@aria-label='May be later']")).click();
 
        search.clear();
        search.sendKeys("car wash services");

        Thread.sleep(2000);
 
        List<WebElement> suggestion = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//a[contains(@class,'search_dropanchor')]")));
        for(WebElement ele:suggestion)
        {
            String name=ele.findElement(By.xpath("./div[contains(@class,'search_text')]")).getText();
            
            if(name.contains("Car Wash Services"))
            {
                ele.click();
                break;
            }
                
        }
 
    }
}
