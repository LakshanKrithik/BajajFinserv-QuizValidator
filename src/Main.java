import java.io.*;
import java.net.*;
import java.util.*;
import org.json.*;

public class Main {

    static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    static final String REG_NO = "RA2311003011679";

    public static void main(String[] args) throws Exception {

        Set<String> seen = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        for (int poll = 0; poll < 10; poll++) {
            System.out.println("Polling " + poll + "...");

            String url = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + poll;
            String response = getRequest(url);

            JSONObject json = new JSONObject(response);
            JSONArray events = json.getJSONArray("events");

            for (int i = 0; i < events.length(); i++) {
                JSONObject event = events.getJSONObject(i);

                String roundId = event.getString("roundId");
                String participant = event.getString("participant");
                int score = event.getInt("score");

                // Dedup key: roundId + participant as per problem spec
                String key = roundId + "_" + participant;

                if (!seen.contains(key)) {
                    seen.add(key);
                    scores.put(participant, scores.getOrDefault(participant, 0) + score);
                    System.out.println("Added: " + participant + " +" + score + " (round " + roundId + ")");
                } else {
                    System.out.println("Duplicate skipped: " + key);
                }
            }

            if (poll < 9) {
                Thread.sleep(5000);
            }
        }

        List<Map.Entry<String, Integer>> leaderboard = new ArrayList<>(scores.entrySet());
        leaderboard.sort((a, b) -> b.getValue() - a.getValue());

        JSONArray leaderboardJson = new JSONArray();
        int total = 0;

        for (Map.Entry<String, Integer> entry : leaderboard) {
            JSONObject obj = new JSONObject();
            obj.put("participant", entry.getKey());
            obj.put("totalScore", entry.getValue());
            leaderboardJson.put(obj);
            total += entry.getValue();
        }

        System.out.println("\nLeaderboard:");
        for (Map.Entry<String, Integer> entry : leaderboard) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue());
        }
        System.out.println("Total Score: " + total);

        JSONObject submitBody = new JSONObject();
        submitBody.put("regNo", REG_NO);
        submitBody.put("leaderboard", leaderboardJson);

        System.out.println("\nSubmitting...");
        String result = postRequest(BASE_URL + "/quiz/submit", submitBody.toString());
        System.out.println("Response: " + result);
    }

    public static String getRequest(String urlStr) throws Exception {
        int retries = 3;

        while (retries-- > 0) {
            try {
                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int status = conn.getResponseCode();

                if (status == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) response.append(line);
                    br.close();
                    return response.toString();
                } else {
                    System.out.println("Retrying... Status: " + status);
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }

            Thread.sleep(2000);
        }

        throw new RuntimeException("Failed after retries");
    }

    public static String postRequest(String urlStr, String jsonInput) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        OutputStream os = conn.getOutputStream();
        os.write(jsonInput.getBytes());
        os.flush();
        os.close();

        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) response.append(line);
        br.close();
        return response.toString();
    }
}git