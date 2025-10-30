package org.cuatrovientos.aramendiaiker.psp;

/**
 * Modelo: Representa un Tamagotchi.
 * Implementa Runnable para ejecutarse en su propio Hilo (Thread).
 */
public class Tamagotchi implements Runnable {

    // --- Atributos de Estado ---
    private String nombre;
    private int velocidadComer;

    // 'volatile' asegura que los cambios sean visibles entre hilos.
    private volatile int suciedad;
    private volatile boolean estaVivo;
    private volatile int estadoActual; // 0=Ocioso, 1=Comiendo...

    private long tiempoInicio;
    private long ultimoTiempoSuciedad;

    private Thread miHilo;
    // Objeto usado como "candado" para la sincronización.
    private final Object bloqueo = new Object();

    // Tiempos (constantes)
    private final long TIEMPO_VIDA_MS = 300000; // 5 minutos
    private final int TIEMPO_ENSUCIARSE_MS = 20000; // 20 segundos
    private final int TIEMPO_BANIO_MS = 5000; // 5 segundos

    // Constructor (El listener se añadirá en el próximo commit)
    public Tamagotchi(String nombre, int velocidadComer) {
        this.nombre = nombre;
        this.velocidadComer = velocidadComer;
        this.estaVivo = true;
        this.suciedad = 0;
        this.estadoActual = 0; // Ocioso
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
                // Pausa para no consumir 100% de CPU.
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            // Si el hilo es interrumpido (ej. al matar), morirá.
            this.estaVivo = false;
        }
    }

    // --- Getters (para la vista) ---
    public String getNombre() { return nombre; }
    public boolean isVivo() { return estaVivo; }
}