import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class HangMan {
//нужно добавить на ГитХаб!!!!! :))
    public static void main(String[] args) {
        printHello();
        checkVictory(gameProcess());
        newGame();
    }

    public static void printHello() {
        System.out.println("Добро пожаловать в Виселицу!");
        System.out.println();
    }

    public static void checkVictory(List <StringBuilder> a) {

        String mask = a.get(0).toString();
        String wordInGame = a.get(1).toString();

        if (mask.contains("*")) {
            System.out.println("К сожалению, Вы проиграли! Это было слово " + "\"" + wordInGame + "\"");
            System.out.println();
        } else {
            System.out.println("Поздравляем, Вы выиграли!");
            System.out.println();
        }
    }

    public static List<StringBuilder> gameProcess() {
        StringBuilder wordInGame = new StringBuilder(getStringFromVocab());
        StringBuilder mask = new StringBuilder(turnToAsterisks(wordInGame));

        System.out.println("Ваше слово: " + mask);

        int countOfMistakes = 0;
        Set<String> usedLetters = new HashSet<>();

        System.out.println(HANGMAN_STATES.get(countOfMistakes));

        while (mask.toString().contains("*") && countOfMistakes < 6) {
            String letter = getStringFromUser();
            boolean letterIsUsed = checkDouble(letter, usedLetters);

            if (letterIsUsed == true) {
                System.out.println("Вы уже использовали эту букву!");
                System.out.println(HANGMAN_STATES.get(countOfMistakes));
            } else if (mask.toString().equals(checkUserLetter(letter, wordInGame, mask).toString())) {
                System.out.println("Такой буквы нет! " + mask);
                countOfMistakes++;
                System.out.println(HANGMAN_STATES.get(countOfMistakes));
            } else {
                mask = checkUserLetter(letter, wordInGame, mask);
                System.out.println("Есть такая буква! " + mask);
                System.out.println(HANGMAN_STATES.get(countOfMistakes));
            }
            System.out.println("Вы использовали буквы: " + usedLetters);
            System.out.println("Осталось попыток: " + (HANGMAN_STATES.size() - countOfMistakes - 1));
        }
        List <StringBuilder> wordInGameAndMask = List.of(mask, wordInGame);

        return wordInGameAndMask;
    }

    public static void newGame() {

        while (true) {
            System.out.println("Хотите продолжить игру? Введите Да/Нет");
            System.out.println();

            String answer = scanner.nextLine().toLowerCase().trim();

            if (answer.equals("да")) {
                System.out.println("Отлично! Давайте продолжим!");
                checkVictory(gameProcess());
            } else {
                System.out.println("Спасибо за игру!");
                break;
            }
        }
    }

    public static String getStringFromUser() {

        while (true) {
            String userString = scanner.nextLine().toLowerCase().trim();
            if (userString.length() == 1 && userString.matches("[А-Яа-яЁё]+")) {
                return userString;
            }
            System.out.println("Ошибка! Вы должны ввести только одну букву на кириллице! Попробуйте ещё раз: ");
        }

    }

    public static StringBuilder getStringFromVocab() {
        String filePath = "Dictionary.txt";
        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath), StandardCharsets.UTF_8);

            if (!lines.isEmpty()) {
                Random random = new Random();
                return new StringBuilder(lines.get(random.nextInt(lines.size())));
            }
        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла: " + e.getMessage());
        }
        return new StringBuilder();
    }

    public static String turnToAsterisks(StringBuilder a) {
        String stars = "";
        for (int i = 0; i < a.length(); i++) {
            stars = stars + "*";
        }
        return stars;
    }

    public static StringBuilder checkUserLetter(String a, StringBuilder fromVocab, StringBuilder stars) {
        char letter = a.charAt(0);
        StringBuilder stars1 = new StringBuilder(stars);

        for (int i = 0; i < fromVocab.length(); i++) {
            if (fromVocab.charAt(i) == letter) {
                stars1 = stars1.replace(i, i + 1, a);
            }
        }
        return stars1;
    }

    public static boolean checkDouble(String a, Set b) {
        boolean hasLetter = false;

        if (b.contains(a)) {
            hasLetter = true;
        } else {
            b.add(a);
        }
        return hasLetter;
    }

    static Scanner scanner = new Scanner(System.in);

    private static final List<String> HANGMAN_STATES = List.of(
            """   
                         ┌───┐
                         │   │
                         │
                         │
                         │
                         ══════╧═══
                         """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │
                    │
                    ══════╧═══
                    """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │   |
                    │
                    ══════╧═══
                    """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │  /|
                    │
                    ══════╧═══
                    """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │  /|\\
                    │
                    ══════╧═══
                    """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │  /|\\ 
                    │  / 
                    ══════╧═══
                    """,
            """
                    ┌───┐
                    │   │
                    │   o
                    │  /|\\ 
                    │  / \\ 
                    ══════╧═══
                    """
    );

}




