package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.Lane;
import support.TestHelper;

/** Movimento e ataque dos zumbis. */
class ZombieTest {

    private Lane lane;
    private Grandma grandma;

    @BeforeEach
    void setUp() {
        lane = new Lane(1);
        grandma = new Grandma();
    }

    // ----- entrada -----

    @Test
    void basicZombie_startsAtEntranceColumn() {
        assertEquals(Lane.SPAWN_COLUMN, new BasicZombie().getPosition());
    }

    @Test
    void fastZombie_startsAtEntranceColumn() {
        assertEquals(Lane.SPAWN_COLUMN, new FastZombie().getPosition());
    }

    // ----- movimento -----

    @Test
    void basicZombie_movesOneCellPerUpdate() {
        Zombie z = new BasicZombie();
        assertNull(z.update(lane, grandma));
        assertEquals(Lane.SPAWN_COLUMN - 1, z.getPosition());
        z.update(lane, grandma);
        assertEquals(Lane.SPAWN_COLUMN - 2, z.getPosition());
    }

    @Test
    void fastZombie_movesTwoCellsPerUpdate() {
        Zombie z = new FastZombie();
        assertNull(z.update(lane, grandma));
        assertEquals(Lane.SPAWN_COLUMN - 2, z.getPosition());
    }

    @Test
    void zombie_neverMovesToTheRight() {
        Zombie z = new BasicZombie();
        int last = z.getPosition();
        for (int i = 0; i < 20; i++) {
            z.update(lane, grandma);
            assertTrue(z.getPosition() <= last);
            last = z.getPosition();
        }
    }

    @Test
    void zombie_neverGoesBelowColumnZero() {
        Zombie z = new FastZombie();
        for (int i = 0; i < 20; i++) {
            z.update(lane, grandma);
            assertTrue(z.getPosition() >= 0);
        }
    }

    // ----- ataque a plantas -----

    @Test
    void zombie_stopsAndBitesPlantInFront() {
        Potato nut = new Potato();
        lane.placePlant(nut, 5);
        Zombie z = TestHelper.zombieAt(lane, 6);

        String message = z.update(lane, grandma);

        assertNotNull(message);
        assertEquals(6, z.getPosition(), "o zumbi não deve andar enquanto morde");
        assertEquals(Potato.HEALTH - z.getDamage(), nut.getHealth());
    }

    @Test
    void zombie_doesNotWalkThroughALivingPlant() {
        Potato nut = new Potato();
        lane.placePlant(nut, 3);
        Zombie z = TestHelper.zombieAt(lane, 4);
        for (int i = 0; i < 5 && nut.isAlive(); i++) {
            z.update(lane, grandma);
            assertEquals(4, z.getPosition());
        }
        assertTrue(nut.getHealth() < Potato.HEALTH);
    }

    @Test
    void zombie_walksOverADeadPlant() {
        Peashooter dead = new Peashooter();
        dead.takeDamage(dead.getMaxHealth());
        lane.placePlant(dead, 5);
        Zombie z = TestHelper.zombieAt(lane, 6);

        z.update(lane, grandma);

        assertEquals(5, z.getPosition());
    }

    @Test
    void zombie_onlyBitesThePlantRightInFront() {
        Peashooter near = new Peashooter();
        Peashooter far = new Peashooter();
        lane.placePlant(near, 5);
        lane.placePlant(far, 2);
        Zombie z = TestHelper.zombieAt(lane, 6);

        z.update(lane, grandma);

        assertEquals(near.getMaxHealth() - z.getDamage(), near.getHealth());
        assertEquals(far.getMaxHealth(), far.getHealth());
    }

    @Test
    void fastZombie_canMoveOneCellAndThenBiteInTheSameTurn() {
        Peashooter plant = new Peashooter();
        lane.placePlant(plant, 6); // zumbi em 8: anda para 7 e já morde a casa 6
        Zombie z = new FastZombie();

        String message = z.update(lane, grandma);

        assertNotNull(message);
        assertEquals(7, z.getPosition());
        assertEquals(plant.getMaxHealth() - FastZombie.DAMAGE, plant.getHealth());
    }

    @Test
    void zombie_canKillAPlantAndTheCorpseIsStillThereUntilTheLaneCleansUp() {
        Peashooter plant = new Peashooter();
        plant.takeDamage(plant.getMaxHealth() - 1);
        lane.placePlant(plant, 5);
        Zombie z = TestHelper.zombieAt(lane, 6);

        z.update(lane, grandma);

        assertFalse(plant.isAlive());
        assertEquals(0, plant.getHealth());
    }

    // ----- ataque à Senhorinha -----

    @Test
    void zombie_reachesGrandmaThroughAnEmptyLaneAndHitsHer() {
        Zombie z = new BasicZombie();
        lane.addZombie(z);
        int updates = 0;
        while (!z.hasReachedGrandma() && updates < 50) {
            z.update(lane, grandma);
            updates++;
        }
        assertTrue(z.hasReachedGrandma());
        assertEquals(Lane.SPAWN_COLUMN + 1, updates, "8 passos até a coluna 1 + 1 ataque");
        assertEquals(Grandma.MAX_HEALTH - BasicZombie.DAMAGE, grandma.getHealth());
    }

    @Test
    void fastZombie_hitsGrandmaWithItsOwnDamage() {
        Zombie z = new FastZombie();
        lane.addZombie(z);
        for (int i = 0; i < 20 && !z.hasReachedGrandma(); i++) {
            z.update(lane, grandma);
        }
        assertTrue(z.hasReachedGrandma());
        assertEquals(Grandma.MAX_HEALTH - FastZombie.DAMAGE, grandma.getHealth());
    }

    @Test
    void zombie_hitsGrandmaOnlyOnce() {
        Zombie z = new BasicZombie();
        lane.addZombie(z);
        for (int i = 0; i < 20; i++) {
            z.update(lane, grandma);
        }
        int healthAfterFirstHit = grandma.getHealth();
        assertNull(z.update(lane, grandma));
        assertEquals(healthAfterFirstHit, grandma.getHealth());
    }

    @Test
    void zombie_messageMentionsGrandmaWhenItReachesHer() {
        Zombie z = TestHelper.zombieAt(lane, 0);
        String message = z.update(lane, grandma);
        assertNotNull(message);
        assertTrue(message.contains("Senhorinha"));
    }

    // ----- zumbi morto -----

    @Test
    void deadZombie_doesNothing() {
        Zombie z = new BasicZombie();
        z.takeDamage(z.getMaxHealth());
        assertNull(z.update(lane, grandma));
        assertEquals(Lane.SPAWN_COLUMN, z.getPosition());
        assertEquals(Grandma.MAX_HEALTH, grandma.getHealth());
    }

    @Test
    void deadZombie_doesNotBitePlants() {
        Peashooter plant = new Peashooter();
        lane.placePlant(plant, 5);
        Zombie z = TestHelper.zombieAt(lane, 6);
        z.takeDamage(z.getMaxHealth());
        assertNull(z.update(lane, grandma));
        assertEquals(plant.getMaxHealth(), plant.getHealth());
    }
}
