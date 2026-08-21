import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestParse13 {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_cached.html")));
        Matcher blockMatcher = Pattern.compile("getElementById\\(['\"]courseAttendanceChart['\"]\\)(.*?)(?:getElementById|</script>)", Pattern.DOTALL).matcher(html);
        if (blockMatcher.find()) {
            String extracted = blockMatcher.group(1);
            System.out.println("Extracted length: " + extracted.length());
            System.out.println("Does it contain CSC211 91.94? " + extracted.contains("91.94"));
            System.out.println("End of string: " + extracted.substring(Math.max(0, extracted.length() - 100)));
        }
    }
}
