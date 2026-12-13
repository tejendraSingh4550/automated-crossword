import java.util.*;

/** Console-based automatic crossword generator. Requires Java 8 or newer. */
public class Crossword {
    private static final int SIZE = 31;
    private static final Scanner INPUT = new Scanner(System.in);
    private static final Random RANDOM = new Random();

    private static class Entry {
        String word, clue;
        int row, col, dr, dc;
        Entry(String word, String clue) { this.word = word; this.clue = clue; }
    }

    private static List<Entry> sampleWords() {
        String[][] data = {
            {"PYTHON", "A popular programming language named after a snake"},
            {"PUZZLE", "A game that tests your thinking"},
            {"COMPUTER", "An electronic machine for processing information"},
            {"KEYBOARD", "You use this to type"},
            {"ALGORITHM", "A step-by-step method for solving a problem"},
            {"BROWSER", "An app used to explore the web"},
            {"NETWORK", "Connected computers that share information"},
            {"CODING", "Writing instructions for a computer"},
            {"SCREEN", "The display on a computer or phone"},
            {"MOUSE", "A hand-held pointing device"}
        };
        List<Entry> result = new ArrayList<>();
        for (String[] item : data) result.add(new Entry(item[0], item[1]));
        return result;
    }

    private static boolean canPlace(char[][] grid, String word, int row, int col, int dr, int dc) {
        int endRow = row + dr * (word.length() - 1);
        int endCol = col + dc * (word.length() - 1);
        if (Math.min(row, col) < 1 || Math.max(Math.max(endRow, endCol), Math.max(row, col)) >= SIZE - 1)
            return false;
        if (grid[row - dr][col - dc] != ' ' || grid[endRow + dr][endCol + dc] != ' ')
            return false;
        int crossings = 0;
        for (int i = 0; i < word.length(); i++) {
            int r = row + dr * i, c = col + dc * i;
            char current = grid[r][c], letter = word.charAt(i);
            if (current != ' ' && current != letter) return false;
            if (current == letter) crossings++;
            else if (grid[r - dc][c + dr] != ' ' || grid[r + dc][c - dr] != ' ') return false;
        }
        return crossings > 0;
    }

    private static void place(char[][] grid, Entry entry, int row, int col, int dr, int dc) {
        entry.row = row; entry.col = col; entry.dr = dr; entry.dc = dc;
        for (int i = 0; i < entry.word.length(); i++)
            grid[row + dr * i][col + dc * i] = entry.word.charAt(i);
    }

    private static List<Entry> generate(List<Entry> entries, char[][] grid) {
        entries.sort((a, b) -> Integer.compare(b.word.length(), a.word.length()));
        List<Entry> placed = new ArrayList<>();
        Entry first = entries.get(0);
        place(grid, first, SIZE / 2, (SIZE - first.word.length()) / 2, 0, 1);
        placed.add(first);
        for (int n = 1; n < entries.size(); n++) {
            Entry entry = entries.get(n);
            List<int[]> options = new ArrayList<>();
            int bestCrossings = 0;
            for (int r = 1; r < SIZE - 1; r++) for (int c = 1; c < SIZE - 1; c++) {
                for (int[] direction : new int[][]{{0, 1}, {1, 0}}) {
                    int dr = direction[0], dc = direction[1];
                    if (!canPlace(grid, entry.word, r, c, dr, dc)) continue;
                    int crosses = 0;
                    for (int i = 0; i < entry.word.length(); i++)
                        if (grid[r + dr * i][c + dc * i] == entry.word.charAt(i)) crosses++;
                    if (crosses > bestCrossings) { bestCrossings = crosses; options.clear(); }
                    if (crosses == bestCrossings) options.add(new int[]{r, c, dr, dc});
                }
            }
            if (!options.isEmpty()) {
                int[] selected = options.get(RANDOM.nextInt(options.size()));
                place(grid, entry, selected[0], selected[1], selected[2], selected[3]);
                placed.add(entry);
            }
        }
        return placed;
    }

