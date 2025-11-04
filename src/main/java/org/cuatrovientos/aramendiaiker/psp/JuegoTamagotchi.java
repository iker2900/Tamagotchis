package org.cuatrovientos.aramendiaiker.psp;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * CONTROLADOR y VISTA (Consola):
 * - Gestiona el bucle principal del juego.
 * - Maneja el 'Scanner' (input).
 * - Implementa 'TamagotchiListener' para manejar el 'System.out.println' (output).
 */
public class JuegoTamagotchi implements TamagotchiListener {

    private Scanner scanner;
    private List<Tamagotchi> misTamagotchis;

    public JuegoTamagotchi() {
        this.scanner = new Scanner(System.in);
        this.misTamagotchis = new ArrayList<>();
    }

    /**
     * Método principal que contiene el bucle del juego (Game Loop).
     */
    public void iniciar() {
        imprimirSistema("Lanzando tamagotchis al mundo...");

        Tamagotchi t1 = new Tamagotchi("Pikachu", 7000, this);
        Tamagotchi t2 = new Tamagotchi("Snorlax", 2000, this);
        Tamagotchi t3 = new Tamagotchi("Charmander", 4000, this);

        misTamagotchis.add(t1);
        misTamagotchis.add(t2);
        misTamagotchis.add(t3);

        for (Tamagotchi t : misTamagotchis) {
            t.lanzarAlMundo();
        }

        // Bucle principal del Cuidador
        boolean seguirCuidando = true;
        while (seguirCuidando) {
            mostrarMenu();
            try {
                int opcion = scanner.nextInt();
                switch (opcion) {
                    case 1: accAlimentar(); break;
                    case 2: accLimpiar(); break;
                    case 3: accJugar(); break;
                    case 4: accComprobarEstado(); break;
                    case 5: accMatar(); break;
                    case 0:
                        seguirCuidando = false;
                        matarATodos(); // Intentar matar a todos al salir
                        break;
                    default:
                        imprimirError("Opción no válida.");
                }
                Thread.sleep(500); // Pausa para el cuidador
            } catch (InputMismatchException e) {
                imprimirError("Debes introducir un número válido.");
                scanner.next(); // Limpia el buffer
            } catch (InterruptedException e) {
                imprimirError("El cuidador ha sido interrumpido. Saliendo.");
                seguirCuidando = false;
            }
        }

        imprimirSistema("El cuidador se va. El programa ha terminado.");
        scanner.close();
    }

    /**
     * Muestra el menú de opciones.
     */
    private void mostrarMenu() {
        System.out.println("\n========================================");
        System.out.println("====== MENÚ DEL CUIDADOR DE TAMAGOTCHIS ======");
        System.out.println("1. Alimentar   2. Limpiar   3. Jugar");
        System.out.println("4. Ver Estado   5. Matar     0. Salir");
        System.out.print("Elige una opción: ");
    }

    /**
     * Pide al usuario que seleccione un Tamagotchi y lo devuelve.
     * Devuelve el Tamagotchi seleccionado, o null si la selección es inválida.
     */
    private Tamagotchi seleccionarTamagotchi() {
        System.out.println("¿Con qué Tamagotchi quieres interactuar?");
        for (int i = 0; i < misTamagotchis.size(); i++) {
            // Muestra el estado para ayudar al usuario a elegir
            System.out.println(i + ". " + misTamagotchis.get(i).getNombre() + " (" + misTamagotchis.get(i).getEstadoSimple() + ")");
        }
        System.out.print("Elige un número: ");

        try {
            int indice = scanner.nextInt();
            if (indice < 0 || indice >= misTamagotchis.size()) {
                imprimirError("Índice incorrecto.");
                return null;
            }
            return misTamagotchis.get(indice);
        } catch (InputMismatchException e) {
            imprimirError("Error: Introduce un número válido.");
            scanner.next(); // Limpia buffer
            return null;
        }
    }

    /**
     * Gestiona la acción de alimentar.
     */
    private void accAlimentar() {
        Tamagotchi t = seleccionarTamagotchi();
        if (t == null) return; // Selección fallida
        try {
            t.alimentar();
        } catch (TamagotchiOcupadoException | TamagotchiMuertoException e) {
            imprimirError(e.getMessage());
        }
    }

    /**
     * Gestiona la acción de limpiar.
     */
    private void accLimpiar() {
        Tamagotchi t = seleccionarTamagotchi();
        if (t == null) return;
        try {
            t.limpiar();
        } catch (TamagotchiOcupadoException | TamagotchiMuertoException e) {
            imprimirError(e.getMessage());
        }
    }

    /**
     * Gestiona la acción de jugar.
     * Contiene el bucle para pedir la respuesta.
     */
    private void accJugar() {
        Tamagotchi t = seleccionarTamagotchi();
        if (t == null) return;
        try {
            String pregunta = t.iniciarJuego();
            boolean acertado = false;

            // El bucle de juego se maneja aquí
            while (!acertado && t.isVivo()) {
                System.out.print("PREGUNTA (" + t.getNombre() + "): " + pregunta);
                int respuesta = scanner.nextInt();

                acertado = t.intentarRespuestaJuego(respuesta);
                if(!acertado && t.isVivo()) {
                    pregunta = t.getPreguntaJuego(); // Obtiene la nueva pregunta
                }
            }
        } catch (TamagotchiOcupadoException | TamagotchiMuertoException e) {
            imprimirError(e.getMessage());
        } catch (InputMismatchException e) {
            imprimirError("Respuesta no válida. El juego se cancela.");
            scanner.next(); // Limpiar buffer
            t.cancelarAccion(); // Devuelve al Tamagotchi a "Ocioso"
        }
    }

    /**
     * Gestiona la acción de matar.
     */
    private void accMatar() {
        Tamagotchi t = seleccionarTamagotchi();
        if (t == null) return;
        try {
            t.matar();
        } catch (TamagotchiMuertoException e) {
            imprimirError(e.getMessage());
        }
    }

    /**
     * Muestra el estado de todos los Tamagotchis.
     */
    private void accComprobarEstado() {
        imprimirSistema("--- ESTADO DE TODOS LOS TAMAGOTCHIS ---");
        for (Tamagotchi t : misTamagotchis) {
            System.out.println(t.getEstadoCompleto());
        }
    }

    /**
     * Intenta matar a todos los Tamagotchis al salir.
     */
    private void matarATodos() {
        imprimirSistema("Saliendo... matando a todos los Tamagotchis restantes.");
        for (Tamagotchi t : misTamagotchis) {
            if (t.isVivo()) {
                try {
                    t.matar(); // Intenta matarlo (solo funciona si está ocioso)
                } catch (TamagotchiMuertoException e) {
                    // Ignorar, ya estaba muerto o murió
                }
            }
        }
    }

    @Override
    public void onTamagotchiDijo(Tamagotchi t, String mensaje) {
        System.out.println("\nAVISO (" + t.getNombre() + "): " + mensaje);
    }

    @Override
    public void onTamagotchiMurio(Tamagotchi t, String causa) {
        System.out.println("\n¡¡MUERTE!! (" + t.getNombre() + "): Ha muerto " + causa + ". Adiós.");
    }

    @Override
    public void onEstadoActualizado(Tamagotchi t) {
        // Silencioso por defecto
    }
    private void imprimirError(String mensaje) {
        System.err.println("ERROR (Cuidador): " + mensaje);
    }

    private void imprimirSistema(String mensaje) {
        System.out.println("SISTEMA: " + mensaje);
    }
}