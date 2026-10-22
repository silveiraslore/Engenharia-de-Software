package model;

import strategy.NoAttack;

/** [B] Batata resistente: bloqueia o caminho do zumbi até ser comida. Vida: 100. */
public class Potato extends Plant {

    public static final int HEALTH = 100;

    public Potato() {
        super('B', "Batata", HEALTH, new NoAttack());
    }
}
