import java.nio.file.Files;
import java.nio.file.Paths;

public class TestIndex {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_real.html")));
        int i1 = html.indexOf("courseAttendanceChart");
        int i2 = html.lastIndexOf("courseAttendanceChart");
        System.out.println("First: " + i1);
        System.out.println("Last: " + i2);
        System.out.println("Context at Last: " + html.substring(i2 - 30, i2 + 30));
    }
}
