package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class MainPage {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    private final By homeTab = By.xpath("//android.widget.TextView[@text='Home']");
    private final By searchTab = By.xpath("//android.widget.TextView[@text='Search']");
    private final By skip = By.xpath("//android.widget.TextView[@text='Skip']");
    private final By close = AppiumBy.accessibilityId("Close");
    private final By forward = AppiumBy.accessibilityId("Forward");
    private final By next = AppiumBy.accessibilityId("Next");

    public MainPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void waitUntilHome() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(homeTab),
                ExpectedConditions.presenceOfElementLocated(forward)
        ));
        for (int step = 0; step < 8 && !isVisible(homeTab); step++) {
            if (clickIfPresent(skip) || clickIfPresent(close) || clickIfPresent(forward) || clickIfPresent(next)) {
                continue;
            }
            break;
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(homeTab));
    }

    public boolean isHomeVisible() {
        return isVisible(homeTab);
    }

    public boolean isSearchTabVisible() {
        return isVisible(searchTab);
    }

    private boolean isVisible(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    private boolean clickIfPresent(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        if (elements.isEmpty() || !elements.get(0).isDisplayed()) {
            return false;
        }
        WebElement element = elements.get(0);
        element.click();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.stalenessOf(element));
        } catch (TimeoutException ignored) {
            // The next onboarding page can keep a control with the same locator.
        }
        return true;
    }
}
