package game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.BasicZombie;
import model.Chomper;
import model.FastZombie;
import model.Peashooter;
import model.Potato;
import model.Zombie;
import support.TestHelper;

class LaneTest {

    private Lane lane;

    @BeforeEach
    void setUp() {
        lane = new Lane(2);
    }

    @Test
    void keepsItsNumber() {
        assertEquals(2, lane.getNumber());
    }

    // ----- plantas -----

    @Test
    void placePlant_onAFreeCell_works() {
        Peashooter p = new Peashooter();
        assertTrue(lane.placePlant(p, 3));
        assertSame(p, lane.getPlantAt(3));
    }

    @Test
    void placePlant_acceptsEveryColumnBeforeTheEntrance() {
        for (int col = 0; col < Lane.SPAWN_COLUMN; col++) {
            assertTrue(lane.placePlant(new Potato(), col), "coluna " + col);
        }
    }

    @Test
    void placePlant_onAnOccupiedCell_isRejectedAndKeepsTheOriginal() {
        Peashooter first = new Peashooter();
        lane.placePlant(first, 2);
        assertFalse(lane.placePlant(new Chomper(), 2));
        assertSame(first, lane.getPlantAt(2));
    }

    @Test
    void placePlant_onTheEntranceColumn_isRejected() {
        assertFalse(lane.placePlant(new Peashooter(), Lane.SPAWN_COLUMN));
        assertNull(lane.getPlantAt(Lane.SPAWN_COLUMN));
    }

    @Test
    void placePlant_outsideTheBoard_isRejected() {
        assertFalse(lane.placePlant(new Peashooter(), -1));
        assertFalse(lane.placePlant(new Peashooter(), Lane.COLUMNS));
        assertFalse(lane.placePlant(new Peashooter(), 100));
    }

    @Test
    void placePlant_null_isRejected() {
        assertFalse(lane.placePlant(null, 2));
        assertNull(lane.getPlantAt(2));
    }

    @Test
    void placePlant_whereALivingZombieStands_isRejected() {
        TestHelper.zombieAt(lane, 3);
        assertFalse(lane.placePlant(new Peashooter(), 3));
    }

    @Test
    void placePlant_whereADeadZombieLies_isAllowed() {
        Zombie z = TestHelper.zombieAt(lane, 3);
        z.takeDamage(z.getMaxHealth());
        assertTrue(lane.placePlant(new Peashooter(), 3));
    }

    @Test
    void getPlantAt_outsideTheBoard_returnsNull() {
        assertNull(lane.getPlantAt(-1));
        assertNull(lane.getPlantAt(Lane.COLUMNS));
        assertNull(lane.getPlantAt(500));
    }

    // ----- entrada de zumbis -----

    @Test
    void addZombie_acceptsZombiesOnTheEntranceColumn() {
        lane.addZombie(new BasicZombie());
        lane.addZombie(new FastZombie());
        assertEquals(2, lane.getZombies().size());
    }

    @Test
    void addZombie_rejectsAZombieThatIsNotOnTheEntranceColumn() {
        Zombie moved = new BasicZombie();
        moved.update(new Lane(9), new model.Grandma()); // agora está na casa 7
        assertThrows(IllegalArgumentException.class, () -> lane.addZombie(moved));
        assertEquals(0, lane.getZombies().size());
    }

