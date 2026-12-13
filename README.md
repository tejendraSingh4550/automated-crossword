# Automated Crossword Console

A simple Java console application that creates crossword puzzles from sample words or words and clues you provide. It prints the puzzle, lists the Across and Down clues, and can show an answer key.

## Requirements

- Java 8 or newer

## Run

Open a terminal in this project folder and compile the program:

```bash
javac Crossword.java
```

Then start it:

```bash
java Crossword
```

## Use

1. Choose the sample-word option or enter your own words and clues.
2. The program places words that share letters and prints the crossword and clues.
3. Choose `y` when prompted to display the answer key.

Words that cannot connect to the crossword are skipped. For best results, use words with shared letters.
