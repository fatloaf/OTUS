package ru.otus.factory;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Locale;

/**
 * Фабрика WebDriver: создаёт драйвер по имени с заданными (если были) options.
 * <p>
 * Примеры использования:
 * <pre>
 * WebDriver wd = WebDriverFactory.createNewDriver("chrome");
 *
 * FirefoxOptions options = new FirefoxOptions();
 * WebDriver wd = WebDriverFactory.createNewDriver("firefox", options);
 * </pre>
 */
public final class WebDriverFactory {

    private static final String CHROME = "chrome";
    private static final String FIREFOX = "firefox";
    private static final String EDGE = "edge";

    private WebDriverFactory() {
    }

    /**
     * Создаёт драйвер по имени с настройками по умолчанию.
     */
    public static WebDriver createNewDriver(String webDriverName) {
        return createNewDriver(webDriverName, null);
    }

    /**
     * Создаёт драйвер по имени; если options переданы, применяет их.
     *
     * @param webDriverName имя браузера: chrome / firefox / edge
     * @param options       настройки драйвера (ChromeOptions, FirefoxOptions, EdgeOptions...), могут быть null
     * @return соответствующий имени экземпляр WebDriver
     */
    public static WebDriver createNewDriver(String webDriverName, MutableCapabilities options) {
        String name = normalize(webDriverName);
        return switch (name) {
            case CHROME -> new ChromeDriver(toType(options, ChromeOptions.class, CHROME));
            case FIREFOX -> new FirefoxDriver(toType(options, FirefoxOptions.class, FIREFOX));
            case EDGE -> new EdgeDriver(toType(options, EdgeOptions.class, EDGE));
            default -> throw new IllegalArgumentException(
                    "Неизвестный браузер: '" + webDriverName + "'. Доступны: chrome, firefox, edge");
        };
    }

    /**
     * Сокращённый псевдоним create() из задания.
     */
    public static WebDriver create(String webDriverName, MutableCapabilities options) {
        return createNewDriver(webDriverName, options);
    }

    public static WebDriver create(String webDriverName) {
        return createNewDriver(webDriverName);
    }

    private static String normalize(String webDriverName) {
        if (webDriverName == null || webDriverName.isBlank()) {
            throw new IllegalArgumentException("Имя вебдрайвера обязательно (chrome / firefox / edge)");
        }
        return webDriverName.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Приводит options к нужному типу: если options не переданы — создаёт настройки по умолчанию.
     */
    private static <T extends MutableCapabilities> T toType(MutableCapabilities options, Class<T> type, String browserName) {
        if (options == null) {
            try {
                return type.getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Не удалось создать options для " + browserName, e);
            }
        }
        if (!type.isInstance(options)) {
            throw new IllegalArgumentException(
                    "Options " + options.getClass().getSimpleName()
                            + " не подходят для браузера '" + browserName + "'");
        }
        return type.cast(options);
    }
}
