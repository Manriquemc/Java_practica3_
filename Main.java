/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package irrgarten.UI;

import irrgarten.Game;


public class Main {
    public static void main(String[] args) {
        int numJugadores = 2;                     // número de jugadores
        Game juego = new Game(numJugadores);      // modelo
        TextUI vista = new TextUI();              // vista
        Controller controlador = new Controller(juego, vista);  // controlador
        controlador.play();                       // arranca el juego
    }
}

