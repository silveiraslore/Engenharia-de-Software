package strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.Lane;
import model.BasicZombie;
import model.Zombie;
import support.TestHelper;

class MeleeAttackTest {

    private static final int DAMAGE = 9;
    private Lane lane;
    private MeleeAttack attack;

    @BeforeEach
    void setUp() {
        lane = new Lane(1);
        attack = new MeleeAttack(DAMAGE);
    }

    @Test
    void hitsTheZombieInTheCellRightInFront() {
        Zombie z = TestHelper.zombieAt(lane, 4);
        assertNotNull(attack.attack(lane, 3));
        assertEquals(BasicZombie.HEALTH - DAMAGE, z.getHealth());
    }

    @Test
    void doesNotHitAZombieTwoCellsAway() {
        Zombie z = TestHelper.zombieAt(lane, 5);
        assertNull(attack.attack(lane, 3));
        assertEquals(BasicZombie.HEALTH, z.getHealth());
    }

    @Test
    void doesNotHitAZombieBehindOrInTheSameCell() {
        Zombie same = TestHelper.zombieAt(lane, 3);
        Zombie behind = TestHelper.zombieAt(lane, 2);
        assertNull(attack.attack(lane, 3));
        assertEquals(BasicZombie.HEALTH, same.getHealth());
        assertEquals(BasicZombie.HEALTH, behind.getHealth());
    }

    @Test
    void canHitAZombieOnTheEntranceColumn_fromTheLastPlantColumn() {
        int lastPlantColumn = Lane.SPAWN_COLUMN - 1;
        Zombie z = TestHelper.zombieAt(lane, Lane.SPAWN_COLUMN);
        assertNotNull(attack.attack(lane, lastPlantColumn));
        assertEquals(BasicZombie.HEALTH - DAMAGE, z.getHealth());
    }

    @Test
    void ignoresDeadZombies() {
        Zombie z = TestHelper.zombieAt(lane, 4);
        z.takeDamage(z.getMaxHealth());
        assertNull(attack.attack(lane, 3));
    }

    @Test
    void returnsNull_whenNobodyIsInFront() {
        assertNull(attack.attack(lane, 0));
    }

    @Test
    void hitsOnlyOneZombie_whenTwoShareTheCell() {
        Zombie a = TestHelper.zombieAt(lane, 4);
        Zombie b = TestHelper.zombieAt(lane, 4);
        attack.attack(lane, 3);
        int totalLost = (BasicZombie.HEALTH - a.getHealth()) + (BasicZombie.HEALTH - b.getHealth());
        assertEquals(DAMAGE, totalLost);
    }
}
