LANE DEFENSE - Plantas vs Zumbis (console)

COMO IMPORTAR NO ECLIPSE
File > Import > General > Existing Projects into Workspace > Select root directory: pasta LaneDefense > Finish.
Execute com botão direito em Main.java > Run As > Java Application.

COMO EXECUTAR PELO TERMINAL
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin Main            # sorteio aleatório
java -cp bin Main 42         # mesma sequência de zumbis sempre (semente 42)

COMANDOS
A 1 3  coloca [A] na lane 1, coluna 3 (idem M e B)
C 2 4  usa maçã na planta da lane 2, coluna 4
C G    usa maçã na Senhorinha
N      termina a preparação e joga a rodada
H      ajuda
Q      sair

REGRAS RÁPIDAS
- Zumbis entram SEMPRE pela coluna 9 (última casa); plantas ficam nas colunas 1 a 8.
- 1 planta por rodada (usar maçã não conta). 12 rodadas de ondas de zumbis.
- A cada 5 zumbis eliminados pelas plantas: 1 maçã (cura 10 de vida).

TESTES (JUnit 5) - pasta test/
No Eclipse: botão direito no projeto > Run As > JUnit Test.
(O .classpath já inclui a pasta test e a biblioteca JUnit 5. Se o Eclipse pedir, aceite "Add JUnit 5 library".)

Pelo terminal (baixe o junit-platform-console-standalone-*.jar em https://junit.org/junit5/):
javac -encoding UTF-8 -d bin -cp junit-platform-console-standalone.jar $(find src test -name "*.java")
java -jar junit-platform-console-standalone.jar --class-path bin --scan-class-path

O que cada teste cobre:
  model/EntityTest      dano e cura (sem vida negativa, sem passar do máximo, cura não ressuscita)
  model/StatsTest       constantes batem com as classes + relações básicas de balanceamento
  model/ZombieTest      movimento, mordida em plantas, ataque à Senhorinha, zumbi morto
  model/PlantTest       comportamento de cada planta
  strategy/*Test        RangedAttack, MeleeAttack, NoAttack (alcance, alvos, zumbis mortos)
  factory/*Test         PlantFactory e ZombieFactory (tipos válidos/inválidos)
  game/LaneTest         colocar plantas, entrada de zumbis só na última casa, consultas, limpeza
  game/AppleManagerTest maçãs: ganhar a cada N abates e usar
  game/GameTest         comandos, limite por rodada, ondas, fim de jogo, partidas completas
  game/BalanceTest      jogadores-robô: sem plantas perde, aleatório quase sempre perde, defesa boa vence
  ui/ConsoleUITest      tabuleiro, status, ajuda, leitura de comandos
