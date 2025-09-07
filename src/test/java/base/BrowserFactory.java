package base;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;

public enum BrowserFactory {

    CHROME {

        @Override
        public WebDriver createDriver() {return new ChromeDriver(createLocalOptions());}

        @Override
        public ChromeOptions createLocalOptions(){
            ChromeOptions chromeOptions = new ChromeOptions();
            chromeOptions.setPageLoadStrategy(PageLoadStrategy.NORMAL);
            chromeOptions.setAcceptInsecureCerts(true);
            chromeOptions.addArguments("--disable-extensions");
            chromeOptions.addArguments("--allow-running-insecure-content");
            chromeOptions.addArguments("--ignore-certificate-errors");
            chromeOptions.addArguments("excludeSwitches", "enable-automation");
            chromeOptions.addArguments("--disable-web-security");
            return chromeOptions;
        }
    },

    FIREFOX {
        @Override
        public WebDriver createDriver() {
            return new FirefoxDriver(createLocalOptions());
        }

        @Override
        public FirefoxOptions createLocalOptions() {
            FirefoxOptions firefoxOptions = new FirefoxOptions();
            firefoxOptions.setPageLoadStrategy(PageLoadStrategy.NORMAL);
            firefoxOptions.setAcceptInsecureCerts(true);

            // Firefox preferences
            firefoxOptions.addPreference("security.tls.insecure_fallback_hosts", "");
            firefoxOptions.addPreference("security.insecure_connection_text.enabled", false);
            firefoxOptions.addPreference("security.insecure_field_warning.contextual.enabled", false);
            firefoxOptions.addPreference("dom.webnotifications.enabled", false);
            firefoxOptions.addPreference("media.navigator.permission.disabled", true);

            // Disable automation indicators
            firefoxOptions.addPreference("dom.webdriver.enabled", false);
            firefoxOptions.addPreference("useAutomationExtension", false);

            return firefoxOptions;
        }
    };


    public abstract WebDriver createDriver();

    public abstract AbstractDriverOptions<?> createLocalOptions();

}
