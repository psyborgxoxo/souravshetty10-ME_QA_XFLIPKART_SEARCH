package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.time.Duration;
import java.util.Collections;
import java.util.Comparator;


// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    /*
     * TODO: Write your tests here with testng @Test annotation. 
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */

    @Test
    public void testCase01() throws InterruptedException {
        System.out.println("Start Test case: testCase01");
        driver.get("https://www.flipkart.com/");

        // Handle potential login popup
        List<WebElement> loginPopup = driver.findElements(By.xpath("//button[contains(text(),'✕')]"));
        if (!loginPopup.isEmpty()) {
            Wrappers.click(loginPopup.get(0));
        }

        // Search for "Washing Machine"
        WebElement searchBox = driver.findElement(By.name("q"));
        Wrappers.sendKeys(searchBox, "Washing Machine");
        searchBox.sendKeys(Keys.ENTER);

        // Sort by Popularity
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement popularity = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[text()='Popularity']")));
        Wrappers.click(popularity);

        // Wait for results to load after sorting
        Thread.sleep(2000); // Allow time for sorting to apply

        // Count items with rating <= 4
        List<WebElement> ratings = driver.findElements(By.xpath("//div[@class='_3LWZlK']"));
        int count = 0;
        for (WebElement ratingElement : ratings) {
            try {
                String ratingText = ratingElement.getText();
                double ratingValue = Double.parseDouble(ratingText);
                if (ratingValue <= 4.0) {
                    count++;
                }
            } catch (NumberFormatException e) {
                // Ignore elements that don't have a valid number rating
            }
        }
        System.out.println("Count of items with rating <= 4 stars: " + count);
        System.out.println("End Test case: testCase01");
    }

  

    @Test
