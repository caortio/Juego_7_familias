package servidorCliente;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

import componentes.*;

public class Servidor {
    private static final int PUERTO = 8888;
    static final int MAX_JUGADORES = 4;
    static int contadorJugadores = 0;

    static Partida partida = new Partida(new ArrayList<>());
    static List<JugadorConexion> jugadoresConectados = Collections.synchronizedList(new ArrayList<>());
    static CountDownLatch latch = new CountDownLatch(MAX_JUGADORES);
	public static boolean partidaIniciada = false;

    public static void main(String[] args) 
    {
        ExecutorService pool = Executors.newCachedThreadPool();
        try (ServerSocket server = new ServerSocket(PUERTO)) 
        {
            System.out.println("=== SERVIDOR 7 FAMILIAS === Esperando jugadores...");

            while (true)
            {
            	try 
            	{
	                Socket s = server.accept();
	                JugadorConexion jc = new JugadorConexion(s);
	                jugadoresConectados.add(jc);
	                AtenderPeticion hilo = new AtenderPeticion(jc, partida, jugadoresConectados);
	                pool.execute(hilo);
            	}
            	catch (IOException ex)
            	{
            		ex.printStackTrace();
            	}
            }
        }
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        pool.shutdown();
    }
}