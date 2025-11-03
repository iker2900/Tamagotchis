package org.cuatrovientos.aramendiaiker.psp;

/**
 * Excepción personalizada.
 * Se lanza cuando se intenta una acción y el Tamagotchi está muerto.
 */
public class TamagotchiMuertoException extends Exception {
    public TamagotchiMuertoException(String mensaje) {
        super(mensaje);
    }
}