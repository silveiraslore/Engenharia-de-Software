package model;

import strategy.RangedAttack;

/** [A] Atira ervilhas e causa dano à distância. Vida: 30. */
public class Peashooter extends Plant {

    public static final int HEALTH = 30;
    public static final int DAMAGE = 10;

    public Peashooter() {
        super('A', "Atiradora de Ervilhas", HEALTH, new RangedAttack(DAMAGE));
    }
}