public void testCase02() throws InterruptedException {
    System.out.println("Start Test case: testCase02");
    driver.get("https://www.flipkart.com/");

    // Handle potential login popup with multiple selectors
    List<WebElement> loginPopup = driver.findElements(By.xpath("//button[contains(text(),'✕')]"));
    if (loginPopup.isEmpty()) {
        loginPopup = driver.findElements(By.xpath("//button[@class='_2KpZ6l _2doB4z']"));
    }
    if (loginPopup.isEmpty()) {
        loginPopup = driver.findElements(By.xpath("//span[text()='✕']/parent::button"));
    }
    if (!loginPopup.isEmpty()) {
        try {
            Wrappers.click(loginPopup.get(0));
            Thread.sleep(1000); // Brief wait after closing popup
        } catch (Exception e) {
            System.out.println("Could not close popup: " + e.getMessage());
        }
    }

    // Search for "iPhone"
    WebElement searchBox = driver.findElement(By.name("q"));
    Wrappers.sendKeys(searchBox, "iPhone");
    searchBox.sendKeys(Keys.ENTER);

    // Wait for search results with multiple possible selectors
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    
    List<WebElement> items = new ArrayList<>();
    String[] possibleSelectors = {
        "//div[@data-id]//a[contains(@class, '_1fQZEK') or contains(@class, 'IRpwTa')]",
        "//div[contains(@class, '_1AtVbE')]//a",
        "//div[contains(@class, 'col-12-12')]//a",
        "//div[@data-id]//div[contains(@class, '_4rR01T')]/parent::*/parent::a",
        "//div[contains(@class, '_13oc-S')]//a",
        "//div[contains(@class, '_1YokD2')]//a"
    };
    
    // Try different selectors until we find items
    for (String selector : possibleSelectors) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(selector)));
            items = driver.findElements(By.xpath(selector));
            if (!items.isEmpty()) {
                System.out.println("Found " + items.size() + " items using selector: " + selector);
                break;
            }
        } catch (Exception e) {
            System.out.println("Selector failed: " + selector);
            continue;
        }
    }
    
    // If no items found with above selectors, try a more generic approach
    if (items.isEmpty()) {
        try {
            // Wait for any product links to appear
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(@href, '/p/')]")));
            items = driver.findElements(By.xpath("//a[contains(@href, '/p/')]"));
            System.out.println("Found " + items.size() + " items using generic product link selector");
        } catch (Exception e) {
            System.out.println("No items found with any selector");
        }
    }

    if (items.isEmpty()) {
        System.out.println("No search results found. Page might have different structure.");
        System.out.println("Current URL: " + driver.getCurrentUrl());
        System.out.println("Page title: " + driver.getTitle());
        return;
    }

    System.out.println("Processing " + items.size() + " items for discounts > 17%:");
    int itemsWithHighDiscount = 0;

    for (int i = 0; i < Math.min(items.size(), 20); i++) { // Limit to first 20 items to avoid timeout
        WebElement item = items.get(i);
        try {
            // Multiple possible discount selectors
            String[] discountSelectors = {
                ".//span[contains(text(), '% off')]",
                ".//span[contains(text(), '%')]"
            };
            
            WebElement discountElement = null;
            String discountText = "";
            
            for (String discountSelector : discountSelectors) {
                try {
                    discountElement = item.findElement(By.xpath(discountSelector));
                    discountText = discountElement.getText();
                    if (discountText.contains("%")) {
                        break;
                    }
                } catch (Exception e) {
                    continue;
                }
            }
            
            if (discountElement != null && discountText.contains("%")) {
                // Extract discount percentage
                discountText = discountText.replaceAll("[^0-9]", "").trim();
                if (!discountText.isEmpty()) {
                    int discount = Integer.parseInt(discountText);
                    
                    if (discount > 17) {
                        // Multiple possible title selectors
                        String[] titleSelectors = {
                            ".//div[@class='_4rR01T']",
                            ".//div[contains(@class, '_4rR01T')]",
                            ".//a[@class='_1fQZEK']",
                            ".//div[contains(@class, 'KzDlHZ')]",
                            ".//*[contains(@class, 'title') or contains(@class, 'name')]"
                        };
                        
                        String title = "Title not found";
                        for (String titleSelector : titleSelectors) {
                            try {
                                WebElement titleElement = item.findElement(By.xpath(titleSelector));
                                title = titleElement.getText().trim();
                                if (!title.isEmpty()) {
                                    break;
                                }
                            } catch (Exception e) {
                                continue;
                            }
                        }
                        
                        System.out.println("Title: " + title + ", Discount: " + discount + "%");
                        itemsWithHighDiscount++;
                    }
                }
            }
        } catch (Exception e) {
            // Item might not have a discount or title, skip it
            continue;
        }
    }
    
    System.out.println("Found " + itemsWithHighDiscount + " items with discount > 17%");
    System.out.println("End Test case: testCase02");
}

    @Test
    public void testCase03() throws InterruptedException {
        System.out.println("Start Test case: testCase03");
        driver.get("https://www.flipkart.com/");

        // Handle potential login popup
        List<WebElement> loginPopup = driver.findElements(By.xpath("//button[contains(text(),'✕')]"));
        if (!loginPopup.isEmpty()) {
            Wrappers.click(loginPopup.get(0));
        }

        // Search for "Coffee Mug"
        WebElement searchBox = driver.findElement(By.name("q"));
        Wrappers.sendKeys(searchBox, "Coffee Mug");
        searchBox.sendKeys(Keys.ENTER);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        // Filter by 4 stars and above
        WebElement fourStarAndUp = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@title='4★ & above']")));
        Wrappers.click(fourStarAndUp);

        Thread.sleep(2000); // Wait for filter to apply

        List<WebElement> items = driver.findElements(By.xpath("//div[@data-id]"));
        List<Item> coffeeMugs = new ArrayList<>();

        for (WebElement item : items) {
            try {
                String title = item.findElement(By.xpath(".//a[@class='s1Q9rs']")).getAttribute("title");
                String imageUrl = item.findElement(By.xpath(".//img[@class='_396cs4']")).getAttribute("src");
                String reviewsText = item.findElement(By.xpath(".//span[contains(text(),'Reviews')]")).getText().replaceAll("[^0-9]", "");
                int reviews = Integer.parseInt(reviewsText);
                coffeeMugs.add(new Item(title, imageUrl, reviews));
            } catch (Exception e) {
                // Skip items that don't match the structure
            }
        }

        coffeeMugs.sort(Comparator.comparingInt(Item::getReviews).reversed());

        System.out.println("Top 5 Coffee Mugs by Reviews:");
        for (int i = 0; i < 5 && i < coffeeMugs.size(); i++) {
            Item mug = coffeeMugs.get(i);
            System.out.println("Title: " + mug.getTitle() + ", Image URL: " + mug.getImageUrl());
        }

        System.out.println("End Test case: testCase03");
    }

    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser()
    {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 

        driver = new ChromeDriver(options);
        Wrappers.setDriver(driver);

        driver.manage().window().maximize();
    }

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();

    }

    // Helper class for testCase03
    class Item {
        private String title;
        private String imageUrl;
        private int reviews;

        public Item(String title, String imageUrl, int reviews) {
            this.title = title;
            this.imageUrl = imageUrl;
            this.reviews = reviews;
        }

        public String getTitle() {
            return title;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public int getReviews() {
            return reviews;
        }
    }
}