package org.cuatrovientos.aramendiaiker.psp;

/**
 * Modelo: Representa un Tamagotchi.
 * Implementa Runnable para ejecutarse en su propio Hilo (Thread).
 */
public class Tamagotchi implements Runnable {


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

    private int numJuego1, numJuego2, resultadoJuego;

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

    // --- Getters ---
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
        synchronized (bloqueo) {
            verificarSiPuedeActuar();
            this.estadoActual = 1; // Comiendo
        }

        listener.onTamagotchiDijo(this, "Comienza a comer (tardará " + this.velocidadComer + "ms)");

        try {
            Thread.sleep(this.velocidadComer);
        } catch (InterruptedException e) {
            morir("interrumpido mientras comía");
        }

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
     * Inicia el juego. El Tamagotchi solo genera la pregunta.
     * devuelve el string de la pregunta para el cuidador.
     */
    public String iniciarJuego() throws TamagotchiOcupadoException, TamagotchiMuertoException {
        synchronized (bloqueo) {
            verificarSiPuedeActuar();
            this.estadoActual = 3; // Jugando
            generarNuevaPregunta();
            listener.onTamagotchiDijo(this, "¡Quiero jugar!");
            return getPreguntaJuego();
        }
    }

    /**
     * Comprueba la respuesta del jugador.
     * devuelve true si es correcta, false si no.
     */
    public boolean intentarRespuestaJuego(int respuesta) {
        synchronized (bloqueo) {
            if (this.estadoActual != 3) return false; // Ya no está jugando

            if (respuesta == this.resultadoJuego) {
                listener.onTamagotchiDijo(this, "¡Correcto! Qué divertido.");
                this.estadoActual = 0; // Ocioso
                return true;
            } else {
                listener.onTamagotchiDijo(this, "¡Incorrecto! Sigo jugando...");
                generarNuevaPregunta(); // Genera nueva pregunta para el siguiente intento
                return false;
            }
        }
    }

    /**
     * Fuerza al Tamagotchi a volver a estado Ocioso (ej. si el usuario falla el input)
     */
    public void cancelarAccion() {
        synchronized (bloqueo) {
            if (this.estadoActual == 3) { // Si estaba jugando
                listener.onTamagotchiDijo(this, "¡Oh! Bueno, jugamos luego.");
                this.estadoActual = 0; // Ocioso
            }
        }
    }

    /**
     * Mata al Tamagotchi, solo si está ocioso.
     */
    public void matar() throws TamagotchiMuertoException {
        synchronized (bloqueo) {
            if (!this.estaVivo) {
                throw new TamagotchiMuertoException(nombre + " ya estaba muerto.");
            }
            if (this.estadoActual == 0) { // Ocioso
                morir("asesinado por el cuidador");
            } else {
                listener.onTamagotchiDijo(this, "No se puede matar, está ocupado (" + getEstadoSimple() + ").");
            }
        }
    }


    /**
     * Helper interno para chequear si puede actuar.
     */
    private void verificarSiPuedeActuar() throws TamagotchiOcupadoException, TamagotchiMuertoException {
        if (!this.estaVivo) {
            throw new TamagotchiMuertoException(this.nombre + " no puede actuar, está muerto.");
        }
        if (this.estadoActual != 0) { // No está Ocioso
            throw new TamagotchiOcupadoException(this.nombre + " no puede actuar, está ocupado (" + getEstadoSimple() + ").");
        }
    }

    /**
     * Genera una nueva suma (0-4) + (0-4).
     */
    private void generarNuevaPregunta() {
        this.numJuego1 = (int) (Math.random() * 5);
        this.numJuego2 = (int) (Math.random() * 5);
        this.resultadoJuego = numJuego1 + numJuego2;
    }

    /**
     * Devuelve la pregunta actual.
     */
    public String getPreguntaJuego() {
        return "¿Cuánto es " + numJuego1 + " + " + numJuego2 + "? ";
    }
}