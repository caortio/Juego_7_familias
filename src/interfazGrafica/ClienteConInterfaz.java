package interfazGrafica;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

import componentes.Jugador;
import componentes.Partida;

public class ClienteConInterfaz {

	private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Jugador yo;
    private Partida partida;
    private VentanaJuego ventana;

    public ClienteConInterfaz () 
    {
        try 
        {
            socket = new Socket("localhost", 8888);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            out.flush();

            // Crear jugador local
            partida = new Partida(new ArrayList<>());

            new Thread(() -> {
                try 
                {
                    while (true) 
                    {
                        Object obj = in.readObject();
                        if (!(obj instanceof String)) continue;
                        String msg = (String) obj;
                        System.out.println("[CLIENTE " + (yo != null ? yo.getNombre() : "?") + "] Recibido: " + msg);

                        if (msg.startsWith("NOMBRE_ASIGNADO:"))
                        {
                            String nombre = msg.split(":", 2)[1];
                            yo = new Jugador(nombre);
                            
                            SwingUtilities.invokeLater(() -> {
                                ventana = new VentanaJuego(yo, partida, this);
                            });
                            continue;
                        }
                        
                        if (msg.startsWith("JUGADORES:")) 
                        {
                            String lista = msg.substring("JUGADORES:".length()).trim();
                            lista = lista.replace("[", "").replace("]", "");
                            String[] nombres = lista.split(",");

                            List<Jugador> js = new ArrayList<>();
                            for (String n : nombres) 
                            {
                                String nombre = n.trim();
                                if (nombre.isEmpty()) continue;
                                if (yo != null && nombre.equals(yo.getNombre()))
                                {
                                    js.add(yo);
                                } 
                                else 
                                {
                                    js.add(new Jugador(nombre));
                                }
                            }
                            partida.setJugadores(js);

                            if (ventana != null) 
                            {
                                SwingUtilities.invokeLater(() -> 
                                {
                                    ventana.actualizarListaJugadores();
                                    if (ventana.getPanelPeticion() != null)
                                    {
                                        ventana.getPanelPeticion().actualizarJugadoresDisponibles();
                                    }
                                });
                            }
                            continue;
                        }

                        if (msg.startsWith("RESULTADOS_FINALES:")) 
                        {
                            if (ventana != null) {
                                String finalMsg = msg;
                                SwingUtilities.invokeLater(() -> ventana.actualizarDesdeServidor(finalMsg));
                            }
                            break; 
                        }

                        if (msg.equals("SALIR"))
                        {
                            try
                            {
                                socket.close();
                            }
                            catch (IOException e) 
                            {
                                e.printStackTrace();
                            }
                            break; 
                        }

                        if (ventana != null) 
                        {
                            String finalMsg = msg;
                            SwingUtilities.invokeLater(() -> ventana.actualizarDesdeServidor(finalMsg));
                        }
                    }
                }
                catch (java.io.EOFException eof) 
                {
                    System.out.println("Conexión cerrada por servidor");
                } 
                catch (IOException | ClassNotFoundException e) 
                {
                    e.printStackTrace();
                } 
            }).start();

        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
    }

    public void enviar(String comando) 
    {
        try 
        {
            out.writeObject(comando);
            out.flush();
        } 
        catch (IOException e)
        {
        	e.printStackTrace();
        }
    }
}