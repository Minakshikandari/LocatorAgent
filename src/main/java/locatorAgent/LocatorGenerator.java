/* LocatorGenerator Class
 * Purpose:
  Core engine that scans the DOM and generates best possible locators
 for visible and meaningful web elements.
  Locator Priority:
  1. id (100)
  2. data-testid (90)
  3. name (80)
  4. aria-label (70)
  5. text (75/60)
  6. placeholder (60)
  7. class (40)
  8. fallback XPath (10)
 * Output:
 List of LocatorInfo with best locator and score.
 */
package locatorAgent;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class LocatorGenerator {

    public List<LocatorInfo> generate(WebDriver driver) {

        List<LocatorInfo> list = new ArrayList<>();

        // FIX 1: Correct single element collection
        List<WebElement> elements = driver.findElements(
                By.xpath("//input | //button | //a | //select | //textarea")
        );

        for (WebElement e : elements) {

            System.out.println(
                    "TAG: " + e.getTagName() +
                            " | NAME: " + e.getDomAttribute("name") +
                            " | ID: " + e.getDomAttribute("id")
            );

            if (!e.isDisplayed() && !e.isEnabled()) continue;

            LocatorInfo info = new LocatorInfo();

            String tag = e.getTagName();
            String text = e.getText();

            String id = e.getDomAttribute("id");
            String name = e.getDomAttribute("name");
            String testId = e.getDomAttribute("data-testid");
            String aria = e.getDomAttribute("aria-label");
            String placeholder = e.getDomAttribute("placeholder");
            String cls = e.getDomAttribute("class");

            info.setTagName(tag);
            info.setText(text);

            int bestScore = 0;
            String bestLocator = "";

            // 1. ID (100)
            if (id != null && !id.isBlank()) {
                bestScore = 100;
                bestLocator = "//*[@id='" + id + "']";
                info.setId(id);
            }

            // 2. data-testid (90)
            else if (testId != null && !testId.isBlank()) {
                bestScore = 90;
                bestLocator = "//*[@data-testid='" + testId + "']";
            }

            // 3. name (80)
            else if (name != null && !name.isBlank()) {
                bestScore = 80;
                bestLocator = "//*[@name='" + name + "']";
                info.setName(name);
            }

            // 4. aria-label (70)
            else if (aria != null && !aria.isBlank()) {
                bestScore = 70;
                bestLocator = "//*[@aria-label='" + aria + "']";
            }

            // 5. TEXT BASED LOCATOR (IMPORTANT IMPROVEMENT)
            else if (text != null && !text.isBlank()) {

                String normalizedText = text.trim();

                if (tag.equalsIgnoreCase("a")) {
                    bestScore = 75;
                    bestLocator = "//a[normalize-space()='" + normalizedText + "']";
                }
                else if (tag.equalsIgnoreCase("button")) {
                    bestScore = 75;
                    bestLocator = "//button[normalize-space()='" + normalizedText + "']";
                }
                else {
                    bestScore = 60;
                    bestLocator = "//*[normalize-space()='" + normalizedText + "']";
                }
            }

            // 6. CLASS (LAST OPTION)
            else if (cls != null && !cls.isBlank()) {
                String firstClass = cls.split(" ")[0];
                bestScore = 40;
                bestLocator = "//*[contains(@class,'" + firstClass + "')]";
            }

            // 7. FALLBACK
            if (bestScore == 0) {
                bestScore = 10;
                bestLocator = "//" + tag;
            }

            info.setXpath(bestLocator);
            info.setBestLocator(bestLocator);
            info.setScore(bestScore);

            list.add(info);
        }

        return list;
    }
}