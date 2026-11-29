import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HangMan {

    private static final List<String> HANGMAN_STATES = List.of(
            """   
                    ┌───┐
                    │   │
                    │
                    │
                    │
                    ╧═════════
                    """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │
                    │
                    ╧═════════
                    """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │   |
                    │
                    ╧═════════
                    """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │  /|
                    │
                    ╧═════════
                    """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │  /|\\
                    │
                    ╧═════════
                    """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │  /|\\
                    │  /
                    ╧═════════
                    """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │  /|\\
                    │  / \\
                    ╧═════════
                    """
    );

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final String MASK_SYMBOL = "*";
    private static final int MAX_MISTAKE = 6;
    private static final String FILEPATH = "Dictionary.txt";
    private static final String REGEX = "[А-Яа-яЁё]+";
    private static final Pattern PATTERN = Pattern.compile(REGEX);
    private static final String START = "да";
    private static final String QUIT = "нет";

    private static String word;
    private static StringBuilder mask;
    private static int mistakeCount;
    private static Set<Character> usedLetters;
    private static String input;
    private static char letter;
    private static String answer;


    static void main(String[] args) {
        printHello();
        startGame();
    }

    private static void printHello() {
        System.out.println("""
                              Добро пожаловать в игру Виселица!
                              Вы должны отгадать слово, скрытое звёздочками.
                              Если не угадаете первую букву, на виселице появится голова, вторую - рука, и так далее -
                              с каждой ошибочной буквой. Игра закончится, когда человечек на виселице появится полностью.
                              После можете сыграть ещё раз или выйти""");
        System.out.println();
    }

    private static void startGame(){
        do
        { runGameSession();
        }
        while (!isSessionOver());
    }

    private static void runGameSession(){
        initGame();
        playGame();
        printGameResult();
        processReplayChoice();
    }

    private static boolean isSessionOver(){
        return answer.equals(QUIT);
    }


    private static void initGame(){
        word = getRandomWord();
        mask = new StringBuilder(createMask());
        usedLetters = new LinkedHashSet<>();
        mistakeCount = 0;

        System.out.println("Ваше слово: " + mask);
        System.out.println(HANGMAN_STATES.get(mistakeCount));
        System.out.println("Введите одну букву русского алфавита от а до я: ");
    }

    private static String getRandomWord () {
        String result = "";
        try {
            List<String> lines = Files.readAllLines(Paths.get(FILEPATH), StandardCharsets.UTF_8);
            if (!lines.isEmpty()) {
                Random random = new Random();
                result = lines.get(random.nextInt(lines.size()));
            }
        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла: " + e.getMessage());
        }
        return result;
    }

    private static String createMask () {
        int count = word.length();
        return MASK_SYMBOL.repeat(count);
    }

    private static void playGame() {

        while (!isGameOver()) {
            handleInput();
            mask = substituteLetter();
            if (isUsedLetter()) {
                System.out.print("Вы уже использовали эту букву! ");
            } else if (!hasLetter()) {
                System.out.print("Такой буквы нет! ");
                mistakeCount++;
            } else {
                System.out.print("Есть такая буква! ");
            }
            System.out.println(mask);
            addUsedLetter();
            printGameStatus();
            System.out.print("Ввод буквы: ");
        }
    }

    private static boolean isGameOver() {
        return isWin() || isLose();
    }

    private static boolean isWin() {
        return  !mask.toString().contains(MASK_SYMBOL);
    }

    private static boolean isLose() {
        return mistakeCount >= MAX_MISTAKE;
    }

    private static void handleInput(){
        readInput();
        inputUserLetter();
    }

    private static void readInput() {
        input = SCANNER.nextLine().toLowerCase().trim();
    }

    private static void inputUserLetter() {
        while (!isCorrect()) {
            readInput();
        }
        letter = input.charAt(0);
    }

    private static boolean isCorrect() {
        return isRussian() && isOneSymbol();
    }

    private static boolean isRussian() {
        Matcher matcher = PATTERN.matcher(input);
        if (!matcher.matches()) {
            System.out.println("Ошибка! Вы должны вводить только буквы русского алфавита от а до я!");
            return false;
        }
        return true;
    }

    private static boolean isOneSymbol() {
        if (input.length() != 1) {
            System.out.println("Ошибка! Вы должны ввести один символ!");
            return false;
        }
        return true;
    }

    private static StringBuilder substituteLetter () {

        for (int i = 0; i < word.length(); i++) {
            if (word.charAt(i) == letter) {
                mask.replace(i, i + 1, String.valueOf(letter));
            }
        }
        return mask;
    }

    private static boolean isUsedLetter() {
        return usedLetters.contains(letter);
    }

    private static boolean hasLetter() {
        String text = mask.toString();
        String userLetter = String.valueOf(letter);
        return text.contains(userLetter);
    }

    private static void addUsedLetter() {
        usedLetters.add(letter);
    }

    private static void printGameStatus() {
        System.out.println("Вы использовали буквы: " + usedLetters);
        System.out.println("Осталось попыток: " + (MAX_MISTAKE - mistakeCount));
        System.out.println(HANGMAN_STATES.get(mistakeCount));
    }

    private static void printGameResult () {
        if (isWin()) {
            System.out.println("Поздравляем, Вы выиграли!");
        } else if (isLose()) {
            System.out.printf("К сожалению, Вы проиграли! Это было слово '%s' \n", word);
        }
    }

    private static void processReplayChoice(){
            askToContinue();
            continueGame();
            quitGame();
    }

    private static void askToContinue() {
        System.out.println("Хотите продолжить игру? Введите Да/Нет");
        System.out.println();
    }

    private static void continueGame(){
        readUserAnswer();
        discardWrongAnswer();
        if (!isSessionOver()){
            System.out.println("Отлично! Давайте продолжим!");
        }
    }
    private static void quitGame() {
        if (isSessionOver()) {
            System.out.println("Спасибо за игру!");
        }
    }

    private static void readUserAnswer (){
        answer = SCANNER.nextLine().toLowerCase().trim();
    }

    private static void discardWrongAnswer(){
        while (!isAnswerCorrect()){
            System.out.println("Ошибка! Введите да/нет");
            readUserAnswer();
        }
    }

    private static boolean isAnswerCorrect (){
        return answer.equals(START) || answer.equals(QUIT);
    }

    }




