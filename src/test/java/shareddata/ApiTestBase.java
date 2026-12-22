package shareddata;

import api.ApiResponse;
import api.ShopApiClient;
import com.aventstack.chaintest.plugins.ChainTestListener;
import logger.LoggerUtility;
import objectdata.ApiObject;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import xmlreader.XmlDataLoader;

import java.lang.reflect.Method;

/**
 * Parent of the API test classes. It does the same work as TestBasePage, without a browser:
 * every test gets a new API client, which is a new guest customer with an empty cart.
 *
 * The client is kept in a ThreadLocal, so test methods can run in parallel.
 */
@Listeners(ChainTestListener.class)
public class ApiTestBase {

    private static final String DATA_FILE = "ApiData.xml";

    private static final ThreadLocal<ShopApiClient> api = new ThreadLocal<>();
    private static final ThreadLocal<String> testName = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public void initialiseClient(Method method) {
        testName.set(this.getClass().getSimpleName() + "." + method.getName());
        LoggerUtility.startTestCase(testName.get());
        api.set(new ShopApiClient());
    }

    @AfterMethod(alwaysRun = true)
    public void clearClient(ITestResult result) {
        try {
            // The error is checked instead of the status, because TestNG marks a retried attempt as skipped
            if (result.getThrowable() != null) {
                LoggerUtility.errorLog(String.valueOf(result.getThrowable()));
                if (getApi() != null) {
                    ChainTestListener.log(getApi().getLastExchange());
                }
            }
        } finally {
            LoggerUtility.endTestCase(testName.get());
            // Threads are reused by TestNG: the values of this test must not stay behind
            api.remove();
            testName.remove();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void finishLogFiles() {
        LoggerUtility.mergeFiles();
    }

    // The API client of the current thread
    protected ShopApiClient getApi() {
        return api.get();
    }

    // A new copy of the data set at every call
    protected ApiObject loadData(String dataSetName) {
        return XmlDataLoader.loadDataSet(DATA_FILE, dataSetName, ApiObject.class);
    }

    // The shop answers with status 200 even when it refuses a request, so the tests also check the content
    protected void assertJsonAnswer(ApiResponse response) {
        Assert.assertEquals(response.getStatusCode(), 200, "Wrong status code");
        Assert.assertTrue(response.isJson(), "The answer is not JSON: " + response.getBody());
    }
}
