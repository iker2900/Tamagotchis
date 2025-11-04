package org.cuatrovientos.aramendiaiker.psp;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class JuegoTamagotchi implements TamagotchiListener {

    private Scanner scanner;
    private List<Tamagotchi> misTamagotchis;

    public JuegoTamagotchi() {
        this.scanner = new Scanner(System.in);
        this.misTamagotchis = new ArrayList<>();
    }

    /**
     * Método principal que contiene el bucle principal.
     */
    public void iniciar() {
        imprimirSistema("Lanzando tamagotchis al mundo...");

        // Creamos los Tamagotchis y les pasamos 'this' (esta clase) como listener
        Tamagotchi t1 = new Tamagotchi("Pikachu", 7000, this);
        Tamagotchi t2 = new Tamagotchi("Snorlax", 2000, this);
        Tamagotchi t3 = new Tamagotchi("Charmander", 4000, this);

        misTamagotchis.add(t1);
        misTamagotchis.add(t2);
        misTamagotchis.add(t3);

        // Lanzamos sus hilos de vida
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
                    case 1: // accAlimentar();
                        imprimirSistema("Acción 'Alimentar' (pendiente de implementar)");
                        break;
                    case 2: // accLimpiar();
                        imprimirSistema("Acción 'Limpiar' (pendiente de implementar)");
                        break;
                    case 3: // accJugar();
                        imprimirSistema("Acción 'Jugar' (pendiente de implementar)");
                        break;
                    case 4: // accComprobarEstado();
                        imprimirSistema("Acción 'Ver Estado' (pendiente de implementar)");
                        break;
                    case 5: // accMatar();
                        imprimirSistema("Acción 'Matar' (pendiente de implementar)");
                        break;
                    case 0:
                        seguirCuidando = false;
                        // matarATodos();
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

    // --- Métodos del Listener ---
    // Aquí es donde el Tamagotchi "habla"

    @Override
    public void onTamagotchiDijo(Tamagotchi t, String mensaje) {
        // Usamos \n para que el aviso no se mezcle con el input del usuario
        System.out.println("\nAVISO (" + t.getNombre() + "): " + mensaje);
    }

    @Override
    public void onTamagotchiMurio(Tamagotchi t, String causa) {
        System.out.println("\n¡¡MUERTE!! (" + t.getNombre() + "): Ha muerto " + causa + ". Adiós.");
    }

    @Override
    public void onEstadoActualizado(Tamagotchi t) {
        // Silencioso por defecto para no saturar la consola

    }


    private void imprimirError(String mensaje) {
        System.err.println("ERROR (Cuidador): " + mensaje);
    }

    private void imprimirSistema(String mensaje) {
        System.out.println("SISTEMA: " + mensaje);
    }
}