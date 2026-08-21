import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestParse17 {
    public static void main(String[] args) {
        String testStr = "name: 'CSC211',\n" +
                         "type: 'bar',\n" +
                         "barGap: 0,\n" +
                         "label: labelOption,\n" +
                         "emphasis: { focus: 'series' },\n" +
                         "data: [100,82,100,94,91]";
        Pattern seriesPattern = Pattern.compile("name\\s*:\\s*['\"]([^'\"]+)['\"]\\s*,.*?data\\s*:\\s*\\[([^\\]]+)\\]", Pattern.DOTALL);
        Matcher matcher = seriesPattern.matcher(testStr);
        if (matcher.find()) {
            System.out.println("Match: " + matcher.group(1) + " -> " + matcher.group(2));
        } else {
            System.out.println("NO MATCH!");
        }
    }
}
