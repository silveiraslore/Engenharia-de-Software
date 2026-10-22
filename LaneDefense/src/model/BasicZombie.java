package model;

/** Zumbi básico: anda 1 casa por rodada e tem ataque fraco. */
public class BasicZombie extends Zombie {

    public static final int HEALTH = 60;
    public static final int DAMAGE = 5;
    public static final int SPEED = 1;

    public BasicZombie() {
        super("Zumbi Básico", 'Z', HEALTH, DAMAGE, SPEED);
    }
}
