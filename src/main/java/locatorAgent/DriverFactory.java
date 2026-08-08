package locatorAgent;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
  /*DriverFactory Class
 Purpose:
 This class is responsible for creating and configuring the WebDriver instance.
  Why we use it:
  Instead of creating ChromeDriver in every class, we centralize browser setup here.
 This improves reusability and maintainability.
 * Returns:
 * WebDriver instance (Chrome browser)*/

public class DriverFactory {
    public static WebDriver getDriver() {

            WebDriver driver = new ChromeDriver();
            driver.manage().window().maximize();
            return driver;
        }
    }
