package ru.otus;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Страница Inputs: поле принимает только числа")
class InputsTest {

    private static final String BASE_URL = System.getProperty("sut.url", "https://the-internet.herokuapp.com");

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver(new ChromeOptions().addArguments("--headless=new"));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("Введенное число сохраняется в поле")
    void shouldKeepNumericValue() {
        driver.get(BASE_URL + "/inputs");

        WebElement input = driver.findElement(By.tagName("input"));
        input.sendKeys("42");

        assertEquals("42", input.getDomProperty("value"), "Поле должно сохранять введенное число");
    }

    @Test
    @DisplayName("Буквы в числовое поле не вводятся")
    void shouldRejectNonNumericInput() {
        driver.get(BASE_URL + "/inputs");

        WebElement input = driver.findElement(By.tagName("input"));
        input.sendKeys("abc");

        assertEquals("", input.getDomProperty("value"), "Поле не должно принимать буквы");
    }
}
