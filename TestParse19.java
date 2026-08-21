import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestParse19 {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_cached.html")));
        Matcher blockMatcher = Pattern.compile("getElementById\\(['\"]courseAttendanceChart['\"]\\)(.*?)(?:getElementById|</script>)", Pattern.DOTALL).matcher(html);
        if (blockMatcher.find()) {
            String chartHtml = blockMatcher.group(1);
            System.out.println("Contains CSC211? " + chartHtml.contains("CSC211"));
            int idx = chartHtml.indexOf("CSC211");
            if (idx != -1) {
                System.out.println(chartHtml.substring(Math.max(0, idx - 50), Math.min(idx + 50, chartHtml.length())));
            }
        }
    }
}
