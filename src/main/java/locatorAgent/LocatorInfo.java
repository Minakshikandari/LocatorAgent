/* LocatorInfo Class
  Purpose:
 This is a POJO (Plain Old Java Object) used to store information about each web element and its generated locators.
  Each object represents ONE element in the DOM.
  Stored Data:
 - tag name (input, button, etc.)
  - text
 - id attribute
 - name attribute
 - generated XPath
  - generated CSS selector
 - best locator chosen by ranking
  - score of locator quality
 Why needed:
 Helps transfer structured data from LocatorGenerator to ExcelWriter.*/
package locatorAgent;

public class LocatorInfo {

    private String tagName;
    private String text;

    private String id;
    private String name;
    private String css;
    private String xpath;

    private String bestLocator;
    private int score;

    public String getTagName() { return tagName; }
    public void setTagName(String tagName) { this.tagName = tagName; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCss() { return css; }
    public void setCss(String css) { this.css = css; }

    public String getXpath() { return xpath; }
    public void setXpath(String xpath) { this.xpath = xpath; }

    public String getBestLocator() { return bestLocator; }
    public void setBestLocator(String bestLocator) { this.bestLocator = bestLocator; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
}