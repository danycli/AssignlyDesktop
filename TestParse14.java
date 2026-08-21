import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.LinkedHashMap;

public class TestParse14 {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_cached.html")));
        Map<String, Double> attendance = new LinkedHashMap<>();
        if (html.contains("courseAttendanceChart")) {
            Matcher blockMatcher = Pattern.compile("getElementById\\(['\"]courseAttendanceChart['\"]\\)(.*?)(?:getElementById|</script>)", Pattern.DOTALL).matcher(html);
            if (blockMatcher.find()) {
                String chartHtml = blockMatcher.group(1);
                System.out.println("Chart HTML contains " + chartHtml.length() + " chars");

                Pattern seriesPattern = Pattern.compile(
                    "name\\s*:\\s*['\"]([^'\"]+)['\"]\\s*,.*?data\\s*:\\s*\\[([^\\]]+)\\]", 
                    Pattern.DOTALL
                );
                Matcher matcher = seriesPattern.matcher(chartHtml);
                while (matcher.find()) {
                    String courseName = matcher.group(1).trim();
                    String dataStr = matcher.group(2);
                    System.out.println("Found series: " + courseName + " -> " + dataStr);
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
        System.out.println("\nFinal Map:");
        for (Map.Entry<String, Double> entry : attendance.entrySet()) {
            System.out.println(entry.getKey() + " = " + entry.getValue() + "%");
        }
        if (attendance.isEmpty()) System.out.println("EMPTY");
    }
}
