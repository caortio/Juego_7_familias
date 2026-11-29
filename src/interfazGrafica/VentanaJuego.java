package interfazGrafica;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import componentes.Carta;
import componentes.Jugador;
import componentes.Partida;

public class VentanaJuego extends JFrame 
{	
    private final Jugador yo;
    private final Partida partida;
    private final ClienteConInterfaz cliente;
    private final Set<String> familiasDescartadas = new HashSet<>();

    private PanelCartas panelCartas;
    private PanelPeticion panelPeticion;
    private JTextArea areaMensajes;
    private JTextArea areaJugadores;
    private JLabel lblTurno;

    public VentanaJuego(Jugador yo, Partida partida, ClienteConInterfaz cliente) 
    {
        this.yo = yo;
        this.partida = partida;
        this.cliente = cliente;

        setTitle("7 Familias - " + yo.getNombre());
        setSize(1350, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout(15, 15));
        setExtendedState(JFrame.MAXIMIZED_BOTH);  
        setVisible(true);
        
        // ==================== TURNO ====================
        lblTurno = new JLabel("Esperando inicio de partida...", SwingConstants.CENTER);
        lblTurno.setFont(new Font("Arial", Font.BOLD, 26));
        lblTurno.setForeground(new Color(0, 120, 0));
        lblTurno.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(lblTurno, BorderLayout.NORTH);

        // ==================== TUS CARTAS POR FAMILIA ====================
        panelCartas = new PanelCartas();
        JScrollPane scrollCartas = new JScrollPane(panelCartas);
        scrollCartas.setBorder(BorderFactory.createTitledBorder("Tus familias"));
        add(scrollCartas, BorderLayout.CENTER);

        // ==================== INFO + PEDIR + MENSAJES ====================
        JPanel panelDerecha = new JPanel(new BorderLayout(0, 15));
        panelDerecha.setPreferredSize(new Dimension(500, 0));
        panelDerecha.setBackground(Color.WHITE);
        panelDerecha.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Lista de jugadores
        areaJugadores = new JTextArea(5, 5);
        areaJugadores.setEditable(false);
        areaJugadores.setFont(new Font("Consolas", Font.BOLD, 14));
        areaJugadores.setBackground(new Color(245, 245, 245));
        JScrollPane scrollJugadores = new JScrollPane(areaJugadores);
        scrollJugadores.setBorder(BorderFactory.createTitledBorder("Jugadores"));
        panelDerecha.add(scrollJugadores, BorderLayout.NORTH);

        // Panel de pedir carta 
        panelPeticion = new PanelPeticion(this);
        panelDerecha.add(panelPeticion, BorderLayout.CENTER);

        // Área de mensajes
        areaMensajes = new JTextArea(12, 60);
        areaMensajes.setEditable(false);
        areaMensajes.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scrollMensajes = new JScrollPane(areaMensajes);
        scrollMensajes.setBorder(BorderFactory.createTitledBorder("Mensajes"));
        panelDerecha.add(scrollMensajes, BorderLayout.SOUTH);

        add(panelDerecha, BorderLayout.EAST);

        setVisible(true);
    }

    public void enviarPeticion(int idObjetivo, String familia, String parentesco) 
    {
        String comando = "PEDIR:" + idObjetivo + ":" + familia + ":" + parentesco;
        cliente.enviar(comando);
        añadirMensaje("→ Has pedido " + familia + " - " + parentesco + " al jugador " + idObjetivo);
    }

    public void añadirMensaje(String texto) 
    {
        areaMensajes.append(texto + "\n");
        areaMensajes.setCaretPosition(areaMensajes.getDocument().getLength());
    }

    public List<String> getFaltantesDeFamilia(String familia)
    {
        String[] todos = {"Padre", "Madre", "Hijo", "Hija", "Abuelo", "Abuela"};
        List<String> faltan = new ArrayList<>();
        for (String p : todos) 
        {
            if (!yo.tieneCarta(familia, p))
            {
                faltan.add(p);
            }
        }
        return faltan;
    }

    public Jugador getYo() { return yo; }

