import com.assignly.service.PortalRepository;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

public class TestParse11 {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("dashboard_cached.html")));
        PortalRepository repo = new PortalRepository();
        PortalRepository.DashboardData data = repo.parseDashboard(html);
        if (data != null && data.attendanceOverall() != null) {
            System.out.println("Attendance: ");
            for (Map.Entry<String, Double> entry : data.attendanceOverall().entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue() + "%");
            }
            if (data.attendanceOverall().isEmpty()) System.out.println("EMPTY");
        } else {
            System.out.println("Failed to parse DashboardData");
        }
    }
}
