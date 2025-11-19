/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package irrgarten;

/**
 *
 * @author manriquemc
 */
public class Monster {
    
    private static final int INITIAL_HEALTH = 5;
    private String name;
    private float strength;
    private float intelligence;
    private float health;
    private int row;
    private int col;
    
    public Monster(String name, float intelligence, float strength){
        this.name = name;
        this.intelligence = intelligence;
        this.strength = strength;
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
        return Dice.intensity(strength);
    }
    
    public void setPos(int row, int col){
        this.row = row;
        this.col = col;
    }
    
    public String toString(){
        return "Monster: " + name + ", intelligence: " + intelligence + ", strength" + strength +"\n";
    }
    
    public void gotWounded(){
        health--;
    }
    
    public boolean defend(float receivedAttack){
            boolean isDead = dead();
            if(!isDead){
                float defensiveEnergy = Dice.intensity(intelligence);
                if(defensiveEnergy < receivedAttack){
                    gotWounded();
                    isDead = dead();
                }
            }
            return isDead;
    }
}
