package com.eBaytests.tests;

import com.eBaytests.base.BaseTest;
import com.eBaytests.pages.RegistrationPage;
import com.eBaytests.utils.ConfigReader;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * eBay "create an account" scenarios.
 *
 * TC01-TC05 and TC07 only exercise form validation and never create an account.
 * TC06 and TC08 submit the form, so they are OFF by default. Opt in with:
 *   mvn test -Debay.register=true -Dregister.email.domain=yourdomain.com
 */
public class RegistrationTest extends BaseTest {

    private static final String VALID_PASSWORD = "Str0ng!Passw0rd#2026";

    private static boolean submitTestsEnabled() {
        return !Boolean.parseBoolean(System.getProperty("ebay.register", "false"));
    }

    private static String uniqueEmail() {
        String domain = ConfigReader.get("register.email.domain", "example.com");
        return "ebaytest+" + System.currentTimeMillis() + "@" + domain;
    }

    @DataProvider(name = "invalidEmails")
    public Object[][] invalidEmails() {
        return new Object[][]{
                {"plainaddress"},
                {"missing-at-sign.com"},
                {"user@"},
                {"@no-local-part.com"},
                {"user@@double.com"}
        };
    }

    @DataProvider(name = "weakPasswords")
    public Object[][] weakPasswords() {
        return new Object[][]{
                {"abc"},            // far too short
                {"12345678"},       // digits only
                {"password"}        // common word, no variety
        };
    }

    @Test(description = "TC01: Registration form loads with all fields and the Create account button")
    public void registrationFormLoads() {
        RegistrationPage page = new RegistrationPage(driver).openViaHomepage();
        Assert.assertTrue(page.isFormDisplayed(), page.describeMissingFields());
        Assert.assertTrue(page.isFormDisplayed(), "All registration fields should be visible");
    }

    @Test(description = "TC02: Submitting an empty form is blocked and shows errors")
    public void emptyFormIsRejected() {
        RegistrationPage page = new RegistrationPage(driver).open();
        page.attemptSubmit();
        Assert.assertTrue(page.isErrorDisplayed() || !page.isSubmitEnabled(),
                "Empty form should show an error or keep the button disabled");
        Assert.assertFalse(page.hasLeftSignupPage(), "Must stay on the sign-up page");
    }

    @Test(dataProvider = "invalidEmails",
            description = "TC03: Malformed email addresses are rejected")
    public void invalidEmailIsRejected(String email) {
        RegistrationPage page = new RegistrationPage(driver).open();
        page.fillForm("Test", "User", email, VALID_PASSWORD).attemptSubmit();
        Assert.assertTrue(page.isErrorDisplayed(), "Expected an error for email: '" + email + "'");
    }

    @Test(dataProvider = "weakPasswords",
            description = "TC04: Weak or too-short passwords are rejected")
    public void weakPasswordIsRejected(String password) {
        RegistrationPage page = new RegistrationPage(driver).open();
        page.fillForm("Test", "User", uniqueEmail(), password).blurPasswordField().attemptSubmit();
        Assert.assertTrue(page.isErrorDisplayed(), "Expected an error for password: '" + password + "'");
    }

    @Test(description = "TC05: Password field masks its input")
    public void passwordFieldIsMasked() {
        RegistrationPage page = new RegistrationPage(driver).open();
        page.enterPassword(VALID_PASSWORD);
        Assert.assertTrue(page.isPasswordMasked(), "Password input type should be 'password'");
    }

    @Test(description = "TC06: Email that already has an eBay account is rejected (needs ebay.username)")
    public void existingEmailIsRejected() {
        if (submitTestsEnabled()) {
            throw new SkipException("Submitting tests are off. Use -Debay.register=true to enable");
        }
        String existing = System.getProperty("ebay.username", System.getenv("EBAY_USERNAME"));
        if (existing == null || !existing.contains("@")) {
            throw new SkipException("Set ebay.username to an email that already has an eBay account");
        }
        RegistrationPage page = new RegistrationPage(driver).open();
        page.fillForm("Test", "User", existing, VALID_PASSWORD).attemptSubmit();
        Assert.assertTrue(page.isErrorDisplayed(), "Expected an 'email already registered' error");
    }

    @Test(description = "TC07: Required fields left blank individually show an error")
    public void missingSingleFieldIsRejected() {
        RegistrationPage page = new RegistrationPage(driver).open();
        // Everything filled except last name
        page.enterFirstName("Test").enterEmail(uniqueEmail()).enterPassword(VALID_PASSWORD)
                .attemptSubmit();
        Assert.assertTrue(page.isErrorDisplayed() || !page.isSubmitEnabled(),
                "A missing last name should block the submission");
        Assert.assertFalse(page.hasLeftSignupPage(), "Must stay on the sign-up page");
    }

    @Test(description = "TC08: Valid details submit successfully (creates a REAL account request)")
    public void validRegistrationSubmits() {
        if (submitTestsEnabled()) {
            throw new SkipException("Submitting tests are off. Use -Debay.register=true to enable");
        }
        RegistrationPage page = new RegistrationPage(driver).open();
        page.fillForm("Test", "User", uniqueEmail(), VALID_PASSWORD).attemptSubmit();
        Assert.assertTrue(page.hasLeftSignupPage(),
                "Browser should move past the sign-up form (a CAPTCHA or email "
                        + "verification step will block full automation)");
    }
}