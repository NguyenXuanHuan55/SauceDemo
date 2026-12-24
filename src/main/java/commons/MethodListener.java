package commons;

import java.util.List;
import java.util.stream.Collectors;

import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

import reportConfigs.Attachments;

/**
 * Turns the soft assertions that failed into the result of the test. A suite without this listener would report such a test as
 * passed, so every suite must have it ({@code SourceRulesTest} checks it).
 */
public class MethodListener implements IInvokedMethodListener {

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod()) {
            VerificationFailures.drain();
        }
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (!method.isTestMethod()) {
            return;
        }
        List<Throwable> failures = VerificationFailures.drain();
        Throwable hardFailure = result.getThrowable();
        if (hardFailure != null) {
            failures.forEach(hardFailure::addSuppressed);
            Attachments.screenshot(BaseTest.currentDriver(), "Page when the test stopped");
        } else if (!failures.isEmpty()) {
            String summary = failures.stream().map(Throwable::getMessage).collect(Collectors.joining(System.lineSeparator()));
            AssertionError merged = new AssertionError(failures.size() + " verification(s) failed:" + System.lineSeparator() + summary);
            failures.forEach(merged::addSuppressed);
            result.setThrowable(merged);
            result.setStatus(ITestResult.FAILURE);
        }
    }
}
