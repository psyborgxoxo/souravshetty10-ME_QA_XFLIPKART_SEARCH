package demo.wrappers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class Wrappers {
    private static WebDriver driver;
    private static WebDriverWait wait;
    
    /**
     * Set the WebDriver instance and initialize WebDriverWait
     * @param webDriver ChromeDriver instance
     */
    public static void setDriver(ChromeDriver webDriver) {
        driver = webDriver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    
    /**
     * Click on a WebElement with explicit wait
     * @param element WebElement to click
     */
    public static void click(WebElement element) {
        try {
            // Wait for element to be clickable
            wait.until(ExpectedConditions.elementToBeClickable(element));
            element.click();
        } catch (Exception e) {
            System.err.println("Error clicking element: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Send keys to a WebElement with explicit wait
     * @param element WebElement to send keys to
     * @param text Text to send
     */
    public static void sendKeys(WebElement element, String text) {
        try {
            // Wait for element to be visible
            wait.until(ExpectedConditions.visibilityOf(element));
            element.clear(); // Clear any existing text
            element.sendKeys(text);
        } catch (Exception e) {
            System.err.println("Error sending keys to element: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Send keys followed by Enter key
     * @param element WebElement to send keys to
     * @param text Text to send
     */
    public static void sendKeysAndEnter(WebElement element, String text) {
        try {
            wait.until(ExpectedConditions.visibilityOf(element));
            element.clear();
            element.sendKeys(text);
            element.sendKeys(Keys.ENTER);
        } catch (Exception e) {
            System.err.println("Error sending keys and Enter to element: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Wait for element to be visible
     * @param element WebElement to wait for
     * @return WebElement once visible
     */
    public static WebElement waitForElementToBeVisible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }
    
    /**
     * Wait for element to be clickable
     * @param element WebElement to wait for
     * @return WebElement once clickable
     */
    public static WebElement waitForElementToBeClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }
    
    /**
     * Get text from WebElement with explicit wait
     * @param element WebElement to get text from
     * @return String text content
     */
    public static String getText(WebElement element) {
        try {
            wait.until(ExpectedConditions.visibilityOf(element));
            return element.getText();
        } catch (Exception e) {
            System.err.println("Error getting text from element: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Check if element is displayed
     * @param element WebElement to check
     * @return boolean true if displayed
     */
    public static boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get the current WebDriver instance
     * @return WebDriver instance
     */
    public static WebDriver getDriver() {
        return driver;
    }
    
    /**
     * Find element using multiple selectors as fallback
     * @param selectors Array of XPath selectors to try
     * @return WebElement if found, null otherwise
     */
    public static WebElement findElementWithFallback(String[] selectors) {
        for (String selector : selectors) {
            try {
                List<WebElement> elements = driver.findElements(By.xpath(selector));
                if (!elements.isEmpty()) {
                    return elements.get(0);
                }
            } catch (Exception e) {
                continue;
            }
        }
        return null;
    }
    
    /**
     * Find elements using multiple selectors as fallback
     * @param selectors Array of XPath selectors to try
     * @return List of WebElements
     */
    public static List<WebElement> findElementsWithFallback(String[] selectors) {
        for (String selector : selectors) {
            try {
                List<WebElement> elements = driver.findElements(By.xpath(selector));
                if (!elements.isEmpty()) {
                    return elements;
                }
            } catch (Exception e) {
                continue;
            }
        }
        return new ArrayList<>();
    }
    
    /**
     * Wait for presence of element located by XPath with timeout
     * @param xpath XPath selector
     * @param timeoutSeconds Timeout in seconds
     * @return WebElement if found
     */
    public static WebElement waitForElementByXPath(String xpath, int timeoutSeconds) {
        WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return customWait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(xpath)));
    }
    
    /**
     * Find elements by XPath with wait
     * @param xpath XPath selector
     * @return List of WebElements
     */
    public static List<WebElement> findElementsByXPath(String xpath) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(xpath)));
            return driver.findElements(By.xpath(xpath));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
    
    /**
     * Scroll to element to make it visible
     * @param element WebElement to scroll to
     */
    public static void scrollToElement(WebElement element) {
        try {
            ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView(true);", element);
            Thread.sleep(500); // Brief pause after scrolling
        } catch (Exception e) {
            System.err.println("Error scrolling to element: " + e.getMessage());
        }
    }
    
    /**
     * Get attribute value from WebElement
     * @param element WebElement
     * @param attributeName Attribute name
     * @return Attribute value
     */
    public static String getAttribute(WebElement element, String attributeName) {
        try {
            wait.until(ExpectedConditions.visibilityOf(element));
            return element.getAttribute(attributeName);
        } catch (Exception e) {
            System.err.println("Error getting attribute: " + e.getMessage());
            return "";
        }
    }
}