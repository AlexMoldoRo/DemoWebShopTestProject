package shareddata;

import api.ApiUnavailableException;
import logger.LoggerUtility;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Runs an API test once more when the shop could not be reached. The test starts again from the
 * beginning, with a new session, so a repeated "add to cart" cannot change the result.
 *
 * A wrong answer is never retried: a test that passes only the second time would hide a real problem.
 * Every retry stays visible: a line in the log, and the first attempt is reported as skipped.
 */
public class RetryOnConnectionError implements IRetryAnalyzer {

    private static final int MAX_RETRIES = 1;
    private int retries = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (result.getThrowable() instanceof ApiUnavailableException && retries < MAX_RETRIES) {
            retries++;
            LoggerUtility.errorLog("RETRY " + retries + " of " + MAX_RETRIES + " for " + result.getName()
                    + ": " + result.getThrowable().getMessage());
            return true;
        }
        return false;
    }
}
