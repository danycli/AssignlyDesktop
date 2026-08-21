import com.assignly.service.PortalRepository;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

public class TestParse7 {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_real.html")));
        PortalRepository repo = new PortalRepository();
        PortalRepository.DashboardData data = repo.parseDashboard(html);
        if (data != null) {
            System.out.println("Attendance: ");
            for (Map.Entry<String, Double> entry : data.attendanceOverall().entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue() + "%");
            }
        } else {
            System.out.println("Failed to parse DashboardData");
        }
    }
}
