package factory;

import model.Chomper;
import model.Peashooter;
import model.Plant;
import model.Potato;

/** Factory Method: cria plantas a partir do caractere digitado pelo jogador. */
public class PlantFactory {

    private PlantFactory() {
    }

    public static boolean isValidType(char type) {
        char t = Character.toUpperCase(type);
        return t == 'A' || t == 'M' || t == 'B';
    }

    public static Plant create(char type) {
        switch (Character.toUpperCase(type)) {
            case 'A':
                return new Peashooter();
            case 'M':
                return new Chomper();
            case 'B':
                return new Potato();
            default:
                throw new IllegalArgumentException("Tipo de planta inválido: " + type);
        }
    }
}
