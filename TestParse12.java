import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestParse12 {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_cached.html")));
        Matcher blockMatcher = Pattern.compile("getElementById\\(['\"]courseAttendanceChart['\"]\\)(.*?)(?:getElementById|</script>)", Pattern.DOTALL).matcher(html);
        if (blockMatcher.find()) {
            System.out.println("MATCH FOUND! Length: " + blockMatcher.group(1).length());
            System.out.println("Content: " + blockMatcher.group(1).substring(0, Math.min(100, blockMatcher.group(1).length())));
        } else {
            System.out.println("NO MATCH!");
        }
    }
}
