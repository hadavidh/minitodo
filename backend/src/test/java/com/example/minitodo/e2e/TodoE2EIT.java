package com.example.minitodo.e2e;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URL;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class TodoE2EIT {

  WebDriver driver;
  WebDriverWait wait;
  String baseUrl;

  @BeforeEach
  void setUp() throws Exception {
    baseUrl = System.getProperty("app.baseUrl", "http://localhost:4173");

    ChromeOptions options = new ChromeOptions();
    options.addArguments("--headless=new");
    options.addArguments("--no-sandbox");
    options.addArguments("--disable-dev-shm-usage");

    String remoteUrl = System.getProperty("selenium.remoteUrl", "");
    if (!remoteUrl.isBlank()) {
      driver = new RemoteWebDriver(new URL(remoteUrl), options);
    } else {
      WebDriverManager.chromedriver().setup();
      driver = new ChromeDriver(options);
    }

    wait = new WebDriverWait(driver, Duration.ofSeconds(10));
  }

  @AfterEach
  void tearDown() {
    if (driver != null) {
      driver.quit();
    }
  }

  @Test
  void user_can_add_toggle_and_delete_todo() {
    driver.get(baseUrl);

    WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='todo-input']")));
    input.sendKeys("Write Selenium test");

    driver.findElement(By.cssSelector("[data-testid='todo-add']")).click();

    WebElement firstRow = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='todo-row']")));
    assertThat(firstRow.getText()).contains("Write Selenium test");

    WebElement checkbox = firstRow.findElement(By.cssSelector("input[type='checkbox']"));
    checkbox.click();
    wait.until(d -> checkbox.isSelected());

    firstRow.findElement(By.cssSelector("[data-testid='todo-delete']")).click();

    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("[data-testid='todo-row']")));
  }
}
