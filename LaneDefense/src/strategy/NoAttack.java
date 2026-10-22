package strategy;

import game.Lane;

/** Sem ataque: usado pela Batata, que só serve de barreira. */
public class NoAttack implements AttackStrategy {

    @Override
    public String attack(Lane lane, int col) {
        return null;
    }
}
