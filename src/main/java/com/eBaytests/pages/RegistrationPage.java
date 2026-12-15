package com.eBaytests.pages;

import com.eBaytests.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page object for the eBay "Create an account" form (Personal tab).
 *
 * Locators match on likely ids/names AND on the visible label, because the
 * exact ids could not be confirmed. Once you know the real ids, you can
 * shorten each locator to just By.id(...).
 */
public class RegistrationPage extends BasePage {

    private final By registerLink = By.xpath("//a[normalize-space()='register']");

    private final By personalTab = By.xpath(
            "//*[(self::button or @role='tab' or @role='radio' or self::label or self::span)"
                    + " and normalize-space()='Personal']");

    private final By firstNameInput = By.xpath(
            "//input[@id='firstname' or @name='firstname' or @name='firstName'"
                    + " or @aria-label='First name' or @placeholder='First name']"
                    + " | //label[normalize-space()='First name']/following::input[1]");

    private final By lastNameInput = By.xpath(
            "//input[@id='lastname' or @name='lastname' or @name='lastName'"
                    + " or @aria-label='Last name' or @placeholder='Last name']"
                    + " | //label[normalize-space()='Last name']/following::input[1]");

    private final By emailInput = By.xpath(
            "//input[@id='Email' or @id='email' or @name='email' or @type='email'"
                    + " or @aria-label='Email' or @placeholder='Email']"
                    + " | //label[normalize-space()='Email']/following::input[1]");

    private final By passwordInput = By.xpath(
            "//input[@id='password' or @name='password' or @type='password'"
                    + " or @aria-label='Password' or @placeholder='Password']"
                    + " | //label[normalize-space()='Password']/following::input[1]");

    private final By createAccountButton = By.xpath(
            "//button[normalize-space()='Create personal account']"
                    + " | //button[@id='EMAIL_REG_FORM_SUBMIT']");

    private final By errorMessage = By.cssSelector(
            "[id$='-err'], [id$='error'], [role='alert'], .inline-notice--attention");

    public RegistrationPage(WebDriver driver) {
        super(driver);
    }

    /** Direct URL. eBay may redirect automated sessions to a CAPTCHA. */
    public RegistrationPage open() {
        driver.get(ConfigReader.get("signup.url"));
        return selectPersonalTab();
    }

    /** Same path a person takes: homepage, then the "register" link. */
    public RegistrationPage openViaHomepage() {
        driver.get("https://www.ebay.com");
        click(registerLink);
        return selectPersonalTab();
    }

    /** The form can open on the Business tab, so always switch to Personal. */
    public RegistrationPage selectPersonalTab() {
        click(personalTab);
        waitForVisible(firstNameInput);
        return this;
    }

    public boolean isFormDisplayed() {
        return isVisible(firstNameInput) && isVisible(lastNameInput)
                && isVisible(emailInput) && isVisible(passwordInput)
                && isVisible(createAccountButton);
    }

    public RegistrationPage enterFirstName(String value) {
        type(firstNameInput, value);
        return this;
    }

    public RegistrationPage enterLastName(String value) {
        type(lastNameInput, value);
        return this;
    }

    public RegistrationPage enterEmail(String value) {
        type(emailInput, value);
        return this;
    }

    public RegistrationPage enterPassword(String value) {
        type(passwordInput, value);
        return this;
    }

    public RegistrationPage fillForm(String first, String last, String email, String password) {
        return enterFirstName(first).enterLastName(last).enterEmail(email).enterPassword(password);
    }

    /** Moves focus out of the password field, which triggers inline validation. */
    public RegistrationPage blurPasswordField() {
        waitForVisible(passwordInput).sendKeys(Keys.TAB);
        return this;
    }

    public boolean isSubmitEnabled() {
        return waitForVisible(createAccountButton).isEnabled();
    }

    /** Clicks Create account. Does nothing if the button is disabled. */
    public RegistrationPage attemptSubmit() {
        try {
            click(createAccountButton);
        } catch (TimeoutException e) {
            // Button disabled: the form itself blocked the submission.
        }
        return this;
    }

    public boolean isPasswordMasked() {
        return "password".equals(waitForVisible(passwordInput).getAttribute("type"));
    }

    public boolean isErrorDisplayed() {
        return isVisible(errorMessage);
    }

    public String getErrorText() {
        return getText(errorMessage);
    }

    /** True once the browser has left the sign-up form. */
    public boolean hasLeftSignupPage() {
        try {
            return wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("signup.ebay")));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Failure-message helper: shows where the browser is and which fields were not found. */
    public String describeMissingFields() {
        java.util.Map<String, By> fields = new java.util.LinkedHashMap<>();
        fields.put("personalTab", personalTab);
        fields.put("firstname", firstNameInput);
        fields.put("lastname", lastNameInput);
        fields.put("email", emailInput);
        fields.put("password", passwordInput);
        fields.put("createAccountButton", createAccountButton);

        StringBuilder missing = new StringBuilder();
        fields.forEach((name, by) -> {
            if (driver.findElements(by).isEmpty()) missing.append(name).append(' ');
        });
        return "URL=" + driver.getCurrentUrl() + " | title=" + driver.getTitle()
                + " | missing: " + missing;
    }
}