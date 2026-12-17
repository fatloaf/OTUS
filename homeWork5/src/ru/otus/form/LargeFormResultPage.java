package ru.otus.form;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.logging.Logger;

/**
 * Page Object страницы подтверждения отправки формы
 * (заголовок "Form Submitted" и таблица #submitted-data).
 */
public class LargeFormResultPage {

    private static final Logger log = Logger.getLogger(LargeFormResultPage.class.getName());

    private final WebDriver driver;
    private final WebDriverWait wait;

    public LargeFormResultPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String getHeader() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("h3"))).getText();
    }

    /**
     * Значение поля из таблицы результатов по его ключу (например, "first_name").
     */
    public String getSubmittedValue(String key) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(valueLocator(key))).getText();
    }

    static By valueLocator(String key) {
        return By.xpath("//table[@id='submitted-data']//td[text()='" + key + "']/following-sibling::td");
    }
}
