import java.util.Scanner;

public class Main {

    // Score system variables daw ni Venjo
    static int score = 0;
    static int correctAnswers = 0;
    static int wrongAnswers = 0;
    static int totalAttempts = 0;

    // Point values ni Venjo
    static final int CORRECT_POINTS = 10;
    static final int WRONG_POINTS = 5;

    // Sudoku board ni Tim
    static int[][] sudoku = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

    static boolean[][] fixed = new boolean[9][9];
    static Scanner input = new Scanner(System.in);

    //Challenge ni Bern
    static int challengeIndex = 0;
    static String[][] javaChallenges = {
            {
                    "What is the default value of an int array element in Java?",
                    "1) null",
                    "2) 0",
                    "3) -1",
                    "2"
            },
            {
                    "Which keyword is used to inherit a class in Java?",
                    "1) extends",
                    "2) implements",
                    "3) inherits",
                    "1"
            },
            {
                    "Which method is the entry point of a standard Java application?",
                    "1) start()",
                    "2) run()",
                    "3) main(String[] args)",
                    "3"
            },
            {
                    "Which primitive type uses 8 bytes of memory in Java?",
                    "1) int",
                    "2) long",
                    "3) short",
                    "2"
            },
            {
                    "Which loop guarantees its body runs at least once?",
                    "1) for loop",
                    "2) while loop",
                    "3) do-while loop",
                    "3"
            }
    };

    //kay Tim na namans
    public static void main(String[] args) {

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                fixed[row][col] = sudoku[row][col] != 0;
            }
        }

        System.out.println("SUDOKU GAME WITH JAVA CHALLENGES");
        System.out.print("Enter player name: ");
        String playerName = input.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Player 1";
        }

        resetScore();
        boolean completed = false;

        while (true) {
            displayBoard();
            displayScore();

            if (isSolved()) {
                System.out.println("\nCONGRATULATIONS! YOU WIN!");
                completed = true;
                break;
            }

            System.out.println("\nEnter 0 as row to exit.");

            System.out.print("Enter row (1-9): ");
            int row = input.nextInt();

            if (row == 0) {
                System.out.println("Game ended.");
                break;
            }

            System.out.print("Enter column (1-9): ");
            int col = input.nextInt();

            System.out.print("Enter number (1-9, 0 to erase): ");
            int num = input.nextInt();

            if (row < 1 || row > 9 ||
                    col < 1 || col > 9 ||
                    num < 0 || num > 9) {
                System.out.println("Invalid input!");
                continue;
            }

            row--;
            col--;

            if (fixed[row][col]) {
                System.out.println("You cannot change this cell!");
                continue;
            }

            if (num == 0) {
                sudoku[row][col] = 0;
                System.out.println("Cell cleared.");
                continue;
            }

            if (isValid(row, col, num)) {
                boolean passedChallenge = askJavaChallenge();
                if (passedChallenge) {
                    sudoku[row][col] = num;
                    updateScore(true);
                    System.out.println("Challenge passed! Move placed.");
                } else {
                    updateScore(false);
                    System.out.println("Challenge failed! Move not placed.");
                }
            } else {
                updateScore(false);
                System.out.println("Wrong Sudoku move! Try again.");
            }
        }

        displayResults(playerName, completed);
        input.close();
    }

    //Venjo
    public static void updateScore(boolean correct) {
        totalAttempts++;

        if (correct) {
            score = score + CORRECT_POINTS;
            correctAnswers++;
            System.out.println("Correct! +" + CORRECT_POINTS + " points");
        } else {
            score = score - WRONG_POINTS;
            if (score < 0) {
                score = 0;
            }
            wrongAnswers++;
            System.out.println("Wrong! -" + WRONG_POINTS + " points");
        }

        System.out.println("Current Score: " + score);
    }

    public static void displayScore() {
        System.out.println("\n===== SCORE SUMMARY =====");
        System.out.println("Total Score: " + score);
        System.out.println("Correct Answers: " + correctAnswers);
        System.out.println("Wrong Answers: " + wrongAnswers);
        System.out.println("Total Attempts: " + totalAttempts);
    }

    public static void resetScore() {
        score = 0;
        correctAnswers = 0;
        wrongAnswers = 0;
        totalAttempts = 0;
        System.out.println("\nScore has been reset!");
    }

    public static void displayResults(String playerName, boolean completed) {
        System.out.println("\n================================");
        System.out.println("          GAME RESULTS");
        System.out.println("================================");
        System.out.println("Player: " + playerName);
        System.out.println("Final Score: " + score);
        System.out.println("Correct Answers: " + correctAnswers);
        System.out.println("Wrong Answers: " + wrongAnswers);
        System.out.println("Total Attempts: " + totalAttempts);

        if (completed) {
            System.out.println("Status: COMPLETED!");
        } else {
            System.out.println("Status: INCOMPLETE");
        }

        System.out.println("================================");
    }

    static boolean askJavaChallenge() {
        String[] current = javaChallenges[challengeIndex];
        challengeIndex = (challengeIndex + 1) % javaChallenges.length;

        System.out.println("\n--- JAVA CHALLENGE ---");
        System.out.println(current[0]);
        System.out.println(current[1]);
        System.out.println(current[2]);
        System.out.println(current[3]);
        System.out.print("Your answer (1-3): ");

        int answer = input.nextInt();
        int correctAnswer = Integer.parseInt(current[4]);

        if (answer == correctAnswer) {
            System.out.println("Correct Java answer!");
            return true;
        } else {
            System.out.println("Incorrect! The right answer is option " + correctAnswer + ".");
            return false;
        }
    }

    static void displayBoard() {
        System.out.println("\n-----------------------");

        for (int row = 0; row < 9; row++) {
            if (row > 0 && row % 3 == 0) {
                System.out.println("------+-------+------");
            }

            for (int col = 0; col < 9; col++) {
                if (col > 0 && col % 3 == 0) {
                    System.out.print("| ");
                }

                if (sudoku[row][col] == 0) {
                    System.out.print(". ");
                } else {
                    System.out.print(sudoku[row][col] + " ");
                }
            }
            System.out.println();
        }

        System.out.println("-----------------------");
    }
    // Cuizon pa ubos
    static boolean isValid(int row, int col, int num) {
        for (int c = 0; c < 9; c++) {
            if (sudoku[row][c] == num) {
                return false;
            }
        }

        for (int r = 0; r < 9; r++) {
            if (sudoku[r][col] == num) {
                return false;
            }
        }

        int boxRowStart = (row / 3) * 3;
        int boxColStart = (col / 3) * 3;

        for (int r = boxRowStart; r < boxRowStart + 3; r++) {
            for (int c = boxColStart; c < boxColStart + 3; c++) {
                if (sudoku[r][c] == num) {
                    return false;
                }
            }
        }

        return true;
    }

    static boolean isSolved() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (sudoku[row][col] == 0) {
                    return false;
                }
            }
        }
        return true;
    }
}
    // Cuizon part ends here.