package tests.api;

import api.ApiResponse;
import objectdata.ApiObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import shareddata.ApiTestBase;
import shareddata.RetryOnConnectionError;

import java.util.List;

/**
 * The suggestions shown under the search box while the customer types.
 */
public class SearchApiTest extends ApiTestBase {

    @Test(groups = {"smoke", "api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_01 - Search suggestions for an existing keyword")
    public void suggestionsForExistingKeyword() {
        ApiObject data = loadData("searchExistingKeyword");

        ApiResponse response = getApi().searchSuggestions(data.getKeyword());

        assertJsonAnswer(response);
        List<String> names = response.getValues("label");
        Assert.assertFalse(names.isEmpty(), "No product was suggested");
        for (String name : names) {
            Assert.assertTrue(name.toLowerCase().contains(data.getKeyword()), "Unexpected suggestion: " + name);
        }
        for (String url : response.getValues("producturl")) {
            Assert.assertTrue(url.startsWith("/"), "Wrong product link: " + url);
        }
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_02 - Search suggestions ignore upper and lower case")
    public void suggestionsIgnoreCase() {
        ApiObject data = loadData("searchExistingKeyword");

        ApiResponse lowerCase = getApi().searchSuggestions(data.getKeyword());
        ApiResponse upperCase = getApi().searchSuggestions(data.getKeyword().toUpperCase());

        assertJsonAnswer(lowerCase);
        assertJsonAnswer(upperCase);
        Assert.assertFalse(lowerCase.getValues("label").isEmpty(), "No product was suggested");
        Assert.assertEquals(upperCase.getValues("label"), lowerCase.getValues("label"));
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_03 - Search suggestions for a keyword with no results")
    public void suggestionsForKeywordWithNoResults() {
        ApiResponse response = getApi().searchSuggestions(loadData("searchNoResults").getKeyword());

        assertJsonAnswer(response);
        Assert.assertEquals(response.getBody(), "[]");
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_04 - Search suggestions for a keyword shorter than 3 characters")
    public void suggestionsForShortKeyword() {
        ApiResponse response = getApi().searchSuggestions(loadData("searchShortKeyword").getKeyword());

        // The shop sends an empty body here, not an empty JSON list
        Assert.assertEquals(response.getStatusCode(), 200, "Wrong status code");
        Assert.assertEquals(response.getBody(), "");
    }
}
