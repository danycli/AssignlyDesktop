import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestParse15 {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_cached.html")));
        Matcher blockMatcher = Pattern.compile("getElementById\\(['\"]courseAttendanceChart['\"]\\)(.*?)(?:getElementById|</script>)", Pattern.DOTALL).matcher(html);
        while (blockMatcher.find()) {
            System.out.println("----- BLOCK MATCH -----");
            String block = blockMatcher.group(1);
            System.out.println("Length: " + block.length());
            System.out.println("Contains 91.94? " + block.contains("91.94"));
            System.out.println("Contains 100,82,100? " + block.contains("100,82,100"));
        }
    }
}
