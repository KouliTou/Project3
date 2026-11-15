import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class TriviaGame {

    /** Sends a request to the Open Trivia Database and returns the response text. */
    public static String fetchQuestions(String url) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            return response.body();
        }
        return null;
    }

    // Planned methods for the final version:
    // parseQuestions - turn the JSON response into questions and answers
    // askQuestion - print one question with its choices and read the user's answer
    // checkAnswer - compare the user's answer to the correct one
    // showScore - print the final score at the end

    public static void main(String[] args) throws Exception {
        // Hard-coded URL for the check-in. The final version will ask the user
        // for the amount and difficulty and build this URL from their input.
        String url = "https://opentdb.com/api.php?amount=5&difficulty=medium&type=multiple";

        String responseText = fetchQuestions(url);
        if (responseText != null) {
            System.out.println(responseText);
        } else {
            System.out.println("Request failed.");
        }
    }
}