    @Test
    void addZombie_rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> lane.addZombie(null));
    }

    @Test
    void getZombies_isReadOnly() {
        lane.addZombie(new BasicZombie());
        List<Zombie> view = lane.getZombies();
        assertThrows(UnsupportedOperationException.class, () -> view.add(new BasicZombie()));
        assertThrows(UnsupportedOperationException.class, () -> view.clear());
    }

    // ----- consultas -----

    @Test
    void getZombiesByPosition_isSortedFromClosestToGrandma_andIsACopy() {
        Zombie far = TestHelper.zombieAt(lane, 7);
        Zombie near = TestHelper.zombieAt(lane, 2);
        Zombie mid = TestHelper.zombieAt(lane, 5);

        List<Zombie> sorted = lane.getZombiesByPosition();

        assertSame(near, sorted.get(0));
        assertSame(mid, sorted.get(1));
        assertSame(far, sorted.get(2));
        sorted.clear(); // mexer na cópia não afeta a lane
        assertEquals(3, lane.getZombies().size());
    }

    @Test
    void getFirstZombieAfter_returnsTheClosestAliveZombieAhead() {
        TestHelper.zombieAt(lane, 7);
        Zombie closest = TestHelper.zombieAt(lane, 4);
        TestHelper.zombieAt(lane, 1);

        assertSame(closest, lane.getFirstZombieAfter(2));
    }

    @Test
    void getFirstZombieAfter_isStrictlyAhead() {
        Zombie z = TestHelper.zombieAt(lane, 3);
        assertNull(lane.getFirstZombieAfter(3));
        assertSame(z, lane.getFirstZombieAfter(2));
    }

    @Test
    void getFirstZombieAfter_skipsDeadZombies() {
        Zombie dead = TestHelper.zombieAt(lane, 4);
        dead.takeDamage(dead.getMaxHealth());
        Zombie alive = TestHelper.zombieAt(lane, 6);
        assertSame(alive, lane.getFirstZombieAfter(0));
    }

    @Test
    void getFirstZombieAfter_onAnEmptyLane_returnsNull() {
        assertNull(lane.getFirstZombieAfter(0));
    }

    @Test
    void getZombieAt_findsOnlyLivingZombiesOnThatExactColumn() {
        Zombie z = TestHelper.zombieAt(lane, 5);
        assertSame(z, lane.getZombieAt(5));
        assertNull(lane.getZombieAt(4));
        assertNull(lane.getZombieAt(6));
        z.takeDamage(z.getMaxHealth());
        assertNull(lane.getZombieAt(5));
    }

    @Test
    void countZombies_ignoresDeadOnes() {
        Zombie a = TestHelper.zombieAt(lane, 5);
        TestHelper.zombieAt(lane, 6);
        assertEquals(2, lane.countZombies());
        a.takeDamage(a.getMaxHealth());
        assertEquals(1, lane.countZombies());
    }

    @Test
    void hasZombies_followsTheListUntilCleanup() {
        assertFalse(lane.hasZombies());
        Zombie z = TestHelper.zombieAt(lane, 5);
        assertTrue(lane.hasZombies());
        z.takeDamage(z.getMaxHealth());
        lane.removeDead();
        assertFalse(lane.hasZombies());
    }

    // ----- limpeza -----

    @Test
    void removeDead_countsOnlyKilledZombies() {
        Zombie killed1 = TestHelper.zombieAt(lane, 5);
        Zombie killed2 = TestHelper.zombieAt(lane, 6);
        Zombie alive = TestHelper.zombieAt(lane, 7);
        killed1.takeDamage(killed1.getMaxHealth());
        killed2.takeDamage(killed2.getMaxHealth());

        assertEquals(2, lane.removeDead());

        assertEquals(1, lane.getZombies().size());
        assertSame(alive, lane.getZombies().get(0));
    }

    @Test
    void removeDead_removesZombiesThatReachedGrandma_withoutCountingThemAsKills() {
        Zombie reached = new BasicZombie();
        lane.addZombie(reached);
        model.Grandma grandma = new model.Grandma();
        for (int i = 0; i < 20; i++) {
            reached.update(lane, grandma);
        }
        assertTrue(reached.hasReachedGrandma());
        assertTrue(reached.isAlive());

        assertEquals(0, lane.removeDead());
        assertEquals(0, lane.getZombies().size());
    }

    @Test
    void removeDead_clearsDeadPlants_andKeepsLivingOnes() {
        Peashooter dead = new Peashooter();
        Peashooter alive = new Peashooter();
        lane.placePlant(dead, 1);
        lane.placePlant(alive, 2);
        dead.takeDamage(dead.getMaxHealth());

        lane.removeDead();

        assertNull(lane.getPlantAt(1));
        assertNotNull(lane.getPlantAt(2));
    }

    @Test
    void removeDead_onAnEmptyLane_returnsZero() {
        assertEquals(0, lane.removeDead());
    }
}
