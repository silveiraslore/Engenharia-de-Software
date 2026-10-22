package model;

import strategy.MeleeAttack;

/** [M] Morde o zumbi quando ele está a 1 quadrado de distância. Vida: 40 (frente de batalha: só ataca quem está colada nela). */
public class Chomper extends Plant {

    public static final int HEALTH = 40;
    public static final int DAMAGE = 20;

    public Chomper() {
        super('M', "Mordedora", HEALTH, new MeleeAttack(DAMAGE));
    }
}
