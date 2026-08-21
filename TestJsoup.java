import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestJsoup {
    public static void main(String[] args) throws Exception {
        Document doc = Jsoup.parse(new File("dashboard_real.html"), "UTF-8");
        for (Element script : doc.select("script")) {
            String scriptContent = script.data();
            if (scriptContent.contains("courseAttendanceChart")) {
                System.out.println("FOUND SCRIPT!");
                Matcher xMatcher = Pattern.compile("data:\\s*\\[(.*?)\\]", Pattern.DOTALL).matcher(scriptContent);
                while (xMatcher.find()) {
                    System.out.println("Found Data Array: " + xMatcher.group(1));
                }
            }
        }
    }
}
