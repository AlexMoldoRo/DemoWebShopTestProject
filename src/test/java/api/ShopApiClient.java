package api;

import configutility.Configuration;
import configutility.ConfigurationReader;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.cookie.CookieFilter;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import logger.LoggerUtility;

import java.io.IOException;
import java.util.Map;

/**
 * Sends the requests that the pages of the shop send in the background. Paths and parameters
 * are written only here, the way locators are written only in the page objects.
 *
 * Each client keeps its own cookies: a new client is a new guest customer with an empty cart.
 */
public class ShopApiClient {

    private static final String SHOPPING_CART = "1";
    private static final String WISHLIST = "2";
    private static final int MAX_LOGGED_BODY = 2000;

    private final RequestSpecification session;
    private String lastExchange = "No request was sent";

    public ShopApiClient() {
        Configuration configuration = ConfigurationReader.getConfiguration();
        int timeout = configuration.getExplicitWaitSeconds() * 1000;

        session = new RequestSpecBuilder()
                .setBaseUri(configuration.getBaseUrl())
                .addHeader("X-Requested-With", "XMLHttpRequest")
                .addFilter(new CookieFilter())
                // Without a timeout, a server that does not answer would block the run
                .setConfig(RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeout)
                        .setParam("http.socket.timeout", timeout)))
                .build();
    }

    // Suggestions listed under the search box while the customer types
    public ApiResponse searchSuggestions(String keyword) {
        return send(Method.GET, "/catalog/searchtermautocomplete", Map.of("term", keyword));
    }

    // "Add to cart" button of a product list
    public ApiResponse addToCartFromList(String productId, String quantity) {
        return send(Method.POST, addFromListPath(productId, quantity), Map.of());
    }

    // The same address, opened with GET (the shop accepts only POST)
    public ApiResponse addToCartFromListWithGet(String productId, String quantity) {
        return send(Method.GET, addFromListPath(productId, quantity), Map.of());
    }

    // "Add to cart" button of the product page
    public ApiResponse addToCart(String productId, String quantity) {
        return addToCart(productId, quantity, Map.of());
    }

    public ApiResponse addToCart(String productId, String quantity, Map<String, String> options) {
        return addFromProductPage(productId, SHOPPING_CART, quantity, options);
    }

    // "Add to wishlist" button of the product page
    public ApiResponse addToWishlist(String productId, String quantity) {
        return addFromProductPage(productId, WISHLIST, quantity, Map.of());
    }

    public ApiResponse subscribeToNewsletter(String email) {
        return send(Method.POST, "/subscribenewsletter", Map.of("email", email));
    }

    public ApiResponse voteInPoll(String pollAnswerId) {
        return send(Method.POST, "/poll/vote", Map.of("pollAnswerId", pollAnswerId));
    }

    // States or provinces for the address forms
    public ApiResponse getStates(String countryId) {
        return send(Method.GET, "/country/getstatesbycountryid",
                Map.of("countryId", countryId, "addEmptyStateIfRequired", "true"));
    }

    // "Continue" button of the first checkout step
    public ApiResponse saveBillingAddress() {
        return send(Method.POST, "/checkout/OpcSaveBilling/", Map.of());
    }

    // Last request and its response, for the report of a failed test
    public String getLastExchange() {
        return lastExchange;
    }

    private static String addFromListPath(String productId, String quantity) {
        return "/addproducttocart/catalog/" + productId + "/" + SHOPPING_CART + "/" + quantity;
    }

    private ApiResponse addFromProductPage(String productId, String cartType, String quantity, Map<String, String> options) {
        return send(Method.POST, "/addproducttocart/details/" + productId + "/" + cartType,
                Map.of("addtocart_" + productId + ".EnteredQuantity", quantity), options);
    }

    private ApiResponse send(Method method, String path, Map<String, String> parameters) {
        return send(method, path, parameters, Map.of());
    }

    private ApiResponse send(Method method, String path, Map<String, String> parameters, Map<String, String> options) {
        String request = method + " " + path + " " + parameters + (options.isEmpty() ? "" : " " + options);
        lastExchange = request + "\nNo response";
        LoggerUtility.infoLog("Request: " + request);

        RequestSpecification specification = RestAssured.given().spec(session);
        if (method == Method.GET) {
            specification.queryParams(parameters);
        } else {
            specification.contentType(ContentType.URLENC.withCharset("UTF-8"))
                    .formParams(parameters)
                    .formParams(options);
        }

        Response response = execute(specification, method, path);
        lastExchange = request + "\nStatus " + response.getStatusCode() + "\n" + shorten(response.asString());
        LoggerUtility.infoLog("Response: status " + response.getStatusCode() + ", " + response.getTime() + " ms, "
                + shorten(response.asString()));

        int status = response.getStatusCode();
        if (status == 502 || status == 503 || status == 504) {
            throw new ApiUnavailableException("The shop is temporarily unavailable, status " + status, null);
        }
        return new ApiResponse(response);
    }

    private static Response execute(RequestSpecification specification, Method method, String path) {
        try {
            return specification.request(method, path);
        } catch (Exception e) {
            // REST Assured throws the original IOException although its methods do not declare it
            if (e instanceof IOException) {
                throw new ApiUnavailableException("The shop could not be reached: " + e, e);
            }
            throw e;
        }
    }

    // Some answers are whole HTML pages: the beginning is enough in the log
    private static String shorten(String body) {
        return body.length() <= MAX_LOGGED_BODY ? body : body.substring(0, MAX_LOGGED_BODY) + "... (shortened)";
    }
}
