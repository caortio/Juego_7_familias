package interfazGrafica;

import componentes.Carta;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.*;

public class PanelCartas extends JPanel 
{

    private static final int ANCHO_CARTA = 100;
    private static final int ALTO_CARTA = 150;

    public PanelCartas() 
    {
        setBackground(Color.WHITE);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
    }

    public void actualizar(List<Carta> mano) 
    {
        removeAll();

        if (mano == null || mano.isEmpty())
        {
            JLabel lbl = new JLabel("Tu mano está vacía");
            lbl.setFont(new Font("Arial", Font.ITALIC, 18));
            lbl.setForeground(Color.GRAY);
            add(lbl);
            revalidate();
            repaint();
            return;
        }

        Map<String, List<Carta>> familias = new TreeMap<>();
        for (Carta c : mano) 
        {
            familias.computeIfAbsent(c.getFamilia(), k -> new ArrayList<>()).add(c);
        }

        for (String familia : familias.keySet()) 
        {
            JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
            fila.setBackground(Color.WHITE);

            JLabel lblFamilia = new JLabel(familia + ":");
            lblFamilia.setFont(new Font("Arial", Font.BOLD, 18));
            lblFamilia.setForeground(new Color(0, 100, 0));
            fila.add(lblFamilia);

            for (Carta c : familias.get(familia)) 
            {
                String ruta = "/cartas/" + c.getFamilia().toLowerCase() + "_" +
                              c.getParentesco().toLowerCase() + ".jpg";

                ImageIcon iconoOriginal = new ImageIcon(getClass().getResource(ruta));

                Image imgEscalada = iconoOriginal.getImage().getScaledInstance(ANCHO_CARTA, ALTO_CARTA, Image.SCALE_SMOOTH);
                JLabel lblCarta = new JLabel(new ImageIcon(imgEscalada));
                lblCarta.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
                lblCarta.setToolTipText(c.getParentesco());
                fila.add(lblCarta);
            }
            
            add(fila);
            add(Box.createVerticalStrut(15));
        }
        revalidate();
        repaint();
    }
}