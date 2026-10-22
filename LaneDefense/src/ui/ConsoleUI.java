package ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import game.AppleManager;
import game.Game;
import game.Lane;
import model.BasicZombie;
import model.Chomper;
import model.FastZombie;
import model.Grandma;
import model.Peashooter;
import model.Plant;
import model.Potato;
import model.Zombie;

/**
 * Toda a entrada e saída do console fica aqui.
 * A entrada e a saída podem ser injetadas (útil para testes automatizados).
 */
public class ConsoleUI {

    /** Largura do conteúdo de uma casa do tabuleiro (sem as barras). */
    static final int CELL_WIDTH = 5;
    /** Largura do rótulo à esquerda de cada lane ("Lane 1 G "). */
    static final int LABEL_WIDTH = 9;
    private static final int HEALTH_BAR_WIDTH = 10;

    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleUI() {
        this(System.in, System.out);
    }

    public ConsoleUI(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in);
        this.out = out;
    }

    public void showWelcome() {
        out.println("==================================================");
        out.println("      LANE DEFENSE - Plantas vs Zumbis");
        out.println("==================================================");
        out.println("Defenda a Senhorinha (G) dos zumbis que entram pela coluna "
                + Lane.COLUMNS + "!");
        out.println("Se um zumbi passar pelas plantas e chegar ao fim da lane, ele ataca a Senhorinha.");
        showHelp();
    }

    public void showHelp() {
        out.println();
        out.println("PLANTAS (colunas 1 a " + (Lane.COLUMNS - 1) + ")");
        out.println(" [A] Atiradora  vida " + Peashooter.HEALTH + " | atira no 1º zumbi da lane,"
                + " de qualquer distância (dano " + Peashooter.DAMAGE + ")");
        out.println(" [M] Mordedora  vida " + Chomper.HEALTH + " | morde o zumbi na casa logo"
                + " à frente (dano " + Chomper.DAMAGE + ")");
        out.println(" [B] Batata     vida " + Potato.HEALTH + " | não ataca; bloqueia o"
                + " caminho enquanto é comida");
        out.println("ZUMBIS (entram sempre pela coluna " + Lane.COLUMNS + ")");
        out.println(" [Z] Básico  vida " + BasicZombie.HEALTH + " | anda " + BasicZombie.SPEED
                + " casa/rodada  | dano " + BasicZombie.DAMAGE);
        out.println(" [F] Rápido  vida " + FastZombie.HEALTH + " | anda " + FastZombie.SPEED
                + " casas/rodada | dano " + FastZombie.DAMAGE);
        out.println();
        out.println("COMANDOS");
        out.println(" A 1 3  -> coloca [A] na lane 1, coluna 3 (idem para M e B)");
        out.println(" C 2 4  -> usa uma maçã na planta da lane 2, coluna 4");
        out.println(" C G    -> usa uma maçã na Senhorinha");
        out.println(" N      -> termina a preparação e joga a rodada");
        out.println(" H      -> mostra esta ajuda         Q -> sai do jogo");
        out.println();
        out.println("REGRAS");
        out.println(" - Máximo de " + Game.MAX_PLANTS_PER_ROUND
                + " planta(s) por rodada (usar maçã não conta nesse limite).");
        out.println(" - Cada " + AppleManager.KILLS_PER_APPLE + " zumbis eliminados dão 1 maçã"
                + " (cura " + AppleManager.HEAL_AMOUNT + " de vida).");
        out.println(" - Os números dentro das casas do tabuleiro são a vida atual.");
        out.println(" - Zumbis eliminados pelas plantas contam; os que chegam à Senhorinha somem.");
    }

    /** Desenha o tabuleiro em grade, com a vida de cada planta/zumbi dentro das casas. */
    public void showBoard(List<Lane> lanes, Grandma grandma) {
        int blockWidth = CELL_WIDTH + 1;
        int gridWidth = Lane.COLUMNS * blockWidth + 1;
        String margin = spaces(LABEL_WIDTH);

        StringBuilder sb = new StringBuilder("\n");

        // linha de legenda: Senhorinha à esquerda, entrada dos zumbis à direita
        String left = "G = Senhorinha";
        String right = "entrada";
        int gap = LABEL_WIDTH + gridWidth - 1 - left.length() - right.length();
        sb.append(left).append(spaces(Math.max(1, gap))).append(right).append("\n");

        // números das colunas
        sb.append(margin);
        for (int c = 1; c <= Lane.COLUMNS; c++) {
            sb.append(" ").append(center(String.valueOf(c)));
        }
        sb.append("\n");

        String border = margin + repeat("+" + repeat("-", CELL_WIDTH), Lane.COLUMNS) + "+\n";
        sb.append(border);
        for (Lane lane : lanes) {
            sb.append("Lane ").append(lane.getNumber()).append(" G ");
            for (int col = 0; col < Lane.COLUMNS; col++) {
                sb.append("|").append(cellText(lane, col));
            }
            sb.append("|\n").append(border);
        }
        out.print(sb);

        String stacks = describeStacks(lanes);
        if (!stacks.isEmpty()) {
            out.println("Zumbis juntos: " + stacks);
        }
        out.println("Legenda: A/M/B plantas | Z/F zumbis | número = vida | Zx2 = 2 zumbis na casa");
    }

    /** Conteúdo de uma casa, sempre com CELL_WIDTH caracteres. */
    String cellText(Lane lane, int col) {
        Plant plant = lane.getPlantAt(col);
        if (plant != null) {
            return center(plant.getSymbol() + String.valueOf(plant.getHealth()));
        }
        int count = 0;
        Zombie first = null;
        boolean mixed = false;
        for (Zombie z : lane.getZombies()) {
            if (z.isAlive() && z.getPosition() == col) {
                if (first == null) {
                    first = z;
                } else if (z.getSymbol() != first.getSymbol()) {
                    mixed = true;
                }
                count++;
            }
        }
        if (count == 0) {
            return spaces(CELL_WIDTH);
        }
        if (count == 1) {
            return center(first.getSymbol() + String.valueOf(first.getHealth()));
        }
        char symbol = mixed ? '*' : first.getSymbol();
        return center(symbol + "x" + (count > 99 ? "99" : String.valueOf(count)));
    }

    /** Lista, em uma linha, a vida de cada zumbi quando há mais de um na mesma casa. */
    private String describeStacks(List<Lane> lanes) {
        StringBuilder sb = new StringBuilder();
        for (Lane lane : lanes) {
            for (int col = 0; col < Lane.COLUMNS; col++) {
                StringBuilder group = new StringBuilder();
                int count = 0;
                for (Zombie z : lane.getZombiesByPosition()) {
                    if (z.isAlive() && z.getPosition() == col) {
                        if (count > 0) {
                            group.append(" ");
                        }
                        group.append(z.getSymbol()).append(z.getHealth());
                        count++;
                    }
                }
                if (count > 1) {
                    if (sb.length() > 0) {
                        sb.append(" | ");
                    }
                    sb.append("L").append(lane.getNumber()).append(" C").append(col + 1)
                            .append(" [").append(group).append("]");
                }
            }
        }
        return sb.toString();
    }

    public void showStatus(int round, int totalRounds, Grandma grandma, int placed,
                           int maxPlants, int apples, int killsToNext, int zombiesLeft) {
        out.println("Rodada " + round + "/" + totalRounds
                + " | Senhorinha: " + grandma.getHealth() + "/" + grandma.getMaxHealth()
                + " " + healthBar(grandma.getHealth(), grandma.getMaxHealth())
                + " | Zumbis restantes: " + zombiesLeft);
        out.println("Plantas nesta rodada: " + placed + "/" + maxPlants
                + " | Maçãs: " + apples + " (próxima em " + killsToNext + " eliminações)");
        out.println("Comandos: A/M/B lane col | C lane col | C G | N jogar | H ajuda | Q sair");
    }

    private String healthBar(int health, int maxHealth) {
        int filled = maxHealth <= 0 ? 0 : (int) Math.ceil(
                (double) health * HEALTH_BAR_WIDTH / maxHealth);
        filled = Math.max(0, Math.min(HEALTH_BAR_WIDTH, filled));
        return "[" + repeat("#", filled) + repeat(".", HEALTH_BAR_WIDTH - filled) + "]";
    }

    /** Lê uma linha de comando. Se a entrada acabar (EOF), devolve "Q" para encerrar. */
    public String readCommand() {
        out.print("> ");
        out.flush();
        if (!scanner.hasNextLine()) {
            return "Q";
        }
        return scanner.nextLine();
    }

    public void showMessage(String message) {
        out.println(message);
    }

    public void showEvents(List<String> events) {
        out.println("\n--- O que aconteceu na rodada ---");
        if (events.isEmpty()) {
            out.println("Nada aconteceu.");
        }
        for (String e : events) {
            out.println(" * " + e);
        }
    }

    // ----- utilitários de texto -----

    /** Texto com no máximo CELL_WIDTH-1 caracteres, com 1 espaço à esquerda e completado à direita. */
    private static String center(String text) {
        String t = text.length() > CELL_WIDTH - 1 ? text.substring(0, CELL_WIDTH - 1) : text;
        return " " + t + spaces(CELL_WIDTH - 1 - t.length());
    }

    private static String spaces(int n) {
        return repeat(" ", n);
    }

    private static String repeat(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(s);
        }
        return sb.toString();
    }
}
