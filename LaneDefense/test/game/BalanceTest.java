package game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import model.Grandma;
import model.Plant;
import support.TestHelper;

/**
 * Testes de balanceamento: jogam partidas completas (sem console) com
 * "jogadores-robô" e conferem que o jogo é justo, ou seja:
 * não dá para vencer sem fazer nada, sem pensar, nem de forma trivial,
 * mas uma defesa bem montada vence na maioria das vezes.
 * Se você mudar as vidas e esses testes falharem, o jogo ficou fácil ou difícil demais.
 */
class BalanceTest {

    private static final int GAMES = 100;

    /** Resultado de uma partida simulada. */
    private static class Outcome {
        final boolean won;
        final int grandmaHealth;

        Outcome(boolean won, int grandmaHealth) {
            this.won = won;
            this.grandmaHealth = grandmaHealth;
        }
    }

    private interface Bot {
        void play(Game game, Random random);
    }

    private static Outcome play(Bot bot, long seed) {
        Game game = new Game(new Random(seed), TestHelper.silentUi());
        Random random = new Random(seed * 31 + 7);
        for (int guard = 0; guard < 100 && !game.isGameOver(); guard++) {
            game.beginRound();
            bot.play(game, random);
            game.resolveRound();
        }
        return new Outcome(game.getGrandma().isAlive(), game.getGrandma().getHealth());
    }

    private static double winRate(Bot bot) {
        int wins = 0;
        for (long seed = 1; seed <= GAMES; seed++) {
            if (play(bot, seed).won) {
                wins++;
            }
        }
        return (double) wins / GAMES;
    }

    // ----- jogadores-robô -----

    /** Não coloca nenhuma planta. */
    private static final Bot DOES_NOTHING = new Bot() {
        @Override
        public void play(Game game, Random random) {
        }
    };

    /** Coloca só uma atiradora por lane e para. */
    private static final Bot ONE_SHOOTER_PER_LANE = new Bot() {
        @Override
        public void play(Game game, Random random) {
            for (int i = 0; i < Game.LANES; i++) {
                if (game.getLanes().get(i).getPlantAt(0) == null
                        && game.getPlantsPlacedThisRound() < Game.MAX_PLANTS_PER_ROUND) {
                    game.placePlant('A', i + 1, 1);
                }
            }
        }
    };

    /** Escolhe tipo, lane e coluna totalmente ao acaso. */
    private static final Bot RANDOM_PLACEMENT = new Bot() {
        @Override
        public void play(Game game, Random random) {
            String types = "AMB";
            for (int tries = 0; tries < 30
                    && game.getPlantsPlacedThisRound() < Game.MAX_PLANTS_PER_ROUND; tries++) {
                game.placePlant(types.charAt(random.nextInt(3)), 1 + random.nextInt(Game.LANES),
                        1 + random.nextInt(Lane.COLUMNS - 1));
            }
        }
    };

    /** Jogador com um plano: preenche cada lane na ordem do layout, começando pela mais ameaçada. */
    private static Bot planner(final String layout) {
        final String[] items = layout.split(" ");
        return new Bot() {
            @Override
            public void play(Game game, Random random) {
                while (game.getAppleManager().hasApple() && healMostDamagedPlant(game)) {
                    // gasta as maçãs curando a planta mais ferida
                }
                for (int guard = 0; guard < 10
                        && game.getPlantsPlacedThisRound() < Game.MAX_PLANTS_PER_ROUND; guard++) {
                    int best = -1;
                    double bestScore = -1e9;
                    for (int i = 0; i < Game.LANES; i++) {
                        Lane lane = game.getLanes().get(i);
                        if (nextMissing(lane, items) == null) {
                            continue;
                        }
                        double score = lane.countZombies() * 3.0 - attackers(lane) + random.nextDouble() * 0.1;
                        if (score > bestScore) {
                            bestScore = score;
                            best = i;
                        }
                    }
                    if (best < 0) {
                        return;
                    }
                    String item = nextMissing(game.getLanes().get(best), items);
                    game.placePlant(item.charAt(0), best + 1, Integer.parseInt(item.substring(1)));
                }
            }
        };
    }

    private static String nextMissing(Lane lane, String[] items) {
        for (String item : items) {
            if (lane.getPlantAt(Integer.parseInt(item.substring(1)) - 1) == null) {
                return item;
            }
        }
        return null;
    }

    private static int attackers(Lane lane) {
        int n = 0;
        for (int c = 0; c < Lane.COLUMNS; c++) {
            Plant p = lane.getPlantAt(c);
            if (p != null && p.getSymbol() != 'B') {
                n++;
            }
        }
        return n;
    }

    private static boolean healMostDamagedPlant(Game game) {
        int bestLane = -1;
        int bestCol = -1;
        int missing = AppleManager.HEAL_AMOUNT - 1;
        for (int i = 0; i < Game.LANES; i++) {
            for (int c = 0; c < Lane.COLUMNS; c++) {
                Plant p = game.getLanes().get(i).getPlantAt(c);
                if (p != null && p.getMaxHealth() - p.getHealth() > missing) {
                    missing = p.getMaxHealth() - p.getHealth();
                    bestLane = i + 1;
                    bestCol = c + 1;
                }
            }
        }
        if (bestLane < 0) {
            return false;
        }
        game.useApple(new String[] {"C", String.valueOf(bestLane), String.valueOf(bestCol)});
        return true;
    }

    // ----- testes -----

    @Test
    void doingNothing_alwaysLoses() {
        assertEquals(0.0, winRate(DOES_NOTHING), 0.0001);
    }

    @Test
    void oneShooterPerLane_isNotEnough() {
        assertTrue(winRate(ONE_SHOOTER_PER_LANE) <= 0.05);
    }

    @Test
    void placingPlantsAtRandom_rarelyWins() {
        assertTrue(winRate(RANDOM_PLACEMENT) <= 0.5);
    }

    @Test
    void aCoherentShooterDefense_usuallyWins() {
        assertTrue(winRate(planner("A1 A2 A3 A4 A5")) >= 0.8);
    }

    @Test
    void aShooterAndWallDefense_usuallyWins() {
        assertTrue(winRate(planner("A1 A2 B5 A3 A4")) >= 0.8);
    }

    @Test
    void aChomperFrontLineDefense_usuallyWins() {
        assertTrue(winRate(planner("A1 A2 A3 M4")) >= 0.8);
    }

    @Test
    void winningIsNeverTrivial_grandmaUsuallyLosesSomeHealth() {
        long total = 0;
        int wins = 0;
        for (long seed = 1; seed <= GAMES; seed++) {
            Outcome o = play(planner("A1 A2 B5 A3 A4"), seed);
            if (o.won) {
                wins++;
                total += o.grandmaHealth;
            }
        }
        assertTrue(wins > 0);
        assertTrue((double) total / wins < Grandma.MAX_HEALTH * 0.95,
                "a Senhorinha quase não toma dano: o jogo está fácil demais");
    }

    @Test
    void everyGameEnds() {
        for (long seed = 1; seed <= 20; seed++) {
            Game game = new Game(new Random(seed), TestHelper.silentUi());
            int rounds = 0;
            while (!game.isGameOver() && rounds < 200) {
                game.beginRound();
                game.resolveRound();
                rounds++;
            }
            assertTrue(game.isGameOver(), "seed " + seed + " não terminou");
        }
    }
}
