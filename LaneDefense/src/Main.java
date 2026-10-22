import game.Game;

/**
 * Ponto de entrada do jogo.
 * Opcionalmente aceita uma semente (seed) como argumento para tornar
 * o sorteio dos zumbis reproduzível (útil para testes).
 */
public class Main {

    public static void main(String[] args) {
        Game game;
        if (args.length > 0) {
            game = new Game(Long.parseLong(args[0]));
        } else {
            game = new Game();
        }
        game.start();
    }
}
