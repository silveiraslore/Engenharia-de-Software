package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import factory.PlantFactory;
import factory.ZombieFactory;
import model.Entity;
import model.Grandma;
import model.Plant;
import model.Zombie;
import ui.ConsoleUI;

/**
 * Controla o fluxo do jogo. Uma rodada tem as fases:
 * 1) jogador coloca plantas / usa maçãs (até digitar N)
 * 2) plantas agem
 * 3) zumbis agem
 * 4) novos zumbis entram (sempre pela última casa da lane)
 *
 * Os métodos sem modificador de acesso são visíveis no pacote apenas para
 * permitir testes automatizados e simulações sem precisar do console.
 */
public class Game {

    public static final int LANES = 3;
    public static final int MAX_PLANTS_PER_ROUND = 1;
    /** Número de rodadas em que ainda entram zumbis novos. */
    public static final int SPAWN_ROUNDS = 12;
    public static final double FAST_ZOMBIE_CHANCE = 0.35;
    public static final int FAST_ZOMBIE_FIRST_ROUND = 3;

    private final List<Lane> lanes = new ArrayList<Lane>();
    private final Grandma grandma = new Grandma();
    private final AppleManager appleManager = new AppleManager();
    private final ConsoleUI ui;
    private final Random random;
    private final List<String> events = new ArrayList<String>();

    private int round = 0;
    private int plantsPlacedThisRound = 0;
    private int kills = 0;
    private boolean quit = false;
    private boolean redrawBoard = true;

    public Game() {
        this(new Random(), new ConsoleUI());
    }

    public Game(long seed) {
        this(new Random(seed), new ConsoleUI());
    }

    /** Construtor completo: permite injetar o sorteio e a interface (usado nos testes). */
    public Game(Random random, ConsoleUI ui) {
        this.random = random;
        this.ui = ui;
        for (int i = 1; i <= LANES; i++) {
            lanes.add(new Lane(i));
        }
    }

    /** Quantos zumbis entram na rodada indicada (1, 1, 1, 2, 2, 2, 2, 3...). */
    public static int zombiesInWave(int round) {
        if (round < 1 || round > SPAWN_ROUNDS) {
            return 0;
        }
        return 1 + round / 4;
    }

    /** Laço principal: joga rodadas até o jogo acabar e mostra o resultado. */
    public void start() {
        ui.showWelcome();
        while (!isGameOver()) {
            playRound();
        }
        ui.showBoard(lanes, grandma);
        if (quit) {
            ui.showMessage("\nJogo encerrado pelo jogador.");
        } else if (!grandma.isAlive()) {
            ui.showMessage("\nDERROTA! A Senhorinha não resistiu aos zumbis...");
        } else {
            ui.showMessage("\nVITÓRIA! Você defendeu a Senhorinha de todos os zumbis!");
        }
        ui.showMessage("Rodadas jogadas: " + roundsPlayed() + " | Zumbis eliminados: " + kills);
    }

    /** Executa uma rodada completa (preparação com comandos + resolução). */
    private void playRound() {
        beginRound();
        ui.showMessage("\n================ RODADA " + round + " de " + SPAWN_ROUNDS
                + " ================");

        boolean endTurn = false;
        redrawBoard = true;
        while (!endTurn && !quit) {
            if (redrawBoard) {
                ui.showBoard(lanes, grandma);
                ui.showStatus(round, SPAWN_ROUNDS, grandma, plantsPlacedThisRound,
                        MAX_PLANTS_PER_ROUND, appleManager.getApples(),
                        appleManager.killsToNext(), zombiesRemaining());
                redrawBoard = false;
            }
            endTurn = handleCommand(ui.readCommand());
        }
        if (quit) {
            return;
        }

        resolveRound();
        ui.showEvents(events);
    }

    /** Começa uma nova rodada: zera o contador de plantas e a lista de eventos. */
    void beginRound() {
        round++;
        plantsPlacedThisRound = 0;
        events.clear();
    }

    /** Resolve a rodada depois da preparação: plantas, zumbis e entrada de novos zumbis. */
    void resolveRound() {
        updatePlants();
        updateZombies();
        spawnZombies();
    }

