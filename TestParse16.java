import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestParse16 {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_cached.html")));
        Matcher blockMatcher = Pattern.compile("getElementById\\(['\"]courseAttendanceChart['\"]\\)(.*?)(?:getElementById|</script>)", Pattern.DOTALL).matcher(html);
        if (blockMatcher.find()) {
            String chartHtml = blockMatcher.group(1);
            Pattern seriesPattern = Pattern.compile("name\\s*:\\s*['\"]([^'\"]+)['\"]\\s*,.*?data\\s*:\\s*\\[([^\\]]+)\\]", Pattern.DOTALL);
            Matcher matcher = seriesPattern.matcher(chartHtml);
            while (matcher.find()) {
                System.out.println("Match: " + matcher.group(1) + " -> " + matcher.group(2));
            }
        }
    }
}
