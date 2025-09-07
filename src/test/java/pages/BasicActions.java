package pages;

import base.DriverFactory;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static gluecode.BaseTest.PAGE;

public abstract class BasicActions {

    public static final int DEFAULT_WAIT = 30;
    public static final int IMPLICIT_DEFAULT_WAIT = 10;
    WebDriver driver = DriverFactory.driverPool.get();
    public WebDriverWait wait;
    SecureRandom random = new SecureRandom();
    private Actions actions;

    /**
     * WebDriver'ı bir JavascriptExecutor nesnesine dönüştürür ve döndürür.
     * Bu, JavaScript kodlarını çalıştırmak için kullanılır.
     *
     * @return JavascriptExecutor nesnesi.
     */
    protected JavascriptExecutor getJSExecutor() {
        return (JavascriptExecutor) driver;
    }

    /**
     * Sürücü nesnesini ve varsayılan bekleme süresini (DEFAULT_WAIT) kullanarak
     * sayfa nesnelerini başlatır.
     * Elementlerin yüklenmesini beklemek için WebDriverWait nesnesini başlatır.
     */
    public BasicActions() {
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, DEFAULT_WAIT), this);
        wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_WAIT));
        actions = new Actions(driver);
    }

    /**
     * Tarayıcıyı belirtilen URL'ye yönlendirir.
     *
     * @param name Yönlendirilecek sayfanın URL adı.
     */
    public void goToUrl(String name) {
        driver.navigate().to(PAGE + name);
    }

    /**
     * Belirtilen elementin görünür olduğunu doğrular ve eğer görünür değilse
     * hata mesajı fırlatır.
     *
     * @param by      Elementin konumu (By sınıfı).
     * @param message Elementin görünür olmaması durumunda fırlatılacak hata mesajı.
     * @param timeout İsteğe bağlı bekleme süresi (saniye cinsinden). Varsayılan DEFAULT_WAIT'tir.
     */
    public void assertVisible(By by, String message, int... timeout) {
        int timeoutFinal = timeout.length == 0 ? DEFAULT_WAIT : timeout[0];
        Assert.assertTrue(isElementVisible(by, timeoutFinal), message);
    }

    /**
     * Belirtilen elementin belirtilen süre içinde görünür olup olmadığını kontrol eder.
     *
     * @param by                Elementin konumu (By sınıfı).
     * @param timeOutInSeconds  Maksimum bekleme süresi (saniye cinsinden).
     * @return Element görünürse true, aksi halde false.
     */
    protected boolean isElementVisible(By by, int timeOutInSeconds) {
        boolean isVisible;
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(timeOutInSeconds));
            FluentWait<WebDriver> waitSeconds = new WebDriverWait(driver, Duration.ofSeconds(timeOutInSeconds))
                    .ignoring(NoSuchElementException.class)
                    .pollingEvery(Duration.ofMillis(300));

            isVisible = waitSeconds.until(ExpectedConditions.visibilityOfElementLocated(by)).isDisplayed();
        } catch (Exception e) {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(IMPLICIT_DEFAULT_WAIT));
            return false;
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(IMPLICIT_DEFAULT_WAIT));
        return isVisible;
    }

    /**
     * Belirtilen elemente tıklar. Eğer tıklama hatası oluşursa (StaleElementReferenceException veya
     * ElementClickInterceptedException), tekrar deneme yapar.
     *
     * @param by Elementin konumu (By sınıfı).
     */
    public void clickElement(By by) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(by));
            driver.findElement(by).click();
        } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
            driver.findElement(by).click();
        }
    }

    /**
     * Güncel sınıfın adını kullanarak bir Logger nesnesi oluşturur.
     * Loglama işlemleri için kullanılır.
     *
     * @return Logger nesnesi.
     */
    public static Logger logger() {
        String declaringClass = Thread.currentThread().getStackTrace()[2].getClassName();
        return LoggerFactory.getLogger(declaringClass);
    }

    /**
     * JavaScript kullanarak belirtilen elemente tıklar.
     *
     * @param element Tıklanacak WebElement nesnesi.
     */
    public void clickJs(WebElement element) {
        try {
            getJSExecutor().executeScript("arguments[0].click();", element);
        } catch (Exception e) {
            Assert.fail("Elemente tıklanılamadı Hata " + e);
        }
    }

    /**
     * Belirtilen konuma uyan tüm elementleri bulur ve bir liste olarak döndürür.
     *
     * @param by Elementlerin konumu (By sınıfı).
     * @return Bulunan WebElement'lerin listesi. Eğer element bulunamazsa boş liste döner.
     */
    public List<WebElement> findElements(By by) {
        List<WebElement> elementList = new ArrayList<>();
        try {
            elementList = driver.findElements(by);
        } catch (Exception e) {
            logger().error(by + " Element Listesi Bulunamadı" + e.getMessage());
        }
        return elementList;
    }

    /**
     * Belirtilen aralıkta (başlangıç ve bitiş dahil) rastgele bir tam sayı üretir.
     *
     * @param start Rastgele sayının başlangıç değeri.
     * @param end   Rastgele sayının bitiş değeri.
     * @return Üretilen rastgele sayı.
     */
    public int randomNumber(int start, int end) {
        int randomNum = 0;
        if (start > end) {
            Assert.fail();
        } else {
            randomNum = random.nextInt((end - start) + 1) + start;
        }
        return randomNum;
    }

    /**
     * Belirtilen süre içinde ve dinamik bekleme ayarlarıyla bir element bulur.
     * Eğer element görünür değilse NoSuchElementException veya StaleElementReferenceException hatalarını göz ardı eder.
     *
     * @param by      Elementin konumu (By sınıfı).
     * @param timeout Maksimum bekleme süresi (saniye cinsinden).
     * @return Bulunan WebElement nesnesi.
     */
    public WebElement findElement(By by, int timeout) {
        FluentWait<WebDriver> webDriverFluentWait = waitDynamic(timeout)
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);

        return webDriverFluentWait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    /**
     * Belirtilen saniye cinsinden bekleme süresiyle bir WebDriverWait nesnesi oluşturur.
     *
     * @param seconds Bekleme süresi (saniye cinsinden).
     * @return WebDriverWait nesnesi.
     */
    public WebDriverWait waitDynamic(int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    /**
     * Belirtilen elemente kadar sayfayı kaydırır.
     *
     * @param element Sayfanın kaydırılacağı WebElement nesnesi.
     */
    public void scrollToElement(WebElement element) {
        try {
            if (element != null) {
                scrollTo(element.getLocation().getX(), element.getLocation().getY());
            }
        } catch (Exception e) {
            String declaringClass = Thread.currentThread().getStackTrace()[2].getClassName();
            Assert.fail("");
        }
    }

    /**
     * Belirtilen X ve Y koordinatlarına kadar sayfayı kaydırmak için JavaScript çalıştırır.
     *
     * @param x X koordinatı.
     * @param y Y koordinatı.
     */
    protected void scrollTo(int x, int y) {
        String jsScroll = String.format("window.scrollTo(%d, %d)", x, y);
        executeJs(jsScroll, true);
    }

    /**
     * Belirtilen JavaScript kodunu çalıştırır.
     *
     * @param js   Çalıştırılacak JavaScript kodu.
     * @param wait Kodun tamamlanmasını bekleyip beklemediğini belirten boolean değer.
     * @return JavaScript kodunun döndürdüğü nesne.
     */
    protected Object executeJs(String js, boolean wait) {
        return wait ? getJSExecutor().executeScript(js, "") : getJSExecutor().executeAsyncScript(js, "");
    }

    /**
     * Belirtilen elemente bir metin gönderir. İsteğe bağlı olarak ENTER tuşuna basar.
     *
     * @param by        Metnin gönderileceği elementin konumu (By sınıfı).
     * @param value     Gönderilecek metin.
     * @param pressEnter Metin gönderildikten sonra ENTER'a basılacaksa true, aksi halde false.
     */
    public void sendKeyElement(By by, String value, boolean pressEnter) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(by));
            driver.findElement(by).sendKeys(value);
            if (pressEnter) {
                driver.findElement(by).sendKeys(Keys.ENTER);
            }
        } catch (Exception e) {
            driver.findElement(by).sendKeys(value);
            if (pressEnter) {
                driver.findElement(by).sendKeys(Keys.ENTER);
            }
        }
    }

    /**
     * Sayfanın sonuna kadar kaydırır.
     */
    public void scrollToPageEnd() {
        try {
            executeJs("window.scrollTo(0, document.body.scrollHeight)", true);
            timeUnitMilliSeconds(5);
        } catch (TimeoutException e) {
            Assert.fail("Page Scrolling Failed " + e.getMessage());
        }
    }

    /**
     * Belirtilen milisaniye cinsinden bekleme süresi sağlar.
     *
     * @param milliSeconds Bekleme süresi (milisaniye cinsinden).
     */
    protected void timeUnitMilliSeconds(int milliSeconds){
        try {
            TimeUnit.MILLISECONDS.sleep(milliSeconds);
        }catch (InterruptedException e){
            logger().error("Time Unit MilliSeconds Error %s ".formatted(e.getMessage()));
            Thread.currentThread().interrupt();
        }
    }

    /**
     * İki değerin eşit olduğunu doğrular.
     *
     * @param actual  Gerçekleşen değer.
     * @param expected Beklenen değer.
     * @param message Eşit olmaması durumunda fırlatılacak hata mesajı.
     * @param <T>     Karşılaştırılan değerlerin tipi.
     */
    public <T> void assertEquals(T actual, T expected, String message){
        Assert.assertEquals(actual, expected, message);
    }

    /**
     * Belirtilen elementin görünür olup olmadığını kontrol eder ve eğer görünürse tıklar.
     * Pop-up'ları veya geçici bildirimleri kapatmak için kullanılır.
     *
     * @param selector Elementin konumu (By sınıfı).
     * @param timeout  Bekleme süresi (saniye cinsinden).
     */
    public void closePopup(By selector, int timeout){
        if (isElementVisible(selector, timeout)){
            clickElement(selector);
        }
    }

    /**
     * Belirtilen elementin görünen metnini alır.
     *
     * @param locator Elementin konumu (By sınıfı).
     * @return Elementin metni.
     */
    public String getText(By locator){
        return findElement(locator, 5).getText();
    }

    /**
     * Belirtilen elementin bir niteliğinin (attribute) değerini alır.
     * Eğer nitelik yoksa boş bir dize döndürür.
     *
     * @param locator   Elementin konumu (By sınıfı).
     * @param attribute Alınacak niteliğin adı.
     * @return Nitelik değeri veya boş dize.
     */
    protected String getAttribute(By locator, String attribute){
        String attr = findElement(locator, 5).getAttribute(attribute);
        return attr == null ? "" : attr;
    }

    /**
     * Aria-valuenow değerini okuyarak hedef saate kadar slider'ı kaydırır
     * @param targetHour Hedef saat (10-24 arası)
     */
    public void slideToHour(int targetHour, By locator) {

        int targetAriaValue = targetHour * 60; // Saat 16 = 960
        slideToAriaValue(targetAriaValue, locator);
    }

    /**
     * Mevcut aria-valuenow'dan hedef değere kadar slider'ı kaydırır
     * @param targetAriaValue Hedef aria-valuenow değeri
     */
    public void slideToAriaValue(int targetAriaValue, By locator) {
        try {
            WebElement handle = driver.findElement(locator);

            // Mevcut değeri oku
            int currentValue = getCurrentAriaValue(locator);
            System.out.println("Başlangıç aria-valuenow: " + currentValue + " (Saat: " + ariaValueToHour(currentValue) + ")");
            System.out.println("Hedef aria-valuenow: " + targetAriaValue + " (Saat: " + ariaValueToHour(targetAriaValue) + ")");

            // Handle'a focus ver
            handle.click();
            Thread.sleep(500);

            // Hedef değere göre hareket et
            if (currentValue < targetAriaValue) {
                // Sağa kaydır (saat artır)
                slideRight(currentValue, targetAriaValue, locator);
            } else if (currentValue > targetAriaValue) {
                // Sola kaydır (saat azalt)
                slideLeft(currentValue, targetAriaValue, locator);
            } else {
                System.out.println("Slider zaten hedef değerde!");
                return;
            }

            // Son kontrol
            int finalValue = getCurrentAriaValue(locator);
            System.out.println("Final aria-valuenow: " + finalValue + " (Saat: " + ariaValueToHour(finalValue) + ")");

        } catch (Exception e) {
            throw new RuntimeException("Slider kaydırılamadı: " + e.getMessage());
        }
    }

    /**
     * Slider'ı sağa kaydırır (saat artırır)
     */
    private void slideRight(int currentValue, int targetValue, By locator) throws InterruptedException {
        WebElement handle = driver.findElement(locator);

        while (getCurrentAriaValue(locator) < targetValue) {
            int beforeMove = getCurrentAriaValue(locator);

            // Klavye ile sağa hareket
            actions.sendKeys(handle, Keys.ARROW_RIGHT).perform();
            Thread.sleep(100);

            int afterMove = getCurrentAriaValue(locator);
            System.out.println("Sağa hareket: " + beforeMove + " -> " + afterMove);

            // Sonsuz döngü koruması
            if (beforeMove == afterMove) {
                // Klavye çalışmadıysa mouse ile dene
                actions.dragAndDropBy(handle, 10, 0).perform();
                Thread.sleep(500);

                if (getCurrentAriaValue(locator) == beforeMove) {
                    System.out.println("Slider hareket etmiyor, çıkılıyor...");
                    break;
                }
            }
        }
    }

    /**
     * Slider'ı sola kaydırır (saat azaltır)
     */
    private void slideLeft(int currentValue, int targetValue, By locator) throws InterruptedException {
        WebElement handle = driver.findElement(locator);

        while (getCurrentAriaValue(locator) > targetValue) {
            int beforeMove = getCurrentAriaValue(locator);

            // Klavye ile sola hareket
            actions.sendKeys(handle, Keys.ARROW_LEFT).perform();
            Thread.sleep(100);

            int afterMove = getCurrentAriaValue(locator);
            System.out.println("Sola hareket: " + beforeMove + " -> " + afterMove);

            // Sonsuz döngü koruması
            if (beforeMove == afterMove) {
                // Klavye çalışmadıysa mouse ile dene
                actions.dragAndDropBy(handle, -10, 0).perform();
                Thread.sleep(200);

                if (getCurrentAriaValue(locator) == beforeMove) {
                    System.out.println("Slider hareket etmiyor, çıkılıyor...");
                    break;
                }
            }
        }
    }

    /**
     * Mevcut aria-valuenow değerini oku
     */
    public int getCurrentAriaValue(By locator) {
        try {
            WebElement handle = driver.findElement(locator);
            String ariaValue = handle.getAttribute("aria-valuenow");
            return Integer.parseInt(ariaValue);
        } catch (Exception e) {
            System.out.println("Aria-valuenow okunamadı: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Aria-valuenow değerini saat formatına çevir
     */
    public int ariaValueToHour(int ariaValue) {
        return ariaValue / 60;
    }

    /**
     * Fiyat metninden sayısal değer çıkar
     */
    public double parsePriceFromText(String priceText) {
        try {
            if (priceText == null || priceText.trim().isEmpty()) {
                return 0.0;
            }

            // "3.041" -> "3041" dönüştür
            String cleanPrice = priceText
                    .replaceAll("[^0-9.,]", "") // Sadece rakam ve nokta/virgül bırak
                    .replace(".", "") // Binlik ayracı noktasını kaldır
                    .replace(",", "."); // Virgülü ondalık nokta yap

            if (cleanPrice.isEmpty()) {
                return 0.0;
            }

            return Double.parseDouble(cleanPrice);

        } catch (NumberFormatException e) {
            logger().info("Parse hatası: " + priceText + " -> " + e.getMessage());
            return 0.0;
        }
    }


    /**
     * Lottie animasyonunun görünmez olmasını bekle (DOM'da kalabilir ama görünmez)
     */
    public void waitForLottieAnimationToBeInvisible(By locator) {
        try {
            System.out.println("Lottie animasyonunun görünmez olması bekleniyor...");

            // Element görünmez olana kadar bekle
            boolean isInvisible = wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));

            if (isInvisible) {
                System.out.println("✅ Lottie animasyonu görünmez hale geldi!");
            }

        } catch (Exception e) {
            System.out.println("⚠️ Lottie animasyonu belirlenen sürede görünmez olmadı!");
            Assert.fail("Lottie animasyonu görünmez olmadı", e);
        }
    }

}