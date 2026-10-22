package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Testes da vida (dano e cura) que todas as entidades compartilham. */
class EntityTest {

    private Entity entity;

    @BeforeEach
    void setUp() {
        entity = new Peashooter();
    }

    @Test
    void startsAlive_withFullHealth() {
        assertTrue(entity.isAlive());
        assertEquals(entity.getMaxHealth(), entity.getHealth());
    }

    @Test
    void takeDamage_reducesHealth() {
        entity.takeDamage(7);
        assertEquals(entity.getMaxHealth() - 7, entity.getHealth());
        assertTrue(entity.isAlive());
    }

    @Test
    void takeDamage_neverMakesHealthNegative() {
        entity.takeDamage(entity.getMaxHealth() + 1000);
        assertEquals(0, entity.getHealth());
        assertFalse(entity.isAlive());
    }

    @Test
    void takeDamage_exactlyLethal_killsEntity() {
        entity.takeDamage(entity.getMaxHealth());
        assertFalse(entity.isAlive());
    }

    @Test
    void takeDamage_oneLessThanLethal_keepsEntityAlive() {
        entity.takeDamage(entity.getMaxHealth() - 1);
        assertEquals(1, entity.getHealth());
        assertTrue(entity.isAlive());
    }

    @Test
    void takeDamage_zeroOrNegative_isIgnored() {
        entity.takeDamage(0);
        entity.takeDamage(-5);
        assertEquals(entity.getMaxHealth(), entity.getHealth());
    }

    @Test
    void heal_restoresHealthAndReturnsHealedAmount() {
        entity.takeDamage(10);
        int healed = entity.heal(4);
        assertEquals(4, healed);
        assertEquals(entity.getMaxHealth() - 6, entity.getHealth());
    }

    @Test
    void heal_isCappedAtMaxHealth() {
        entity.takeDamage(3);
        int healed = entity.heal(50);
        assertEquals(3, healed);
        assertEquals(entity.getMaxHealth(), entity.getHealth());
    }

    @Test
    void heal_onFullHealth_healsNothing() {
        assertEquals(0, entity.heal(10));
        assertEquals(entity.getMaxHealth(), entity.getHealth());
    }

    @Test
    void heal_zeroOrNegative_neverHurts() {
        entity.takeDamage(10);
        int before = entity.getHealth();
        assertEquals(0, entity.heal(0));
        assertEquals(0, entity.heal(-8));
        assertEquals(before, entity.getHealth());
    }

    @Test
    void heal_doesNotReviveDeadEntity() {
        entity.takeDamage(entity.getMaxHealth());
        assertEquals(0, entity.heal(10));
        assertFalse(entity.isAlive());
        assertEquals(0, entity.getHealth());
    }

    @Test
    void maxHealth_doesNotChangeWithDamageOrHeal() {
        int max = entity.getMaxHealth();
        entity.takeDamage(5);
        entity.heal(100);
        assertEquals(max, entity.getMaxHealth());
    }

    @Test
    void grandma_usesItsOwnMaxHealth() {
        Grandma grandma = new Grandma();
        assertEquals(Grandma.MAX_HEALTH, grandma.getMaxHealth());
        assertEquals(Grandma.MAX_HEALTH, grandma.getHealth());
    }
}
