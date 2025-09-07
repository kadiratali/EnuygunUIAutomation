package gluecode;

import base.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BaseTest {

    private final static int DEFAULT_WAIT = 10;
    public final static String PAGE = "https://www.enuygun.com";
    private static final String SCREENSHOT_DIR = "target/screenshots";
    protected static final Logger LOGGER = LoggerFactory.getLogger(BaseTest.class);

    @Before
    public synchronized void setUp(Scenario scenario){
        try {
            DriverFactory.driverPool.set(DriverFactory.createInstance());
            DriverFactory.driverPool.get().manage().window().maximize();

            createScreenshotDirectory();

            openPage(PAGE);

            // Allure'ye test başlangıç bilgisi ekle
            Allure.step("Test başlatıldı: " + scenario.getName());
            scenario.log("Scenario name: " + scenario.getName());
            LOGGER.info("Test başlatıldı: {}", scenario.getName());

        } catch (Exception e) {
            LOGGER.error("Test kurulum hatası: {}", e.getMessage());
            throw new RuntimeException("Test kurulumu başarısız: " + e.getMessage(), e);
        }
    }

    @After
    public synchronized void tearDown(Scenario scenario){
        try {
            if (scenario.isFailed()) {
                handleTestFailure(scenario);
            } else {
                LOGGER.info("Test başarılı: {}", scenario.getName());
                Allure.step("Test başarıyla tamamlandı");
            }

            scenario.log("Scenario completed: " + scenario.getName());

        } catch (Exception e) {
            LOGGER.error("TearDown hatası: {}", e.getMessage());
        } finally {
            DriverFactory.closeDriver();
        }
    }

    /**
     * Test hatası durumunda çağrılır - TEK screenshot alır
     */
    private void handleTestFailure(Scenario scenario) {
        LOGGER.error("Test BAŞARISIZ: {}", scenario.getName());

        try {
            // TEK screenshot al - tüm ekler birlikte
            takeFailureScreenshot(scenario);

            // Browser bilgilerini al (screenshot içermez)
            String browserInfo = getBrowserInfo();

            // Allure'ye hata bilgisi ekle
            Allure.step("❌ Test başarısız oldu");

            // Browser info'yu text olarak ekle
            Allure.addAttachment("Browser Information", "text/plain", browserInfo);

        } catch (Exception e) {
            LOGGER.error("Failure handling hatası: {}", e.getMessage());
        }
    }


    /**
     * Browser bilgilerini al (Attachment annotation olmadan)
     */
    private String getBrowserInfo() {
        try {
            WebDriver driver = DriverFactory.driverPool.get();
            if (driver == null) return "Driver bilgisi alınamadı";

            StringBuilder browserInfo = new StringBuilder();
            browserInfo.append("Browser: ").append(driver.getClass().getSimpleName()).append("\n");
            browserInfo.append("Current URL: ").append(driver.getCurrentUrl()).append("\n");
            browserInfo.append("Page Title: ").append(driver.getTitle()).append("\n");
            browserInfo.append("Window Size: ").append(driver.manage().window().getSize()).append("\n");
            browserInfo.append("Timestamp: ").append(LocalDateTime.now()).append("\n");

            String info = browserInfo.toString();
            LOGGER.info("Browser bilgileri hazırlandı");

            return info;

        } catch (Exception e) {
            LOGGER.error("Browser bilgisi alma hatası: {}", e.getMessage());
            return "Browser bilgisi alma hatası: " + e.getMessage();
        }
    }


    /**
     * Sadece failure durumunda screenshot al
     */
    private byte[] takeFailureScreenshot(Scenario scenario) {
        try {
            WebDriver driver = DriverFactory.driverPool.get();
            if (driver == null) {
                LOGGER.warn("Driver null, screenshot alınamadı");
                return new byte[0];
            }

            // Screenshot al
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            // Dosya olarak kaydet
            saveScreenshotToFile(scenario, "FAILURE", screenshot);

            // Allure'ye ekle (sadece bir kez)
            Allure.addAttachment("Failure Screenshot", new ByteArrayInputStream(screenshot));

            LOGGER.info("Failure screenshot alındı");
            return screenshot;

        } catch (Exception e) {
            LOGGER.error("Screenshot alma hatası: {}", e.getMessage());
            return new byte[0];
        }
    }

    private void saveScreenshotToFile(Scenario scenario, String attachmentName, byte[] screenshot) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String scenarioName = scenario.getName().replaceAll("[^a-zA-Z0-9]", "_");
            String fileName = String.format("%s_%s_%s.png", scenarioName, attachmentName, timestamp);

            Path screenshotPath = Paths.get(SCREENSHOT_DIR, fileName);
            Files.write(screenshotPath, screenshot);

            LOGGER.info("Screenshot kaydedildi: {}", screenshotPath.toString());

        } catch (IOException e) {
            LOGGER.error("Screenshot dosya kaydetme hatası: {}", e.getMessage());
        }
    }


    private synchronized void openPage(String targetPage){
        DriverFactory.driverPool.get().manage().timeouts().scriptTimeout(Duration.ofMinutes(2));
        DriverFactory.driverPool.get().manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        DriverFactory.driverPool.get().manage().timeouts().implicitlyWait(Duration.ofSeconds(DEFAULT_WAIT));

        DriverFactory.driverPool.get().get(targetPage);
        WebDriverWait wait = new WebDriverWait(DriverFactory.driverPool.get(), Duration.ofSeconds(60));
        wait.until(ExpectedConditions.urlContains(targetPage));
    }

    /**
     * Screenshot klasörünü oluştur
     */
    private void createScreenshotDirectory() {
        try {
            Path screenshotPath = Paths.get(SCREENSHOT_DIR);
            if (!Files.exists(screenshotPath)) {
                Files.createDirectories(screenshotPath);
                LOGGER.info("Screenshot klasörü oluşturuldu: {}", SCREENSHOT_DIR);
            }
        } catch (IOException e) {
            LOGGER.error("Screenshot klasörü oluşturma hatası: {}", e.getMessage());
        }
    }

}
