import java.util.*;
import java.util.regex.*;

public class SpaceportTransitNetwork {

    double shuttleSpeed;
    final double walkSpeed = 1000 / 6.0;

    Station start, end;
    List<ShuttleCorridor> corridors;

    String content;

    int getInt(String v) {
        Pattern p = Pattern.compile(v + "\\s*=\\s*([0-9]+)");
        Matcher m = p.matcher(content);
        if (m.find()) {
            if (m.groupCount() >= 1 && m.group(1) != null) {
                return Integer.parseInt(m.group(1).trim());
            }
        }
        return 0;
    }

    double getDouble(String v) {
        Pattern p = Pattern.compile(v + "\\s*=\\s*([-0-9]+(?:\\.[0-9]+)?)");
        Matcher m = p.matcher(content);
        if (m.find()) {
            if (m.groupCount() >= 1 && m.group(1) != null) {
                return Double.parseDouble(m.group(1).trim());
            }
        }
        return 0.0;
    }

    Point getPoint(String v) {
        Pattern p = Pattern.compile(v + "\\s*=\\s*\\(\\s*([-0-9]+)\\s*,\\s*([-0-9]+)\\s*\\)");
        Matcher m = p.matcher(content);
        if (m.find()) {
            if (m.groupCount() >= 2 && m.group(1) != null && m.group(2) != null) {
                return new Point(Integer.parseInt(m.group(1).trim()), Integer.parseInt(m.group(2).trim()));
            }
        }
        return null;
    }

    List<ShuttleCorridor> parseCorridors() {
        List<ShuttleCorridor> list = new ArrayList<>();
        // TODO: Parse corridor names and stations
        int numCorridors = getInt("num_shuttle_corridors");

        Pattern namePattern = Pattern.compile("corridor_name\\s*=\\s*\"([^\"]+)\"");
        Pattern stationsPattern = Pattern.compile("corridor_stations\\s*=\\s*([^\\n]+)");
        Pattern pointPattern = Pattern.compile("\\(\\s*([-0-9]+)\\s*,\\s*([-0-9]+)\\s*\\)");

        Matcher nameMatcher = namePattern.matcher(content);
        Matcher stationsMatcher = stationsPattern.matcher(content);

        for (int i = 0; i < numCorridors; i++) {
            if (nameMatcher.find() && stationsMatcher.find()) {
                String corridorName = nameMatcher.group(1);
                String stationsLine = stationsMatcher.group(1);
                Matcher pointMatcher = pointPattern.matcher(stationsLine);
                List<Station> stations = new ArrayList<>();
                int stationIndex = 1;
                while (pointMatcher.find()) {
                    int x = Integer.parseInt(pointMatcher.group(1));
                    int y = Integer.parseInt(pointMatcher.group(2));
                    stations.add(new Station(new Point(x, y), corridorName + " Station " + stationIndex));
                    stationIndex++;
                }
                list.add(new ShuttleCorridor(corridorName, stations));
            }
        }
        return list;
    }

    void readInput(String f) {
        // TODO: Read file and initialize variables
        content = new String();
        try {
            try (Scanner sc = new Scanner(new java.io.File(f))) {
                while (sc.hasNextLine()) {
                    content += sc.nextLine() + "\n";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        shuttleSpeed = getDouble("average_shuttle_speed") * 1000 / 60;
        start = new Station(getPoint("origin_point"), "Origin Point");
        end = new Station(getPoint("destination_point"), "Destination Point");
        corridors = parseCorridors();
    }
}