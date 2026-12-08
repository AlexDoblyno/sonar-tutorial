package edu.byu.cs.sonar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CustomFileReaderTest {

    private CustomFileReader sut;

    @BeforeEach
    void setUp() {
        sut = new CustomFileReader("readMe1.txt");
    }

    @Test
    void testHowManyWordsInFile() throws FileNotFoundException {
        assertEquals(4, sut.howManyWordsInFile(), "There should be 4 words in readMe1.txt");
    }

    @Test
    void testReturnThatWord() throws FileNotFoundException {
        assertEquals("I", sut.returnThatWord(1), "The first word should be I in readMe1.txt");
    }

    @Test
    void testFindNewWord() throws FileNotFoundException {
        sut.findNewWord("C");
        assertEquals("Computer ", sut.getNewSentence(), "Computer should be found when C queried");
    }

    @Test
    void testGetNewSentence() {
        assertEquals("", sut.getNewSentence(), "New sentence should be empty initially");
    }

    @Test
    void setNewSentence() {
        String betterSentence = "New Sentence.";
        sut.setNewSentence(betterSentence);
        assertEquals(betterSentence, sut.getNewSentence());
    }

    @Test
    void testRepeatedWordCount() throws FileNotFoundException {
        assertEquals(4, sut.howManyWordsInFile());
        assertEquals(8, sut.howManyWordsInFile());
    }

    @Test
    void testEqualsAndHashCode() {
        CustomFileReader other = new CustomFileReader("readMe1.txt");
        assertEquals(sut, other);
        assertEquals(sut.hashCode(), other.hashCode());
        assertEquals(sut, sut);
        assertNotEquals(sut, new CustomFileReader("readMe2.txt"));
    }

    @Test
    void testEqualsDifferentTypesAndNull() {
        assertFalse(sut.equals(null));
        assertFalse(sut.equals("readMe1.txt"));
    }

    @Test
    void testEqualsDifferentSentences() {
        CustomFileReader other = new CustomFileReader("readMe1.txt");
        other.setNewSentence("Different sentence");
        assertNotEquals(sut, other);
    }

    @Test
    void testEqualsDifferentCounts() throws FileNotFoundException {
        CustomFileReader other = new CustomFileReader("readMe1.txt");
        other.howManyWordsInFile();
        assertNotEquals(sut, other);
    }

    @Test
    void testToString() throws FileNotFoundException {
        sut.howManyWordsInFile();
        sut.setNewSentence("Example");
        assertEquals("Example 4", sut.toString());
    }

    @Test
    void testMissingFile(@TempDir Path directory) {
        CustomFileReader missing = new CustomFileReader(directory.resolve("missing.txt").toString());
        assertThrows(FileNotFoundException.class, missing::howManyWordsInFile);
        assertThrows(FileNotFoundException.class, () -> missing.returnThatWord(1));
        assertThrows(FileNotFoundException.class, () -> missing.findNewWord("a"));
    }

    @Test
    void testMainWithValidFiles(@TempDir Path directory) throws IOException {
        Path first = Files.writeString(directory.resolve("first.txt"), "one two");
        Path second = Files.writeString(directory.resolve("second.txt"), "one apple three banana");
        Path third = Files.writeString(directory.resolve("third.txt"), "cat bird");
        String[] args = {first.toString(), second.toString(), third.toString(), "2"};
        assertDoesNotThrow(() -> Main.main(args));
    }

    @Test
    void testMainWithMissingFile(@TempDir Path directory) {
        String missing = directory.resolve("missing.txt").toString();
        String[] args = {missing, missing, missing, "1"};
        assertDoesNotThrow(() -> Main.main(args));
    }
}
