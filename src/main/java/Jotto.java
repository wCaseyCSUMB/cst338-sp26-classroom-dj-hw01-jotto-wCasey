import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Jotto {
    private final int WORD_SIZE = 5;
    private String currentWord;
    private int score;
    private ArrayList<String> playerGuesses;
    private ArrayList<String> playWords;
    private final String filename;
    private ArrayList<String> wordList;
    private final boolean DEBUG = true;

    public Jotto(String filename) throws IOException {
        this.filename = filename;
        readWords();
    }

    public boolean pickWord() {
        return false;
    }

    public String showWordList() {
        StringBuilder sb = new StringBuilder();
        sb.append("Current word list: ");
        for (int i = 0; i < wordList.size(); i++) {
            sb.append(wordList.get(i) + "\n");
        }
        return sb.toString();
    }

    public ArrayList<String> showPlayerGuesses() throws IOException {
        Scanner s = new Scanner(System.in);
        System.out.println("Current player guesses: ");
        for (int i = 0; i < playerGuesses.size(); i++) {
            System.out.println(playerGuesses.get(i));
        }
        String input;
        System.out.println("Would you like to add words to the words list? (y/n)");
        input = s.next();
        while (!input.equalsIgnoreCase("y") && !input.equalsIgnoreCase("n")) {
            System.out.println("Answer type not accepted");
            System.out.println("Would you like to add words to the words list? (y/n)");
            input = s.next();
        }
        if (input.equalsIgnoreCase("n")) {
            return playerGuesses;
        } else if (input.equalsIgnoreCase("y")) {
            System.out.println("Updating word list:");
            updateWordList();
            System.out.println(showWordList());
            return playerGuesses;
        }
        return playerGuesses;
    }

    public void playerGuessScores(ArrayList<String> playerGuesses) {
    }

    public void setCurrentWord(String input) {
        currentWord = input;
    }

    public ArrayList<String> readWords() throws IOException {
        try {
            FileReader fr = new FileReader(filename);
            Scanner fs = new Scanner(fr);
            while (fs.hasNext()) {
                wordList.add(fs.next());
            }
            return wordList;
        } catch (FileNotFoundException e) {
            System.out.println("Couldn't open " + filename);
            return wordList;
        }
    }

    public void play() throws IOException {
        Scanner s = new Scanner(System.in);
        String input;
        System.out.println("Welcome to the game.\n Current score: " + score + "\n =-=-=-=-=-=-=-=-=-=-=");
        System.out.println("Choose one of the following:\n1:\t Start the game\n2:\t See the word list\n3:\t See the chosen words\n4:\t Show Player guesses\nzz to exit\n=-=-=-=-=-=-=-=-=-=-=");
        System.out.println("What is your choice: ");
        input = s.next().trim();
        if (input.equalsIgnoreCase("1") || input.equalsIgnoreCase("one")) {
            boolean check = pickWord();
            if (!check) {
                showPlayerGuesses();
            } else {
                guess();
            }
        } else if (input.equalsIgnoreCase("2") || input.equalsIgnoreCase("two")) {
            showWordList();
        } else if (input.equalsIgnoreCase("3") || input.equalsIgnoreCase("three")) {
            showPlayedWords();
        } else if (input.equalsIgnoreCase("4") || input.equalsIgnoreCase("four")) {
            showPlayerGuesses();
        } else if (input.equalsIgnoreCase("zz")) {
            s.close();
        }
        System.out.println("Press enter to continue");
    }

    public int guess() {
        return 0;
    }

    public ArrayList<String> getPlayedWords() {
        return null;
    }

    public String getCurrentWord() {
        return currentWord;
    }

    public int getLetterCount(String wordGuess) {
        int count;
        if (wordGuess.equals(currentWord)) {
            return 5;
        }
    }

    public String showPlayedWords() {
        return null;
    }

    public boolean addPlayerGuess(String wordGuess) {
        boolean valid = true;
        for (int i = 0; i < playerGuesses.size(); i++) {
            if (playerGuesses.get(i).equals(wordGuess)) {
                valid = false;
            }
        }
        if (valid) {
            playerGuesses.add(wordGuess);
            return true;
        } else {
            return false;
        }
    }

    public void updateWordList() throws IOException {
        FileWriter fw = new FileWriter(filename);
    }
}