    /**
     * Interpreta um comando do jogador.
     * @return true se o jogador terminou a fase de preparação da rodada
     */
    boolean handleCommand(String input) {
        String[] parts = input.trim().toUpperCase().split("\\s+");
        String op = parts[0];

        if (op.isEmpty()) {
            return false;
        }
        if (op.equals("N")) {
            return true;
        }
        if (op.equals("Q")) {
            quit = true;
            return true;
        }
        if (op.equals("H")) {
            ui.showHelp();
            return false;
        }
        if (op.equals("C")) {
            useApple(parts);
            return false;
        }
        if (op.length() == 1 && PlantFactory.isValidType(op.charAt(0))) {
            if (parts.length != 3) {
                ui.showMessage("Uso: " + op + " <lane 1-" + LANES + "> <coluna 1-"
                        + (Lane.COLUMNS - 1) + ">");
                return false;
            }
            try {
                int lane = Integer.parseInt(parts[1]);
                int col = Integer.parseInt(parts[2]);
                placePlant(op.charAt(0), lane, col);
            } catch (NumberFormatException e) {
                ui.showMessage("Lane e coluna precisam ser números.");
            }
            return false;
        }
        ui.showMessage("Comando desconhecido. Digite H para ver a ajuda.");
        return false;
    }

    /** Tenta colocar uma planta (lane e coluna começando em 1). */
    void placePlant(char type, int lane, int col) {
        if (plantsPlacedThisRound >= MAX_PLANTS_PER_ROUND) {
            ui.showMessage("Você já colocou " + MAX_PLANTS_PER_ROUND
                    + " planta(s) nesta rodada. Digite N para continuar.");
            return;
        }
        if (lane < 1 || lane > LANES) {
            ui.showMessage("A lane deve estar entre 1 e " + LANES + ".");
            return;
        }
        if (col < 1 || col > Lane.COLUMNS - 1) {
            ui.showMessage("A coluna deve estar entre 1 e " + (Lane.COLUMNS - 1)
                    + " (a coluna " + Lane.COLUMNS + " é a entrada dos zumbis).");
            return;
        }
        Plant plant = PlantFactory.create(type);
        if (!lanes.get(lane - 1).placePlant(plant, col - 1)) {
            ui.showMessage("Não foi possível: a casa está ocupada por uma planta ou por um zumbi.");
            return;
        }
        plantsPlacedThisRound++;
        redrawBoard = true;
        ui.showMessage(plant.getName() + " colocada na lane " + lane + ", coluna " + col + ".");
        if (plantsPlacedThisRound >= MAX_PLANTS_PER_ROUND) {
            ui.showMessage("Limite de plantas desta rodada atingido. Digite N para jogar a rodada.");
        }
    }

    /** Usa uma maçã: "C G" cura a Senhorinha; "C lane coluna" cura uma planta. */
    void useApple(String[] parts) {
        Entity target;
        String targetName;

        if (parts.length == 2 && parts[1].equals("G")) {
            target = grandma;
            targetName = "a Senhorinha";
        } else if (parts.length == 3) {
            int lane;
            int col;
            try {
                lane = Integer.parseInt(parts[1]);
                col = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                ui.showMessage("Lane e coluna precisam ser números.");
                return;
            }
            if (lane < 1 || lane > LANES || col < 1 || col > Lane.COLUMNS - 1) {
                ui.showMessage("Lane ou coluna fora do tabuleiro.");
                return;
            }
            Plant plant = lanes.get(lane - 1).getPlantAt(col - 1);
            if (plant == null) {
                ui.showMessage("Não há planta nessa casa.");
                return;
            }
            target = plant;
            targetName = plant.getName() + " (lane " + lane + ", coluna " + col + ")";
        } else {
            ui.showMessage("Uso: C G (Senhorinha) ou C <lane> <coluna> (planta)");
            return;
        }

        if (!appleManager.hasApple()) {
            ui.showMessage("Você não tem maçãs. Elimine " + appleManager.killsToNext()
                    + " zumbi(s) para ganhar a próxima.");
            return;
        }
        int before = target.getHealth();
        if (!appleManager.useOn(target)) {
            ui.showMessage("A vida de " + targetName + " já está cheia. A maçã não foi gasta.");
            return;
        }
        redrawBoard = true;
        ui.showMessage("Maçã usada em " + targetName + ": vida " + before + " -> "
                + target.getHealth() + "/" + target.getMaxHealth() + ".");
    }

