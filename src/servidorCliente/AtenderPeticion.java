package servidorCliente;

import java.io.*;
import java.util.*;

import componentes.*;

public class AtenderPeticion implements Runnable 
{
    private JugadorConexion jugadorConexion;
    private List<JugadorConexion> jugadores;
    private Partida partida;
    
    public AtenderPeticion(JugadorConexion j, Partida partida, List<JugadorConexion> jugadores) 
    {
        this.jugadorConexion = j;
        this.jugadores = jugadores;
        this.partida = partida;
    }
    
    @Override
    public void run()
    {
        Jugador j = null;

        try 
        {
        	String nombre;
            synchronized (Servidor.class) 
            {
                Servidor.contadorJugadores++;
                nombre = "Jugador" + Servidor.contadorJugadores;
            }
            j = new Jugador(nombre);
            jugadorConexion.setJugador(j);
            jugadorConexion.enviarMensaje("Conectado correctamente");
            jugadorConexion.enviarMensaje("NOMBRE_ASIGNADO:" + nombre);
            System.out.println("Jugador conectado: " + nombre);

            synchronized (Servidor.class) 
            {
                partida.añadirJugador(j);
                Servidor.latch.countDown();
                System.out.println("Latch restante = " + Servidor.latch.getCount());
            }

            Servidor.latch.await(); 

            synchronized (Servidor.class)
            {
                if (!Servidor.partidaIniciada) 
                {
                    Servidor.partidaIniciada = true;
                    partida.iniciar();

                    System.out.println("Jugadores en partida:");
                    for (Jugador jug : partida.getJugadores()) 
                    {
                        System.out.println(" - " + jug.getNombre());
                    }

                    for (JugadorConexion jc : jugadores) 
                    {
                        Jugador jj = jc.getJugador();
                        System.out.println("Enviando inicio a conexión, jugador=" +
                                (jj != null ? jj.getNombre() : "null"));
                        if (jj == null) continue;

                        jc.enviarMensaje("PARTIDA_INICIADA");
                        jc.enviarMensaje("CARTAS:" + jj.mostrarCartas());
                        jc.enviarMensaje("JUGADORES:" + partida.getJugadores().toString());

                        if (partida.getJugadorEnTurno() == jj) 
                        {
                            jc.enviarMensaje("TU_TURNO");
                        } 
                        else 
                        {
                            jc.enviarMensaje("TURNO:" + partida.getJugadorEnTurno().getNombre());
                        }
                    }
                }
            }

            while (true) 
            {
                synchronized (partida)
                {
                    while (!partida.juegoTerminado() && partida.getJugadorEnTurno() != j) 
                    {
                        partida.wait();
                    }
                    if (partida.juegoTerminado()) break;
                }

                String comando = null;
                try 
                {
                    Object obj = jugadorConexion.getInputStream().readObject();
                    if (obj instanceof String)
                    {
                        comando = (String) obj;
                    } 
                    else 
                    {
                        continue;
                    }
                }
                catch (IOException e) 
                {
                    System.out.println("Error leyendo de " + j.getNombre() + ": " + e.getMessage());
                    synchronized (partida) 
                    {
                        j.setDescartado(true);
                        pasarTurno();
                        partida.notifyAll();
                    }
                    return;
                } 
                catch (ClassNotFoundException e) 
                {
					e.printStackTrace();
				}

                if (j.cartasMano() == 0 && !j.estaDescartado()) 
                {
                    j.setDescartado(true);
                    int puesto = partida.getPuesto(j);
                    int pts = partida.getPuntos(j);
                    notificarTodos("DESCARTADO:" + j.getNombre() + ":" + puesto + ":" + pts);
                    jugadorConexion.enviarMensaje("¡ENHORABUENA! Te has descartado. Puesto " + puesto
                                                  + " con " + pts + " familias. Cerrando conexión...");
                }

                if (comando != null && comando.startsWith("PEDIR:"))
                {
                    procesarPeticion(comando);
                }

                synchronized (partida) 
                {
                    if (partida.juegoTerminado()) 
                    {
                        StringBuilder sb = new StringBuilder("RESULTADOS_FINALES:");
                        for (Jugador jug : partida.getJugadores()) 
                        {
                            sb.append(jug.getNombre())
                              .append(":")
                              .append(partida.getPuntos(jug))
                              .append(";");
                        }
                    	System.out.println("Enviando RESULTADOS_FINALES a todos: " + sb);
                        for (JugadorConexion jc : jugadores)
                        {
                            jc.enviarMensaje("PARTIDA_TERMINADA");
                            jc.enviarMensaje(sb.toString());
                        }
                        return;
                    }
                }
            }

        } 
        catch (InterruptedException e)
        {
			e.printStackTrace();
		} 
        finally 
        {
            jugadorConexion.cerrar();
        }
    }


	
	private void procesarPeticion(String mensaje) 
	{
	    String msg = mensaje.trim();
	    if (!msg.toUpperCase().startsWith("PEDIR:")) {
	        jugadorConexion.enviarMensaje("ERROR:Comando no válido");
	        jugadorConexion.enviarMensaje("TU_TURNO");
	        return;
	    }

	    String[] partes = msg.split(":", 4);
	    if (partes.length != 4) 
	    {
	        jugadorConexion.enviarMensaje("ERROR:Formato incorrecto");
	        jugadorConexion.enviarMensaje("TU_TURNO");
	        return;
	    }

	    int idObjetivo;
	    try 
	    {
	        idObjetivo = Integer.parseInt(partes[1].trim()) - 1;
	    }
	    catch (NumberFormatException e)
	    {
	        jugadorConexion.enviarMensaje("ERROR:ID inválido");
	        jugadorConexion.enviarMensaje("TU_TURNO");
	        return;
	    }

	    if (idObjetivo < 0 || idObjetivo >= partida.getJugadores().size()) 
	    {
	        jugadorConexion.enviarMensaje("ERROR:Jugador no existe");
	        jugadorConexion.enviarMensaje("TU_TURNO");
	        return;
	    }

	    String familia = partes[2].trim();
	    String parentesco = partes[3].trim();
	    boolean obtuvoCarta = false;
	    boolean completoFamilia = false;
        Jugador j = jugadorConexion.getJugador();

	    synchronized (partida) 
	    {
	        obtuvoCarta = partida.pedirCarta(idObjetivo, familia, parentesco);
		    Jugador objetivo = partida.getJugadores().get(idObjetivo);
		    
	        if (obtuvoCarta)
	        {
	        	if (j.familiaCompleta(familia))
	        	{
	        		List<Carta> familiaCompletaCartas = j.tomarFamilia(familia);
	        		partida.addDescartadas(familiaCompletaCartas);
	        		partida.sumarPunto(j);
	        		
	        		completoFamilia = true;
	        		
	        		String resultado = obtuvoCarta ? "OBTUVISTE" : "FALLO";
	        	    jugadorConexion.enviarMensaje("RESULTADO:" + j.getNombre() + ":" + resultado + ":" + familia + ":" + parentesco);
	        	    
	    	        notificarTodos("FAMILIA_COMPLETADA:" + j.getNombre() + ":" + familia.toUpperCase());
	    	        jugadorConexion.enviarMensaje("¡FELICIDADES! Completaste " + familia.toUpperCase() + " → +1 PUNTO");
	    	        jugadorConexion.enviarMensaje("Puntos: " + partida.getPuntos(j));
	        	}
	        }
	        if (j.cartasMano()==0 )
	        {		    
	    		j.setDescartado(true);  
	    		notificarTodos("DESCARTADO:" + j.getNombre());
		    	jugadorConexion.enviarMensaje("¡ENHORABUENA! Te has quedado sin cartas"); 
	        }
	        if (objetivo.cartasMano() == 0 && !objetivo.estaDescartado()) 
	    	{    
	    		objetivo.setDescartado(true);  
	    		int puesto = partida.getPuesto(objetivo);    
	    		int pts = partida.getPuntos(objetivo);  
	    		notificarTodos("DESCARTADO:" + objetivo.getNombre() + ":" + puesto + ":" + pts); 
	    	}
	        if (!obtuvoCarta || j.estaDescartado()) 
	        {
	            pasarTurno();  
	        }
	        
	        partida.notifyAll(); 
	        
	        for (JugadorConexion jc : jugadores) 
	        {
	            jc.enviarMensaje("CARTAS:" + jc.getJugador().mostrarCartas());
	        }
	    }
	    if (!completoFamilia)
	    {
		    String resultado = obtuvoCarta ? "OBTUVISTE" : "FALLO";
		    jugadorConexion.enviarMensaje("RESULTADO:" + j.getNombre() + ":" + resultado + ":" + familia + ":" + parentesco);
	    }

	    for (JugadorConexion jc : jugadores) 
	    {
	        jc.enviarMensaje("CARTAS:" + jc.getJugador().mostrarCartas());
	    }

	    if (obtuvoCarta && j.cartasMano() > 0)
	    {
	        jugadorConexion.enviarMensaje("TU_TURNO");
	    }
	}
	
	private void notificarTodos(String msg) 
	{
        for (JugadorConexion jc : jugadores) 
        {
            jc.enviarMensaje(msg);
        }
    }
	
	private void pasarTurno()
	{
		synchronized (partida) 
		{    
	        partida.avanzarTurno(); 
	
	        Jugador siguiente = partida.getJugadorEnTurno();
	        
	        
	        if (siguiente != null && siguiente.cartasMano() > 0 && !siguiente.estaDescartado()) 
	        {
	            notificarTodos("TURNO:" + siguiente.getNombre());

	            for (JugadorConexion jc : jugadores) {
	                if (jc.getJugador() == siguiente) {
	                    jc.enviarMensaje("TU_TURNO");
	                    break;
	                }
	            }
	        }
	        partida.notifyAll(); 
	    }
    }
	
	private static void mostrarMisCartas (String datos)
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

        for (Map.Entry<String, List<String>> entry : porFamilia.entrySet()) 
        {
            System.out.printf("  %s → %s%n", entry.getKey(), String.join(", ", entry.getValue()));
        }
        System.out.println();
    }

}