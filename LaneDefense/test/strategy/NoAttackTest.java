package strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import game.Lane;
import model.BasicZombie;
import model.Zombie;
import support.TestHelper;

class NoAttackTest {

    @Test
    void neverAttacks_evenWithAZombieRightInFront() {
        Lane lane = new Lane(1);
        Zombie adjacent = TestHelper.zombieAt(lane, 4);
        Zombie far = TestHelper.zombieAt(lane, 7);

        assertNull(new NoAttack().attack(lane, 3));

        assertEquals(BasicZombie.HEALTH, adjacent.getHealth());
        assertEquals(BasicZombie.HEALTH, far.getHealth());
    }

    @Test
    void returnsNull_onAnEmptyLane() {
        assertNull(new NoAttack().attack(new Lane(1), 0));
    }
}
