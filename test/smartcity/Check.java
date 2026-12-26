package smartcity;

/** A tiny test helper, so that the project needs no library besides algs4. */
final class Check {
    interface Action { void run() throws Exception; }

    private static int passed;
    private static int failed;

    private Check() { }

    static void test(String name, Action body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable problem) {
            failed++;
            System.out.println("FAIL  " + name + " -> " + problem);
        }
    }

    static void equal(Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    static void close(double expected, double actual) {
        if (expected != actual && !(Math.abs(expected - actual) < 1e-9)) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    static void fails(Class<? extends Exception> type, Action body) {
        try {
            body.run();
        } catch (Exception problem) {
            if (type.isInstance(problem)) return;
            throw new AssertionError("wrong exception: " + problem);
        }
        throw new AssertionError("expected " + type.getSimpleName());
    }

    static boolean report() {
        System.out.printf("%n%d passed, %d failed%n", passed, failed);
        return failed == 0;
    }
}
