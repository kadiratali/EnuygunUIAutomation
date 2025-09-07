# Enuygun Web Automation

This project presents a robust and scalable web automation framework designed to streamline and accelerate the testing process. Built with the **Page Object Model (POM)** design pattern, the framework ensures a clean, maintainable, and reusable code base.

A key feature of this framework is its support for **parallel test execution**, which significantly reduces the overall test run time, making it ideal for Continuous Integration/Continuous Delivery (CI/CD) environments.

## Features and Technologies
 - Paralell Execution scenarios
 - Page Object Model
 - TestNG
 - Selenium
 - Maven
 - SLF4j
 - Allure
 - Allure Report
 - Allure Server
 - Allure CLI

## Installation
 - Install Java 21
 - Install Maven
 - Install Allure

## Running Tests
```
  - mvn clean install -DskipTests  
  - mvn test -Dcucumber.filter.tags="@Regression"
```

## Creating Report

After running your tests, you can generate and view a detailed test report using Allure. The report is generated from the test results and can be opened in your browser.
```
 allure generate [results_folder]/allure-results -o target/r
 allure open target/r
```

# Flight Analysis Automation

Bu proje **Java + Selenium + Cucumber** kullanılarak geliştirilmiştir.  
Amaç, uçuş fiyatlarının analiz edilmesi ve sonuçların **grafik** ile görselleştirilmesidir.

---

## 🚀 Nasıl Çalışır?
1. `FlightAnalysis.feature` dosyası çalıştırılır.
2. Senaryo başarıyla tamamlandıktan sonra aşağıdaki çıktılar oluşturulur:
    - **`flight_prices.png`** → Uçuş fiyatlarını gösteren heatmap grafiği
    - **`flights.csv`** → Uçuş bilgilerini içeren CSV dosyası

---

## 📊 Heatmap Çıktısı
`flight_prices.png` dosyası aşağıdaki gibi bir görselleştirme sağlar:

![img.png](img.png)

---

## 📂 Çıktı Dosyaları
- `flight_prices.png` → Fiyat dağılım grafiği
- `flights.csv` → Uçuş detaylarının listesi


    


## License

MIT