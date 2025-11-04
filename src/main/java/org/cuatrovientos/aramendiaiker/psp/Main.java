package org.cuatrovientos.aramendiaiker.psp;

/**
 * Punto de entrada principal de la aplicación (Lanzador).
 * Su única responsabilidad es crear e iniciar el juego.
 */
public class Main {
    public static void main(String[] args) {
        // Crea una instancia del controlador del juego y lo inicia.
        JuegoTamagotchi juego = new JuegoTamagotchi();
        juego.iniciar();
    }
}