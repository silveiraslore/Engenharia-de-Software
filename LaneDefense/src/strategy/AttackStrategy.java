package strategy;

import game.Lane;

/** Strategy: define COMO uma planta ataca. */
public interface AttackStrategy {

    /**
     * @param lane lane onde a planta está
     * @param col  coluna (começando em 0) da planta
     * @return descrição do ataque, ou null se não houve ataque
     */
    String attack(Lane lane, int col);
}
