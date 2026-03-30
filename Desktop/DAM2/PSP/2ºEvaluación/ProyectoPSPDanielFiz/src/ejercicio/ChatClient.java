package ejercicio;

import java.io.*;
import java.net.*;

/**
 * Cliente de chat asíncrono que se conecta al servidor mediante sockets TCP.
 * Posee un hilo de envío y un hilo de recepción de datos.
 * * @author Daniel Fiz Almansa
 */
public class ChatClient {

    public static void main(String[] args) {
        final String HOST = "localhost";
        final int PUERTO = 5000;

        try {
            Socket socket = new Socket(HOST, PUERTO);
            System.out.println("Conectado exitosamente al servidor.");

            // Hilo para RECEPCIÓN de datos (procedentes del servidor)
            Thread recibir = new Thread(() -> {
                try (BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                    String mensaje;
                    while ((mensaje = entrada.readLine()) != null) {
                        System.out.println("\n[Servidor]: " + mensaje);
                        System.out.print("Tú (Cliente): "); // Prompt visual
                    }
                } catch (IOException e) {
                    System.out.println("\nConexión finalizada por el servidor.");
                }
            });

            // Hilo para ENVÍO de datos (hacia el servidor)
            Thread enviar = new Thread(() -> {
                try (PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
                     BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {
                    
                    String mensaje;
                    while (true) {
                        System.out.print("Tú (Cliente): ");
                        mensaje = teclado.readLine();
                        if (mensaje == null || mensaje.equalsIgnoreCase("/salir")) {
                            break;
                        }
                        salida.println(mensaje);
                    }
                } catch (IOException e) {
                    System.out.println("Error al enviar datos.");
                } finally {
                    try { socket.close(); } catch (IOException e) { e.printStackTrace(); }
                }
            });

            recibir.start();
            enviar.start();

            recibir.join();
            enviar.join();

        } catch (IOException | InterruptedException e) {
            System.err.println("No se pudo establecer conexión con el servidor.");
        }
    }
}