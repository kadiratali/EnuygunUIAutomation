package base;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DriverFactory {

    public static final InheritableThreadLocal<WebDriver> driverPool = new InheritableThreadLocal<>();
    protected static final Logger LOGGER = LoggerFactory.getLogger(DriverFactory.class);

    // Default browser - can be overridden by system property or environment variable
    private static final String DEFAULT_BROWSER = "CHROME";

    /**
     * Creates a WebDriver instance using the default browser (Chrome)
     */
    public static synchronized WebDriver createInstance() {
        return createInstance(getBrowserFromConfig());
    }

    /**
     * Creates a WebDriver instance for the specified browser
     * @param browserName the browser to use (CHROME or FIREFOX)
     */
    public static synchronized WebDriver createInstance(String browserName) {
        if (driverPool.get() != null) {
            return driverPool.get();
        }

        try {
            BrowserFactory browserFactory = BrowserFactory.valueOf(browserName.toUpperCase());
            LOGGER.info("Initializing {} browser...", browserName);

            WebDriver driver = browserFactory.createDriver();
            driverPool.set(driver);

            LOGGER.info("{} browser initialized successfully", browserName);
            return driver;

        } catch (IllegalArgumentException e) {
            LOGGER.error("Unsupported browser type: {}", browserName);
            throw new IllegalArgumentException("Unsupported browser type: " + browserName +
                    ". Supported browsers: CHROME, FIREFOX", e);
        } catch (Exception e) {
            LOGGER.error("Failed to initialize {} browser: {}", browserName, e.getMessage());
            throw new RuntimeException("Failed to initialize browser: " + browserName, e);
        }
    }

    /**
     * Creates a WebDriver instance using Browser enum
     * @param browser the browser enum to use
     */
    public static synchronized WebDriver createInstance(Browser browser) {
        return createInstance(browser.name());
    }

    /**
     * Gets the browser configuration from system properties or environment variables
     * Priority: System Property -> Environment Variable -> Default (CHROME)
     */
    private static String getBrowserFromConfig() {
        // Check system property first
        String browser = System.getProperty("browser");
        if (browser != null && !browser.trim().isEmpty()) {
            return browser.trim().toUpperCase();
        }

        // Check environment variable
        browser = System.getenv("BROWSER");
        if (browser != null && !browser.trim().isEmpty()) {
            return browser.trim().toUpperCase();
        }

        // Return default
        return DEFAULT_BROWSER;
    }

    /**
     * Closes the current WebDriver session and cleans up resources
     */
    public static void closeDriver() {
        WebDriver driver = driverPool.get();
        if (driver != null) {
            try {
                LOGGER.info("Closing WebDriver session...");
                driver.manage().deleteAllCookies();
                driver.quit();
                LOGGER.info("WebDriver session closed successfully");
            } catch (Exception e) {
                LOGGER.warn("Error occurred while closing WebDriver: {}", e.getMessage());
            } finally {
                driverPool.remove();
            }
        }
    }

    /**
     * Gets the current WebDriver instance (if any)
     * @return current WebDriver instance or null if none exists
     */
    public static WebDriver getDriver() {
        return driverPool.get();
    }

    /**
     * Checks if a WebDriver instance is currently active
     * @return true if driver exists, false otherwise
     */
    public static boolean hasActiveDriver() {
        return driverPool.get() != null;
    }
}