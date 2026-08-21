import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.LinkedHashMap;

public class TestParse6 {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_real.html")));
        Map<String, Double> attendance = new LinkedHashMap<>();
        if (html.contains("courseAttendanceChart")) {
            int startIndex = html.indexOf("getElementById('courseAttendanceChart')");
            int endIndex = html.indexOf("getElementById('gpBarChart')", startIndex);
            if (startIndex != -1) {
                if (endIndex == -1) endIndex = html.length();
                String chartHtml = html.substring(startIndex, endIndex);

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
