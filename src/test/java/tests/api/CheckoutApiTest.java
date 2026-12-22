package tests.api;

import api.ApiResponse;
import objectdata.ApiObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import shareddata.ApiTestBase;
import shareddata.RetryOnConnectionError;

/**
 * Requests of the checkout page. No order is placed.
 */
public class CheckoutApiTest extends ApiTestBase {

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_21 - States of a country for the address form")
    public void statesOfCountry() {
        ApiObject data = loadData("statesOfCanada");

        ApiResponse response = getApi().getStates(data.getCountryId());

        assertJsonAnswer(response);
        Assert.assertEquals(response.getValues("name"), data.getExpectedStates());
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_22 - States of a country that does not exist")
    public void statesOfUnknownCountry() {
        ApiObject data = loadData("statesOfUnknownCountry");

        ApiResponse response = getApi().getStates(data.getCountryId());

        assertJsonAnswer(response);
        Assert.assertEquals(response.getValues("name"), data.getExpectedStates());
    }

    @Test(groups = {"smoke", "api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_23 - Checkout cannot start with an empty cart")
    public void billingAddressWithEmptyCart() {
        ApiObject data = loadData("billingWithEmptyCart");

        ApiResponse response = getApi().saveBillingAddress();

        assertJsonAnswer(response);
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
    }
}
