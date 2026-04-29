package com.solvians.showcase.generator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ISINGeneratorTest {

    private ISINGenerator isinGenerator;
    @BeforeEach
    void setUp() {
        isinGenerator = new ISINGenerator();
    }

    @Test
    void shouldGenerateISINWithValidFormat() {
        String isin = isinGenerator.generateISIN();
        assertTrue(isin.matches("^[A-Z]{2}[0-9A-Z]{9}[0-9]$"));
    }


    @Test
    void shouldGenerateISINWithUniqueISIN() {
        String isin = isinGenerator.generateISIN();
        String isin2 = isinGenerator.generateISIN();
        assertNotEquals(isin, isin2);
    }

    @Test
    void shouldGenerateISINWithValidCheckDigit() {
        String isin = isinGenerator.generateISIN();
        assertTrue(isinGenerator.isValid(isin));
    }

    @Test
    void shouldValidateInvalidISIN() {
        String isin = "DE1234567895";
        assertFalse(isinGenerator.isValid(isin));
    }

    @Test
    void shouldValidateValidISIN() {
        String isin = "DE1234567896";
        assertTrue(isinGenerator.isValid(isin));
    }

}