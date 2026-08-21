import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.LinkedHashMap;

public class TestParse8 {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_real.html")));
        Map<String, Double> attendance = new LinkedHashMap<>();
        if (html.contains("courseAttendanceChart")) {
            
            // Find the script block dynamically
            Matcher scriptMatcher = Pattern.compile("courseAttendanceChart.*?series\\s*:\\s*\\[(.*?)\\]\\s*};", Pattern.DOTALL).matcher(html);
            
            // However, this would match from the FIRST courseAttendanceChart div all the way to the LAST series on the page!
            // We need a non-greedy match that stops at the FIRST "};" after the series.
            
            Matcher blockMatcher = Pattern.compile("getElementById\\(['\"]courseAttendanceChart['\"]\\)(.*?)(?:getElementById|</script>)", Pattern.DOTALL).matcher(html);
            if (blockMatcher.find()) {
                String chartHtml = blockMatcher.group(1);
                Pattern seriesPattern = Pattern.compile(
                    "name\\s*:\\s*['\"]([^'\"]+)['\"]\\s*,.*?data\\s*:\\s*\\[([^\\]]+)\\]", 
                    Pattern.DOTALL
                );
                Matcher matcher = seriesPattern.matcher(chartHtml);
                while (matcher.find()) {
                    String courseName = matcher.group(1).trim();
                    String dataStr = matcher.group(2);
                    for (String part : dataStr.split(",")) {
                        part = part.trim();
                        if (!part.equalsIgnoreCase("null") && !part.isEmpty()) {
                            try {
                                double val = Double.parseDouble(part);
                                if (val >= 0 && val <= 100) {
                                    attendance.put(courseName, val);
                                }
                            } catch (NumberFormatException ignored) {}
                        }
                    }
                }
            }
        }
        for (Map.Entry<String, Double> entry : attendance.entrySet()) {
            System.out.println(entry.getKey() + " = " + entry.getValue() + "%");
        }
    }
}
