package locatorAgent;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Scanner;

/* LocatorAgent Class
 * Purpose:
 * This is the ENTRY POINT of the framework.
 *
 * Flow:
 * 1. Accept URL from user
 * 2. Launch browser
 * 3. Open web page
 * 4. Call LocatorGenerator (core engine)
 * 5. Send data to ExcelWriter
 * 6. Send the same data to POMGenerator to auto-build a Page Object class
 * 7. Close browser
 *
 * Output:
 * - Excel file with best locators for all elements
 * - A ready-to-use PageObject .java file, class-named after the page title
 */
public class LocatorAgent {

    public static void main(String[] args) {

        long startTime = System.currentTimeMillis();

        WebDriver driver = null;

        try (Scanner sc = new Scanner(System.in)) {

            System.out.println("Enter URL:");
            String url = sc.nextLine().trim();

            if (url.isEmpty()) {
                System.out.println("No URL provided. Exiting.");
                return;
            }

            driver = DriverFactory.getDriver();
            driver.get(url);

            // FIX: replaced Thread.sleep(3000) with an explicit wait so we don't
            // stall longer than needed on fast pages, and don't fail on slow ones.
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.presenceOfElementLocated(
                            org.openqa.selenium.By.tagName("body")));

            System.out.println("Page Title: " + driver.getTitle());

            LocatorGenerator generator = new LocatorGenerator();
            List<LocatorInfo> list = generator.generate(driver);

            ExcelWriter.write(list);
            System.out.println("Locator Ranking Excel Generated! (" + list.size() + " elements)");

            // Auto-generate the Page Object class right after the Excel report.
            // Page title becomes the class name (e.g. "Login - MyShop" -> LoginMyShopPage).
            // If the title doesn't produce a useful name, edit and rerun via:
            // POMGenerator.main(new String[]{excelPath, "LoginPage", "LoginPage.java"})
            //
            // Written into src/main/java/pages so it's picked up as a real
            // source file (with a matching "package pages;" line inside),
            // separate from this locatorAgent tooling package.
            String className = driver.getTitle();
            java.io.File pagesDir = new java.io.File("src/main/java/pages");
            if (!pagesDir.exists()) pagesDir.mkdirs();

            String outputJavaPath = new java.io.File(
                    pagesDir, className.replaceAll("[^a-zA-Z0-9]", "") + "Page.java"
            ).getPath();

            POMGenerator.generate(list, className, outputJavaPath);
            System.out.println("Page Object Generated: " + outputJavaPath);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (driver != null) driver.quit();
        }

        long endTime = System.currentTimeMillis();
        System.out.println("Total execution time: " + (endTime - startTime) + " ms");
    }
}
