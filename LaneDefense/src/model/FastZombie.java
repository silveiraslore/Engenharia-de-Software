package model;

/** Zumbi rápido (extra): anda 2 casas por rodada e ataca mais forte. */
public class FastZombie extends Zombie {

    public static final int HEALTH = 40;
    public static final int DAMAGE = 10;
    public static final int SPEED = 2;

    public FastZombie() {
        super("Zumbi Rápido", 'F', HEALTH, DAMAGE, SPEED);
    }
}
