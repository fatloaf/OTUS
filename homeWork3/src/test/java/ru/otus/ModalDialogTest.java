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

@DisplayName("Страница Native Dialog: модальное окно")
class ModalDialogTest {

    private static final String BASE_URL = System.getProperty("sut.url", "https://the-internet.herokuapp.com");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver(new ChromeOptions().addArguments("--kiosk"));
        wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("Модальное окно открывается по кнопке и закрывается по Cancel")
    void shouldOpenAndCloseModalDialog() {
        driver.get(BASE_URL + "/dialog");

        driver.findElement(By.id("open-modal")).click();
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("modal-dialog"))).isDisplayed(),
                "Модальное окно должно открыться по кнопке");

        driver.findElement(By.id("modal-cancel")).click();
        assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("modal-dialog"))),
                "Модальное окно должно закрыться по Cancel");

        String result = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("result"))).getText();
        assertTrue(result.contains("closed with: cancel"),
                "После Cancel ожидалось сообщение о закрытии диалога, получено: " + result);
    }
}
