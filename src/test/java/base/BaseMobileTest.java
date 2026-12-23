package base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.net.URI;
import java.time.Duration;

public abstract class BaseMobileTest {

    protected AndroidDriver driver;

    @BeforeMethod
    public void setUpDriver() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(Config.get("android.platformName"))
                .setAutomationName(Config.get("android.automationName"))
                .setDeviceName(Config.get("android.deviceName"))
                .setAppPackage(Config.get("android.appPackage"))
                .setAppActivity(Config.get("android.appActivity"))
                .setNoReset(false)
                .setAutoGrantPermissions(true)
                .setNewCommandTimeout(Duration.ofSeconds(180));

        String app = Config.get("android.app");
        if (!app.isBlank()) {
            options.setApp(app);
        }
        String chromeDriver = Config.chromeDriver();
        if (!chromeDriver.isBlank()) {
            options.setChromedriverExecutable(chromeDriver);
        }

        driver = new AndroidDriver(URI.create(Config.get("appium.serverUrl")).toURL(), options);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }
}
