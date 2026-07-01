package com.testmu;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.HttpURLConnection;
import java.net.URL;

public class ApiTests {
    @Test
    public void apiEndpointRespondsToUnauthorizedRequest() throws Exception {
        URL url = new URL("http://localhost:4173/api/dashboard");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        int status = connection.getResponseCode();
        Assert.assertEquals(status, 401);
    }
}
