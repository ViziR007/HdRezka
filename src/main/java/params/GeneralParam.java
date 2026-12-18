package params;

/**
 * Run settings. Each one can be overridden from the command line,
 * e.g. {@code ./gradlew test -Dheadless=false -DbaseUrl=https://...}.
 */
public final class GeneralParam {

    public static final String BASE_URL = System.getProperty("baseUrl", "https://automationexercise.com");
    public static final String BROWSER = System.getProperty("browser", "chrome");
    public static final boolean HEADLESS = Boolean.parseBoolean(System.getProperty("headless", "true"));
    public static final String BROWSER_SIZE = System.getProperty("browserSize", "1920x1080");

    /** How long Selenide waits for an element before failing, in milliseconds. */
    public static final long TIMEOUT_MILLISECONDS = Long.parseLong(System.getProperty("timeout", "10000"));
    /** Short wait for elements that may legitimately be absent. */
    public static final long SHORT_TIMEOUT_MILLISECONDS = 3000;
    public static final long PAGE_LOAD_TIMEOUT_MILLISECONDS = 30000;
    public static final int OPEN_PAGE_ATTEMPTS = 3;
    public static final long OVERLOAD_RETRY_PAUSE_MILLISECONDS = 5000;
    /** Text of the page the site shows instead of content when it has too many visitors. */
    public static final String SERVER_OVERLOAD_TEXT = "This website is under heavy load";

    private GeneralParam() {
    }
}
