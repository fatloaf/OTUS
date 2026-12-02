package ru.otus;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Страница Login: вход валидным пользователем")
class LoginTest {

    private static final String BASE_URL = System.getProperty("sut.url", "https://the-internet.herokuapp.com");
    private static final String VALID_USERNAME = "tomsmith";
    private static final String VALID_PASSWORD = "SuperSecretPassword!";

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver(new ChromeOptions().addArguments("--start-fullscreen"));
        wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("Вход с валидными кредами ведет на secure area")
    void shouldLoginWithValidCredentials() {
        driver.get(BASE_URL + "/login");

        driver.findElement(By.id("username")).sendKeys(VALID_USERNAME);
        driver.findElement(By.id("password")).sendKeys(VALID_PASSWORD);
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        String flash = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("flash"))).getText();
        assertTrue(flash.contains("You logged into a secure area!"),
                "Ожидалось сообщение об успешном входе, получено: " + flash);
        assertTrue(driver.getCurrentUrl().contains("/secure"), "После входа ожидается переход на /secure");
    }
}
