package api;

import io.restassured.response.Response;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The answer of one API request. It knows where each value is in the JSON of the shop,
 * so the tests do not depend on field names or HTML. Like a page object, it returns values and never asserts.
 */
public class ApiResponse {

    private final Response response;

    public ApiResponse(Response response) {
        this.response = response;
    }

    public int getStatusCode() {
        return response.getStatusCode();
    }

    public String getBody() {
        return response.asString();
    }

    public boolean isJson() {
        String contentType = response.getContentType();
        return contentType != null && contentType.contains("application/json");
    }

    // The cart answers with "success", the newsletter with "Success"
    public boolean isSuccess() {
        return Boolean.TRUE.equals(firstValueOf("success", "Success"));
    }

    /**
     * The messages for the customer, without HTML tags. The shop sends one text or a list of texts,
     * in "message" (cart, checkout), "error" (poll) or "Result" (newsletter).
     */
    public List<String> getMessages() {
        Object value = firstValueOf("message", "error", "Result");
        if (value == null) {
            return List.of();
        }
        List<?> messages = value instanceof List<?> list ? list : List.of(value);
        return messages.stream().map(message -> withoutHtml(message.toString())).toList();
    }

    // Values of one field, when the answer is a list (search suggestions, states)
    public List<String> getValues(String field) {
        return response.jsonPath().getList(field, String.class);
    }

    public String getRedirect() {
        return response.jsonPath().getString("redirect");
    }

    // Number shown next to "Shopping cart" in the header
    public int getCartQuantity() {
        return headerCounter("updatetopcartsectionhtml");
    }

    // Number shown next to "Wishlist" in the header
    public int getWishlistQuantity() {
        return headerCounter("updatetopwishlistsectionhtml");
    }

    // Price of a product in the small cart from the header
    public double getUnitPrice(String productName) {
        return amountAfter(Pattern.quote(productName) + ".*?Unit price:");
    }

    public double getSubTotal() {
        return amountAfter("Sub-Total:");
    }

    private Object firstValueOf(String... fields) {
        for (String field : fields) {
            Object value = response.jsonPath().get(field);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    // "(3)" -> 3
    private int headerCounter(String field) {
        return Integer.parseInt(textOf(field).replaceAll("\\D", ""));
    }

    private double amountAfter(String label) {
        String cart = withoutHtml(textOf("updateflyoutcartsectionhtml"));
        Matcher matcher = Pattern.compile(label + "\\s*([\\d.,]+)").matcher(cart);
        if (!matcher.find()) {
            throw new IllegalStateException("No amount found after '" + label + "' in: " + cart);
        }
        return Double.parseDouble(matcher.group(1).replace(",", ""));
    }

    private String textOf(String field) {
        String text = response.jsonPath().getString(field);
        if (text == null) {
            throw new IllegalStateException("The response has no '" + field + "': " + getBody());
        }
        return text;
    }

    private static String withoutHtml(String html) {
        return html.replaceAll("<[^>]+>", "").replaceAll("\\s+", " ").trim();
    }
}
