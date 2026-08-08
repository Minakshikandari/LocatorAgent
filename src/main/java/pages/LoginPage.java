package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

public class LoginPage {

    // "Shop" button
    @FindBy(xpath = "//button[normalize-space()='Shop']")
    WebElement shopButton;

    // "About us" a
    @FindBy(xpath = "//a[normalize-space()='About us']")
    WebElement aboutUsLink;

    // "logo-icon" a
    @FindBy(xpath = "//*[contains(@class,'logo-icon')]")
    WebElement logoIconLink;

    // "search__icon" a
    @FindBy(xpath = "//*[contains(@class,'search__icon')]")
    WebElement searchIconLink;

    // "Shopping cart with 0 items" button
    @FindBy(xpath = "//*[@aria-label='Shopping cart with 0 items']")
    WebElement shoppingCartButton;

    // "Home" a
    @FindBy(xpath = "//a[normalize-space()='Home']")
    WebElement homeLink;

    // "email" input
    @FindBy(xpath = "//*[@id='field-email']")
    WebElement emailField;

    // "password" input
    @FindBy(xpath = "//*[@id='field-password']")
    WebElement passwordField;

    // "transition-colors" button
    @FindBy(xpath = "//*[contains(@class,'transition-colors')]")
    WebElement transitionColorsButton;

    // "Sign In" button
    @FindBy(xpath = "//button[normalize-space()='Sign In']")
    WebElement signInButton;

    // "Create an account" a
    @FindBy(xpath = "//a[normalize-space()='Create an account']")
    WebElement createAccountLink;

    // "Forgot your password?" a
    @FindBy(xpath = "//a[normalize-space()='Forgot your password?']")
    WebElement forgotPasswordLink;

    public LoginPage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    /** Clicks "Shop" button. */
    public void clickShopButton() {
        shopButton.click();
    }

    /** Clicks "About us" a. */
    public void clickAboutUsLink() {
        aboutUsLink.click();
    }

    /** Clicks "logo-icon" a. */
    public void clickLogoIconLink() {
        logoIconLink.click();
    }

    /** Clicks "search__icon" a. */
    public void clickSearchIconLink() {
        searchIconLink.click();
    }

    /** Clicks "Shopping cart with 0 items" button. */
    public void clickShoppingCartButton() {
        shoppingCartButton.click();
    }

    /** Clicks "Home" a. */
    public void clickHomeLink() {
        homeLink.click();
    }

    /** Types the given value into "email" input. */
    public void enterEmailField(String value) {
        emailField.sendKeys(value);
    }

    /** Types the given value into "password" input. */
    public void enterPasswordField(String value) {
        passwordField.sendKeys(value);
    }

    /** Clicks "transition-colors" button. */
    public void clickTransitionColorsButton() {
        transitionColorsButton.click();
    }

    /** Clicks "Sign In" button. */
    public void clickSignInButton() {
        signInButton.click();
    }

    /** Clicks "Create an account" a. */
    public void clickCreateAccountLink() {
        createAccountLink.click();
    }

    /** Clicks "Forgot your password?" a. */
    public void clickForgotPasswordLink() {
        forgotPasswordLink.click();
    }

    // Elements skipped by POMGenerator (low-confidence locators):
    // Skipped (score 10, too brittle): //a
}
