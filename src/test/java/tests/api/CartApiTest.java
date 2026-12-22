package tests.api;

import api.ApiResponse;
import objectdata.ApiObject;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import shareddata.ApiTestBase;
import shareddata.RetryOnConnectionError;

/**
 * "Add to cart" from the product lists (TC_API_05 - 08, 24) and from the product page (TC_API_09 - 15).
 */
public class CartApiTest extends ApiTestBase {

    @DataProvider
    public Object[] invalidQuantities() {
        return loadData("invalidQuantity").getInvalidQuantities().toArray();
    }

    @Test(groups = {"smoke", "api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_05 - Add a product to the cart from a product list")
    public void addFromList() {
        ApiObject data = loadData("addFromList");

        ApiResponse response = getApi().addToCartFromList(data.getProductId(), data.getQuantity());

        assertJsonAnswer(response);
        Assert.assertTrue(response.isSuccess(), "The product was not added: " + response.getMessages());
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
        Assert.assertEquals(response.getCartQuantity(), 1, "Wrong number in the header");
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_06 - Add a product that does not exist")
    public void addUnknownProduct() {
        ApiObject data = loadData("unknownProduct");

        ApiResponse response = getApi().addToCartFromList(data.getProductId(), data.getQuantity());

        assertJsonAnswer(response);
        Assert.assertFalse(response.isSuccess(), "The product was added");
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_07 - A product with options cannot be added directly from a list")
    public void addProductWithOptionsFromList() {
        ApiObject data = loadData("productWithOptionsFromList");

        ApiResponse response = getApi().addToCartFromList(data.getProductId(), data.getQuantity());

        assertJsonAnswer(response);
        Assert.assertFalse(response.isSuccess(), "The product was added without its options");
        Assert.assertEquals(response.getRedirect(), data.getExpectedRedirect(), "Wrong product page");
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_08 - Add quantity 0 from a product list")
    public void addZeroQuantityFromList() {
        ApiObject data = loadData("zeroQuantityFromList");

        ApiResponse response = getApi().addToCartFromList(data.getProductId(), data.getQuantity());

        assertJsonAnswer(response);
        Assert.assertFalse(response.isSuccess(), "The product was added");
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
    }

    @Test(groups = {"smoke", "api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_09 - Add several pieces from the product page")
    public void addSeveralPieces() {
        ApiObject data = loadData("addFromProductPage");

        ApiResponse response = getApi().addToCart(data.getProductId(), data.getQuantity());

        assertJsonAnswer(response);
        Assert.assertTrue(response.isSuccess(), "The product was not added: " + response.getMessages());
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());

        int quantity = Integer.parseInt(data.getQuantity());
        Assert.assertEquals(response.getCartQuantity(), quantity, "Wrong number in the header");
        Assert.assertEquals(response.getSubTotal(), response.getUnitPrice(data.getProductName()) * quantity,
                0.001, "Wrong Sub-Total");
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class, dataProvider = "invalidQuantities",
            description = "TC_API_10 - Add an invalid quantity from the product page")
    public void addInvalidQuantity(String quantity) {
        ApiObject data = loadData("invalidQuantity");

        ApiResponse response = getApi().addToCart(data.getProductId(), quantity);

        assertJsonAnswer(response);
        Assert.assertFalse(response.isSuccess(), "The product was added");
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_11 - Add more than the maximum quantity")
    public void addQuantityOverMaximum() {
        ApiObject data = loadData("quantityOverMaximum");

        ApiResponse response = getApi().addToCart(data.getProductId(), data.getQuantity());

        assertJsonAnswer(response);
        Assert.assertFalse(response.isSuccess(), "The product was added");
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_12 - Products added one after another are kept in the same cart")
    public void addSeveralProductsInOneSession() {
        ApiObject data = loadData("severalAdds");
        String product = data.getProductId();

        ApiResponse first = getApi().addToCartFromList(product, data.getQuantity());
        ApiResponse second = getApi().addToCartFromList(product, data.getSecondQuantity());
        ApiResponse third = getApi().addToCartFromList(data.getSecondProductId(), data.getQuantity());

        assertJsonAnswer(first);
        assertJsonAnswer(second);
        assertJsonAnswer(third);
        int quantity = Integer.parseInt(data.getQuantity());
        int productQuantity = quantity + Integer.parseInt(data.getSecondQuantity());
        Assert.assertEquals(first.getCartQuantity(), quantity, "Wrong number after the first product");
        Assert.assertEquals(second.getCartQuantity(), productQuantity, "Wrong number after adding the same product again");
        Assert.assertEquals(third.getCartQuantity(), productQuantity + quantity, "Wrong number after the second product");

        double expectedSubTotal = third.getUnitPrice(data.getProductName()) * productQuantity
                + third.getUnitPrice(data.getSecondProductName()) * quantity;
        Assert.assertEquals(third.getSubTotal(), expectedSubTotal, 0.001, "Wrong Sub-Total");
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_13 - Add a product without its mandatory options")
    public void addWithoutMandatoryOptions() {
        ApiObject data = loadData("missingOptions");

        ApiResponse response = getApi().addToCart(data.getProductId(), data.getQuantity());

        assertJsonAnswer(response);
        Assert.assertFalse(response.isSuccess(), "The product was added");
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_14 - Paid options are added to the price")
    public void addWithPaidOptions() {
        ApiObject data = loadData("paidOptions");

        ApiResponse response = getApi().addToCart(data.getProductId(), data.getQuantity(), data.getOptions());

        assertJsonAnswer(response);
        Assert.assertTrue(response.isSuccess(), "The product was not added: " + response.getMessages());
        Assert.assertEquals(response.getUnitPrice(data.getProductName()), Double.parseDouble(data.getExpectedUnitPrice()),
                0.001, "Wrong price");
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_15 - Add a gift card without recipient and sender")
    public void addGiftCardWithoutDetails() {
        ApiObject data = loadData("giftCardWithoutDetails");

        ApiResponse response = getApi().addToCart(data.getProductId(), data.getQuantity());

        assertJsonAnswer(response);
        Assert.assertFalse(response.isSuccess(), "The product was added");
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_24 - The add to cart address does not accept GET")
    public void addToCartWithGet() {
        ApiObject data = loadData("addFromList");

        ApiResponse response = getApi().addToCartFromListWithGet(data.getProductId(), data.getQuantity());

        Assert.assertEquals(response.getStatusCode(), 404, "Wrong status code");
    }
}
