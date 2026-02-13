import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;


public class Jotto {
    private static final int WORD_SIZE = 5;
    private String currentWord;
    private int score;
    private final ArrayList<String> playGuesses;
    private final ArrayList<String> playWords;
    private final String filename;
    private final ArrayList<String> wordList;
    private static final boolean DEBUG = true;

    public Jotto(String filename) throws IOException {
        this.playGuesses = new ArrayList<>();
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
        if(wordList.isEmpty()) {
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
        sb.append("Current word list:\n");
        for (int i = 0; i < wordList.size(); i++) {
            sb.append(wordList.get(i) + "\n");
        }
        return sb.toString();
    }

    public ArrayList<String> showPlayerGuesses() throws IOException {
        if(playGuesses.isEmpty()) {
            System.out.println("No guesses yet");
            return playGuesses;
        }
        Scanner s = new Scanner(System.in);
        System.out.println("Current player guesses: ");
        for (int i = 0; i < playGuesses.size(); i++) {
            System.out.println(playGuesses.get(i));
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
            return playGuesses;
        } else if (input.equalsIgnoreCase("y")) {
            System.out.println("Updating word list:");
            updateWordList();
            System.out.println(showWordList());
            return playGuesses;
        }
        return playGuesses;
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
        }
        return wordList;
    }

    public void play() throws IOException {
        Scanner s = new Scanner(System.in);
        String input;
        while(true) {
            System.out.println("Welcome to the game.\n Current score: " + score + "\n =-=-=-=-=-=-=-=-=-=-=");
            System.out.println("Choose one of the following:\n1:\t Start the game\n2:\t See the word list\n3:\t See the chosen words\n4:\t Show Player guesses\nzz to exit\n=-=-=-=-=-=-=-=-=-=-=");
            System.out.println("What is your choice: ");
            input = s.nextLine().trim().toLowerCase();
            if (input.equalsIgnoreCase("1") || input.equalsIgnoreCase("one")) {
                boolean check = pickWord();
                if (!check) {
                    showPlayerGuesses();
                } else {
                   int tempScore = guess();
                   this.score += tempScore;
                    System.out.println("\nYour score is: " + this.score);
                }
            } else if (input.equalsIgnoreCase("2") || input.equalsIgnoreCase("two")) {
                System.out.println(showWordList());
            } else if (input.equalsIgnoreCase("3") || input.equalsIgnoreCase("three")) {
                System.out.println(showPlayedWords());
            } else if (input.equalsIgnoreCase("4") || input.equalsIgnoreCase("four")) {
                showPlayerGuesses();
            } else if (input.equalsIgnoreCase("zz")) {
                break;
            } else {
                System.out.println("I dont know what " + input + " is.");
                continue;
            }
            System.out.println("Press enter to continue");
            s.nextLine();
        }
        System.out.println("Final score: " + score);
        System.out.println("Thanks for playing!");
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
                System.out.println("Word must be " + WORD_SIZE + " characters (" + wordGuess + " is " + wordGuess.length() + ")");
                continue;
            }

            if (currentGuesses.contains(wordGuess)) {
                System.out.println("You already guessed that!");
                continue;
            }

            if(letterCount == WORD_SIZE && !wordGuess.equals(currentWord)) {
                System.out.println("The word you chose is an anagram.");
            } else {
                System.out.println(wordGuess + " has a Jotto score of " + letterCount);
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
        if(currentWord == null || wordGuess == null) {
            return 0;
        }

        String currentWordFix = currentWord.toLowerCase();
        String wordGuessFix = wordGuess.toLowerCase();

        if(wordGuessFix.equals(currentWordFix)) {
            return WORD_SIZE;
        }
        ArrayList<Character> a1 = new ArrayList<>();
        for (int i = 0; i < currentWordFix.length(); i++) {
            char letter1 = currentWordFix.charAt(i);
            if (!a1.contains(letter1)) {
                a1.add(letter1);
            }
        }

        ArrayList<Character> a2 = new ArrayList<>();
        int count = 0;
        for (int i = 0; i < wordGuessFix.length(); i++) {
            char letter2 = wordGuessFix.charAt(i);
            if (a2.contains(letter2)) {
                continue;
            }
            a2.add(letter2);

            if (a1.contains(letter2)) {
                a1.remove((Character)letter2);
                count++;
            }
        }
        return count;
    }

    public String showPlayedWords() {
        if(playWords.isEmpty()) {
           return "No words have been played.";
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
        for (int i = 0; i < playGuesses.size(); i++) {
            if (playGuesses.get(i).equals(wordGuess)) {
                valid = false;
            }
        }
        if (valid) {
            playGuesses.add(wordGuess);
            return true;
        } else {
            return false;
        }
    }

    public void updateWordList() throws IOException {
        for(int i = 0; i < playGuesses.size(); i++) {
            String guess = playGuesses.get(i);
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