    /** Fase das plantas: cada planta viva age e os zumbis mortos são contabilizados. */
    void updatePlants() {
        for (Lane lane : lanes) {
            for (int col = 0; col < Lane.COLUMNS; col++) {
                Plant plant = lane.getPlantAt(col);
                if (plant != null && plant.isAlive()) {
                    String msg = plant.act(lane, col);
                    if (msg != null) {
                        events.add(msg);
                    }
                }
            }
            registerKills(lane.removeDead());
        }
    }

    /** Fase dos zumbis: cada zumbi vivo age; plantas comidas e zumbis que chegaram saem. */
    void updateZombies() {
        for (Lane lane : lanes) {
            for (Zombie zombie : lane.getZombiesByPosition()) {
                if (zombie.isAlive()) {
                    String msg = zombie.update(lane, grandma);
                    if (msg != null) {
                        events.add(msg);
                    }
                }
            }
            for (int col = 0; col < Lane.COLUMNS; col++) {
                Plant plant = lane.getPlantAt(col);
                if (plant != null && !plant.isAlive()) {
                    events.add(plant.getName() + " da lane " + lane.getNumber()
                            + ", coluna " + (col + 1) + " foi destruída!");
                }
            }
            lane.removeDead();
        }
    }

    /** Fase de entrada: sorteia novos zumbis e os coloca na casa de entrada (última coluna). */
    void spawnZombies() {
        int count = zombiesInWave(round);
        for (int i = 0; i < count; i++) {
            int laneIndex = random.nextInt(LANES);
            boolean fast = round >= FAST_ZOMBIE_FIRST_ROUND
                    && random.nextDouble() < FAST_ZOMBIE_CHANCE;
            Zombie zombie = ZombieFactory.create(fast ? "fast" : "basic");
            lanes.get(laneIndex).addZombie(zombie);
            events.add(zombie.getName() + " entrou pela coluna " + Lane.COLUMNS
                    + " da lane " + (laneIndex + 1) + ".");
        }
    }

    /** Soma as eliminações e libera maçãs quando for o caso. */
    private void registerKills(int count) {
        if (count <= 0) {
            return;
        }
        kills += count;
        events.add(count + " zumbi(s) eliminado(s)! Total: " + kills);
        int apples = appleManager.addKills(count);
        if (apples > 0) {
            events.add("Você ganhou " + apples + " maçã(s)! Use com: C G ou C <lane> <coluna>");
        }
    }

    private boolean anyZombieAlive() {
        for (Lane lane : lanes) {
            if (lane.hasZombies()) {
                return true;
            }
        }
        return false;
    }

    /** Zumbis ainda no tabuleiro + zumbis que ainda vão entrar (incluindo os da rodada atual). */
    int zombiesRemaining() {
        int total = 0;
        for (Lane lane : lanes) {
            total += lane.countZombies();
        }
        for (int r = Math.max(round, 1); r <= SPAWN_ROUNDS; r++) {
            total += zombiesInWave(r);
        }
        return total;
    }

    /** Fim de jogo: jogador saiu, Senhorinha morreu ou todos os zumbis foram eliminados. */
    boolean isGameOver() {
        if (quit || !grandma.isAlive()) {
            return true;
        }
        return round >= SPAWN_ROUNDS && !anyZombieAlive();
    }

    /** Rodadas concluídas (se o jogador saiu no meio de uma rodada, ela não conta). */
    private int roundsPlayed() {
        return quit ? Math.max(0, round - 1) : round;
    }

    // ----- acesso para testes -----

    List<Lane> getLanes() {
        return lanes;
    }

    Grandma getGrandma() {
        return grandma;
    }

    AppleManager getAppleManager() {
        return appleManager;
    }

    List<String> getEvents() {
        return Collections.unmodifiableList(events);
    }

    int getRound() {
        return round;
    }

    int getKills() {
        return kills;
    }

    int getPlantsPlacedThisRound() {
        return plantsPlacedThisRound;
    }

    boolean hasQuit() {
        return quit;
    }
}
