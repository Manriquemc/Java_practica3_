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
public class Player {
    
    private static final int MAX_WEAPONS = 2;
    private static final int MAX_SHIELDS = 3;
    private static final int INITIAL_HEALTH = 10;
    private static final int HITS2LOSE = 3;
    private String name;
    private char number;
    private float intelligence;
    private float strength;
    private float health;
    private int row;
    private int col;
    private int consecutiveHits = 0;
    private ArrayList<Shield> shields;
    private ArrayList<Weapon> weapons;
    
    public Player(char number, float intelligence, float strength){
        this.number = number;
        this.intelligence = intelligence;
        this.strength = strength;
    }
    
    public void resurrect(){
        weapons = new ArrayList<>();
        shields = new ArrayList<>();
        health = INITIAL_HEALTH;
        consecutiveHits = 0;
    }
    
    public void setPos(int row, int col){
        this.row = row;
        this.col = col;
    }
    
    public boolean dead(){
        if(health == 0){
            return true;
        }
        else{
            return false;
        }
    }
    
    public float attack(){
        return (strength + sumWeapons());
    }
    
    public float sumWeapons(){
        float suma = 0;
        for(int i=0; i<weapons.size(); i++){
            suma += weapons.get(i).attack();
        }
        return suma;
    }
    
    public boolean defend(float receivedAttack){
        return manageHit(receivedAttack);
    }
    
    public String toString(){
        return "Player#" + number + ", intelligence: " + intelligence + ", strength" + strength + "\n";
    }
    
    public Weapon newWeapon(){
        float power = Dice.weaponPower();
        int uses = Dice.usesLeft();
        return new Weapon(power, uses);
    }
    
    public Shield newShield(){
        float protection = Dice.shieldPower();
        int uses = Dice.usesLeft();
        return new Shield(protection, uses);
    }
    
    public float defensiveEnergy(){
        return (intelligence + sumShields());
    }

    public float sumShields(){
        float suma = 0;
        for(int i=0; i<shields.size(); i++){
            suma += shields.get(i).protect();
        }
        return suma;
    }
    
    public void resetHits(){
        consecutiveHits = 0;
    }
    
    public void gotWounded(){
        health--;
    }
    
    public void incConsecutiveHits(){
        consecutiveHits++;
    }
    
   public Directions move(Directions direction, Directions[] validMoves) {
    int size = validMoves.length;  
    boolean contained = false;


    for (int i = 0; i < size; i++) {
        if (validMoves[i] == direction) {
            contained = true;
            break;
        }
    }

    
    if (size > 0 && !contained) {
        Directions firstElement = validMoves[0];  
        return firstElement;
    }

    return direction;
}

    
    public void receiveReward(){
        int wreward = Dice.weaponsReward();
        int sreward = Dice.shieldsReward();
        for(int i=0; i<wreward; i++){
            Weapon wnew = newWeapon();
            receiveWeapon(wnew);
        }
        for(int i=0; i<sreward; i++){
            Shield snew = newShield();
            receiveShield(snew);
        }
        int extraHealth = Dice.healthReward();
        health += extraHealth;
    }
    
    public void receiveWeapon(Weapon w){
        for(int i=0; i<weapons.size(); i++){
               Weapon wi = weapons.get(i);
               boolean discard = wi.discard();
               if(discard){
                   weapons.remove(i);
                   i--;
               }
               if(weapons.size() < MAX_WEAPONS){
                   weapons.add(w);
               }
        }
    }
    
    public void receiveShield(Shield s){
        for(int i=0; i<shields.size(); i++){
            Shield si = shields.get(i);
                boolean discard = si.discard();
                if(discard){
                        shields.remove(i);
                        i--;
                }
                int size = shields.size();
                if(size > MAX_SHIELDS){
                    shields.add(s);
                }
        }
    }
    
    public boolean manageHit(float receivedAttack){
           float defense = defensiveEnergy();
           if(defense < receivedAttack){
               gotWounded();
               incConsecutiveHits();
           }
           else{
               resetHits();
           }
           if((consecutiveHits == HITS2LOSE) || (dead())){
               resetHits();
               return true;
           }
           else{
               return false;
           }
    }
    
    public char getNumber(){
        return number;
    }
    
    public int getRow(){
        return row;
    }
    
    public int getCol(){
        return col;
    }
    
    
    
}
