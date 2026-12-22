package tests.api;

import api.ApiResponse;
import objectdata.ApiObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import shareddata.ApiTestBase;
import shareddata.RetryOnConnectionError;

/**
 * "Add to wishlist" from the product page.
 */
public class WishlistApiTest extends ApiTestBase {

    @Test(groups = {"smoke", "api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_16 - Add a product to the wishlist")
    public void addToWishlist() {
        ApiObject data = loadData("addToWishlist");

        ApiResponse response = getApi().addToWishlist(data.getProductId(), data.getQuantity());

        assertJsonAnswer(response);
        Assert.assertTrue(response.isSuccess(), "The product was not added: " + response.getMessages());
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
        Assert.assertEquals(response.getWishlistQuantity(), 1, "Wrong number in the header");
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_17 - Add a product that has the wishlist disabled")
    public void addProductWithWishlistDisabled() {
        ApiObject data = loadData("wishlistDisabled");

        ApiResponse response = getApi().addToWishlist(data.getProductId(), data.getQuantity());

        assertJsonAnswer(response);
        Assert.assertFalse(response.isSuccess(), "The product was added");
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
    }
}
