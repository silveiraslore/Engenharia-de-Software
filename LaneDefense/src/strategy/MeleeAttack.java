package strategy;

import game.Lane;
import model.Zombie;

/** Ataque corpo a corpo: só acerta um zumbi que esteja na casa imediatamente à frente. */
public class MeleeAttack implements AttackStrategy {

    private final int damage;

    public MeleeAttack(int damage) {
        this.damage = damage;
    }

    @Override
    public String attack(Lane lane, int col) {
        Zombie target = lane.getZombieAt(col + 1);
        if (target == null) {
            return null;
        }
        target.takeDamage(damage);
        return "mordeu " + target.getName() + " (HP "
                + target.getHealth() + "/" + target.getMaxHealth() + ")";
    }
}
