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

    // El listener para comunicarse con el exterior
    private TamagotchiListener listener;

    // Tiempos (constantes)
    private final long TIEMPO_VIDA_MS = 300000;
    private final int TIEMPO_ENSUCIARSE_MS = 20000;
    private final int TIEMPO_BANIO_MS = 5000;

    // Constructor actualizado para recibir el listener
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

    /**
     * Crea e inicia el hilo de vida de este Tamagotchi.
     */
    public void lanzarAlMundo() {
        this.miHilo = new Thread(this, this.nombre);
        this.miHilo.start();
    }

    /**
     * Bucle de vida principal del Tamagotchi. Se ejecuta en un hilo separado.
     */
    @Override
    public void run() {
        try {
            while (this.estaVivo) {
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            this.estaVivo = false;
        }
    }

    // --- Getters (para la vista) ---
    public String getNombre() { return nombre; }
    public boolean isVivo() { return estaVivo; }
}