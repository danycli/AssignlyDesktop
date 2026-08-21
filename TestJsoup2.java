import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestJsoup2 {
    public static void main(String[] args) throws Exception {
        Document doc = Jsoup.parse(new File("dashboard_real.html"), "UTF-8");
        boolean found = false;
        for (Element script : doc.select("script")) {
            String scriptContent = script.data();
            if (scriptContent.contains("courseAttendanceChart")) {
                found = true;
                System.out.println("FOUND SCRIPT!");
            }
        }
        if (!found) {
            System.out.println("DID NOT FIND SCRIPT USING JSOUP!");
        }
    }
}
