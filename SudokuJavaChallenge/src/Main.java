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

    // Challenge ni Bern (from JavaCodingChallenges)
    static class Question {
        String question;
        String[] choices;
        String answer;

        Question(String question, String[] choices, String answer) {
            this.question = question;
            this.choices = choices;
            this.answer = answer;
        }
    }

    static int challengeIndex = 0;
    static Question[] activeQuestions;

    // kay Tim na namans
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

        selectDifficulty();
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
            input.nextLine(); // consume leftover newline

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

    // Venjo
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

    // Challenge ni Bern
    static void selectDifficulty() {
        while (true) {
            System.out.println("\nSELECT JAVA CHALLENGE DIFFICULTY");
            System.out.println("[1] Easy");
            System.out.println("[2] Average");
            System.out.println("[3] Hard");
            System.out.print("Choose difficulty: ");

            int level = input.nextInt();
            input.nextLine(); // consume leftover newline

            switch (level) {
                case 1:
                    activeQuestions = easyQuestions();
                    return;
                case 2:
                    activeQuestions = averageQuestions();
                    return;
                case 3:
                    activeQuestions = hardQuestions();
                    return;
                default:
                    System.out.println("Invalid difficulty! Please choose 1, 2, or 3.");
            }
        }
    }

    static boolean askJavaChallenge() {
        Question current = activeQuestions[challengeIndex];
        challengeIndex = (challengeIndex + 1) % activeQuestions.length;

        System.out.println("\n--- JAVA CHALLENGE ---");
        System.out.println(current.question);
        for (String option : current.choices) {
            System.out.println(option);
        }
        System.out.print("Your answer (A-D): ");

        String answer = input.nextLine().trim();

        if (answer.equalsIgnoreCase(current.answer)) {
            System.out.println("Correct Java answer!");
            return true;
        } else {
            System.out.println("Incorrect! The right answer is " + current.answer + ".");
            return false;
        }
    }

    // EASY QUESTIONS
    public static Question[] easyQuestions() {
        return new Question[] {
                new Question("1. Which keyword declares an integer variable?",
                        new String[]{"A. string", "B. int", "C. char", "D. boolean"}, "B"),
                new Question("2. Which command displays output in Java?",
                        new String[]{"A. Scanner", "B. input", "C. System.out.println()", "D. read"}, "C"),
                new Question("3. Which symbol is used for addition?",
                        new String[]{"A. +", "B. -", "C. *", "D. /"}, "A"),
                new Question("4. Which data type stores true or false?",
                        new String[]{"A. int", "B. double", "C. String", "D. boolean"}, "D"),
                new Question("5. Which symbol ends a Java statement?",
                        new String[]{"A. :", "B. ;", "C. .", "D. ,"}, "B"),
                new Question("6. Which keyword creates a class?",
                        new String[]{"A. class", "B. create", "C. object", "D. new"}, "A"),
                new Question("7. Which data type stores whole numbers?",
                        new String[]{"A. String", "B. double", "C. int", "D. boolean"}, "C"),
                new Question("8. Which operator is used for multiplication?",
                        new String[]{"A. +", "B. /", "C. -", "D. *"}, "D"),
                new Question("9. What is the correct way to declare a String?",
                        new String[]{"A. String name;", "B. string name;", "C. name String;", "D. text name;"}, "A"),
                new Question("10. Which method is the starting point of a Java program?",
                        new String[]{"A. start()", "B. main()", "C. run()", "D. begin()"}, "B"),
                new Question("11. Which keyword is used to create an object?",
                        new String[]{"A. class", "B. static", "C. new", "D. void"}, "C"),
                new Question("12. Which data type stores decimal numbers?",
                        new String[]{"A. int", "B. char", "C. boolean", "D. double"}, "D"),
                new Question("13. Which symbol is used for subtraction?",
                        new String[]{"A. -", "B. +", "C. *", "D. %"}, "A"),
                new Question("14. Which statement is used to receive input with Scanner?",
                        new String[]{"A. System.out.println()", "B. nextInt()", "C. print()", "D. display()"}, "B"),
                new Question("15. What is the index of the first element in a Java array?",
                        new String[]{"A. 1", "B. -1", "C. 0", "D. 2"}, "C"),
                new Question("16. Which keyword is used to define a constant?",
                        new String[]{"A. final", "B. constant", "C. fixed", "D. static"}, "A"),
                new Question("17. Which operator means division?",
                        new String[]{"A. *", "B. %", "C. +", "D. /"}, "D"),
                new Question("18. Which symbol starts a single-line comment?",
                        new String[]{"A. /*", "B. //", "C. #", "D. <!--"}, "B"),
                new Question("19. Which keyword indicates that a method returns no value?",
                        new String[]{"A. int", "B. return", "C. void", "D. null"}, "C"),
                new Question("20. Which statement is used to make a decision?",
                        new String[]{"A. if", "B. import", "C. package", "D. class"}, "A")
        };
    }

    // AVERAGE QUESTIONS
    public static Question[] averageQuestions() {
        return new Question[] {
                new Question("1. Which operator checks if two values are equal?",
                        new String[]{"A. =", "B. ==", "C. !=", "D. >"}, "B"),
                new Question("2. What is the result of 10 % 3?",
                        new String[]{"A. 1", "B. 2", "C. 3", "D. 0"}, "A"),
                new Question("3. Which loop is commonly used when the number of repetitions is known?",
                        new String[]{"A. if", "B. while", "C. for", "D. switch"}, "C"),
                new Question("4. Which statement executes when an if condition is false?",
                        new String[]{"A. for", "B. else", "C. break", "D. continue"}, "B"),
                new Question("5. What is the output of System.out.println(5 + 3)?",
                        new String[]{"A. 53", "B. 2", "C. 8", "D. 15"}, "C"),
                new Question("6. Which operator means NOT EQUAL?",
                        new String[]{"A. ==", "B. =", "C. <=", "D. !="}, "D"),
                new Question("7. Which keyword stops a loop immediately?",
                        new String[]{"A. break", "B. continue", "C. stop", "D. exit"}, "A"),
                new Question("8. Which loop executes at least once?",
                        new String[]{"A. for", "B. while", "C. do-while", "D. foreach"}, "C"),
                new Question("9. What is the value of x after int x = 5; x++;?",
                        new String[]{"A. 4", "B. 5", "C. 7", "D. 6"}, "D"),
                new Question("10. Which operator checks if a value is greater than another?",
                        new String[]{"A. <", "B. >", "C. ==", "D. !="}, "B"),
                new Question("11. Which keyword skips the current loop iteration?",
                        new String[]{"A. break", "B. return", "C. continue", "D. stop"}, "C"),
                new Question("12. What is the output of 4 * 3 + 2?",
                        new String[]{"A. 14", "B. 20", "C. 18", "D. 10"}, "A"),
                new Question("13. Which method gets the number of elements in an array?",
                        new String[]{"A. size()", "B. count()", "C. length()", "D. length"}, "D"),
                new Question("14. Which keyword is used for multiple conditional branches?",
                        new String[]{"A. repeat", "B. else if", "C. loop", "D. new"}, "B"),
                new Question("15. What is the result of 15 / 4 using integer division?",
                        new String[]{"A. 3", "B. 3.75", "C. 4", "D. 2"}, "A"),
                new Question("16. Which operator represents logical AND?",
                        new String[]{"A. ||", "B. !", "C. &&", "D. =="}, "C"),
                new Question("17. What is the output of int x = 10; System.out.println(x > 5);?",
                        new String[]{"A. false", "B. 10", "C. 5", "D. true"}, "D"),
                new Question("18. Which Scanner method reads a complete line of text?",
                        new String[]{"A. nextInt()", "B. nextLine()", "C. nextDouble()", "D. nextBoolean()"}, "B"),
                new Question("19. Which keyword is used to select between multiple cases?",
                        new String[]{"A. if", "B. for", "C. switch", "D. while"}, "C"),
                new Question("20. What is the output of 2 + 3 * 4?",
                        new String[]{"A. 14", "B. 20", "C. 24", "D. 9"}, "A")
        };
    }

    // HARD QUESTIONS
    public static Question[] hardQuestions() {
        return new Question[] {
                new Question("1. What is the first index of a Java array?",
                        new String[]{"A. 1", "B. -1", "C. 0", "D. 2"}, "C"),
                new Question("2. Which keyword is used to inherit a class?",
                        new String[]{"A. implements", "B. extends", "C. import", "D. static"}, "B"),
                new Question("3. What is the output of int x = 5; System.out.println(x++);?",
                        new String[]{"A. 5", "B. 6", "C. 4", "D. Error"}, "A"),
                new Question("4. What is a constructor in Java?",
                        new String[]{"A. A loop", "B. A variable", "C. An operator", "D. A special method used to initialize objects"}, "D"),
                new Question("5. Which keyword refers to the current object?",
                        new String[]{"A. super", "B. this", "C. current", "D. object"}, "B"),
                new Question("6. Which keyword is used to prevent method overriding?",
                        new String[]{"A. static", "B. public", "C. final", "D. void"}, "C"),
                new Question("7. What is the output of int[] numbers = {2, 4, 6}; System.out.println(numbers[1]);?",
                        new String[]{"A. 2", "B. 4", "C. 6", "D. 1"}, "B"),
                new Question("8. Which keyword is used to implement an interface?",
                        new String[]{"A. implements", "B. extends", "C. interface", "D. import"}, "A"),
                new Question("9. What happens when an array index is out of range?",
                        new String[]{"A. It returns zero", "B. It skips the value", "C. It creates a new array", "D. An ArrayIndexOutOfBoundsException occurs"}, "D"),
                new Question("10. Which concept allows a class to have multiple methods with the same name but different parameters?",
                        new String[]{"A. Inheritance", "B. Encapsulation", "C. Method overloading", "D. Abstraction"}, "C"),
                new Question("11. Which access modifier allows access from anywhere?",
                        new String[]{"A. private", "B. public", "C. protected", "D. default"}, "B"),
                new Question("12. What is the purpose of the super keyword?",
                        new String[]{"A. Refers to the parent class", "B. Creates an array", "C. Ends a loop", "D. Declares a variable"}, "A"),
                new Question("13. Which keyword is used to handle exceptions?",
                        new String[]{"A. switch", "B. throw", "C. catch", "D. extends"}, "C"),
                new Question("14. What is the output of int x = 10; System.out.println(x / 2);?",
                        new String[]{"A. 2", "B. 10", "C. 20", "D. 5"}, "D"),
                new Question("15. Which concept hides internal data and controls access through methods?",
                        new String[]{"A. Encapsulation", "B. Inheritance", "C. Looping", "D. Iteration"}, "A"),
                new Question("16. What is the default value of an int instance variable in Java?",
                        new String[]{"A. 1", "B. 0", "C. null", "D. false"}, "B"),
                new Question("17. Which keyword is used to create an abstract class?",
                        new String[]{"A. final", "B. static", "C. abstract", "D. private"}, "C"),
                new Question("18. What is method overriding?",
                        new String[]{"A. Creating a new variable", "B. Repeating a loop", "C. Deleting a method", "D. Redefining an inherited method in a subclass"}, "D"),
                new Question("19. Which method converts a String into an integer?",
                        new String[]{"A. Integer.parseInt()", "B. String.toInt()", "C. Integer.toString()", "D. parseString()"}, "A"),
                new Question("20. Which OOP concept allows one interface or parent type to have different implementations?",
                        new String[]{"A. Encapsulation", "B. Polymorphism", "C. Compilation", "D. Initialization"}, "B")
        };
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