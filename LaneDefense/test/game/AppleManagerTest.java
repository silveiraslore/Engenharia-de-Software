package game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.Grandma;
import model.Peashooter;

class AppleManagerTest {

    private AppleManager apples;

    @BeforeEach
    void setUp() {
        apples = new AppleManager();
    }

    @Test
    void startsWithNoApples() {
        assertEquals(0, apples.getApples());
        assertFalse(apples.hasApple());
        assertEquals(AppleManager.KILLS_PER_APPLE, apples.killsToNext());
    }

    @Test
    void killsBelowTheThreshold_giveNoApple() {
        int earned = apples.addKills(AppleManager.KILLS_PER_APPLE - 1);
        assertEquals(0, earned);
        assertEquals(0, apples.getApples());
        assertEquals(1, apples.killsToNext());
    }

    @Test
    void reachingTheThreshold_givesOneApple() {
        assertEquals(1, apples.addKills(AppleManager.KILLS_PER_APPLE));
        assertEquals(1, apples.getApples());
        assertTrue(apples.hasApple());
        assertEquals(AppleManager.KILLS_PER_APPLE, apples.killsToNext());
    }

    @Test
    void progressAccumulatesAcrossCalls() {
        for (int i = 0; i < AppleManager.KILLS_PER_APPLE - 1; i++) {
            assertEquals(0, apples.addKills(1));
        }
        assertEquals(1, apples.addKills(1));
        assertEquals(1, apples.getApples());
    }

    @Test
    void manyKillsAtOnce_giveSeveralApples_andKeepTheRemainder() {
        int earned = apples.addKills(2 * AppleManager.KILLS_PER_APPLE + 2);
        assertEquals(2, earned);
        assertEquals(2, apples.getApples());
        assertEquals(AppleManager.KILLS_PER_APPLE - 2, apples.killsToNext());
    }

    @Test
    void zeroKills_changeNothing() {
        assertEquals(0, apples.addKills(0));
        assertEquals(AppleManager.KILLS_PER_APPLE, apples.killsToNext());
    }

    @Test
    void useOn_healsAndSpendsTheApple() {
        apples.addKills(AppleManager.KILLS_PER_APPLE);
        Peashooter plant = new Peashooter();
        plant.takeDamage(20);

        assertTrue(apples.useOn(plant));

        assertEquals(0, apples.getApples());
        assertEquals(plant.getMaxHealth() - 20 + AppleManager.HEAL_AMOUNT, plant.getHealth());
    }

    @Test
    void useOn_neverHealsBeyondMaxHealth() {
        apples.addKills(AppleManager.KILLS_PER_APPLE);
        Peashooter plant = new Peashooter();
        plant.takeDamage(1);

        assertTrue(apples.useOn(plant));

        assertEquals(plant.getMaxHealth(), plant.getHealth());
    }

    @Test
    void useOn_aFullHealthTarget_doesNotSpendTheApple() {
        apples.addKills(AppleManager.KILLS_PER_APPLE);
        assertFalse(apples.useOn(new Peashooter()));
        assertEquals(1, apples.getApples());
    }

    @Test
    void useOn_withoutApples_doesNothing() {
        Grandma grandma = new Grandma();
        grandma.takeDamage(30);
        assertFalse(apples.useOn(grandma));
        assertEquals(Grandma.MAX_HEALTH - 30, grandma.getHealth());
    }

    @Test
    void useOn_aDeadTarget_doesNotSpendTheApple() {
        apples.addKills(AppleManager.KILLS_PER_APPLE);
        Peashooter dead = new Peashooter();
        dead.takeDamage(dead.getMaxHealth());

        assertFalse(apples.useOn(dead));

        assertEquals(1, apples.getApples());
        assertFalse(dead.isAlive());
    }

    @Test
    void useOn_null_isSafe() {
        apples.addKills(AppleManager.KILLS_PER_APPLE);
        assertFalse(apples.useOn(null));
        assertEquals(1, apples.getApples());
    }

    @Test
    void useOn_canHealGrandma() {
        apples.addKills(AppleManager.KILLS_PER_APPLE);
        Grandma grandma = new Grandma();
        grandma.takeDamage(40);
        assertTrue(apples.useOn(grandma));
        assertEquals(Grandma.MAX_HEALTH - 40 + AppleManager.HEAL_AMOUNT, grandma.getHealth());
    }

    @Test
    void eachAppleHealsOnlyOnce() {
        apples.addKills(2 * AppleManager.KILLS_PER_APPLE);
        Grandma grandma = new Grandma();
        grandma.takeDamage(50);
        apples.useOn(grandma);
        assertEquals(1, apples.getApples());
        apples.useOn(grandma);
        assertEquals(0, apples.getApples());
        assertEquals(Grandma.MAX_HEALTH - 50 + 2 * AppleManager.HEAL_AMOUNT, grandma.getHealth());
    }
}
