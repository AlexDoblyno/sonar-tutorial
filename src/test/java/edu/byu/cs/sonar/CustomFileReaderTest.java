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
        assertTrue(sut.getNewSentence().isEmpty(), "New sentence should be empty initially");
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
        // Check the equals contract directly, including reflexivity.
        assertEquality(other, sut, true);
        assertEquality(sut, sut, true);

        int expectedHashCode = other.hashCode();
        assertEquals(expectedHashCode, sut.hashCode());
        assertEquality(sut, new CustomFileReader("readMe2.txt"), false);
    }

    @Test
    void testEqualsDifferentTypesAndNull() {
        assertEquality(sut, null, false);
        assertEquality(sut, "readMe1.txt", false);
    }

    @Test
    void testEqualsDifferentSentences() {
        CustomFileReader other = new CustomFileReader("readMe1.txt");
        other.setNewSentence("Different sentence");
        assertEquality(sut, other, false);
    }

    @Test
    void testEqualsDifferentCounts() throws FileNotFoundException {
        CustomFileReader other = new CustomFileReader("readMe1.txt");
        other.howManyWordsInFile();
        assertEquality(sut, other, false);
    }

    // Call equals directly so identity and null checks in the implementation
    // are exercised, rather than relying on JUnit's own equality shortcuts.
    private static void assertEquality(CustomFileReader reader,
                                       Object other, boolean expected) {
        boolean actual = reader.equals(other);
        assertEquals(expected, actual, "Unexpected equals() result");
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