    private static Map<String, Integer> numberStarts(List<Entry> entries) {
        TreeSet<String> starts = new TreeSet<>((a, b) -> {
            String[] x = a.split(","), y = b.split(",");
            int rowCompare = Integer.compare(Integer.parseInt(x[0]), Integer.parseInt(y[0]));
            return rowCompare != 0 ? rowCompare : Integer.compare(Integer.parseInt(x[1]), Integer.parseInt(y[1]));
        });
        for (Entry e : entries) starts.add(e.row + "," + e.col);
        Map<String, Integer> result = new HashMap<>();
        int number = 1;
        for (String start : starts) result.put(start, number++);
        return result;
    }

    private static void printGrid(char[][] grid, Map<String, Integer> numbers, boolean answers) {
        int minR = SIZE, maxR = -1, minC = SIZE, maxC = -1;
        for (int r = 0; r < SIZE; r++) for (int c = 0; c < SIZE; c++) if (grid[r][c] != ' ') {
            minR = Math.min(minR, r); maxR = Math.max(maxR, r);
            minC = Math.min(minC, c); maxC = Math.max(maxC, c);
        }
        for (int r = minR; r <= maxR; r++) {
            for (int c = minC; c <= maxC; c++) {
                if (grid[r][c] == ' ') System.out.print("###");
                else if (answers) System.out.print(" " + grid[r][c] + " ");
                else {
                    Integer number = numbers.get(r + "," + c);
                    System.out.print(number == null ? "   " : String.format("%02d ", number));
                }
            }
            System.out.println();
        }
    }

    private static void makeCrossword(List<Entry> entries) {
        if (entries.size() < 2) { System.out.println("Kam se kam 2 words chahiye."); return; }
        char[][] grid = new char[SIZE][SIZE];
        for (char[] row : grid) Arrays.fill(row, ' ');
        List<Entry> placed = generate(entries, grid);
        if (placed.size() < 2) {
            System.out.println("Words connect nahi ho paaye. Shared letters wale words try karein.");
            return;
        }
        Map<String, Integer> numbers = numberStarts(placed);
        System.out.println("\nCrossword: " + placed.size() + " of " + entries.size() + " words placed.\n");
        printGrid(grid, numbers, false);
        System.out.println("\nACROSS");
        for (Entry e : placed) if (e.dc == 1)
            System.out.println(numbers.get(e.row + "," + e.col) + ". " + e.clue);
        System.out.println("\nDOWN");
        for (Entry e : placed) if (e.dr == 1)
            System.out.println(numbers.get(e.row + "," + e.col) + ". " + e.clue);
        System.out.print("\nAnswer key dikhayein? (y/N): ");
        if (INPUT.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("\nANSWER KEY");
            printGrid(grid, numbers, true);
            for (Entry e : placed)
                System.out.println((e.dc == 1 ? "Across " : "Down ") + numbers.get(e.row + "," + e.col) + ": " + e.word);
        }
    }

    private static List<Entry> readCustomWords() {
        List<Entry> entries = new ArrayList<>();
        System.out.println("\nWord aur clue enter karein. Word blank chhod kar finish karein.");
        while (true) {
            System.out.print("Word: ");
            String word = INPUT.nextLine().toUpperCase(Locale.ROOT).replaceAll("[^A-Z]", "");
            if (word.isEmpty()) break;
            if (word.length() < 2 || word.length() >= SIZE - 2) {
                System.out.println("Word 2 se " + (SIZE - 3) + " letters ke beech hona chahiye.");
                continue;
            }
            System.out.print("Clue: ");
            String clue = INPUT.nextLine().trim();
            entries.add(new Entry(word, clue.isEmpty() ? word.length() + "-letter word" : clue));
        }
        return entries;
    }

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n============================================");
            System.out.println("       AUTOMATED CROSSWORD CONSOLE");
            System.out.println("============================================");
            System.out.println("1. Sample words se crossword banayein");
            System.out.println("2. Apne words se crossword banayein");
            System.out.println("3. Exit");
            System.out.print("Option: ");
            String choice = INPUT.nextLine().trim();
            if (choice.equals("1")) makeCrossword(sampleWords());
            else if (choice.equals("2")) makeCrossword(readCustomWords());
            else if (choice.equals("3")) { System.out.println("Goodbye!"); break; }
            else System.out.println("1, 2, ya 3 choose karein.");
        }
    }
}
