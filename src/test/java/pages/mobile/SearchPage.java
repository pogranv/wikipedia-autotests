package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class SearchPage {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    private final By searchTab = By.xpath("//android.widget.TextView[@text='Search']");
    private final By closePromo = AppiumBy.accessibilityId("Close");
    private final By searchCard = By.id("org.wikipedia:id/search_card");
    private final By searchField = By.id("org.wikipedia:id/search_src_text");

    public SearchPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void openArticle(String title) {
        openSearchField();
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(searchField));
        field.click();
        field.clear();
        field.sendKeys(title);
        By result = By.xpath("//android.widget.TextView[@text=\"" + title + "\"]");
        wait.until(ExpectedConditions.elementToBeClickable(result)).click();
    }

    private void openSearchField() {
        wait.until(ExpectedConditions.elementToBeClickable(searchTab)).click();
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(closePromo),
                ExpectedConditions.visibilityOfElementLocated(searchCard),
                ExpectedConditions.visibilityOfElementLocated(searchField)
        ));
        List<WebElement> closeButtons = driver.findElements(closePromo);
        if (!closeButtons.isEmpty() && closeButtons.get(0).isDisplayed()) {
            closeButtons.get(0).click();
        }
        if (!isVisible(searchField)) {
            wait.until(ExpectedConditions.elementToBeClickable(searchCard)).click();
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchField));
    }

    private boolean isVisible(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }
}
