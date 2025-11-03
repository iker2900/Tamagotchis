package org.cuatrovientos.aramendiaiker.psp;

/**
 * Excepción personalizada.
 * Se lanza cuando se intenta una acción y el Tamagotchi está ocupado.
 */
public class TamagotchiOcupadoException extends Exception {
    public TamagotchiOcupadoException(String mensaje) {
        super(mensaje);
    }
}