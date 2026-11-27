package app.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TypingEngine {

    public enum Difficulty { EASY, MEDIUM, HARD, CODE }

    // ── Sentence pools ────────────────────────────────────────────────────────

    private static final String[] EASY_SENTENCES = {
            "the cat sat on the mat and looked at the bright morning sun",
            "she sells seashells by the seashore every single day of the week",
            "the dog ran fast across the wide green field early in the morning",
            "a big red apple fell slowly from the old oak tree in the garden",
            "the boy walked quietly down the long empty street after school today",
            "birds fly high up in the clear blue sky on a warm sunny morning",
            "the fish swam deep in the cold dark river near the old wooden bridge",
            "a little girl played happily with her favorite toys out in the yard",
            "the wind blew softly through the tall green trees beside the river bank",
            "he drank a cold glass of water slowly after his long morning run",
            "the sun set slowly behind the distant rolling hills near the small town",
            "a small white boat sailed quietly across the wide and open blue sea",
            "the old man read a thick book under the shade of the big tree",
            "she wrote a long and warm letter to her best friend far away",
            "the baby laughed loudly and clapped her tiny little hands with joy",
            "a white fluffy cat slept peacefully on the warm window sill all day",
            "the children played a fun game of tag in the park after school",
            "he cooked a simple and healthy meal of rice and fresh eggs for dinner",
            "the rain fell gently and steadily on the roof of the house all night",
            "a young boy found a shiny gold coin on the wet sidewalk near school",
            "the teacher wrote the answers carefully on the board for the whole class",
            "she picked fresh flowers from the garden and put them in a glass vase",
            "the dog wagged its tail happily when it saw its owner walk through the door",
            "a group of friends sat together under the tree and shared a big meal",
            "the little boy helped his mother carry the heavy bags from the market",
    };

    private static final String[] MEDIUM_SENTENCES = {
            "The Quick Brown Fox Jumps Swiftly Over The Lazy Sleeping Dog By The River",
            "Every Student Must Study Hard Every Day To Achieve Great Academic Results",
            "Technology Has Completely Changed The Way People Communicate With Each Other",
            "The Mountain Climbers Finally Reached The Summit After Three Exhausting Days",
            "Scientists Have Discovered A Brand New Species Deep In The Amazon Rainforest",
            "The Orchestra Performed A Beautiful And Moving Symphony For The Packed Audience",
            "Modern Architecture Successfully Combines Both Function And Aesthetic Visual Appeal",
            "The Brave Astronauts Completed Their Dangerous Mission And Returned Safely To Earth",
            "Reading Books Regularly And Consistently Improves Vocabulary And Critical Thinking Skills",
            "The Talented Chef Carefully Prepared An Elaborate Five Course Dinner For The Guests",
            "Global Warming Continues To Severely Affect Weather Patterns Around The Entire World",
            "The Dedicated Athlete Trained Every Single Morning Before The Big Championship Event",
            "Photography Has The Unique Power To Capture Moments That Would Otherwise Be Lost Forever",
            "The Brilliant Engineer Designed A Strong Bridge That Could Withstand Extreme Weather Conditions",
            "Music Has Always Had The Beautiful Power To Heal And Bring People Closer Together",
            "The Doctor Advised Her Patient To Rest Properly And Drink Plenty Of Clean Water Daily",
            "Traveling Abroad Regularly Exposes You To Many Different Cultures And Fresh New Perspectives",
            "The Public Library Holds Thousands Of Interesting Books Covering Every Topic Imaginable",
            "Plants Efficiently Convert Sunlight Into Energy Through The Natural Process Of Photosynthesis",
            "The Talented Painter Spent Several Weeks Creating A Masterpiece For The Annual Art Exhibition",
            "The Government Announced New Policies To Support Small Businesses Across The Entire Country",
            "Children Who Read From An Early Age Tend To Perform Better In All Academic Subjects",
            "The New Hospital Was Built To Provide Better Healthcare Services To The Growing Community",
            "Scientists Are Working Hard To Find A Cure For Many Of The Deadliest Known Diseases",
            "The Young Entrepreneur Started A Successful Business From Nothing But A Simple Creative Idea",
    };

    private static final String[] HARD_SENTENCES = {
            "\"Impossible\" is a Word Found Only in the Dictionary of Fools! — Napoleon Bonaparte, 1804",
            "The Temperature Dropped to -12 Degrees Celsius, Freezing All 3 Rivers Completely Overnight",
            "\"To Be or Not to Be\" — That's the Famous Question Shakespeare Asked the World in 1603",
            "Section 4.2: There are Exactly 7 Continents and 195 Countries on Planet Earth Today",
            "The Recipe Requires Precisely 3 Cups of Flour, 2 Large Eggs, and 1/4 Teaspoon of Salt",
            "\"Life is What Happens When You're Busy\" — John Lennon Wrote this Famous Quote in 1980",
            "In 2024, Over 5.4 Billion People Around the World Had Access to the Global Internet",
            "The Revolutionary Formula E=MC² Was First Published by Albert Einstein on September 27, 1905",
            "\"Success\" is not Final; \"Failure\" is not Fatal — Winston Churchill Famously Said in the 1940s",
            "Chapter 7: The World Population Grew Rapidly from 3 Billion to 8 Billion in Just 60 Years",
            "The Stock Market Fell a Shocking 12.5% in Just 3 Days During the 2008 Global Financial Crisis",
            "\"Imagination is More Important than Knowledge\" — Albert Einstein Boldly Claimed This in 1929",
            "At Exactly 11:59 PM on December 31st, the Excited Crowd Counted Down Loudly from 10 to 1",
            "The Heavy Package Weighed 4.75 Kilograms and Cost Exactly $23.50 to Ship to Another Country",
            "\"Art is Never Finished, Only Abandoned\" — Leonardo da Vinci Believed This Deeply Until 1519",
            "Version 3.1.4 Successfully Fixed 27 Critical Bugs and Improved Overall Performance by 40%",
            "The Express Train Departed at Exactly 6:30 AM and Arrived 2 Hours and 45 Minutes Later",
            "\"Knowledge is Power\" — Sir Francis Bacon First Wrote this Influential Phrase Back in 1597",
            "The Impressive Building Stood 443 Meters Tall with 102 Floors Rising High Above Ground Level",
            "\"Dream Big, Work Hard, Stay Humble\" — She Repeated This Personal Motto Every Day at 5:00 AM",
            "The 2nd Amendment, Ratified on December 15, 1791, Remains One of the Most Debated US Laws",
            "By 2050, Scientists Predict That Over 68% of the World's Population Will Live in Urban Cities",
            "The Flight Covered a Distance of 8,742 Kilometers and Took Exactly 11 Hours and 20 Minutes",
            "\"Not All Those Who Wander Are Lost\" — J.R.R. Tolkien Wrote This in \"The Fellowship of the Ring\"",
            "The Budget for the New Project Was Set at $4.5 Million with a Strict Deadline of 18 Months",
    };

    private static final String[] CODE_WORDS = {
            // keywords
            "const", "function", "return", "async", "await", "typeof", "instanceof",
            "import", "export", "default", "extends", "implements", "static",
            "public", "private", "boolean", "string", "number", "undefined",
            "null", "void", "true", "false", "new", "this", "super",
            "throw", "try", "catch", "finally", "switch", "case", "break",
            "continue", "for", "while", "let", "var", "class", "package",
            // camelCase methods
            "getType", "getName", "setValue", "getValue", "getLength", "setSize",
            "getIndex", "addItem", "removeItem", "updateState", "fetchData",
            "handleClick", "handleChange", "handleSubmit", "handleError",
            "toString", "indexOf", "forEach", "parseInt", "parseFloat",
            "toUpperCase", "toLowerCase", "substring", "startsWith", "endsWith",
            "getElementById", "addEventListener", "removeEventListener",
            // React / hooks
            "useState", "useEffect", "useRef", "useCallback", "useMemo",
            "useContext", "useReducer", "useNavigate", "useParams",
            "onClick", "onChange", "onSubmit", "onHover", "onFocus", "onBlur",
            "props", "state", "dispatch", "reducer", "selector", "middleware",
            "component", "render", "useEffect",
            // boolean variables
            "isLoading", "isValid", "isEmpty", "isNull", "isError",
            "isActive", "isVisible", "isEnabled", "isDone", "hasData",
            // variable names
            "firstName", "lastName", "totalCount", "maxValue", "minValue",
            "currentUser", "inputField", "buttonText", "pageTitle", "errorMessage",
            "responseData", "requestBody", "statusCode", "apiEndpoint",
            // Java classes
            "StringBuilder", "ArrayList", "HashMap", "LinkedList", "HashSet",
            "NullPointerException", "IllegalArgumentException", "RuntimeException",
            "BufferedReader", "FileWriter", "InputStreamReader", "PrintWriter",
            "EventQueue", "ActionListener", "KeyAdapter", "ComponentEvent",
    };

    private Difficulty difficulty;
    private List<String> wordList; // grows as user types
    private long startTime;
    private boolean started;
    private final Random rng = new Random();

    // Track which sentences have been used to avoid repeats
    private List<Integer> usedEasyIdx   = new ArrayList<>();
    private List<Integer> usedMediumIdx = new ArrayList<>();
    private List<Integer> usedHardIdx   = new ArrayList<>();

    public TypingEngine(Difficulty difficulty) {
        this.difficulty = difficulty;
        wordList = new ArrayList<>();
        generatePrompt();
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        usedEasyIdx.clear();
        usedMediumIdx.clear();
        usedHardIdx.clear();
        wordList = new ArrayList<>();
        generatePrompt();
        reset();
    }

    /** Initial prompt generation — fills with enough words to start */
    public void generatePrompt() {
        wordList.clear();
        usedEasyIdx.clear();
        usedMediumIdx.clear();
        usedHardIdx.clear();
        appendMoreWords();
        appendMoreWords(); // add two batches so there's plenty to start
    }

    /** Add more words to the end of the word list */
    public void appendMoreWords() {
        switch (difficulty) {
            case EASY:
                addSentenceWords(EASY_SENTENCES, usedEasyIdx);
                break;
            case MEDIUM:
                addSentenceWords(MEDIUM_SENTENCES, usedMediumIdx);
                break;
            case HARD:
                addSentenceWords(HARD_SENTENCES, usedHardIdx);
                break;
            case CODE:
                for (int i = 0; i < 20; i++) {
                    wordList.add(CODE_WORDS[rng.nextInt(CODE_WORDS.length)]);
                }
                break;
        }
    }

    private void addSentenceWords(String[] pool, List<Integer> usedIdx) {
        // Reset used list if all sentences have been used
        if (usedIdx.size() >= pool.length) usedIdx.clear();

        int idx;
        do { idx = rng.nextInt(pool.length); } while (usedIdx.contains(idx));
        usedIdx.add(idx);

        String[] words = pool[idx].split(" ");
        for (String w : words) wordList.add(w);
    }

    public String getPrompt() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < wordList.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(wordList.get(i));
        }
        return sb.toString();
    }

    public String[] getCurrentWords() {
        return wordList.toArray(new String[0]);
    }

    public int getTotalWordCount() { return wordList.size(); }

    public void start() { startTime = System.currentTimeMillis(); started = true; }
    public boolean isStarted() { return started; }
    public void reset() { started = false; startTime = 0; }

    public double getElapsedSeconds() {
        if (!started) return 0;
        return (System.currentTimeMillis() - startTime) / 1000.0;
    }

    public int computeWPM(int typedLength) {
        double minutes = getElapsedSeconds() / 60.0;
        if (minutes < 0.001) return 0;
        return (int) Math.round((typedLength / 5.0) / minutes);
    }

    public double computeAccuracy(String typed) {
        if (typed.isEmpty()) return 100.0;
        String prompt = getPrompt();
        int correct = 0;
        for (int i = 0; i < typed.length() && i < prompt.length(); i++) {
            if (typed.charAt(i) == prompt.charAt(i)) correct++;
        }
        return (correct / (double) typed.length()) * 100.0;
    }

    public int computeErrors(String typed) {
        String prompt = getPrompt();
        int errors = 0;
        for (int i = 0; i < typed.length() && i < prompt.length(); i++) {
            if (typed.charAt(i) != prompt.charAt(i)) errors++;
        }
        return errors;
    }

    /**
     * Word states:
     * -1 = not reached
     *  0 = current word
     *  1 = correct
     *  2 = wrong
     */
    public int[] getWordStates(String typed) {
        String[] typedWords = typed.split(" ", -1);
        String[] words = getCurrentWords();
        int[] states = new int[words.length];

        for (int i = 0; i < words.length; i++) {
            if (i < typedWords.length - 1) {
                states[i] = typedWords[i].equals(words[i]) ? 1 : 2;
            } else if (i == typedWords.length - 1) {
                states[i] = 0;
            } else {
                states[i] = -1;
            }
        }
        return states;
    }

    public String getCurrentWordTyped(String typed) {
        String[] parts = typed.split(" ", -1);
        return parts[parts.length - 1];
    }

    /** How many words has the user completed so far */
    public int getCompletedWordCount(String typed) {
        String[] parts = typed.split(" ", -1);
        return Math.max(0, parts.length - 1);
    }
}