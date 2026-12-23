package pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WikiHomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By searchInput = By.id("searchInput");
    private final By searchButton = By.cssSelector("#search-form button[type='submit']");
    private final By searchLanguage = By.id("searchLanguage");
    private final By englishLink = By.id("js-link-box-en");

    public WikiHomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl);
    }

    public boolean isSearchVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput)).isDisplayed();
    }

    public void search(String query) {
        selectEnglish();
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
        input.clear();
        input.sendKeys(query);
        wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();
        wait.until(ExpectedConditions.urlContains("en.wikipedia.org/wiki/"));
    }

    private void selectEnglish() {
        WebElement language = wait.until(ExpectedConditions.presenceOfElementLocated(searchLanguage));
        try {
            new Select(language).selectByValue("en");
        } catch (ElementNotInteractableException exception) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value='en'; arguments[0].dispatchEvent(new Event('change'));",
                    language);
        }
    }

    public void openEnglish() {
        wait.until(ExpectedConditions.elementToBeClickable(englishLink)).click();
        wait.until(ExpectedConditions.urlContains("en.wikipedia.org"));
    }
}
