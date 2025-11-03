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
                Thread.sleep(1000);
                actualizarEstadoVida();
            }
        } catch (InterruptedException e) {
            this.estaVivo = false;
        }
    }

    /**
     * Comprueba y actualiza el estado pasivo (suciedad y edad).
     */
    private void actualizarEstadoVida() {
        synchronized (bloqueo) {
            if (!this.estaVivo) return;

            long ahora = System.currentTimeMillis();

            if (ahora - tiempoInicio > TIEMPO_VIDA_MS) {
                morir("de viejo");
                return;
            }

            if (this.estadoActual == 0) {
                if (ahora - ultimoTiempoSuciedad > TIEMPO_ENSUCIARSE_MS) {
                    this.suciedad++;
                    this.ultimoTiempoSuciedad = ahora;
                    listener.onEstadoActualizado(this);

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
     * Debe ser llamado desde un bloque 'synchronized'.
     */
    private void morir(String causa) {
        if (!this.estaVivo) return;

        this.estaVivo = false;
        this.estadoActual = 99;
        listener.onTamagotchiMurio(this, causa);

        if (this.miHilo != null) {
            this.miHilo.interrupt();
        }
    }

    // --- Getters (para la vista) ---
    public String getNombre() { return nombre; }
    public boolean isVivo() { return estaVivo; }

    public String getEstadoCompleto() {
        return " -> " + nombre + " | Vivo: " + estaVivo + " | Estado: " + getEstadoSimple() + " | Suciedad: " + suciedad + "/10";
    }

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


    /**
     * Acción de alimentar. Tarda un tiempo variable.
     */
    public void alimentar() throws TamagotchiOcupadoException, TamagotchiMuertoException {
        // Sincronizamos el bloque para cambiar el estado
        synchronized (bloqueo) {
            verificarSiPuedeActuar();
            this.estadoActual = 1; // Comiendo
        }

        listener.onTamagotchiDijo(this, "Comienza a comer (tardará " + this.velocidadComer + "ms)");

        try {
            // para no bloquear el hilo de vida (run)
            Thread.sleep(this.velocidadComer);
        } catch (InterruptedException e) {
            morir("interrumpido mientras comía");
        }

        // Volvemos a sincronizar para volver al estado Ocioso
        synchronized (bloqueo) {
            if(this.estaVivo) {
                this.estadoActual = 0; // Ocioso
                listener.onTamagotchiDijo(this, "Finaliza de comer.");
            }
        }
    }

    /**
     * Acción de limpiar. Tarda 5 segundos.
     */
    public void limpiar() throws TamagotchiOcupadoException, TamagotchiMuertoException {
        synchronized (bloqueo) {
            verificarSiPuedeActuar();
            this.estadoActual = 2; // Bañandose
        }

        listener.onTamagotchiDijo(this, "Comienza a bañarse (tardará " + TIEMPO_BANIO_MS + "ms)");

        try {
            Thread.sleep(TIEMPO_BANIO_MS);
        } catch (InterruptedException e) {
            morir("interrumpido mientras se bañaba");
        }

        synchronized (bloqueo) {
            if(this.estaVivo) {
                this.suciedad = 0;
                this.estadoActual = 0; // Ocioso
                listener.onTamagotchiDijo(this, "Finaliza de bañarse. ¡Está limpio! (Suciedad: 0)");
                listener.onEstadoActualizado(this);
            }
        }
    }

    /**
     * Helper interno para comprobar si puede actuar
     */
    private void verificarSiPuedeActuar() throws TamagotchiOcupadoException, TamagotchiMuertoException {
        if (!this.estaVivo) {
            throw new TamagotchiMuertoException(this.nombre + " no puede actuar, está muerto.");
        }
        if (this.estadoActual != 0) { // No está Ocioso
            throw new TamagotchiOcupadoException(this.nombre + " no puede actuar, está ocupado (" + getEstadoSimple() + ").");
        }
    }

}