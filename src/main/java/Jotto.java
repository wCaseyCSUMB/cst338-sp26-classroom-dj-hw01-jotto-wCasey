import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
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
        this.playerGuesses = new ArrayList<>();
        this.playWords = new ArrayList<>();
        this.wordList = new ArrayList<>();
        this.score = 0;
        this.filename = filename;
        readWords();
    }

    public boolean pickWord() {

        if(playWords.size() == wordList.size()) {
            System.out.println("You've guessed them all!");
            return false;
        }
        Random rand = new Random();
        String randString;
        do {
            randString = wordList.get(rand.nextInt(wordList.size()));
        } while (playWords.contains(randString));

        currentWord = randString;
        playWords.add(randString);
        if(DEBUG) {
            System.out.println("DEBUG: current word: " + currentWord);
        }
        return true;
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
        System.out.println("Guess\t\tScore");
        for(int i = 0; i < playerGuesses.size(); i++) {
            String guess = playerGuesses.get(i);
            int score = getLetterCount(guess);
            System.out.println(guess + "\t\t" + score);
        }
        System.out.println();
    }

    public void setCurrentWord(String input) {
        currentWord = input;
    }

    public ArrayList<String> readWords() {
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
        ArrayList<String> currentGuesses = new ArrayList<>();
        Scanner scan = new Scanner(System.in);
        int letterCount = 0;
        int score = WORD_SIZE + 1;
        String wordGuess;

        while (true) {
            System.out.println("Current Score: " + score);
            System.out.print("What is your guess (q to quit):");
            wordGuess = scan.nextLine().trim().toLowerCase();

            if (wordGuess.equals("q")) {
                score = Math.min(0, score);
                break;
            }

            if (wordGuess.length() != WORD_SIZE) {
                System.out.println("Your guess is " + wordGuess.length() + " letters long. It should be " + WORD_SIZE + " letters long.");
                continue;
            }

            if (currentGuesses.contains(wordGuess)) {
                System.out.println("You already guessed that!");
                continue;
            }

            addPlayerGuess(wordGuess);
            currentGuesses.add(wordGuess);

            if (wordGuess.equals(currentWord)) {
                System.out.println("DINGDINGDING!!! the word was " + currentWord);
                playerGuessScores(currentGuesses);
                return score;
            }

            letterCount = getLetterCount(wordGuess);
            System.out.println(wordGuess + " has a Jotto score of " + letterCount);

            playerGuessScores(currentGuesses);
            score--;
        }

        playerGuessScores(currentGuesses);
        return score;
    }

    public ArrayList<String> getPlayedWords() {
        return playWords;
    }

    public String getCurrentWord() {
        return currentWord;
    }

    public int getLetterCount(String wordGuess) {
        int count = 0;
        if (wordGuess.equals(currentWord)) {
            return WORD_SIZE;
        }
        boolean [] usedLetters = new boolean[WORD_SIZE];

        for(int i = 0; i < WORD_SIZE; i++) {
            String letterFromGuess = wordGuess.substring(i, i + 1);

            for(int k = 0; k < WORD_SIZE; k++) {
                String letterFromWord = currentWord.substring(k, k + 1);
                if(! usedLetters[k] && letterFromGuess.equals(letterFromWord)) {
                    usedLetters[k] = true;
                    count++;
                    break;
                }
            }
        }
        return count;
    }

    public String showPlayedWords() {
        if(playWords == null) {
           return "No words played";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Current list of played words:\n");
        for(int i = 0; i < playWords.size(); i++) {
            sb.append(playWords.get(i) + "\n");
        }
        return sb.toString();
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
        for(int i = 0; i < playerGuesses.size(); i++) {
            String guess = playerGuesses.get(i);
            if(! wordList.contains(guess)) {
                wordList.add(guess);
            }
        }
        try {
            FileWriter fw = new FileWriter(filename);

            for(int i = 0; i < wordList.size(); i++) {
                fw.write(wordList.get(i) + "\n");
            }
            fw.close();
        } catch (IOException e) {
            System.out.println("Couldn't write to " + filename);
        }
    }
}