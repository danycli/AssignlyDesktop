import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestRegex {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_real.html")));
        Matcher m = Pattern.compile("courseAttendanceChart.*?data:\\s*\\[(.*?)\\]", Pattern.DOTALL).matcher(html);
        if (m.find()) {
            System.out.println("FOUND Y AXIS: " + m.group(1));
        }
        
        Matcher m2 = Pattern.compile("courseAttendanceChart.*?xAxis.*?data:\\s*\\[(.*?)\\]", Pattern.DOTALL).matcher(html);
        if (m2.find()) {
            System.out.println("FOUND X AXIS: " + m2.group(1));
        }
    }
}
