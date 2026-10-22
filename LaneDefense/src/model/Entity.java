package model;

/**
 * Classe base de tudo que tem vida: Senhorinha, plantas e zumbis.
 */
public abstract class Entity {

    protected int health;
    protected final int maxHealth;

    public Entity(int maxHealth) {
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    /** Reduz a vida, sem deixar ficar negativa. Valores zero ou negativos são ignorados. */
    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }
        health = Math.max(0, health - amount);
    }

    /**
     * Cura até o limite da vida máxima e devolve quanto foi realmente curado.
     * Não faz nada se a entidade já morreu (cura não ressuscita) ou se o valor for <= 0.
     */
    public int heal(int amount) {
        if (amount <= 0 || !isAlive()) {
            return 0;
        }
        int before = health;
        health = Math.min(maxHealth, health + amount);
        return health - before;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }
}
