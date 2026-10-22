package game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

import model.BasicZombie;
import model.Chomper;
import model.FastZombie;
import model.Grandma;
import model.Peashooter;
import model.Potato;
import model.Zombie;
import support.TestHelper;

/** Regras do jogo: entrada dos zumbis, colocação de plantas, comandos, rodadas e fim de jogo. */
class GameTest {

    private ByteArrayOutputStream out;

    private Game newGame(long seed, String input) {
        out = new ByteArrayOutputStream();
        return new Game(new Random(seed), TestHelper.ui(input, out));
    }

    private String output() {
        return out.toString();
    }

    private static Set<Zombie> zombiesOf(Game game) {
        Set<Zombie> all = new HashSet<Zombie>();
        for (Lane lane : game.getLanes()) {
            all.addAll(lane.getZombies());
        }
        return all;
    }

    private static int countPlants(Game game) {
        int n = 0;
        for (Lane lane : game.getLanes()) {
            for (int c = 0; c < Lane.COLUMNS; c++) {
                if (lane.getPlantAt(c) != null) {
                    n++;
                }
            }
        }
        return n;
    }

    private static int occurrences(String text, String part) {
        int count = 0;
        int idx = 0;
        while ((idx = text.indexOf(part, idx)) >= 0) {
            count++;
            idx += part.length();
        }
        return count;
    }

