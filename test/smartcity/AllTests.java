package smartcity;

public final class AllTests {
    private AllTests() { }

    public static void main(String[] args) {
        CoreTests.run();
        if (!Check.report()) System.exit(1);
    }
}
