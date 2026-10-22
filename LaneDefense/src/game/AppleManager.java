package game;

import model.Entity;

/**
 * Extra: maçã de cura. A cada 5 zumbis eliminados o jogador ganha 1 maçã,
 * que cura 10 de vida de uma planta ou da Senhorinha.
 */
public class AppleManager {

    public static final int KILLS_PER_APPLE = 5;
    public static final int HEAL_AMOUNT = 10;

    private int apples = 0;
    private int killProgress = 0;

    /**
     * Registra zumbis eliminados.
     * @return quantas maçãs novas foram ganhas
     */
    public int addKills(int count) {
        killProgress += count;
        int earned = killProgress / KILLS_PER_APPLE;
        killProgress = killProgress % KILLS_PER_APPLE;
        apples += earned;
        return earned;
    }

    public boolean hasApple() {
        return apples > 0;
    }

    public int getApples() {
        return apples;
    }

    /** Quantas eliminações faltam para a próxima maçã. */
    public int killsToNext() {
        return KILLS_PER_APPLE - killProgress;
    }

    /**
     * Usa uma maçã na entidade. Só gasta a maçã se a cura for efetiva
     * (entidade viva e com vida menor que a máxima).
     * @return true se a maçã foi usada
     */
    public boolean useOn(Entity target) {
        if (apples <= 0 || target == null || !target.isAlive()) {
            return false;
        }
        if (target.getHealth() >= target.getMaxHealth()) {
            return false;
        }
        target.heal(HEAL_AMOUNT);
        apples--;
        return true;
    }
}
