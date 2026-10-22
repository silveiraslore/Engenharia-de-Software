package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Confere que os valores de cada classe batem com suas constantes e que
 * as relações básicas de balanceamento fazem sentido. Não fixa números
 * exatos de propósito: se você ajustar as vidas, estes testes continuam válidos.
 */
class StatsTest {

    @Test
    void plantsStartWithTheirConfiguredHealth() {
        assertEquals(Peashooter.HEALTH, new Peashooter().getMaxHealth());
        assertEquals(Chomper.HEALTH, new Chomper().getMaxHealth());
        assertEquals(Potato.HEALTH, new Potato().getMaxHealth());
    }

    @Test
    void zombiesStartWithTheirConfiguredStats() {
        Zombie basic = new BasicZombie();
        Zombie fast = new FastZombie();
        assertEquals(BasicZombie.HEALTH, basic.getMaxHealth());
        assertEquals(BasicZombie.DAMAGE, basic.getDamage());
        assertEquals(BasicZombie.SPEED, basic.getSpeed());
        assertEquals(FastZombie.HEALTH, fast.getMaxHealth());
        assertEquals(FastZombie.DAMAGE, fast.getDamage());
        assertEquals(FastZombie.SPEED, fast.getSpeed());
    }

    @Test
    void everyStatIsPositive() {
        int[] values = {Peashooter.HEALTH, Peashooter.DAMAGE, Chomper.HEALTH, Chomper.DAMAGE,
                Potato.HEALTH, BasicZombie.HEALTH, BasicZombie.DAMAGE, BasicZombie.SPEED,
                FastZombie.HEALTH, FastZombie.DAMAGE, FastZombie.SPEED, Grandma.MAX_HEALTH};
        for (int v : values) {
            assertTrue(v > 0);
        }
    }

    @Test
    void fastZombie_isFasterAndHitsHarderThanBasic() {
        assertTrue(FastZombie.SPEED > BasicZombie.SPEED);
        assertTrue(FastZombie.DAMAGE > BasicZombie.DAMAGE);
    }

    @Test
    void potato_isTheToughestPlant() {
        assertTrue(Potato.HEALTH > Peashooter.HEALTH);
        assertTrue(Potato.HEALTH > Chomper.HEALTH);
    }

    @Test
    void grandma_survivesSeveralZombieHits() {
        // se um único zumbi pudesse matar a Senhorinha, o jogo seria injusto
        assertTrue(Grandma.MAX_HEALTH > 5 * FastZombie.DAMAGE);
    }

    @Test
    void aSinglePeashooterCannotKillAZombieInOneShot() {
        assertTrue(Peashooter.DAMAGE < BasicZombie.HEALTH);
        assertTrue(Peashooter.DAMAGE < FastZombie.HEALTH);
    }

    @Test
    void symbolsAreUnique() {
        Set<Character> symbols = new HashSet<Character>();
        symbols.add(new Peashooter().getSymbol());
        symbols.add(new Chomper().getSymbol());
        symbols.add(new Potato().getSymbol());
        symbols.add(new BasicZombie().getSymbol());
        symbols.add(new FastZombie().getSymbol());
        assertEquals(5, symbols.size());
        assertTrue(!symbols.contains('G'), "G é reservado para a Senhorinha");
    }

    @Test
    void everyCreatureHasAName() {
        assertNotNull(new Peashooter().getName());
        assertNotNull(new Chomper().getName());
        assertNotNull(new Potato().getName());
        assertNotNull(new BasicZombie().getName());
        assertNotNull(new FastZombie().getName());
    }
}
