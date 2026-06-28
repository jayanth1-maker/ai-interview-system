import java.util.Scanner;

public class App {
    private static Scanner scanner = new Scanner(System.in);
    private static UserDAO userManager = new UserDAO();
    private static GeminiService aiService = new GeminiService(); 

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("     AI INTERVIEW PREPARATION SYSTEM     ");
        System.out.println("=========================================");

        while (true) {
            System.out.println("\nMAIN MENU:");
            System.out.println("1. Register New Account");
            System.out.println("2. Login to Dashboard");
            System.out.println("3. Exit");
            System.out.print("Choose an option (1-3): ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                handleRegistration();
            } else if (choice.equals("2")) {
                handleLogin();
            } else if (choice.equals("3")) {
                System.out.println("Closing system. Goodbye!");
                break; 
            } else {
                System.out.println("Invalid choice. Please type 1, 2, or 3.");
            }
        }
    }

private static void handleRegistration() {
        System.out.print("Create a username: ");
        String user = scanner.nextLine();
        
        // --- NEW: Secure Password Masking ---
        java.io.Console console = System.console();
        String pass = "";
        if (console != null) {
            char[] passwordArray = console.readPassword("Create a password (hidden): ");
            pass = new String(passwordArray);
        } else {
            // Fallback just in case your terminal doesn't support hiding
            System.out.print("Create a password: ");
            pass = scanner.nextLine();
        }

        if (userManager.registerUser(user, pass)) {
            System.out.println(">>> SUCCESS: Account created! You can now log in.");
        } else {
            System.out.println(">>> ERROR: Username might already be taken.");
        }
    }

    private static void handleLogin() {
        System.out.print("Enter username: ");
        String user = scanner.nextLine();
        
        // --- NEW: Secure Password Masking ---
        java.io.Console console = System.console();
        String pass = "";
        if (console != null) {
            char[] passwordArray = console.readPassword("Enter password (hidden): ");
            pass = new String(passwordArray);
        } else {
            System.out.print("Enter password: ");
            pass = scanner.nextLine();
        }

        if (userManager.loginUser(user, pass)) {
            System.out.println(">>> SUCCESS: Welcome back, " + user + "!");
            startInterviewSession(user); 
        } else {
            System.out.println(">>> ERROR: Incorrect username or password.");
        }
    }

    private static void startInterviewSession(String username) {
        System.out.println("\n--- NEW INTERVIEW SESSION ---");
        System.out.print("What job role are you interviewing for? (e.g., Java Developer): ");
        String role = scanner.nextLine();
        
        System.out.println("Connecting to AI... Generating a challenging question...");
        String question = aiService.generateInterviewQuestion(role);
        
        System.out.println("\n=========================================");
        System.out.println("AI INTERVIEWER ASKS:");
        System.out.println(question);
        System.out.println("=========================================\n");

        System.out.print("Type your answer: ");
        String answer = scanner.nextLine();

        System.out.println("\nGrading your answer... Please wait...");
        String feedback = aiService.gradeAnswer(question, answer);

        System.out.println("\n=========================================");
        System.out.println("AI FEEDBACK & SCORE:");
        System.out.println(feedback);
        System.out.println("=========================================\n");

        userManager.saveInterviewResult(username, role, question, answer, feedback);
    }
}