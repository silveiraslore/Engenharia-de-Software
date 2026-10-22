package support;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import game.Lane;
import model.BasicZombie;
import model.FastZombie;
import model.Grandma;
import model.Zombie;
import ui.ConsoleUI;

/** Utilidades compartilhadas pelos testes. */
public final class TestHelper {

    private TestHelper() {
    }

    /** Coloca um zumbi básico na lane, já avançado até a posição indicada (0 a 8). */
    public static Zombie zombieAt(Lane lane, int position) {
        return advance(lane, new BasicZombie(), position);
    }

    /** Coloca um zumbi rápido na lane. Como ele anda de 2 em 2, use posições pares (8, 6, 4, 2, 0). */
    public static Zombie fastZombieAt(Lane lane, int position) {
        return advance(lane, new FastZombie(), position);
    }

    private static Zombie advance(Lane lane, Zombie zombie, int position) {
        lane.addZombie(zombie); // entra pela casa de entrada, como no jogo real
        Lane emptyLane = new Lane(99); // faixa vazia: nada bloqueia o caminho
        Grandma dummy = new Grandma();
        while (zombie.getPosition() > position) {
            zombie.update(emptyLane, dummy);
        }
        if (zombie.getPosition() != position) {
            throw new IllegalArgumentException("Posição inalcançável para este zumbi: " + position);
        }
        return zombie;
    }

    /** Cria uma interface de console que lê de um texto e escreve em um buffer. */
    public static ConsoleUI ui(String input, ByteArrayOutputStream out) {
        return new ConsoleUI(new ByteArrayInputStream(input.getBytes()), new PrintStream(out, true));
    }

    /** Interface que descarta toda a saída (para simulações). */
    public static ConsoleUI silentUi() {
        return ui("", new ByteArrayOutputStream());
    }
}
