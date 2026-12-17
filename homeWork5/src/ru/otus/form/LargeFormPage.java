package ru.otus.form;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.logging.Logger;

/**
 * Page Object формы https://the-internet.herokuapp.com/large_form
 */
public class LargeFormPage {

    private static final Logger log = Logger.getLogger(LargeFormPage.class.getName());

    private final WebDriver driver;
    private final WebDriverWait wait;

    // --- Account ---
    @FindBy(id = "first-name")
    private WebElement firstName;

    @FindBy(name = "last_name")
    private WebElement lastName;

    @FindBy(name = "email")
    private WebElement email;

    @FindBy(name = "password")
    private WebElement password;

    @FindBy(name = "nickname")
    private WebElement nickname;

    // --- Details ---
    @FindBy(id = "birthday")
    private WebElement birthday;

    @FindBy(name = "age")
    private WebElement age;

    @FindBy(id = "country")
    private WebElement country;

    @FindBy(name = "languages[]")
    private WebElement languages;

    @FindBy(id = "bio")
    private WebElement bio;

    // --- Preferences ---
    @FindBy(name = "contact")
    private List<WebElement> contactRadios;

    @FindBy(css = "input.interest")
    private List<WebElement> interestCheckboxes;

    @FindBy(id = "experience")
    private WebElement experience;

    @FindBy(name = "color")
    private WebElement color;

    // --- Terms / actions ---
    @FindBy(id = "terms")
    private WebElement terms;

    @FindBy(id = "submit")
    private WebElement submitButton;

    public LargeFormPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }

    public LargeFormPage open(String url) {
        log.info("Открываю страницу " + url);
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOf(firstName));
        return this;
    }

    public LargeFormPage fill(FormData data) {
        log.info("Заполняю поля формы");
        fillAccount(data);
        fillDetails(data);
        fillPreferences(data);
        acceptTerms();
        return this;
    }

    public LargeFormResultPage submit() {
        log.info("Нажимаю кнопку Submit");
        submitButton.click();
        return new LargeFormResultPage(driver);
    }

    private void fillAccount(FormData data) {
        type(firstName, data.getFirstName());
        type(lastName, data.getLastName());
        type(email, data.getEmail());
        typePassword(data);
        type(nickname, data.getNickname());
    }

    private void fillDetails(FormData data) {
        setValueByJs(birthday, data.getBirthday());
        type(age, data.getAge());
        new Select(country).selectByValue(data.getCountry());

        Select languagesSelect = new Select(languages);
        for (String language : data.getLanguages()) {
            languagesSelect.selectByVisibleText(language);
            log.fine("Выбран язык: " + language);
        }
        type(bio, data.getBio());
    }

    private void fillPreferences(FormData data) {
        selectContact(data.getContact());
        selectInterests(data.getInterests());
        setValueByJs(experience, data.getExperience());
        setValueByJs(color, data.getColor());
    }

    /**
     * Проверка пароля: пароль и его подтверждение должны совпадать,
     * иначе заполнение прерывается и форма не отправляется.
     */
    private void typePassword(FormData data) {
        type(password, data.getPassword());
        String entered = password.getDomProperty("value");
        if (!entered.equals(data.getPasswordConfirm())) {
            log.severe("Пароль и подтверждение не совпадают, отправка отменена");
            throw new IllegalArgumentException("Пароль и подтверждение не совпадают");
        }
        log.info("Проверка пароля пройдена: пароль и подтверждение совпадают (значение скрыто)");
    }

    private void selectContact(String contact) {
        contactRadios.stream()
                .filter(radio -> contact.equals(radio.getDomProperty("value")))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Не найден способ связи: " + contact))
                .click();
        log.fine("Выбран способ связи: " + contact);
    }

    private void selectInterests(List<String> interests) {
        for (String interest : interests) {
            interestCheckboxes.stream()
                    .filter(checkbox -> interest.equals(checkbox.getDomProperty("value")))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Не найден интерес: " + interest))
                    .click();
            log.fine("Отмечен интерес: " + interest);
        }
    }

    private void acceptTerms() {
        if (!terms.isSelected()) {
            terms.click();
        }
        log.fine("Отмечено согласие с условиями");
    }

    private void type(WebElement element, String value) {
        element.clear();
        element.sendKeys(value);
    }

    /**
     * Для полей, которые sendKeys заполняет ненадёжно (date, range, color):
     * значение выставляется скриптом с событиями input/change, как при ручном вводе.
     */
    private void setValueByJs(WebElement element, String value) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input'));"
                        + "arguments[0].dispatchEvent(new Event('change'));",
                element, value);
    }

    /**
     * Ожидаемый ключ поля в таблице результатов на странице подтверждения.
     * Используется тестами вместо «сырых» локаторов.
     */
    public static By resultValueLocator(String key) {
        return LargeFormResultPage.valueLocator(key);
    }
}
