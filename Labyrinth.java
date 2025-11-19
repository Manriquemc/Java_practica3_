/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package irrgarten;

import java.util.ArrayList;

/**
 *
 * @author manriquemc
 */
public class Labyrinth {
    
    private static final char BLOCK_CHAR = 'X';
    private static final char EMPTY_CHAR = '-';
    private static final char MONSTER_CHAR = 'M';
    private static final char COMBAT_CHAR = 'C';
    private static final char EXIT_CHAR = 'E';
    private static final int ROW = 0;
    private static final int COL = 1;
    private char[][] labyrinth;
    private Monster[][] monsters;
    private Player[][] players;
    int nRows;
    int nCols;
    int exitRow;
    int exitCol;
    
    public Labyrinth(int nRows, int nCols, int exitRow, int exitCol){
        this.nRows = nRows;
        this.nCols = nCols;
        this.exitRow = exitRow;
        this.exitCol = exitCol;
        labyrinth = new char[nRows][nCols];
        monsters = new Monster[nRows][nCols];
        players = new Player[nRows][nCols];
        for (int i = 0; i < nRows; i++) {
        for (int j = 0; j < nCols; j++) {
            labyrinth[i][j] = EMPTY_CHAR;
        }
    }

    
    labyrinth[exitRow][exitCol] = EXIT_CHAR;
    }
    
    public void spreadPlayers(Player[] players){
        for(int i=0; i < players.length; i++){
            Player p = players[i];
            int[] pos = randomEmptyPos();
            putPlayer2D(-1, -1, pos[ROW], pos[COL], p);
            
        }
    }
    
    public boolean haveAWinner(){
        return (ROW == exitRow && COL == exitCol);
    }
    
    public String toString(){
        String texto = "Labyrinth\n";
        for(int i=0; i < nRows; i++){
            for(int j=0; j < nCols; j++){
                texto += labyrinth[i][j] + " ";
            }
            texto += "\n"; 
        }
        return texto;
    }
    
public boolean addPos(Monster monster, int row, int col) {
    
    if (row < 0 || row >= nRows || col < 0 || col >= nCols){
        return false; 
    }
    
    if (labyrinth[row][col] == BLOCK_CHAR || labyrinth[row][col] == MONSTER_CHAR){
        return false;
    }
    
    monsters[row][col] = monster;

    if (players[row][col] != null){
        labyrinth[row][col] = COMBAT_CHAR;
    }
    else{
        labyrinth[row][col] = MONSTER_CHAR;
    }

    return true;
}

public Monster putPlayer(Directions direction, Player player){
       int oldRow = player.getRow();
       int oldCol = player.getCol();
       int[] newPos = dir2Pos(oldRow, oldCol, direction);
       if(!posOK(newPos[ROW], newPos[COL])){
           return null;
       }
       return putPlayer2D(oldRow, oldCol, newPos[ROW], newPos[COL], player);
}

public void addBlock(Orientation orientation, int startRow, int startCol, int length){
    int incRow;
    int incCol;
    if(orientation == Orientation.VERTICAL){
        incRow = 1;
        incCol = 0;
    }
    else{
        incRow = 0;
        incCol = 1;
    }
    int row = startRow;
    int col = startCol;
    while((posOK(row,col)) && (emptyPos(row,col)) && (length > 0)){
        labyrinth[row][col] = BLOCK_CHAR;
        length-=1;
        row += incRow;
        col += incCol;
    }
}

public Directions[] voidMoves(int row, int col) {
    Directions[] temp = new Directions[4];
    int count = 0;

    if (canStepOn(row + 1, col)) {
        temp[count++] = Directions.DOWN;
    }
    if (canStepOn(row - 1, col)) {
        temp[count++] = Directions.UP;
    }
    if (canStepOn(row, col + 1)) {
        temp[count++] = Directions.RIGHT;
    }
    if (canStepOn(row, col - 1)) {
        temp[count++] = Directions.LEFT;
    }

    // Copiamos solo las direcciones válidas
    Directions[] result = new Directions[count];
    for (int i = 0; i < count; i++) {
        result[i] = temp[i];
    }

    return result;  // nunca contendrá null
}


public boolean posOK(int row, int col){
    return (row > 0 && row < nRows && col > 0 && col < nCols);
}

public boolean emptyPos(int row, int col){
    return (labyrinth[row][col] == EMPTY_CHAR);
}

public boolean monsterPos(int row, int col){
    return (labyrinth[row][col] == MONSTER_CHAR);
}

public boolean exitPos(int row, int col){
    return (labyrinth[row][col] == EXIT_CHAR);
}

public boolean combatPos(int row, int col){
    return (labyrinth[row][col] == COMBAT_CHAR);
}

public boolean canStepOn(int row, int col){
    return (posOK(row,col) && (emptyPos(row,col) || monsterPos(row,col) || exitPos(row,col)));
}

public void updateOldPos(int row, int col){
    if(posOK(row, col)){
        if(labyrinth[row][col] == COMBAT_CHAR){
            labyrinth[row][col] = MONSTER_CHAR;
        }
        else{
            labyrinth[row][col] = EMPTY_CHAR;
        }
    }
}

public int[] dir2Pos(int row, int col, Directions direction) {
    int newRow = row;
    int newCol = col;

    switch (direction) {
        case UP -> newRow = row - 1;
        case DOWN -> newRow = row + 1;
        case LEFT -> newCol = col - 1;
        case RIGHT -> newCol = col + 1;
    }

    return new int[]{newRow, newCol};
}

public int[] randomEmptyPos() {
    int row, col;

    do {
        row = Dice.randomPos(nRows);
        col = Dice.randomPos(nCols);
    } while (labyrinth[row][col] != EMPTY_CHAR);

    return new int[]{row, col};
}

public Monster putPlayer2D(int oldRow, int oldCol, int row, int col, Player player){
    Monster output = null;
    if(canStepOn(row,col)){
        if(posOK(oldRow, oldCol)){
            Player p = players[oldRow][oldCol];
             if(p == player){
                     updateOldPos(oldRow, oldCol);
                     players[oldRow][oldCol] = null;
             }      
        }
        boolean monsterPos = monsterPos(row,col);
        if(monsterPos){
            labyrinth[row][col] = COMBAT_CHAR;
            output = monsters[row][col];
        }
        else{
            char number = player.getNumber();
            labyrinth[row][col] = number;
            
        }
        player = players[row][col];
        player.setPos(row, col);
    }
    return output;
    
    
}




    
}
