package factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import game.Lane;
import model.BasicZombie;
import model.FastZombie;
import model.Zombie;

class ZombieFactoryTest {

    @Test
    void createsBasicAndFastZombies() {
        assertTrue(ZombieFactory.create("basic") instanceof BasicZombie);
        assertTrue(ZombieFactory.create("fast") instanceof FastZombie);
    }

    @Test
    void isCaseInsensitive() {
        assertTrue(ZombieFactory.create("BASIC") instanceof BasicZombie);
        assertTrue(ZombieFactory.create("Fast") instanceof FastZombie);
    }

    @Test
    void createsANewInstanceEveryTime() {
        assertNotSame(ZombieFactory.create("basic"), ZombieFactory.create("basic"));
    }

    @Test
    void rejectsUnknownOrNullTypes() {
        assertThrows(IllegalArgumentException.class, () -> ZombieFactory.create("boss"));
        assertThrows(IllegalArgumentException.class, () -> ZombieFactory.create(""));
        assertThrows(IllegalArgumentException.class, () -> ZombieFactory.create(null));
    }

    @Test
    void everyCreatedZombieStartsOnTheEntranceColumn() {
        Zombie basic = ZombieFactory.create("basic");
        Zombie fast = ZombieFactory.create("fast");
        assertEquals(Lane.SPAWN_COLUMN, basic.getPosition());
        assertEquals(Lane.SPAWN_COLUMN, fast.getPosition());
    }
}
