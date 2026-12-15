package com.eBaytests.tests;

import com.eBaytests.base.BaseTest;
import com.eBaytests.pages.LoginPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * eBay login scenarios.
 *
 * Valid credentials are never stored in code. Supply them at run time:
 *   mvn test -Debay.username=you@example.com -Debay.password=secret
 * or set the EBAY_USERNAME / EBAY_PASSWORD environment variables.
 */
public class LoginTest extends BaseTest {

    private static String credential(String property, String envVar) {
        String value = System.getProperty(property);
        return (value != null && !value.isBlank()) ? value : System.getenv(envVar);
    }

    @DataProvider(name = "invalidUsernames")
    public Object[][] invalidUsernames() {
        return new Object[][]{
                {"no-such-user-zz81734@example.com"},
                {"not an email or username !!!"},
                {"   "}
        };
    }

    @Test(description = "TC01: Sign-in page loads with the username field and Continue button")
    public void loginPageLoads() {
        LoginPage login = new LoginPage(driver).open();
        Assert.assertTrue(login.isLoginFormDisplayed(), "Login form should be visible");
    }

    @Test(description = "TC02: Empty username shows an error")
    public void emptyUsernameShowsError() {
        LoginPage login = new LoginPage(driver).open();
        login.clickContinue();
        Assert.assertTrue(login.isErrorDisplayed(), "An error should appear for an empty username");
    }

    @Test(dataProvider = "invalidUsernames",
            description = "TC03: Unknown or malformed username is rejected")
    public void invalidUsernameShowsError(String username) {
        LoginPage login = new LoginPage(driver).open();
        login.enterUsername(username).clickContinue();
        Assert.assertTrue(login.isErrorDisplayed(),
                "An error should appear for username: '" + username + "'");
    }

    @Test(description = "TC04: Valid username with a wrong password is rejected")
    public void wrongPasswordShowsError() {
        String username = credential("ebay.username", "EBAY_USERNAME");
        if (username == null || username.isBlank()) {
            throw new SkipException("Set ebay.username to run this test");
        }
        LoginPage login = new LoginPage(driver).open();
        login.login(username, "Definitely-Wrong-Password-123!");
        Assert.assertTrue(login.isErrorDisplayed(), "An error should appear for a wrong password");
        Assert.assertFalse(login.isLoggedIn(), "User must not be logged in");
    }

    @Test(description = "TC05: Password field masks its input")
    public void passwordFieldIsMasked() {
        String username = credential("ebay.username", "EBAY_USERNAME");
        if (username == null || username.isBlank()) {
            throw new SkipException("Set ebay.username to run this test");
        }
        LoginPage login = new LoginPage(driver).open();
        login.enterUsername(username).clickContinue();
        Assert.assertTrue(login.isPasswordFieldMasked(), "Password input type should be 'password'");
    }

    @Test(description = "TC06: Valid credentials log the user in")
    public void validLoginSucceeds() {
        String username = credential("ebay.username", "EBAY_USERNAME");
        String password = credential("ebay.password", "EBAY_PASSWORD");
        if (username == null || password == null) {
            throw new SkipException("Set ebay.username and ebay.password to run this test");
        }
        LoginPage login = new LoginPage(driver).open();
        login.login(username, password);
        Assert.assertTrue(login.isLoggedIn(),
                "Browser should leave the sign-in page after a valid login "
                        + "(a CAPTCHA or 2-step verification will block this)");
    }
}