    private static String repeat(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(s);
        }
        return sb.toString();
    }

    // ================= entrada dos zumbis =================

    @Test
    void everyNewZombie_entersThroughTheLastColumn() {
        for (long seed = 1; seed <= 25; seed++) {
            Game game = newGame(seed, "");
            for (int r = 1; r <= Game.SPAWN_ROUNDS + 2; r++) {
                Set<Zombie> before = zombiesOf(game);
                game.beginRound();
                game.resolveRound();
                for (Zombie z : zombiesOf(game)) {
                    if (!before.contains(z)) {
                        assertEquals(Lane.SPAWN_COLUMN, z.getPosition(),
                                "seed " + seed + ", rodada " + r);
                    }
                }
            }
        }
    }

    @Test
    void spawnZombies_addsExactlyTheWaveSize() {
        Game game = newGame(7, "");
        for (int r = 1; r <= Game.SPAWN_ROUNDS + 2; r++) {
            int before = zombiesOf(game).size();
            game.beginRound();
            game.spawnZombies();
            assertEquals(Game.zombiesInWave(r), zombiesOf(game).size() - before, "rodada " + r);
        }
    }

    @Test
    void waves_existOnlyDuringTheSpawnRounds() {
        assertEquals(0, Game.zombiesInWave(0));
        assertEquals(0, Game.zombiesInWave(Game.SPAWN_ROUNDS + 1));
        for (int r = 1; r <= Game.SPAWN_ROUNDS; r++) {
            assertTrue(Game.zombiesInWave(r) >= 1, "rodada " + r);
        }
    }

    @Test
    void waves_neverGetSmallerAsTheGameGoesOn() {
        for (int r = 2; r <= Game.SPAWN_ROUNDS; r++) {
            assertTrue(Game.zombiesInWave(r) >= Game.zombiesInWave(r - 1));
        }
    }

    @Test
    void fastZombies_neverAppearBeforeTheConfiguredRound() {
        for (long seed = 1; seed <= 100; seed++) {
            Game game = newGame(seed, "");
            for (int r = 1; r < Game.FAST_ZOMBIE_FIRST_ROUND; r++) {
                game.beginRound();
                game.spawnZombies();
            }
            for (Zombie z : zombiesOf(game)) {
                assertTrue(z instanceof BasicZombie, "seed " + seed);
            }
        }
    }

    @Test
    void bothZombieTypes_appearDuringAFullGame() {
        int basic = 0;
        int fast = 0;
        for (long seed = 1; seed <= 20; seed++) {
            Game game = newGame(seed, "");
            for (int r = 1; r <= Game.SPAWN_ROUNDS; r++) {
                game.beginRound();
                game.spawnZombies();
            }
            for (Zombie z : zombiesOf(game)) {
                if (z instanceof FastZombie) {
                    fast++;
                } else {
                    basic++;
                }
            }
        }
        assertTrue(basic > 0);
        assertTrue(fast > 0);
    }

    @Test
    void zombies_useEveryLane() {
        boolean[] used = new boolean[Game.LANES];
        for (long seed = 1; seed <= 30; seed++) {
            Game game = newGame(seed, "");
            for (int r = 1; r <= Game.SPAWN_ROUNDS; r++) {
                game.beginRound();
                game.spawnZombies();
            }
            for (int i = 0; i < Game.LANES; i++) {
                if (game.getLanes().get(i).hasZombies()) {
                    used[i] = true;
                }
            }
        }
        for (int i = 0; i < Game.LANES; i++) {
            assertTrue(used[i], "lane " + (i + 1) + " nunca recebeu zumbis");
        }
    }

    @Test
    void sameSeed_givesTheSameZombies() {
        Game a = newGame(42, "");
        Game b = newGame(42, "");
        for (int r = 1; r <= Game.SPAWN_ROUNDS; r++) {
            a.beginRound();
            a.spawnZombies();
            b.beginRound();
            b.spawnZombies();
        }
        for (int i = 0; i < Game.LANES; i++) {
            assertEquals(a.getLanes().get(i).countZombies(), b.getLanes().get(i).countZombies());
        }
    }

    @Test
    void spawnEvent_tellsWhichColumnTheZombieEnteredFrom() {
        Game game = newGame(3, "");
        game.beginRound();
        game.spawnZombies();
        boolean found = false;
        for (String e : game.getEvents()) {
            if (e.contains("coluna " + Lane.COLUMNS)) {
                found = true;
            }
        }
        assertTrue(found);
    }

    // ================= colocar plantas =================

    @Test
    void placePlant_putsThePlantOnTheBoardAndCountsIt() {
        Game game = newGame(1, "");
        game.beginRound();
        game.placePlant('A', 2, 3);
        assertTrue(game.getLanes().get(1).getPlantAt(2) instanceof Peashooter);
        assertEquals(1, game.getPlantsPlacedThisRound());
    }

    @Test
    void placePlant_cannotExceedThePerRoundLimit() {
        Game game = newGame(1, "");
        game.beginRound();
        for (int i = 0; i < Game.MAX_PLANTS_PER_ROUND; i++) {
            game.placePlant('A', 1, i + 1);
        }
        assertEquals(Game.MAX_PLANTS_PER_ROUND, game.getPlantsPlacedThisRound());

        game.placePlant('A', 2, 1);

        assertNull(game.getLanes().get(1).getPlantAt(0));
        assertEquals(Game.MAX_PLANTS_PER_ROUND, game.getPlantsPlacedThisRound());
        assertTrue(output().contains("Digite N"));
    }

    @Test
    void placePlant_limitIsRestoredOnTheNextRound() {
        Game game = newGame(1, "");
        game.beginRound();
        for (int i = 0; i < Game.MAX_PLANTS_PER_ROUND; i++) {
            game.placePlant('A', 1, i + 1);
        }
        game.beginRound();
        assertEquals(0, game.getPlantsPlacedThisRound());
        game.placePlant('M', 2, 1);
        assertTrue(game.getLanes().get(1).getPlantAt(0) instanceof Chomper);
    }

    @Test
    void placePlant_rejectsLanesAndColumnsOutsideTheBoard() {
        Game game = newGame(1, "");
        game.beginRound();
        game.placePlant('A', 0, 1);
        game.placePlant('A', Game.LANES + 1, 1);
        game.placePlant('A', -1, 1);
        game.placePlant('A', 1, 0);
        game.placePlant('A', 1, -3);
        assertEquals(0, countPlants(game));
        assertEquals(0, game.getPlantsPlacedThisRound());
    }

    @Test
    void placePlant_rejectsTheEntranceColumn() {
        Game game = newGame(1, "");
        game.beginRound();
        game.placePlant('A', 1, Lane.COLUMNS);
        assertNull(game.getLanes().get(0).getPlantAt(Lane.SPAWN_COLUMN));
        assertEquals(0, game.getPlantsPlacedThisRound());
        assertTrue(output().contains("entrada"));
    }

    @Test
    void placePlant_onTheLastValidColumn_works() {
        Game game = newGame(1, "");
        game.beginRound();
        game.placePlant('B', 3, Lane.COLUMNS - 1);
        assertTrue(game.getLanes().get(2).getPlantAt(Lane.COLUMNS - 2) instanceof Potato);
    }

    @Test
    void placePlant_failedAttemptDoesNotConsumeTheQuota() {
        Game game = newGame(1, "");
        game.beginRound();
        game.getLanes().get(0).placePlant(new Potato(), 2); // casa já ocupada
        game.placePlant('A', 1, 3);
        assertEquals(0, game.getPlantsPlacedThisRound());
        assertTrue(game.getLanes().get(0).getPlantAt(2) instanceof Potato);

        game.placePlant('A', 1, 4);
        assertEquals(1, game.getPlantsPlacedThisRound());
    }

    @Test
    void placePlant_rejectsACellWhereAZombieIsStanding() {
        Game game = newGame(1, "");
        game.beginRound();
        TestHelper.zombieAt(game.getLanes().get(0), 5);
        game.placePlant('A', 1, 6);
        assertNull(game.getLanes().get(0).getPlantAt(5));
        assertEquals(0, game.getPlantsPlacedThisRound());
    }

    // ================= comandos =================

    @Test
    void command_N_endsThePreparation() {
        Game game = newGame(1, "");
        assertTrue(game.handleCommand("N"));
        assertTrue(game.handleCommand("n"));
        assertTrue(game.handleCommand("   N  "));
        assertFalse(game.hasQuit());
    }

    @Test
    void command_Q_quitsTheGame() {
        Game game = newGame(1, "");
        assertTrue(game.handleCommand("q"));
        assertTrue(game.hasQuit());
        assertTrue(game.isGameOver());
    }

    @Test
    void command_empty_isIgnored() {
        Game game = newGame(1, "");
        assertFalse(game.handleCommand(""));
        assertFalse(game.handleCommand("    "));
        assertEquals("", output());
    }

    @Test
    void command_unknown_showsAHint() {
        Game game = newGame(1, "");
        assertFalse(game.handleCommand("xyz"));
        assertTrue(output().contains("desconhecido"));
    }

    @Test
    void command_H_showsTheHelp() {
        Game game = newGame(1, "");
        assertFalse(game.handleCommand("h"));
        assertTrue(output().contains("COMANDOS"));
    }

    @Test
    void command_plantWithWrongArguments_showsUsageAndPlacesNothing() {
        Game game = newGame(1, "");
        game.beginRound();
        assertFalse(game.handleCommand("A"));
        assertFalse(game.handleCommand("A 1"));
        assertFalse(game.handleCommand("A 1 2 3"));
        assertTrue(occurrences(output(), "Uso: A") == 3);
        assertEquals(0, countPlants(game));
    }

    @Test
    void command_plantWithNonNumericArguments_isHandledGracefully() {
        Game game = newGame(1, "");
        game.beginRound();
        assertFalse(game.handleCommand("A x y"));
        assertFalse(game.handleCommand("A 1 dois"));
        assertFalse(game.handleCommand("A 99999999999 1"));
        assertEquals(0, countPlants(game));
        assertTrue(output().contains("precisam ser"));
    }

    @Test
    void command_plant_isCaseInsensitive_andCreatesTheRightPlants() {
        Game a = newGame(1, "");
        a.beginRound();
        a.handleCommand("a 1 1");
        assertTrue(a.getLanes().get(0).getPlantAt(0) instanceof Peashooter);

        Game m = newGame(1, "");
        m.beginRound();
        m.handleCommand("m 2 3");
        assertTrue(m.getLanes().get(1).getPlantAt(2) instanceof Chomper);

        Game b = newGame(1, "");
        b.beginRound();
        b.handleCommand("B 3 8");
        assertTrue(b.getLanes().get(2).getPlantAt(7) instanceof Potato);
    }

    @Test
    void command_plant_acceptsExtraSpaces() {
        Game game = newGame(1, "");
        game.beginRound();
        game.handleCommand("  A    2    4  ");
        assertTrue(game.getLanes().get(1).getPlantAt(3) instanceof Peashooter);
    }

    // ================= maçãs =================

    @Test
    void apple_healsGrandma() {
        Game game = newGame(1, "");
        game.getAppleManager().addKills(AppleManager.KILLS_PER_APPLE);
        game.getGrandma().takeDamage(30);

        assertFalse(game.handleCommand("C G"));

        assertEquals(Grandma.MAX_HEALTH - 30 + AppleManager.HEAL_AMOUNT, game.getGrandma().getHealth());
        assertEquals(0, game.getAppleManager().getApples());
    }

    @Test
    void apple_healsAPlant() {
        Game game = newGame(1, "");
        Peashooter plant = new Peashooter();
        game.getLanes().get(0).placePlant(plant, 2);
        plant.takeDamage(20);
        game.getAppleManager().addKills(AppleManager.KILLS_PER_APPLE);

        game.handleCommand("C 1 3");

        assertEquals(plant.getMaxHealth() - 20 + AppleManager.HEAL_AMOUNT, plant.getHealth());
        assertEquals(0, game.getAppleManager().getApples());
    }

    @Test
    void apple_withoutApples_explainsHowToGetOne() {
        Game game = newGame(1, "");
        game.getGrandma().takeDamage(30);
        game.handleCommand("C G");
        assertEquals(Grandma.MAX_HEALTH - 30, game.getGrandma().getHealth());
        assertTrue(output().contains("Elimine " + AppleManager.KILLS_PER_APPLE));
    }

    @Test
    void apple_onAFullHealthTarget_isNotSpent() {
        Game game = newGame(1, "");
        game.getAppleManager().addKills(AppleManager.KILLS_PER_APPLE);
        game.getLanes().get(0).placePlant(new Peashooter(), 2);

        game.handleCommand("C G");
        game.handleCommand("C 1 3");

        assertEquals(1, game.getAppleManager().getApples());
    }

    @Test
    void apple_onAnEmptyCell_isNotSpent() {
        Game game = newGame(1, "");
        game.getAppleManager().addKills(AppleManager.KILLS_PER_APPLE);
        game.handleCommand("C 1 5");
        assertEquals(1, game.getAppleManager().getApples());
    }

    @Test
    void apple_outsideTheBoard_isRejected() {
        Game game = newGame(1, "");
        game.getAppleManager().addKills(AppleManager.KILLS_PER_APPLE);
        game.handleCommand("C 0 1");
        game.handleCommand("C 1 0");
        game.handleCommand("C " + (Game.LANES + 1) + " 1");
        game.handleCommand("C 1 " + Lane.COLUMNS);
        assertEquals(1, game.getAppleManager().getApples());
    }

    @Test
    void apple_badUsage_showsUsageWithoutCrashing() {
        Game game = newGame(1, "");
        game.getAppleManager().addKills(AppleManager.KILLS_PER_APPLE);
        game.handleCommand("C");
        game.handleCommand("C 1");
        game.handleCommand("C X");
        game.handleCommand("C 1 2 3");
        game.handleCommand("C a b");
        assertEquals(1, game.getAppleManager().getApples());
        assertTrue(output().contains("Uso: C"));
    }

    @Test
    void apple_doesNotCountAgainstThePlantLimit() {
        Game game = newGame(1, "");
        game.beginRound();
        game.placePlant('A', 1, 1);
        game.getLanes().get(0).getPlantAt(0).takeDamage(15);
        game.getAppleManager().addKills(AppleManager.KILLS_PER_APPLE);
        int placed = game.getPlantsPlacedThisRound();

        game.handleCommand("C 1 1");

        assertEquals(placed, game.getPlantsPlacedThisRound());
    }

    // ================= resolução da rodada =================

    @Test
    void plants_killZombies_andTheKillsAreCounted() {
        Game game = newGame(1, "");
        Lane lane = game.getLanes().get(0);
        lane.placePlant(new Peashooter(), 0);
        lane.addZombie(new BasicZombie());

        for (int i = 0; i < 20 && game.getKills() == 0; i++) {
            game.updatePlants();
        }

        assertEquals(1, game.getKills());
        assertEquals(0, lane.countZombies());
        assertFalse(lane.hasZombies());
        boolean reported = false;
        for (String e : game.getEvents()) {
            if (e.contains("eliminado")) {
                reported = true;
            }
        }
        assertTrue(reported);
    }

    @Test
    void everyFiveKills_theGameGivesAnApple() {
        Game game = newGame(1, "");
        Lane lane = game.getLanes().get(0);
        for (int col = 0; col < 5; col++) {
            lane.placePlant(new Peashooter(), col);
        }
        for (int i = 0; i < AppleManager.KILLS_PER_APPLE; i++) {
            lane.addZombie(new BasicZombie());
        }

        for (int i = 0; i < 50 && game.getKills() < AppleManager.KILLS_PER_APPLE; i++) {
            game.updatePlants();
        }

        assertEquals(AppleManager.KILLS_PER_APPLE, game.getKills());
        assertEquals(1, game.getAppleManager().getApples());
    }

    @Test
    void zombieThatReachesGrandma_hurtsHerAndLeavesWithoutCountingAsAKill() {
        Game game = newGame(1, "");
        Lane lane = game.getLanes().get(0);
        lane.addZombie(new BasicZombie());

        for (int i = 0; i < 20 && game.getGrandma().getHealth() == Grandma.MAX_HEALTH; i++) {
            game.updateZombies();
        }

        assertEquals(Grandma.MAX_HEALTH - BasicZombie.DAMAGE, game.getGrandma().getHealth());
        assertFalse(lane.hasZombies());
        assertEquals(0, game.getKills());
    }

    @Test
    void destroyedPlant_isRemovedAndReported() {
        Game game = newGame(1, "");
        Lane lane = game.getLanes().get(0);
        Peashooter plant = new Peashooter();
        lane.placePlant(plant, 2);
        plant.takeDamage(plant.getMaxHealth() - 1);
        TestHelper.zombieAt(lane, 3);

        game.updateZombies();

        assertNull(lane.getPlantAt(2));
        boolean reported = false;
        for (String e : game.getEvents()) {
            if (e.contains("destru")) {
                reported = true;
            }
        }
        assertTrue(reported);
    }

    @Test
    void zombieBlockedByAPlant_stopsInFrontOfIt() {
        Game game = newGame(1, "");
        Lane lane = game.getLanes().get(0);
        lane.placePlant(new Potato(), 3);
        Zombie z = TestHelper.zombieAt(lane, 5);

        game.updateZombies();
        game.updateZombies();

        assertEquals(4, z.getPosition());
    }

    @Test
    void newRound_clearsLastRoundsEvents() {
        Game game = newGame(1, "");
        game.beginRound();
        game.resolveRound();
        assertFalse(game.getEvents().isEmpty());
        game.beginRound();
        assertTrue(game.getEvents().isEmpty());
    }

    @Test
    void zombiesRemaining_countsBoardPlusFutureWaves() {
        int allWaves = 0;
        for (int r = 1; r <= Game.SPAWN_ROUNDS; r++) {
            allWaves += Game.zombiesInWave(r);
        }
        Game game = newGame(1, "");
        game.beginRound();
        assertEquals(allWaves, game.zombiesRemaining());

        // um zumbi entra no tabuleiro, mas o total restante não muda
        game.resolveRound();
        game.beginRound();
        assertEquals(allWaves, game.zombiesRemaining());
    }

    @Test
    void zombiesRemaining_afterTheLastWave_isJustWhatIsOnTheBoard() {
        Game game = newGame(1, "");
        int spawned = 0;
        for (int r = 1; r <= Game.SPAWN_ROUNDS; r++) {
            game.beginRound();
            game.spawnZombies();
            spawned += Game.zombiesInWave(r);
        }
        game.beginRound();
        assertEquals(spawned, game.zombiesRemaining());
    }

    // ================= fim de jogo =================

    @Test
    void gameIsNotOverAtTheStart() {
        assertFalse(newGame(1, "").isGameOver());
    }

    @Test
    void gameIsOver_whenGrandmaDies() {
        Game game = newGame(1, "");
        game.getGrandma().takeDamage(Grandma.MAX_HEALTH);
        assertTrue(game.isGameOver());
    }

    @Test
    void gameIsNotOver_beforeTheLastSpawnRound_evenWithAnEmptyBoard() {
        Game game = newGame(1, "");
        for (int r = 1; r < Game.SPAWN_ROUNDS; r++) {
            game.beginRound();
            assertFalse(game.isGameOver(), "rodada " + r);
        }
    }

    @Test
    void gameContinues_whileZombiesRemainAfterTheLastSpawnRound() {
        Game game = newGame(1, "");
        for (int r = 1; r <= Game.SPAWN_ROUNDS; r++) {
            game.beginRound();
        }
        TestHelper.zombieAt(game.getLanes().get(1), 4);
        assertFalse(game.isGameOver());
    }

    @Test
    void gameIsWon_afterTheLastSpawnRound_whenNoZombieIsLeft() {
        Game game = newGame(1, "");
        for (int r = 1; r <= Game.SPAWN_ROUNDS; r++) {
            game.beginRound();
        }
        assertTrue(game.isGameOver());
        assertTrue(game.getGrandma().isAlive());
    }

    // ================= partidas completas (start) =================

    @Test
    void start_withNoInput_endsImmediately() {
        Game game = newGame(1, "");
        game.start();
        assertTrue(output().contains("encerrado"));
        assertTrue(output().contains("Rodadas jogadas: 0"));
    }

    @Test
    void start_quitInTheMiddleOfARound_countsOnlyFinishedRounds() {
        Game game = newGame(1, "N\nN\nQ\n");
        game.start();
        assertTrue(output().contains("Rodadas jogadas: 2"));
    }

    @Test
    void start_withoutPlants_endsInDefeat() {
        Game game = newGame(1, repeat("N\n", 200));
        game.start();
        assertTrue(output().contains("DERROTA"));
        assertFalse(output().contains("VIT"));
        assertFalse(game.getGrandma().isAlive());
    }

    @Test
    void start_withAFortifiedBoard_endsInVictory() {
        for (long seed = 1; seed <= 10; seed++) {
            Game game = newGame(seed, repeat("N\n", 200));
            for (Lane lane : game.getLanes()) {
                for (int col = 0; col < 6; col++) {
                    lane.placePlant(new Peashooter(), col);
                }
                lane.placePlant(new Potato(), 6);
                lane.placePlant(new Chomper(), 7);
            }
            game.start();
            assertTrue(output().contains("VIT"), "seed " + seed);
            assertTrue(game.getGrandma().isAlive(), "seed " + seed);
            assertFalse(game.hasQuit(), "seed " + seed);
        }
    }

    @Test
    void start_showsTheFinalKillCount() {
        Game game = newGame(1, repeat("N\n", 200));
        for (Lane lane : game.getLanes()) {
            for (int col = 0; col < 8; col++) {
                lane.placePlant(new Peashooter(), col);
            }
        }
        game.start();
        assertTrue(output().contains("Zumbis eliminados: " + game.getKills()));
        assertTrue(game.getKills() > 0);
    }

    @Test
    void start_boardIsOnlyRedrawnWhenSomethingChanges() {
        Game quiet = newGame(1, "Q\n");
        quiet.start();
        int base = occurrences(output(), "Legenda:");

        Game noisy = newGame(1, "X\nH\nA\nA 1\nA x y\n\nQ\n");
        noisy.start();
        assertEquals(base, occurrences(output(), "Legenda:"));

        Game changed = newGame(1, "A 1 1\nQ\n");
        changed.start();
        assertEquals(base + 1, occurrences(output(), "Legenda:"));
    }

    @Test
    void start_survivesGarbageInput() {
        Game game = newGame(1, "???\n\t\nA 1 1 1 1\nC -1 -1\nA 99999999999 1\nZZZ 1 2\n123\nQ\n");
        game.start();
        assertTrue(output().contains("encerrado"));
        assertNotNull(output());
    }
}
