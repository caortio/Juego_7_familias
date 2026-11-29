package interfazGrafica;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

class VentanaReglas extends JFrame 
{
    public VentanaReglas(JFrame ventanaInicio) 
    {
        setTitle("Reglas del Juego");
        setSize(700, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        // === FONDO ===
        JPanel panelFondo = new JPanel(new BorderLayout()) 
        {
            private Image imagen = new ImageIcon(getClass().getResource("/cartas/7fam.jpeg")).getImage();

            @Override
            protected void paintComponent(Graphics g) 
            {
                super.paintComponent(g);
                if (imagen != null) 
                {
                    g.drawImage(imagen, 0, 0, getWidth(), getHeight(), this);
                } 
                else
                {
                    g.setColor(new Color(0, 80, 0));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        panelFondo.setLayout(new GridBagLayout());
        setContentPane(panelFondo);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(20, 20, 20, 20);
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1.0;

        // === REGLAS ===
        JPanel panelTexto = new JPanel(new BorderLayout()) 
        {
            @Override
            protected void paintComponent(Graphics g) 
            {
                g.setColor(new Color(0, 0, 0, 180));
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        panelTexto.setOpaque(false);
        panelTexto.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel(
        	    "<html><h1 style='color:#ff4444; font-family:Arial; text-align:center;'>REGLAS DEL JUEGO</h1></html>",
        	    SwingConstants.CENTER
        	);
       	titulo.setOpaque(false);
        panelTexto.add(titulo, BorderLayout.NORTH);
       
        JTextArea texto = new JTextArea();
        texto.setEditable(false);
        texto.setFocusable(false);        
        texto.setOpaque(false);           
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setFont(new Font("Arial", Font.PLAIN, 20));
        texto.setForeground(Color.WHITE);

        texto.setText("""
        1. El juego comenzará cuando se hayan conectado 4 jugadores.
        
        2. Cada jugador recibe sus cartas según el número de jugadores.

        3. Se juega por turnos pidiendo cartas (familia + parentesco) a los demás jugadores.

        4. Si pides una carta y el otro la tiene, te la da. Continúas pidiendo hasta que diga 'no'.

        5. Al completar una familia (6 cartas), te descartas y ganas un punto.

        6. Gana quien tenga más familias completas.
        """);
        panelTexto.add(texto, BorderLayout.CENTER);

        // Añadir al GridBag
        c.gridx = 0;
        c.gridy = 0;
        c.weighty = 0.9;
        c.fill = GridBagConstraints.BOTH;

        panelFondo.add(panelTexto, c);

        // === BOTÓN VOLVER ===
        JButton btnVolver = new JButton("VOLVER");
        btnVolver.setFont(new Font("Arial Black", Font.BOLD, 28));
        btnVolver.setBackground(new Color(200, 0, 0));
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setFocusPainted(false);
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolver.setPreferredSize(new Dimension(200, 60));

        c.gridx = 0; c.gridy = 1; c.weighty = 0.1;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.CENTER;
        panelFondo.add(btnVolver, c);

        btnVolver.addActionListener(e -> {
            ventanaInicio.setVisible(true);
            dispose();
        });
       
        setVisible(true);
    }
}