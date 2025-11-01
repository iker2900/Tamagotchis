package org.cuatrovientos.aramendiaiker.psp;

/**
 * Define el contrato de comunicación (Patrón Observer).
 * Permite al Tamagotchi "hablar" sin saber quién le escucha.
 */
public interface TamagotchiListener {
    void onTamagotchiDijo(Tamagotchi t, String mensaje);
    void onTamagotchiMurio(Tamagotchi t, String causa);
    void onEstadoActualizado(Tamagotchi t);
}