package interfazGrafica;

import javax.swing.*;
import java.awt.*;
import componentes.*;
import java.util.List;

public class PanelPeticion extends JPanel 
{
    private final VentanaJuego ventana;

    private final JComboBox<Integer> cbJugador;
    private final JComboBox<String> cbFamilia;
    private final JComboBox<String> cbParentesco;

    private static final String[] FAMILIAS = {"Arabe","Bantu", "China","Esquimal","India","Mejicana","Tiroles"};

    public PanelPeticion(VentanaJuego ventana) 
    {
        this.ventana = ventana;
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder("Pedir carta"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        // A QUIÉN
        c.gridx = 0; c.gridy = 0;
        add(new JLabel("A quién:"), c);
        cbJugador = new JComboBox<>();
        c.gridx = 1;
        add(cbJugador, c);

        // FAMILIA
        c.gridx = 0; c.gridy = 1;
        add(new JLabel("Familia:"), c);
        cbFamilia = new JComboBox<>(FAMILIAS);
        cbFamilia.addActionListener(e -> actualizarParentescos());
        c.gridx = 1;
        add(cbFamilia, c);

        // PARENTESCO
        c.gridx = 0; c.gridy = 2;
        add(new JLabel("Parentesco:"), c);
        cbParentesco = new JComboBox<>();
        c.gridx = 1;
        add(cbParentesco, c);

        // BOTÓN
        JButton btn = new JButton("PEDIR CARTA");
        btn.setBackground(new Color(0, 140, 0));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 16));
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; c.ipady = 10;
        add(btn, c);

        btn.addActionListener(e -> pedirCarta());
    }

    public void actualizarJugadoresDisponibles() 
    {
        cbJugador.removeAllItems();
        List<Jugador> jugadores = ventana.getPartida().getJugadores();
        if (jugadores == null) return;

        for (int i = 0; i < jugadores.size(); i++)
        {
            Jugador j = jugadores.get(i);
            if (!j.getNombre().equals(ventana.getYo().getNombre()) && !j.estaDescartado())
            {
                cbJugador.addItem(i + 1);
            }
        }
        if (cbJugador.getItemCount() == 0) 
        {
            cbJugador.setEnabled(false);
        } 
        else
        {
            cbJugador.setEnabled(true);
        }
    }
    
    public void actualizarParentescos() 
    {
        String familia = (String) cbFamilia.getSelectedItem();
        cbParentesco.removeAllItems();
        List<String> faltan = ventana.getFaltantesDeFamilia(familia);
        for (String p : faltan)
        {
            cbParentesco.addItem(p);
        }
        if (faltan.isEmpty()) {
            cbParentesco.addItem("Completa");
        }
    }

    private void pedirCarta()
    {
        if (cbJugador.getItemCount() == 0 || cbParentesco.getItemCount() == 0) return;
        int id = (Integer) cbJugador.getSelectedItem();
        String fam = (String) cbFamilia.getSelectedItem();
        String par = (String) cbParentesco.getSelectedItem();
        ventana.enviarPeticion(id, fam.toLowerCase(), par);
    }
    

    
    public void actualizarFamilias() 
    {
    	cbFamilia.removeAllItems();
        for (String f : FAMILIAS) 
        {
        	if (ventana.familiaEstaDescartada(f.toLowerCase())) 
        	{
                continue;
            }
        	if (!ventana.getYo().familiaCompleta(f.toLowerCase())) 
        	{
                cbFamilia.addItem(f);
            }
        }
        actualizarParentescos();
    }
    
    @Override
    public void setEnabled(boolean habilitado) 
    {
        cbFamilia.setEnabled(habilitado);
        cbParentesco.setEnabled(habilitado);
        cbJugador.setEnabled(true);

        for (Component c : getComponents()) 
        {
            if (c instanceof JButton) 
            {
                c.setEnabled(habilitado);
            }
        }

        String titulo = habilitado ? "Pedir carta" : "Esperando tu turno...";
        ((javax.swing.border.TitledBorder) getBorder()).setTitle(titulo);
        repaint();
    }
}