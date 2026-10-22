package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.Lane;
import support.TestHelper;

/** Comportamento de cada planta (a estratégia de ataque de cada uma). */
class PlantTest {

    private Lane lane;

    @BeforeEach
    void setUp() {
        lane = new Lane(2);
    }

    @Test
    void symbols_matchTheCommandLetters() {
        assertEquals('A', new Peashooter().getSymbol());
        assertEquals('M', new Chomper().getSymbol());
        assertEquals('B', new Potato().getSymbol());
    }

    @Test
    void peashooter_shootsFromFarAway() {
        Zombie z = TestHelper.zombieAt(lane, 7);
        String msg = new Peashooter().act(lane, 1);
        assertNotNull(msg);
        assertEquals(BasicZombie.HEALTH - Peashooter.DAMAGE, z.getHealth());
    }

    @Test
    void peashooter_doesNothingWithoutZombiesAhead() {
        assertNull(new Peashooter().act(lane, 1));
    }

    @Test
    void chomper_bitesOnlyTheAdjacentZombie() {
        Zombie adjacent = TestHelper.zombieAt(lane, 4);
        Zombie far = TestHelper.zombieAt(lane, 7);
        assertNotNull(new Chomper().act(lane, 3));
        assertEquals(BasicZombie.HEALTH - Chomper.DAMAGE, adjacent.getHealth());
        assertEquals(BasicZombie.HEALTH, far.getHealth());
    }

    @Test
    void chomper_cannotReachAZombieThatIsNotAdjacent() {
        Zombie z = TestHelper.zombieAt(lane, 6);
        assertNull(new Chomper().act(lane, 3));
        assertEquals(BasicZombie.HEALTH, z.getHealth());
    }

    @Test
    void chomper_hitsHarderThanPeashooter() {
        assertTrue(Chomper.DAMAGE > Peashooter.DAMAGE);
    }

    @Test
    void potato_neverAttacks() {
        Zombie adjacent = TestHelper.zombieAt(lane, 4);
        assertNull(new Potato().act(lane, 3));
        assertEquals(BasicZombie.HEALTH, adjacent.getHealth());
    }

    @Test
    void actMessage_identifiesThePlantLaneAndHumanColumn() {
        TestHelper.zombieAt(lane, 7);
        String msg = new Peashooter().act(lane, 1);
        assertTrue(msg.contains("[A]"));
        assertTrue(msg.contains("lane 2"));
        assertTrue(msg.contains("coluna 2"), "a coluna na mensagem começa em 1");
    }
}
