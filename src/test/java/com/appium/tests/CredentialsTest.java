package com.appium.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;

public class CredentialsTest {
    @Test
    public void environmentCredentialsTakePrecedence() {
        Map<String, String> environment = Map.of("APP_USERNAME", "ci-user", "APP_PASSWORD", "ci-password");
        Properties credentials = EndToEndFlowTest.loadCredentials(environment::get, () -> {
            throw new AssertionError("Local credentials should not be read");
        });
        Assert.assertEquals(credentials.getProperty("username"), "ci-user");
        Assert.assertEquals(credentials.getProperty("password"), "ci-password");
    }

    @Test
    public void localCredentialsRemainSupported() {
        Properties credentials = EndToEndFlowTest.loadCredentials(name -> null,
                () -> new ByteArrayInputStream("username=local-user\npassword=local-password\n"
                        .getBytes(StandardCharsets.ISO_8859_1)));
        Assert.assertEquals(credentials.getProperty("username"), "local-user");
        Assert.assertEquals(credentials.getProperty("password"), "local-password");
    }

    @Test
    public void rejectsIncompleteEnvironmentCredentials() {
        Assert.expectThrows(IllegalStateException.class, () -> EndToEndFlowTest.loadCredentials(
                name -> "APP_USERNAME".equals(name) ? "ci-user" : null, () -> null));
        Assert.expectThrows(IllegalStateException.class, () -> EndToEndFlowTest.loadCredentials(
                name -> "APP_USERNAME".equals(name) ? "ci-user" : " ", () -> null));
    }

    @Test
    public void rejectsMissingLocalCredentials() {
        Assert.expectThrows(IllegalStateException.class,
                () -> EndToEndFlowTest.loadCredentials(name -> null, () -> null));
    }
}
