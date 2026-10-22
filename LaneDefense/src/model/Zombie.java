package model;

import game.Lane;

/**
 * Zumbi genérico. Anda para a esquerda (em direção à Senhorinha).
 * A velocidade (casas por rodada) e o dano variam conforme a subclasse.
 */
public abstract class Zombie extends Entity {

    protected final String name;
    protected final char symbol;
    protected final int damage;
    protected final int speed;
    protected int position;
    private boolean reachedGrandma = false;

    public Zombie(String name, char symbol, int maxHealth, int damage, int speed) {
        super(maxHealth);
        this.name = name;
        this.symbol = symbol;
        this.damage = damage;
        this.speed = speed;
        this.position = Lane.SPAWN_COLUMN;
    }

    /**
     * Executa o turno do zumbi: a cada passo (speed passos por rodada),
     * ou ele anda uma casa, ou, se houver uma planta na casa da frente,
     * ele para e a ataca. Se não houver mais nada na frente, ataca a Senhorinha.
     * @return texto descrevendo o ataque, ou null se ele apenas andou
     */
    public String update(Lane lane, Grandma grandma) {
        if (!isAlive() || reachedGrandma) {
            return null;
        }
        for (int step = 0; step < speed; step++) {
            int target = position - 1;

            if (target < 0) {
                grandma.takeDamage(damage);
                reachedGrandma = true;
                return name + " chegou na Senhorinha (lane " + lane.getNumber()
                        + ") e causou " + damage + " de dano! Vida dela: "
                        + grandma.getHealth() + "/" + grandma.getMaxHealth();
            }

            Plant plant = lane.getPlantAt(target);
            if (plant != null && plant.isAlive()) {
                plant.takeDamage(damage);
                return name + " (lane " + lane.getNumber() + ") mordeu "
                        + plant.getName() + " da coluna " + (target + 1)
                        + " (HP " + plant.getHealth() + "/" + plant.getMaxHealth() + ")";
            }

            position--;
        }
        return null;
    }

    public int getPosition() {
        return position;
    }

    public char getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public int getDamage() {
        return damage;
    }

    public int getSpeed() {
        return speed;
    }

    /** Verdadeiro se o zumbi já atacou a Senhorinha (ele sai do jogo depois disso). */
    public boolean hasReachedGrandma() {
        return reachedGrandma;
    }
}
