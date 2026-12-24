package commons;

import java.util.ArrayList;
import java.util.List;

/** The soft assertions that failed in the test running on this thread. {@link MethodListener} turns them into the test result. */
final class VerificationFailures {

    private static final ThreadLocal<List<Throwable>> FAILURES = ThreadLocal.withInitial(ArrayList::new);

    private VerificationFailures() {
    }

    static void add(Throwable failure) {
        FAILURES.get().add(failure);
    }

    /** Returns the failures collected so far and starts again from none. */
    static List<Throwable> drain() {
        List<Throwable> failures = List.copyOf(FAILURES.get());
        FAILURES.remove();
        return failures;
    }
}
