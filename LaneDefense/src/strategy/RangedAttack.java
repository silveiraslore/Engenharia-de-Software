package strategy;

import game.Lane;
import model.Zombie;

/** Ataque à distância: acerta o primeiro zumbi à frente da planta, na mesma lane. */
public class RangedAttack implements AttackStrategy {

    private final int damage;

    public RangedAttack(int damage) {
        this.damage = damage;
    }

    @Override
    public String attack(Lane lane, int col) {
        Zombie target = lane.getFirstZombieAfter(col);
        if (target == null) {
            return null;
        }
        target.takeDamage(damage);
        return "acertou uma ervilha em " + target.getName() + " (HP "
                + target.getHealth() + "/" + target.getMaxHealth() + ")";
    }
}
