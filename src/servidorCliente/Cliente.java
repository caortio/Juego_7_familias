package servidorCliente;

import java.io.*;
import java.net.*;
import java.util.*;

public class Cliente 
{
	public static void main(String [] args)
	{
		try (Socket socket = new Socket("localhost", 8888);
			 ObjectOutputStream enviar = new ObjectOutputStream(socket.getOutputStream());
			 ObjectInputStream lector = new ObjectInputStream(socket.getInputStream()))
		{
			enviar.flush();
			Scanner scanner = new Scanner(System.in);
			System.out.println("Bienvenido al juego de las 7 familias. Por favor, introduce tu nombre");
			String nombre = scanner.nextLine().trim();
			
			while (nombre.isEmpty())
			{
				System.out.println("Nombre vacío. Introducelo de nuevo por favor");
				nombre = scanner.nextLine().trim();
			}
			enviar.writeObject(nombre);
			enviar.flush();
			
			System.out.println("Esperando a los demás jugadores...");
			
			while (true)
			{
			    try
			    {
			        String respuesta = (String) lector.readObject();
			        procesarMensaje(respuesta);

			        if (respuesta.equals("PARTIDA_TERMINADA") || respuesta.contains("TU_TURNO")) 
			        {
			            if (respuesta.equals("PARTIDA_TERMINADA")) {
			                System.out.println("¡Gracias por jugar! Cerrando...");
			                return; 
			            }
			            break;
			        }
			    } catch (EOFException e) {
			        System.out.println("\n¡Partida terminada por el servidor!");
			        return;
			    } catch (IOException | ClassNotFoundException e) {
			        System.out.println("\nConexión cerrada.");
			        return;
			    }
			}

			while (true)
			{
			    System.out.print("Tu jugada → ");
			    String comando = scanner.nextLine();
			    if (comando.equalsIgnoreCase("salir")) break;

			    enviar.writeObject(comando);
			    enviar.flush();

			    while (true)
			    {
			    	try 
			    	{
			            String respuesta = (String) lector.readObject();
			            procesarMensaje(respuesta);

			            if (respuesta.equals("PARTIDA_TERMINADA") || respuesta.startsWith("DESCARTADO:")) 
			            {
			                System.out.println(respuesta.startsWith("DESCARTADO:") 
			                    ? "\n" + respuesta.split(":", 3)[1] + " se ha descartado. ¡Tú también has terminado!"
			                    : "\n¡Partida terminada!");
			                return; 
			            }
			            if (respuesta.contains("TU_TURNO")) 
			            {
			                break; 
			            }
			        } catch (EOFException e) 
			    	{
			        	e.printStackTrace();
			            System.out.println("\n¡El servidor cerró la partida!");
			            return;
			        } 
			    }
			}
		} catch (IOException | ClassNotFoundException e) 
		{
			e.printStackTrace();
		} 
	}
	
	private static void procesarMensaje(String mensaje) 
	{
        String[] partes = mensaje.split(":", 2);
        String comando = partes[0];

        switch (comando) 
        {
            case "OK":
                System.out.println("¡Conectado como " + partes[1] + "!");
                break;

            case "PARTIDA_INICIADA":
                System.out.println("¡PARTIDA EMPEZADA!");
                break;

            case "CARTAS":
                mostrarMisCartas(partes[1]);
                break;

            case "JUGADORES":
                System.out.println("Jugadores en partida: " + partes[1]);
                break;

            case "TU_TURNO":
                System.out.println("¡ES TU TURNO! Escribe:  PEDIR:id:familia:parentesco");
                System.out.println("Ejemplo: PEDIR:2:Mejicana:Hijo");
                System.out.println("id es el número de jugador al que pedir la carta");
                System.out.println("Familias disponibles: Arabe, Bantu, China, Esquimal, India, Mejicana, Tiroles");
                System.out.println("Parentescos disponibles: Padre, Madre, Hijo, Hija, Abuelo, Abuela");
                System.out.print("→ ");
                break;

            case "TURNO":
                System.out.println("Turno de: " + partes[1]);
                break;

            case "CARTA_OBTENIDA":
                System.out.println("¡Has recibido una carta!");
                break;

            case "FAMILIA_COMPLETADA":
            	if (partes.length < 2) break;
                String info = partes[1];
                String[] datos = info.split(":", 2);
                if (datos.length >= 2) 
                {
                    System.out.println(datos[0] + " ha completado la familia " + datos[1].toUpperCase() + "!!!");
                } 
                else
                {
                    System.out.println(info + " ha completado una familia!!!");
                }
                break;
                
            case "DESCARTADO":
            	if(partes.length < 2) break;
                String[] p = partes[1].split(":", 3);
                if (p.length >= 3)
                {
                    System.out.println("¡" + p[0] + " se ha descartado! Puesto " + p[1] + " con " + p[2] + " familias");
                } 
                else 
                {
                    System.out.println(partes[1] + " se ha descartado!");
                }
                break;

            case "PARTIDA_TERMINADA":
                System.out.println("\n¡PARTIDA TERMINADA!");
                break;

            default:
                if (mensaje.startsWith("ERROR:")) 
                {
                    System.out.println("Error: " + partes[1]);
                } 
                else
                {
                    System.out.println(mensaje);
                }
                break;
        }
    }

    private static void mostrarMisCartas(String datos)
    {
        System.out.println("\nTUS CARTAS:");
        String[] cartas = datos.split(";");
        Map<String, List<String>> porFamilia = new HashMap<>();

        for (String c : cartas) 
        {
            if (c.trim().isEmpty()) continue;
            String[] pc = c.split("-");
            String familia = pc[0];
            String rol = pc[1];
            porFamilia.computeIfAbsent(familia, k -> new ArrayList<>()).add(rol);
        }

        for (Map.Entry<String, List<String>> entry : porFamilia.entrySet()) {
            System.out.printf("  %s → %s%n", entry.getKey(), String.join(", ", entry.getValue()));
        }
        System.out.println();
    }
}