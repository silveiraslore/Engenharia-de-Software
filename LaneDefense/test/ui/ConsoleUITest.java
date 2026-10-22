package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.AppleManager;
import game.Game;
import game.Lane;
import model.BasicZombie;
import model.Chomper;
import model.FastZombie;
import model.Grandma;
import model.Peashooter;
import model.Potato;
import support.TestHelper;

/** Testes da saída (tabuleiro, status, ajuda) e da leitura de comandos. */
class ConsoleUITest {

    private ByteArrayOutputStream out;
    private List<Lane> lanes;
    private Grandma grandma;

    @BeforeEach
    void setUp() {
        lanes = new ArrayList<Lane>();
        for (int i = 1; i <= Game.LANES; i++) {
            lanes.add(new Lane(i));
        }
        grandma = new Grandma();
    }

    private ConsoleUI ui(String input) {
        out = new ByteArrayOutputStream();
        return TestHelper.ui(input, out);
    }

    private String[] boardLines() {
        ui("").showBoard(lanes, grandma);
        return out.toString().split("\\r?\\n");
    }

    private String rowOfLane(int number) {
        for (String line : boardLines()) {
            if (line.startsWith("Lane " + number)) {
                return line;
            }
        }
        throw new AssertionError("linha da lane " + number + " não encontrada");
    }

    // ----- tabuleiro -----

    @Test
    void board_hasOneRowPerLane() {
        int rows = 0;
        for (String line : boardLines()) {
            if (line.startsWith("Lane ")) {
                rows++;
            }
        }
        assertEquals(Game.LANES, rows);
    }

    @Test
    void board_rowsAndBordersAllHaveTheSameWidth() {
        int expected = ConsoleUI.LABEL_WIDTH + 1 + Lane.COLUMNS * (ConsoleUI.CELL_WIDTH + 1);
        lanes.get(0).placePlant(new Peashooter(), 0);
        lanes.get(1).placePlant(new Potato(), 7);
        TestHelper.zombieAt(lanes.get(2), 4);
        for (String line : boardLines()) {
            if (line.startsWith("Lane ") || line.trim().startsWith("+")) {
                assertEquals(expected, line.length(), "linha: [" + line + "]");
            }
        }
    }

    @Test
    void board_fitsInAClassicTerminal() {
        for (String line : boardLines()) {
            assertTrue(line.length() <= 80, "linha larga demais: [" + line + "]");
        }
    }

    @Test
    void board_showsHeaderWithAllColumnNumbers() {
        String header = null;
        for (String line : boardLines()) {
            if (line.trim().startsWith("1 ")) {
                header = line;
            }
        }
        assertTrue(header != null);
        for (int c = 1; c <= Lane.COLUMNS; c++) {
            assertTrue(header.contains(String.valueOf(c)));
        }
    }

    @Test
    void board_showsAPlantWithItsHealthInsideTheCell() {
        lanes.get(0).placePlant(new Peashooter(), 1);
        assertTrue(rowOfLane(1).contains("| A" + Peashooter.HEALTH + " |"));
    }

    @Test
    void board_showsDamagedHealth() {
        Peashooter p = new Peashooter();
        lanes.get(1).placePlant(p, 3);
        p.takeDamage(7);
        assertTrue(rowOfLane(2).contains("A" + (Peashooter.HEALTH - 7)));
    }

    @Test
    void board_showsEachPlantType() {
        lanes.get(0).placePlant(new Peashooter(), 0);
        lanes.get(0).placePlant(new Chomper(), 1);
        lanes.get(0).placePlant(new Potato(), 2);
        String row = rowOfLane(1);
        assertTrue(row.contains("A" + Peashooter.HEALTH));
        assertTrue(row.contains("M" + Chomper.HEALTH));
        assertTrue(row.contains("B" + Potato.HEALTH));
    }

    @Test
    void board_showsAZombieOnTheEntranceColumn() {
        lanes.get(0).addZombie(new BasicZombie());
        assertTrue(rowOfLane(1).endsWith("| Z" + BasicZombie.HEALTH + " |"));
    }

    @Test
    void board_showsFastZombiesWithTheirOwnLetter() {
        lanes.get(0).addZombie(new FastZombie());
        assertTrue(rowOfLane(1).contains("F" + FastZombie.HEALTH));
    }

    @Test
    void board_showsTheZombieOnTheColumnItIsStanding() {
        TestHelper.zombieAt(lanes.get(1), 3);
        String row = rowOfLane(2);
        // casas: '|' + 5 caracteres; a coluna 4 começa em LABEL_WIDTH + 3 * 6
        int start = ConsoleUI.LABEL_WIDTH + 3 * (ConsoleUI.CELL_WIDTH + 1) + 1;
        assertTrue(row.substring(start, start + ConsoleUI.CELL_WIDTH).contains("Z"));
    }

    @Test
    void board_stackedZombies_showACountAndAreListedBelow() {
        lanes.get(0).addZombie(new BasicZombie());
        lanes.get(0).addZombie(new BasicZombie());
        assertTrue(rowOfLane(1).contains("Zx2"));
        String all = out.toString();
        assertTrue(all.contains("Zumbis juntos"));
        assertTrue(all.contains("L1 C" + Lane.COLUMNS));
    }

    @Test
    void board_mixedStack_isMarkedWithAStar_andListsEachZombie() {
        lanes.get(2).addZombie(new BasicZombie());
        lanes.get(2).addZombie(new FastZombie());
        assertTrue(rowOfLane(3).contains("*x2"));
        String all = out.toString();
        assertTrue(all.contains("Z" + BasicZombie.HEALTH));
        assertTrue(all.contains("F" + FastZombie.HEALTH));
    }

