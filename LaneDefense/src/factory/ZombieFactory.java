package factory;

import model.BasicZombie;
import model.FastZombie;
import model.Zombie;

/** Factory Method: cria zumbis a partir do nome do tipo ("basic" ou "fast"). */
public class ZombieFactory {

    private ZombieFactory() {
    }

    public static Zombie create(String type) {
        if ("basic".equalsIgnoreCase(type)) {
            return new BasicZombie();
        }
        if ("fast".equalsIgnoreCase(type)) {
            return new FastZombie();
        }
        throw new IllegalArgumentException("Tipo de zumbi inválido: " + type);
    }
}
