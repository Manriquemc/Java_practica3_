/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package irrgarten;

/**
 *
 * @author manriquemc
 */


import java.util.ArrayList;

public class Game {

    private static final int MAX_ROUNDS = 10;

    private int currentPlayerIndex;
    public Player currentPlayer;
    private String log;

    private ArrayList<Player> players;
    private ArrayList<Monster> monsters;
    private Labyrinth labyrinth;

    public Game(int nPlayers) {

    players = new ArrayList<>();
    monsters = new ArrayList<>();
    labyrinth = new Labyrinth(10, 10, 6, 7);  // ajusta si usas otras dimensiones
    log = "";

    // Crear jugadores
    for (int i = 0; i < nPlayers; i++) {
        // Identificador como letra: 'A', 'B', ...
        char number = (char) ('A' + i);
        float intelligence = Dice.randomIntelligence();
        float strength     = Dice.randomStrength();
        Player p = new Player(number, intelligence, strength);
        players.add(p);
    }

    // Quién empieza y jugador actual
    currentPlayerIndex = Dice.whoStarts(nPlayers);
    currentPlayer = players.get(currentPlayerIndex);

    // Configurar el laberinto (bloques + monstruos)
    configureLabyrinth();
}

    
    public void configureLabyrinth() {
    // --- 1) Añadir algunos bloques de obstáculos ---
    for (int i = 0; i < 5; i++) {  // creamos 5 bloques simples
        int row = Dice.randomPos(labyrinth.nRows);
        int col = Dice.randomPos(labyrinth.nCols);

        // Solo si la posición está vacía, ponemos un bloque
        if (labyrinth.emptyPos(row, col)) {
            labyrinth.addBlock(Orientation.HORIZONTAL, row, col, 1);
        }
    }

    // --- 2) Añadir monstruos al laberinto ---
    for (int i = 0; i < players.size(); i++) { // uno por jugador
        String name = "Monster" + (i + 1);
        float intelligence = Dice.randomIntelligence();
        float strength = Dice.randomStrength();
        Monster m = new Monster(name, intelligence, strength);

        // Buscar posición libre
        int[] pos = labyrinth.randomEmptyPos();

        // Colocar monstruo en el laberinto
        labyrinth.addPos(m, pos[0], pos[1]);

        // Guardar también en la lista de monstruos
        monsters.add(m);
    }
}



    public boolean finished() {
        return labyrinth.haveAWinner();
    }

    public GameState getGameState() {
        return new GameState(
                labyrinth.toString(),       
                players.toString(),        
                monsters.toString(),        
                currentPlayerIndex,    
                finished(),                
                log                        
        );
    }

    public void nextPlayer() {
        if (!players.isEmpty()) {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        }
    }

    public void logPlayerWon() {
        log += "El jugador ha ganado el combate.\n";
    }

    public void logMonsterWon() {
        log += "El monstruo ha ganado el combate.\n";
    }

    public void logResurrected() {
        log += "El jugador ha resucitado.\n";
    }

    public void logPlayerSkipTurn() {
        log += "El jugador ha perdido el turno por estar muerto.\n";
    }

    public void logPlayerNoOrders() {
        log += "El jugador no ha seguido las instrucciones del jugador humano.\n";
    }

    public void logNoMonster() {
        log += "El jugador se ha movido a una celda vacía o no ha sido posible moverse.\n";
    }

    public void logRounds(int rounds, int max) {
        log += "Se han producido " + rounds + " de " + max + " rondas de combate.\n";
    }
    
    public boolean nextStep(Directions preferredDirection) {
        log = "";
        boolean dead = currentPlayer.dead();
        if(!dead){
            Directions direction = actualDirection(preferredDirection);
            if(direction != preferredDirection){
                logPlayerNoOrders();
            }
            System.out.println("Direction before putPlayer: " + direction);

            Monster monster = labyrinth.putPlayer(direction, currentPlayer);
            if(monster == null){
                logNoMonster();
            }
            else{
                GameCharacter winner = combat(monster);
                manageReward(winner);
            }
        }
        else{
            manageResurrection();
        }
        boolean endGame = finished();
        if(!endGame){
            nextPlayer();
        }
        return endGame;
    }

    public Directions actualDirection(Directions preferredDirection) {
        int currentRow = currentPlayer.getRow();
        int currentCol = currentPlayer.getCol();
        Directions[] validMoves = labyrinth.voidMoves(currentRow, currentCol);
        Directions output = currentPlayer.move(preferredDirection, validMoves);
        return output;
    }

    public GameCharacter combat(Monster monster) {
        int rounds = 0;
        GameCharacter winner = GameCharacter.PLAYER;
        float playerAttack = currentPlayer.attack();
        boolean lose = monster.defend(playerAttack);
        while((!lose) && (rounds < MAX_ROUNDS)){
            winner = GameCharacter.MONSTER;
            rounds++;
            float monsterAttack = monster.attack();
            lose = currentPlayer.defend(monsterAttack);
            if(!lose){
                playerAttack = currentPlayer.attack();
                winner = GameCharacter.PLAYER;
            }
            else{
                lose = monster.defend(playerAttack);
            }
        }
        logRounds(rounds, MAX_ROUNDS);
        return winner;
    }

    public void manageReward(GameCharacter winner) {
        if(winner == GameCharacter.PLAYER){
            currentPlayer.receiveReward();
            logPlayerWon();
        }
        else{
            logMonsterWon();
        }
    }

    public void manageResurrection() {
        boolean resurrect = Dice.resurrectPlayer();
        if(resurrect){
            currentPlayer.resurrect();
            logResurrected();
        }
        else{
            logPlayerSkipTurn();
        }
    }
}
