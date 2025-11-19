package irrgarten;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author manriquemc
 */
public class Shield {
    
    private float protection;
    private int uses;
    
    public Shield(float protection, int uses){
        this.protection = protection;
        this.uses = uses;
    }
    
    public float protect(){
        if(uses > 0){
            protection--;
            return protection;
        }
        else{
            return 0;
        }
    }
    
    public String to_string(){
        return "S[" + protection + "," + uses + "]";
    }
    
    public boolean discard(){
        Dice resultado = new Dice(); 
        return resultado.discardElement(uses);
    }
}
