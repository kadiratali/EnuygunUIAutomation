package testrunners;

import base.Browser;
import base.DriverFactory;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Parameters;

/**
 * Cucumber testlerini çalıştırmak için kullanılan TestNG test runner sınıfıdır.
 * Bu sınıf, özellik dosyalarını (`features`) ve adım tanımlama dosyalarını (`glue`)
 * belirterek Cucumber'ı yapılandırır.
 * <p>
 * Cross-browser testing desteği ile birlikte hem Chrome hem Firefox'ta testler çalıştırılabilir.
 * <p>
 * {@link CucumberOptions} anotasyonu, Cucumber'ın nasıl çalışacağını tanımlar:
 * <ul>
 * <li>`tags`: Hangi senaryoların çalıştırılacağını belirler. Genellikle
 * komut satırı argümanları ile dinamik olarak ayarlanır.</li>
 * <li>`features`: Özellik dosyalarının yolunu belirtir.</li>
 * <li>`glue`: Adım tanımlama (step definition) dosyalarının bulunduğu paketi belirtir.</li>
 * <li>`plugin`: Test sonuçlarını Allure raporlama aracıyla entegre etmek için kullanılır.</li>
 * </ul>
 */
@CucumberOptions(
        tags = "${cucumber.filter.tags}",
        features = "${cucumber.features}",
        glue = "gluecode",
        plugin = {
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm",
                "pretty"
        }
)
public class TestRunner extends AbstractTestNGCucumberTests {

    private static final Logger LOGGER = LoggerFactory.getLogger(TestRunner.class);
    private static final ThreadLocal<String> BROWSER_THREAD_LOCAL = new ThreadLocal<>();

    /**
     * Test sınıfı başlamadan önce çalışır.
     * Browser konfigürasyonunu ayarlar ve loglar.
     *
     * @param browserName TestNG XML'den gelen browser parametresi
     */
    @BeforeClass(alwaysRun = true)
    @Parameters("browser")
    public void setUp(String browserName) {
        if (browserName == null || browserName.trim().isEmpty()) {
            browserName = getBrowserFromConfig();
        }

        BROWSER_THREAD_LOCAL.set(browserName.toUpperCase());
        LOGGER.info("Test sınıfı başlatılıyor - Browser: {}", browserName);

        validateBrowser(browserName);
    }

    /**
     * Test sınıfı bittikten sonra çalışır.
     * Thread local değişkenleri temizler.
     */
    @AfterClass(alwaysRun = true)
    public void tearDown() {
        String browser = BROWSER_THREAD_LOCAL.get();
        LOGGER.info("Test sınıfı tamamlandı - Browser: {}", browser);
        BROWSER_THREAD_LOCAL.remove();

        if (DriverFactory.hasActiveDriver()) {
            LOGGER.warn("WebDriver session still active, closing...");
            DriverFactory.closeDriver();
        }
    }

    /**
     * TestNG'nin senaryoları paralel olarak çalıştırmasına olanak tanıyan veri sağlayıcı metodu.
     * Bu metot, {@link AbstractTestNGCucumberTests#scenarios()} metodunu geçersiz kılarak
     * testlerin aynı anda farklı thread'lerde çalışmasını sağlar.
     *
     * @return Cucumber senaryolarını içeren bir Object dizisi.
     */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }

    /**
     * Mevcut thread için browser adını döndürür.
     *
     * @return Browser adı (CHROME veya FIREFOX)
     */
    public static String getCurrentBrowser() {
        String browser = BROWSER_THREAD_LOCAL.get();
        return browser != null ? browser : getBrowserFromConfig();
    }

    /**
     * Browser konfigürasyonunu sistem özelliklerinden veya environment variable'lardan alır.
     * Öncelik sırası: System Property -> Environment Variable -> Default (CHROME)
     *
     * @return Browser adı
     */
    private static String getBrowserFromConfig() {
        // System property kontrolü
        String browser = System.getProperty("browser");
        if (browser != null && !browser.trim().isEmpty()) {
            return browser.trim().toUpperCase();
        }

        // Environment variable kontrolü
        browser = System.getenv("BROWSER");
        if (browser != null && !browser.trim().isEmpty()) {
            return browser.trim().toUpperCase();
        }

        // Default browser
        return "CHROME";
    }

    /**
     * Browser'ın desteklenip desteklenmediğini kontrol eder.
     *
     * @param browserName Kontrol edilecek browser adı
     * @throws IllegalArgumentException Eğer browser desteklenmiyorsa
     */
    private void validateBrowser(String browserName) {
        try {
            Browser.valueOf(browserName.toUpperCase());
        } catch (IllegalArgumentException e) {
            String supportedBrowsers = String.join(", ",
                    java.util.Arrays.stream(Browser.values())
                            .map(Browser::name)
                            .toArray(String[]::new));

            LOGGER.error("Desteklenmeyen browser: {}. Desteklenen browserlar: {}",
                    browserName, supportedBrowsers);

            throw new IllegalArgumentException(
                    String.format("Desteklenmeyen browser: %s. Desteklenen browserlar: %s",
                            browserName, supportedBrowsers), e);
        }
    }
}