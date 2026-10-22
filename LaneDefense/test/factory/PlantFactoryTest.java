package factory;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import model.Chomper;
import model.Peashooter;
import model.Potato;

class PlantFactoryTest {

    @Test
    void createsTheRightPlantForEachLetter() {
        assertTrue(PlantFactory.create('A') instanceof Peashooter);
        assertTrue(PlantFactory.create('M') instanceof Chomper);
        assertTrue(PlantFactory.create('B') instanceof Potato);
    }

    @Test
    void isCaseInsensitive() {
        assertTrue(PlantFactory.create('a') instanceof Peashooter);
        assertTrue(PlantFactory.create('m') instanceof Chomper);
        assertTrue(PlantFactory.create('b') instanceof Potato);
    }

    @Test
    void createsANewInstanceEveryTime() {
        assertNotSame(PlantFactory.create('A'), PlantFactory.create('A'));
    }

    @Test
    void rejectsUnknownTypes() {
        assertThrows(IllegalArgumentException.class, () -> PlantFactory.create('Z'));
        assertThrows(IllegalArgumentException.class, () -> PlantFactory.create('1'));
        assertThrows(IllegalArgumentException.class, () -> PlantFactory.create(' '));
    }

    @Test
    void isValidType_acceptsOnlyPlantLetters() {
        assertTrue(PlantFactory.isValidType('A'));
        assertTrue(PlantFactory.isValidType('m'));
        assertTrue(PlantFactory.isValidType('B'));
        assertFalse(PlantFactory.isValidType('N'));
        assertFalse(PlantFactory.isValidType('C'));
        assertFalse(PlantFactory.isValidType('Q'));
        assertFalse(PlantFactory.isValidType('H'));
        assertFalse(PlantFactory.isValidType('G'));
    }

    @Test
    void everyValidTypeCanBeCreated() {
        for (char c = 'A'; c <= 'Z'; c++) {
            if (PlantFactory.isValidType(c)) {
                PlantFactory.create(c); // não deve lançar exceção
            }
        }
    }
}
