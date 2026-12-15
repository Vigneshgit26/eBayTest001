package com.eBaytests.pages;

import com.eBaytests.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page object for the eBay sign-in page.
 * eBay uses a two-step flow: username -> Continue, then password -> Sign in.
 * NOTE: eBay changes its markup from time to time. If a test fails to find an
 * element, inspect the page (F12) and update the locators below.
 */
public class LoginPage extends BasePage {

    private final By usernameInput = By.id("userid");
    private final By continueButton = By.id("signin-continue-btn");
    private final By passwordInput = By.id("pass");
    private final By signInButton = By.id("sgnBt");
    private final By errorMessage =
            By.cssSelector("#userid-err, #pass-err, #errormsg, [role='alert']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(ConfigReader.get("login.url"));
        return this;
    }

    public boolean isLoginFormDisplayed() {
        return isVisible(usernameInput) && isVisible(continueButton);
    }

    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    public LoginPage clickContinue() {
        click(continueButton);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public LoginPage clickSignIn() {
        click(signInButton);
        return this;
    }

    /** Runs the full two-step login. */
    public void login(String username, String password) {
        enterUsername(username).clickContinue();
        enterPassword(password).clickSignIn();
    }

    public boolean isPasswordFieldMasked() {
        return "password".equals(waitForVisible(passwordInput).getAttribute("type"));
    }

    public boolean isErrorDisplayed() {
        return isVisible(errorMessage);
    }

    public String getErrorText() {
        return getText(errorMessage);
    }

    /** True once the browser has left the sign-in pages (successful login). */
    public boolean isLoggedIn() {
        try {
            return wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("signin")));
        } catch (TimeoutException e) {
            return false;
        }
    }
}