    public void actualizarDesdeServidor(String msg)
    {
    	if (msg.startsWith("CARTAS:")) 
    	{
            String datos = msg.substring(7);
            yo.limpiarMano();
            if (!datos.isEmpty()) 
            {
                for (String c : datos.split(";")) {
                    if (c.isBlank()) continue;
                    String[] partes = c.split("-");
                    yo.recibirCarta(new Carta(partes[0], partes[1]));
                }
            }
            panelCartas.actualizar(yo.getMano());
            if (panelPeticion != null) 
            {
            	panelPeticion.actualizarJugadoresDisponibles();
            	panelPeticion.actualizarFamilias();
            }

        }
    	else if (msg.startsWith("JUGADORES:")) 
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

            actualizarListaJugadores();
            if (panelPeticion != null)
            {
                panelPeticion.actualizarJugadoresDisponibles();
            }
        }
    	else if (msg.startsWith("TU_TURNO")) 
    	{
            lblTurno.setText("¡ES TU TURNO!");
            lblTurno.setForeground(Color.RED);
            añadirMensaje("¡ES TU TURNO!");
            panelPeticion.setEnabled(true);
            List<Jugador> jugadores = partida.getJugadores();
            if (jugadores != null) 
            {
                for (int i = 0; i < jugadores.size(); i++)
                {
                    if (jugadores.get(i).getNombre().equals(yo.getNombre())) 
                    {
                        partida.setTurno(i);
                        break;
                    }
                }
            }
            actualizarListaJugadores();

        } 
    	else if (msg.startsWith("TURNO:")) 
    	{
    	    String nombreTurno = msg.substring(6);
            lblTurno.setText("Turno de: " + msg.substring(6));
            lblTurno.setForeground(new Color(0, 120, 0));
            panelPeticion.setEnabled(false);
            List<Jugador> jugadores = partida.getJugadores();
            if (jugadores != null) 
            {
                for (int i = 0; i < jugadores.size(); i++)
                {
                    if (jugadores.get(i).getNombre().equals(nombreTurno)) 
                    {
                        partida.setTurno(i);
                        break;
                    }
                }
            }
            actualizarListaJugadores();
        }
    	else if (msg.startsWith("DESCARTADO:")) 
    	{
    		String[] partes = msg.split(":", 4);
    	    String nombreDescartado = partes[1];

    	    if (nombreDescartado.equals(yo.getNombre()))
    	    {
    	        lblTurno.setText("¡Enhorabuena! Te has descartado.");
    	        lblTurno.setForeground(Color.BLUE);
    	        panelPeticion.setEnabled(false); 
    	    }
    	    añadirMensaje("Descartado: " + nombreDescartado);

    	    
    	    for (Jugador j : partida.getJugadores()) 
    	    {
    	        if (j.getNombre().equals(nombreDescartado)) 
    	        {
    	            j.setDescartado(true);
    	            break;
    	        }
    	    }

    	    actualizarListaJugadores();

    	    if (panelPeticion != null) 
    	    {
    	        panelPeticion.actualizarJugadoresDisponibles();
    	    }
            
        }
    	else if (msg.startsWith("FAMILIA_COMPLETADA:")) 
    	{
            String[] p = msg.split(":");
            añadirMensaje("¡" + p[1] + " COMPLETÓ LA FAMILIA " + p[2] + "!");
            familiasDescartadas.add(p[2].toLowerCase());  
            if (p[1].equals(yo.getNombre()) && panelPeticion != null) {
                panelPeticion.actualizarFamilias();
            }
            actualizarListaJugadores();

        } 
    	else if (msg.startsWith("PARTIDA_INICIADA"))
    	{
            añadirMensaje("¡PARTIDA INICIADA!");
            actualizarListaJugadores();
    	}
    	else if (msg.startsWith("RESULTADOS_FINALES:")) 
    	{    		
    		System.out.println("HAN LLEGADO LOS RESULTADOS");
    		añadirMensaje("¡Partida finalizada!");
    	    actualizarListaJugadores(); 
    	    String datos = msg.substring("RESULTADOS_FINALES:".length());
    	    String[] pares = datos.split(";");
    	    for (String par : pares) 
    	    {
    	        if (par.isBlank()) continue;
    	        String[] np = par.split(":");
    	        if (np.length != 2) continue;
    	        String nombre = np[0];
    	        int puntos = Integer.parseInt(np[1]);

    	        for (Jugador j : partida.getJugadores())
    	        {
    	            if (j.getNombre().equals(nombre))
    	            {
    	                j.setFamiliasCompletadas(puntos);
    	                break;
    	            }
    	        }
    	    }

    	    List<Jugador> jugadoresFinales = partida.getJugadores();
    	    javax.swing.SwingUtilities.invokeLater(() -> {
    	            VentanaJuego.this.dispose();
    	            new VentanaResultados(jugadoresFinales);
    	    });

    	    cliente.enviar("SALIR");
    	}
    	else 
    	{
    		if (msg.contains("cartas") || msg.contains("[") || msg.contains("]"))
    		{
    	        return;
    	    }
    	    añadirMensaje(msg);
        }
    }
    
    public void actualizarListaJugadores() 
    {
        areaJugadores.setText("");
        List<Jugador> jugadores = partida.getJugadores();
        if (jugadores == null || jugadores.isEmpty()) {
            areaJugadores.append("Esperando jugadores...\n");
            return;
        }

        int turno = partida.getTurno();

        for (int i = 0; i < jugadores.size(); i++) 
        {
            Jugador j = jugadores.get(i);
            String estado = j.estaDescartado() ? " (Descartado)" : "";
            String marcaTurno = (i == turno) ? "  ← TURNO" : "";
            areaJugadores.append((i + 1) + ". " + j.getNombre() + estado + marcaTurno + "\n");
        }
    }
    
    
    public boolean familiaEstaDescartada(String familiaLower)
    {
        return familiasDescartadas.contains(familiaLower);
    }
    
    public Partida getPartida() { return partida; }


	public PanelPeticion getPanelPeticion() 
	{
		return this.panelPeticion;
	}
    

}