    @Test
    void board_withoutStacks_hasNoStackLine() {
        lanes.get(0).addZombie(new BasicZombie());
        boardLines();
        assertFalse(out.toString().contains("Zumbis juntos"));
    }

    @Test
    void board_ignoresDeadZombies() {
        BasicZombie dead = new BasicZombie();
        dead.takeDamage(dead.getMaxHealth());
        lanes.get(0).addZombie(dead);
        assertFalse(rowOfLane(1).contains("Z"));
    }

    @Test
    void board_marksGrandmaAndTheEntrance() {
        String[] lines = boardLines();
        assertTrue(lines[1].contains("Senhorinha"));
        assertTrue(lines[1].contains("entrada"));
        assertTrue(rowOfLane(1).contains(" G "));
    }

    @Test
    void cellText_isAlwaysExactlyTheCellWidth() {
        ConsoleUI ui = ui("");
        lanes.get(0).placePlant(new Potato(), 0);
        lanes.get(0).addZombie(new BasicZombie());
        lanes.get(0).addZombie(new BasicZombie());
        lanes.get(1).addZombie(new FastZombie());
        for (Lane lane : lanes) {
            for (int col = 0; col < Lane.COLUMNS; col++) {
                assertEquals(ConsoleUI.CELL_WIDTH, ui.cellText(lane, col).length());
            }
        }
    }

    // ----- status -----

    @Test
    void status_showsRoundHealthApplesAndZombiesLeft() {
        grandma.takeDamage(25);
        ui("").showStatus(3, 12, grandma, 1, 2, 4, 3, 17);
        String text = out.toString();
        assertTrue(text.contains("Rodada 3/12"));
        assertTrue(text.contains("Senhorinha: " + (Grandma.MAX_HEALTH - 25) + "/" + Grandma.MAX_HEALTH));
        assertTrue(text.contains("1/2"));
        assertTrue(text.contains("17"));
        assertTrue(text.contains("Comandos"));
    }

    @Test
    void status_healthBarMatchesGrandmasHealth() {
        ui("").showStatus(1, 12, grandma, 0, 1, 0, 5, 10);
        assertTrue(out.toString().contains("[##########]"));

        grandma.takeDamage(Grandma.MAX_HEALTH / 2);
        ui("").showStatus(1, 12, grandma, 0, 1, 0, 5, 10);
        assertTrue(out.toString().contains("[#####.....]"));

        grandma.takeDamage(Grandma.MAX_HEALTH);
        ui("").showStatus(1, 12, grandma, 0, 1, 0, 5, 10);
        assertTrue(out.toString().contains("[..........]"));
    }

    // ----- ajuda / boas-vindas -----

    @Test
    void help_listsAllCommands() {
        ui("").showHelp();
        String text = out.toString();
        for (String part : Arrays.asList("A 1 3", "C 2 4", "C G", "N ", "H ", "Q ")) {
            assertTrue(text.contains(part), "faltou: " + part);
        }
    }

    @Test
    void help_usesTheRealStatsFromTheCode() {
        ui("").showHelp();
        String text = out.toString();
        assertTrue(text.contains("vida " + Peashooter.HEALTH));
        assertTrue(text.contains("vida " + Chomper.HEALTH));
        assertTrue(text.contains("vida " + Potato.HEALTH));
        assertTrue(text.contains("vida " + BasicZombie.HEALTH));
        assertTrue(text.contains("vida " + FastZombie.HEALTH));
        assertTrue(text.contains(Game.MAX_PLANTS_PER_ROUND + " planta"));
        assertTrue(text.contains("coluna " + Lane.COLUMNS));
        assertTrue(text.contains(String.valueOf(AppleManager.KILLS_PER_APPLE)));
    }

    @Test
    void welcome_includesTheHelp() {
        ui("").showWelcome();
        assertTrue(out.toString().contains("LANE DEFENSE"));
        assertTrue(out.toString().contains("COMANDOS"));
    }

    // ----- eventos e mensagens -----

    @Test
    void events_emptyList_saysNothingHappened() {
        ui("").showEvents(new ArrayList<String>());
        assertTrue(out.toString().contains("Nada aconteceu"));
    }

    @Test
    void events_areListedOnePerLine() {
        ui("").showEvents(Arrays.asList("primeiro", "segundo"));
        String text = out.toString();
        assertTrue(text.contains(" * primeiro"));
        assertTrue(text.contains(" * segundo"));
        assertFalse(text.contains("Nada aconteceu"));
    }

    @Test
    void showMessage_printsTheText() {
        ui("").showMessage("olá, mundo");
        assertTrue(out.toString().contains("olá, mundo"));
    }

    // ----- entrada -----

    @Test
    void readCommand_returnsEachLineInOrder() {
        ConsoleUI ui = ui("A 1 3\nN\n");
        assertEquals("A 1 3", ui.readCommand());
        assertEquals("N", ui.readCommand());
    }

    @Test
    void readCommand_returnsQuitWhenInputEnds() {
        ConsoleUI ui = ui("");
        assertEquals("Q", ui.readCommand());
        assertEquals("Q", ui.readCommand());
    }

    @Test
    void readCommand_keepsBlankLines() {
        ConsoleUI ui = ui("\nN\n");
        assertEquals("", ui.readCommand());
        assertEquals("N", ui.readCommand());
    }

    @Test
    void readCommand_printsAPrompt() {
        ConsoleUI ui = ui("N\n");
        ui.readCommand();
        assertTrue(out.toString().contains(">"));
    }
}
