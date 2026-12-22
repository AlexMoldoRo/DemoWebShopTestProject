package objectdata;

import java.util.List;
import java.util.Map;

/**
 * One data set from ApiData.xml.
 */
public class ApiObject {

    private String keyword;
    private String productId;
    private String productName;
    private String quantity;
    private String secondQuantity;
    private String secondProductId;
    private String secondProductName;
    private List<String> invalidQuantities;
    private Map<String, String> options;
    private String email;
    private String pollAnswerId;
    private String countryId;
    private String expectedRedirect;
    private String expectedUnitPrice;
    private List<String> expectedMessages;
    private List<String> expectedStates;

    public String getKeyword() {
        return keyword;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getQuantity() {
        return quantity;
    }

    public String getSecondQuantity() {
        return secondQuantity;
    }

    public String getSecondProductId() {
        return secondProductId;
    }

    public String getSecondProductName() {
        return secondProductName;
    }

    public List<String> getInvalidQuantities() {
        return invalidQuantities;
    }

    public Map<String, String> getOptions() {
        return options;
    }

    public String getEmail() {
        return email;
    }

    public String getPollAnswerId() {
        return pollAnswerId;
    }

    public String getCountryId() {
        return countryId;
    }

    public String getExpectedRedirect() {
        return expectedRedirect;
    }

    public String getExpectedUnitPrice() {
        return expectedUnitPrice;
    }

    public List<String> getExpectedMessages() {
        return expectedMessages;
    }

    public List<String> getExpectedStates() {
        return expectedStates;
    }
}
