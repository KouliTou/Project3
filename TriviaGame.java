import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;
 
import org.json.JSONArray;
import org.json.JSONObject;
 
public class TriviaGame {
 
    /** Builds the request URL from the user's amount and difficulty. */
    public static String buildUrl(int amount, String difficulty) {
        return "https://opentdb.com/api.php?amount=" + amount
                + "&difficulty=" + difficulty + "&type=multiple";
    }
 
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
 
    /** Turns the JSON response text into an array of question objects. */
    public static JSONArray parseQuestions(String responseText) {
        JSONObject data = new JSONObject(responseText);
        return data.getJSONArray("results");
    }
 
    /** Replaces the codes the API uses for symbols like quotes and apostrophes. */
    public static String fixText(String text) {
        text = text.replace("&quot;", "\"");
        text = text.replace("&#039;", "'");
        text = text.replace("&amp;", "&");
        text = text.replace("&eacute;", "e");
        return text;
    }
 
    /** Mixes the correct answer in with the wrong answers at a random spot. */
    public static ArrayList<String> makeChoices(JSONObject question) {
        ArrayList<String> choices = new ArrayList<String>();
        JSONArray wrongAnswers = question.getJSONArray("incorrect_answers");
        for (int i = 0; i < wrongAnswers.length(); i++) {
            choices.add(fixText(wrongAnswers.getString(i)));
        }
        Random random = new Random();
        int spot = random.nextInt(choices.size() + 1);
        choices.add(spot, fixText(question.getString("correct_answer")));
        return choices;
    }
 
    /** Asks one question, reads the user's answer, and returns true if it was right. */
    public static boolean askQuestion(Scanner input, JSONObject question, int number) {
        System.out.println();
        System.out.println("Question " + number + ": " + fixText(question.getString("question")));
 
        ArrayList<String> choices = makeChoices(question);
        for (int i = 0; i < choices.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + choices.get(i));
        }
 
        int pick = 0;
        while (pick < 1 || pick > choices.size()) {
            System.out.print("Your answer (1-" + choices.size() + "): ");
            pick = Integer.parseInt(input.nextLine());
        }
 
        String correct = fixText(question.getString("correct_answer"));
        if (choices.get(pick - 1).equals(correct)) {
            System.out.println("Correct!");
            return true;
        } else {
            System.out.println("Wrong. The answer was: " + correct);
            return false;
        }
    }
 
    /** Prints the final score and a message based on how well the user did. */
    public static void showScore(int score, int total) {
        System.out.println();
        System.out.println("You got " + score + " out of " + total + " right.");
        if (score == total) {
            System.out.println("Perfect score!");
        } else if (score >= total / 2) {
            System.out.println("Nice job!");
        } else {
            System.out.println("Better luck next time!");
        }
    }
 
    public static void main(String[] args) throws Exception {
        Scanner input = new Scanner(System.in);
        System.out.println("Welcome to the Trivia Game!");
 
        int amount = 0;
        while (amount < 1 || amount > 10) {
            System.out.print("How many questions do you want (1-10)? ");
            amount = Integer.parseInt(input.nextLine());
        }
 
        String difficulty = "";
        while (!difficulty.equals("easy") && !difficulty.equals("medium") && !difficulty.equals("hard")) {
            System.out.print("Pick a difficulty (easy, medium, hard): ");
            difficulty = input.nextLine().toLowerCase();
        }
 
        String url = buildUrl(amount, difficulty);
        String responseText = fetchQuestions(url);
        if (responseText == null) {
            System.out.println("Request failed. Try again later.");
            return;
        }
 
        JSONArray questions = parseQuestions(responseText);
        if (questions.length() == 0) {
            System.out.println("No questions came back. Try again.");
            return;
        }
 
        int score = 0;
        for (int i = 0; i < questions.length(); i++) {
            if (askQuestion(input, questions.getJSONObject(i), i + 1)) {
                score++;
            }
        }
 
        showScore(score, questions.length());
        input.close();
    }
}

