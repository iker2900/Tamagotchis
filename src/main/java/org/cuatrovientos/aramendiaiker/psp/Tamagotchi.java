package org.cuatrovientos.aramendiaiker.psp;

/**
 * Modelo: Representa un Tamagotchi.
 * Implementa Runnable para ejecutarse en su propio Hilo (Thread).
 */
public class Tamagotchi implements Runnable {

    // --- Atributos de Estado ---
    private String nombre;
    private int velocidadComer;

    private volatile int suciedad;
    private volatile boolean estaVivo;
    private volatile int estadoActual;

    private long tiempoInicio;
    private long ultimoTiempoSuciedad;

    private Thread miHilo;
    private final Object bloqueo = new Object();

    private TamagotchiListener listener;

    // Tiempos (constantes)
    private final long TIEMPO_VIDA_MS = 300000;
    private final int TIEMPO_ENSUCIARSE_MS = 20000;
    private final int TIEMPO_BANIO_MS = 5000;

    public Tamagotchi(String nombre, int velocidadComer, TamagotchiListener listener) {
        this.nombre = nombre;
        this.velocidadComer = velocidadComer;
        this.listener = listener;
        this.estaVivo = true;
        this.suciedad = 0;
        this.estadoActual = 0;
        this.tiempoInicio = System.currentTimeMillis();
        this.ultimoTiempoSuciedad = System.currentTimeMillis();
    }

    public void lanzarAlMundo() {
        this.miHilo = new Thread(this, this.nombre);
        this.miHilo.start();
    }

    /**
     * Bucle de vida principal del Tamagotchi.
     */
    @Override
    public void run() {
        try {
            while (this.estaVivo) {
                Thread.sleep(1000); // Revisa el estado cada segundo
                actualizarEstadoVida();
            }
        } catch (InterruptedException e) {
            this.estaVivo = false;
        }
    }

    /**
     * Comprueba y actualiza el estado pasivo (suciedad y edad).
     * Este método se llama desde el hilo 'run()'.
     */
    private void actualizarEstadoVida() {


        synchronized (bloqueo) {
            if (!this.estaVivo) return;

            long ahora = System.currentTimeMillis();

            // 1. Lógica de Tiempo de Vida (5 minutos)
            if (ahora - tiempoInicio > TIEMPO_VIDA_MS) {
                morir("de viejo");
                return;
            }

            // 2. Lógica de Suciedad (Solo si está Ocioso)
            if (this.estadoActual == 0) {
                if (ahora - ultimoTiempoSuciedad > TIEMPO_ENSUCIARSE_MS) {
                    this.suciedad++;
                    this.ultimoTiempoSuciedad = ahora;
                    listener.onEstadoActualizado(this); // Notifica al listener

                    if (this.suciedad == 5) {
                        listener.onTamagotchiDijo(this, "¡Empiezo a estar muy sucio!");
                    } else if (this.suciedad >= 10) {
                        morir("de suciedad");
                    }
                }
            }
        }
    }

    /**
     * Método privado para gestionar la muerte.
     */
    private void morir(String causa) {
        if (!this.estaVivo) return; // Evita muertes múltiples

        this.estaVivo = false;
        this.estadoActual = 99; // Estado "Muerto"
        listener.onTamagotchiMurio(this, causa); // Notifica al listener

        if (this.miHilo != null) {
            this.miHilo.interrupt(); // Interrumpe el Thread.sleep() en run()
        }
    }

    // --- Getters ---
    public String getNombre() { return nombre; }
    public boolean isVivo() { return estaVivo; }

    /**
     * Devuelve una cadena formateada con el estado completo.
     */
    public String getEstadoCompleto() {
        return " -> " + nombre + " | Vivo: " + estaVivo + " | Estado: " + getEstadoSimple() + " | Suciedad: " + suciedad + "/10";
    }

    /**
     * Devuelve el nombre simple del estado actual.
     */
    public String getEstadoSimple() {
        switch (estadoActual) {
            case 0: return "Ocioso";
            case 1: return "Comiendo";
            case 2: return "Bañandose";
            case 3: return "Jugando";
            case 99: return "Muerto";
            default: return "Desconocido";
        }
    }
}