package ejercicio;

import java.io.*;
import java.net.*;

/**
 * Servidor de chat asíncrono que utiliza sockets TCP.
 * Implementa dos hilos para permitir el envío y recepción de datos simultáneos.
 * * @author Daniel Fiz Almansa
 */
public class ChatServer {

    public static void main(String[] args) {
        final int PUERTO = 5000;

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor a la escucha en el puerto " + PUERTO);
            System.out.println("Esperando a que el cliente se conecte...");

            Socket socket = servidor.accept();
            System.out.println("Cliente conectado desde: " + socket.getInetAddress());

            // Hilo para RECEPCIÓN de datos (procedentes del cliente)
            Thread recibir = new Thread(() -> {
                try (BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                    String mensaje;
                    while ((mensaje = entrada.readLine()) != null) {
                        System.out.println("\n[Cliente]: " + mensaje);
                        System.out.print("Tú (Servidor): "); // Prompt visual
                    }
                } catch (IOException e) {
                    System.out.println("\nConexión cerrada por el cliente.");
                }
            });

            // Hilo para ENVÍO de datos (hacia el cliente)
            Thread enviar = new Thread(() -> {
                try (PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
                     BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {
                    
                    String mensaje;
                    while (true) {
                        System.out.print("Tú (Servidor): ");
                        mensaje = teclado.readLine();
                        if (mensaje == null || mensaje.equalsIgnoreCase("/salir")) {
                            break;
                        }
                        salida.println(mensaje);
                    }
                } catch (IOException e) {
                    System.out.println("Error al enviar mensaje.");
                } finally {
                    try { socket.close(); } catch (IOException e) { e.printStackTrace(); }
                }
            });

            recibir.start();
            enviar.start();

            // Esperar a que los hilos terminen para cerrar el programa
            recibir.join();
            enviar.join();

        } catch (IOException | InterruptedException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }
}