package strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.Lane;
import model.BasicZombie;
import model.Zombie;
import support.TestHelper;

class RangedAttackTest {

    private static final int DAMAGE = 7;
    private Lane lane;
    private RangedAttack attack;

    @BeforeEach
    void setUp() {
        lane = new Lane(1);
        attack = new RangedAttack(DAMAGE);
    }

    @Test
    void hitsTheZombieClosestToThePlant_notTheFarthest() {
        Zombie near = TestHelper.zombieAt(lane, 4);
        Zombie far = TestHelper.zombieAt(lane, 7);

        assertNotNull(attack.attack(lane, 1));

        assertEquals(BasicZombie.HEALTH - DAMAGE, near.getHealth());
        assertEquals(BasicZombie.HEALTH, far.getHealth());
    }

    @Test
    void hasUnlimitedRange_hitsZombieOnTheEntranceColumn() {
        Zombie z = TestHelper.zombieAt(lane, Lane.SPAWN_COLUMN);
        assertNotNull(attack.attack(lane, 0));
        assertEquals(BasicZombie.HEALTH - DAMAGE, z.getHealth());
    }

    @Test
    void ignoresZombiesBehindThePlant() {
        Zombie behind = TestHelper.zombieAt(lane, 1);
        assertNull(attack.attack(lane, 3));
        assertEquals(BasicZombie.HEALTH, behind.getHealth());
    }

    @Test
    void ignoresZombieInTheSameColumn() {
        Zombie same = TestHelper.zombieAt(lane, 3);
        assertNull(attack.attack(lane, 3));
        assertEquals(BasicZombie.HEALTH, same.getHealth());
    }

    @Test
    void skipsDeadZombies_andHitsTheNextAliveOne() {
        Zombie dead = TestHelper.zombieAt(lane, 4);
        dead.takeDamage(dead.getMaxHealth());
        Zombie alive = TestHelper.zombieAt(lane, 6);

        assertNotNull(attack.attack(lane, 1));

        assertEquals(BasicZombie.HEALTH - DAMAGE, alive.getHealth());
    }

    @Test
    void returnsNull_whenThereIsNoTarget() {
        assertNull(attack.attack(lane, 2));
    }

    @Test
    void hitsOnlyOneZombie_evenIfSeveralShareTheCell() {
        Zombie a = TestHelper.zombieAt(lane, 5);
        Zombie b = TestHelper.zombieAt(lane, 5);

        attack.attack(lane, 1);

        int totalLost = (BasicZombie.HEALTH - a.getHealth()) + (BasicZombie.HEALTH - b.getHealth());
        assertEquals(DAMAGE, totalLost);
    }

    @Test
    void doesNotAffectZombiesFromOtherLanes() {
        Lane other = new Lane(2);
        Zombie elsewhere = TestHelper.zombieAt(other, 5);
        assertNull(attack.attack(lane, 1));
        assertEquals(BasicZombie.HEALTH, elsewhere.getHealth());
    }

    @Test
    void message_mentionsTheTargetAndItsRemainingHealth() {
        TestHelper.zombieAt(lane, 5);
        String msg = attack.attack(lane, 1);
        assertNotNull(msg);
        assertTrue(msg.contains(String.valueOf(BasicZombie.HEALTH - DAMAGE)));
    }
}
