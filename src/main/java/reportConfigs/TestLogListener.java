package reportConfigs;

import java.util.Arrays;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Writes the start and the result of each test to the console and to logs/automation.log. */
public class TestLogListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestLogListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("START {}", nameOf(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASS  {} ({} ms)", nameOf(result), result.getEndMillis() - result.getStartMillis());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("FAIL  {}: {}", nameOf(result), result.getThrowable().getMessage());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("SKIP  {}", nameOf(result));
    }

    @Override
    public void onFinish(ITestContext context) {
        LOG.info("{}: {} passed, {} failed, {} skipped", context.getName(), context.getPassedTests().size(),
                context.getFailedTests().size(), context.getSkippedTests().size());
    }

    private static String nameOf(ITestResult result) {
        String description = result.getMethod().getDescription();
        String name = description == null ? result.getMethod().getMethodName() : description;
        return result.getParameters().length == 0 ? name : name + " " + Arrays.toString(result.getParameters());
    }
}
