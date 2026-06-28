import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class GeminiService {
    
    // Paste your secret API key inside the quotes below
    private static final String API_KEY = "YOUR_API_KEY_HERE";    
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + API_KEY;

    public String generateInterviewQuestion(String jobRole) {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            String prompt = "You are an expert technical interviewer. Ask exactly one challenging interview question for a " + jobRole + " role. Do not include any other text, just the question.";
            String jsonInputString = "{\"contents\": [{\"parts\":[{\"text\": \"" + prompt + "\"}]}]}";

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInputString.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int responseCode = connection.getResponseCode();
            
            if (responseCode == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"));
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                return extractQuestion(response.toString());
            } else {
                BufferedReader br = new BufferedReader(new InputStreamReader(connection.getErrorStream(), "utf-8"));
                StringBuilder errorResponse = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    errorResponse.append(responseLine.trim());
                }
                System.out.println("\n[DEBUG] GOOGLE'S EXACT ERROR MESSAGE:");
                System.out.println(errorResponse.toString());
                return "Error: See the debug message above.";
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Could not connect to the internet.";
        }
    }

    public String gradeAnswer(String question, String answer) {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            // --- NEW: Sanitize the text so it doesn't break the JSON! ---
            String safeQuestion = question.replace("\"", "'").replace("\n", " ").replace("\r", " ");
            String safeAnswer = answer.replace("\"", "'").replace("\n", " ").replace("\r", " ");

            String prompt = "You are an expert interviewer. The question was: " + safeQuestion + ". The candidate answered: " + safeAnswer + ". Give brief feedback and a score out of 10. Keep it under 3 sentences.";
            String jsonInputString = "{\"contents\": [{\"parts\":[{\"text\": \"" + prompt + "\"}]}]}";

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInputString.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            if (connection.getResponseCode() == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) response.append(line.trim());
                return extractQuestion(response.toString()); 
            } else {
                return "Error: Google rejected the grading request. Status code: " + connection.getResponseCode();
            }
        } catch (Exception e) {
            return "Error: Could not connect to the internet.";
        }
    }

    private String extractQuestion(String rawJson) {
        try {
            int startIndex = rawJson.indexOf("\"text\": \"") + 9;
            int endIndex = rawJson.indexOf("\"}],\"role\"");
            
            if (startIndex > 8 && endIndex > startIndex) {
                String cleanText = rawJson.substring(startIndex, endIndex);
                return cleanText.replace("\\n", "\n")
                                .replace("\\\"", "\"")
                                .replace("\\u003c", "<")
                                .replace("\\u003e", ">");
            }
        } catch (Exception e) {
            System.out.println("Error extracting question.");
        }
        return rawJson; 
    }
}