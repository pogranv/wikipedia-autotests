package base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class BaseWebTest {

    private static final Pattern CHROME_VERSION = Pattern.compile("(\\d+\\.\\d+\\.\\d+\\.\\d+)");

    protected WebDriver driver;

    @BeforeMethod
    public void setUpDriver() throws IOException, InterruptedException {
        ChromeOptions options = new ChromeOptions();
        String binary = Config.chromeBinary();
        WebDriverManager manager = WebDriverManager.chromedriver()
                .cachePath(driverCache().toString());
        if (!binary.isBlank()) {
            options.setBinary(binary);
            manager.browserVersion(readChromeVersion(binary));
        }
        manager.setup();

        if (Config.flag("web.headless", true)) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,900");
        options.addArguments("--disable-gpu");
        options.addArguments("--lang=en-US");

        ChromeDriverService service = new ChromeDriverService.Builder()
                .usingDriverExecutable(Path.of(manager.getDownloadedDriverPath()).toFile())
                .build();
        driver = new ChromeDriver(service, options);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    private static Path driverCache() throws IOException {
        Path cache = Path.of(System.getProperty("user.dir"), ".toolchain", "wdm");
        Files.createDirectories(cache);
        return cache;
    }

    private static String readChromeVersion(String binary) throws IOException, InterruptedException {
        Process process = new ProcessBuilder(binary, "--version")
                .redirectErrorStream(true)
                .start();
        String output = new String(process.getInputStream().readAllBytes());
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IllegalStateException("Chrome version command failed: " + output);
        }
        Matcher matcher = CHROME_VERSION.matcher(output);
        if (!matcher.find()) {
            throw new IllegalStateException("Cannot parse Chrome version from: " + output);
        }
        return matcher.group(1);
    }
}
