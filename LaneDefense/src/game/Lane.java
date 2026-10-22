package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import model.Plant;
import model.Zombie;

/**
 * Uma lane (caminho). Tem COLUMNS casas, numeradas de 0 (perto da Senhorinha)
 * até COLUMNS-1 (onde os zumbis entram). Plantas só podem ficar nas casas
 * 0 até COLUMNS-2; a última casa é a zona de entrada dos zumbis.
 */
public class Lane {

    public static final int COLUMNS = 9;
    public static final int SPAWN_COLUMN = COLUMNS - 1;

    private final int number;
    private final Plant[] cells = new Plant[COLUMNS];
    private final List<Zombie> zombies = new ArrayList<Zombie>();

    public Lane(int number) {
        this.number = number;
    }

    public int getNumber() {
        return number;
    }

    /** Coloca a planta na coluna, se a casa for válida, estiver livre e sem zumbi. */
    public boolean placePlant(Plant plant, int col) {
        if (plant == null) {
            return false;
        }
        if (col < 0 || col >= SPAWN_COLUMN) {
            return false;
        }
        if (cells[col] != null) {
            return false;
        }
        if (getZombieAt(col) != null) {
            return false;
        }
        cells[col] = plant;
        return true;
    }

    public Plant getPlantAt(int col) {
        if (col < 0 || col >= COLUMNS) {
            return null;
        }
        return cells[col];
    }

    /**
     * Adiciona um zumbi à lane. Regra do jogo: zumbis só podem entrar pela
     * última casa (SPAWN_COLUMN); qualquer outra posição é rejeitada.
     * @throws IllegalArgumentException se o zumbi for nulo ou não estiver na casa de entrada
     */
    public void addZombie(Zombie zombie) {
        if (zombie == null) {
            throw new IllegalArgumentException("Zumbi nulo.");
        }
        if (zombie.getPosition() != SPAWN_COLUMN) {
            throw new IllegalArgumentException("Zumbis só podem entrar pela última casa (coluna "
                    + COLUMNS + "), mas este estava na posição " + zombie.getPosition() + ".");
        }
        zombies.add(zombie);
    }

    public List<Zombie> getZombies() {
        return Collections.unmodifiableList(zombies);
    }

    /** Cópia da lista de zumbis ordenada do mais perto da Senhorinha para o mais longe. */
    public List<Zombie> getZombiesByPosition() {
        List<Zombie> copy = new ArrayList<Zombie>(zombies);
        Collections.sort(copy, new Comparator<Zombie>() {
            @Override
            public int compare(Zombie a, Zombie b) {
                return Integer.compare(a.getPosition(), b.getPosition());
            }
        });
        return copy;
    }

    /** Primeiro zumbi vivo que está à frente (posição maior) da coluna dada. */
    public Zombie getFirstZombieAfter(int col) {
        Zombie first = null;
        for (Zombie z : zombies) {
            if (z.isAlive() && z.getPosition() > col) {
                if (first == null || z.getPosition() < first.getPosition()) {
                    first = z;
                }
            }
        }
        return first;
    }

    /** Zumbi vivo exatamente na posição dada, ou null. */
    public Zombie getZombieAt(int position) {
        for (Zombie z : zombies) {
            if (z.isAlive() && z.getPosition() == position) {
                return z;
            }
        }
        return null;
    }

    public boolean hasZombies() {
        return !zombies.isEmpty();
    }

    /** Quantidade de zumbis vivos na lane. */
    public int countZombies() {
        int count = 0;
        for (Zombie z : zombies) {
            if (z.isAlive()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Remove plantas mortas e zumbis mortos ou que já atacaram a Senhorinha.
     * @return quantos zumbis foram ELIMINADOS (mortos); os que chegaram na
     *         Senhorinha saem do jogo mas não contam como eliminados
     */
    public int removeDead() {
        int kills = 0;
        Iterator<Zombie> it = zombies.iterator();
        while (it.hasNext()) {
            Zombie z = it.next();
            if (!z.isAlive()) {
                kills++;
                it.remove();
            } else if (z.hasReachedGrandma()) {
                it.remove();
            }
        }
        for (int col = 0; col < COLUMNS; col++) {
            if (cells[col] != null && !cells[col].isAlive()) {
                cells[col] = null;
            }
        }
        return kills;
    }
}
