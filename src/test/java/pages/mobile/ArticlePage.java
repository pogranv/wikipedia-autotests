package pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ArticlePage {

    private static final String WEBVIEW = "WEBVIEW_org.wikipedia";

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    private final By heading = By.cssSelector("h1");
    private final By references = By.cssSelector("#References");

    public ArticlePage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public String heading() {
        switchToArticle();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(heading)).getText().trim();
    }

    public String scrollToReferences() {
        switchToArticle();
        WebElement section = wait.until(ExpectedConditions.presenceOfElementLocated(references));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", section);
        return wait.until(ExpectedConditions.visibilityOf(section)).getText().trim();
    }

    private void switchToArticle() {
        if (WEBVIEW.equals(driver.getContext())) {
            return;
        }
        wait.until(d -> driver.getContextHandles().contains(WEBVIEW));
        driver.context(WEBVIEW);
        for (String handle : driver.getWindowHandles()) {
            driver.switchTo().window(handle);
            if (!driver.findElements(heading).isEmpty()) {
                return;
            }
        }
    }
}
