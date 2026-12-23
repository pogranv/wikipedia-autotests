package pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WikiArticlePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By heading = By.id("firstHeading");
    private final By content = By.id("mw-content-text");

    public WikiArticlePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String heading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(heading)).getText().trim();
    }

    public boolean isContentVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(content)).isDisplayed();
    }
}
