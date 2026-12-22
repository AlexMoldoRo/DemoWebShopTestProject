package tests.api;

import api.ApiResponse;
import objectdata.ApiObject;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import shareddata.ApiTestBase;
import shareddata.RetryOnConnectionError;

/**
 * The newsletter and the community poll. Only refused requests are tested,
 * so the tests do not leave subscriptions or votes on the public site.
 */
public class CommunityApiTest extends ApiTestBase {

    @DataProvider
    public Object[] invalidEmails() {
        return new Object[]{"newsletterInvalidEmail", "newsletterEmptyEmail"};
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class, dataProvider = "invalidEmails",
            description = "TC_API_18 - Subscribe to the newsletter with an invalid email")
    public void subscribeWithInvalidEmail(String dataSetName) {
        ApiObject data = loadData(dataSetName);

        ApiResponse response = getApi().subscribeToNewsletter(data.getEmail());

        assertJsonAnswer(response);
        Assert.assertFalse(response.isSuccess(), "The email was accepted");
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_19 - Vote in the poll as a guest")
    public void voteAsGuest() {
        ApiObject data = loadData("pollAsGuest");

        ApiResponse response = getApi().voteInPoll(data.getPollAnswerId());

        assertJsonAnswer(response);
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
    }

    @Test(groups = {"api", "regression"}, retryAnalyzer = RetryOnConnectionError.class,
            description = "TC_API_20 - Vote for a poll answer that does not exist")
    public void voteForUnknownAnswer() {
        ApiObject data = loadData("pollUnknownAnswer");

        ApiResponse response = getApi().voteInPoll(data.getPollAnswerId());

        assertJsonAnswer(response);
        Assert.assertEquals(response.getMessages(), data.getExpectedMessages());
    }
}
