package model;

import game.Lane;
import strategy.AttackStrategy;

/**
 * Planta genérica. O comportamento de ataque vem da AttackStrategy (padrão Strategy).
 */
public abstract class Plant extends Entity {

    protected final char symbol;
    protected final String name;
    protected final AttackStrategy attack;

    public Plant(char symbol, String name, int maxHealth, AttackStrategy attack) {
        super(maxHealth);
        this.symbol = symbol;
        this.name = name;
        this.attack = attack;
    }

    /**
     * Executa a ação da planta na rodada.
     * @return texto descrevendo o que aconteceu, ou null se nada aconteceu
     */
    public String act(Lane lane, int col) {
        String result = attack.attack(lane, col);
        if (result == null) {
            return null;
        }
        return "[" + symbol + "] " + name + " (lane " + lane.getNumber()
                + ", coluna " + (col + 1) + "): " + result;
    }

    public char getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }
}
