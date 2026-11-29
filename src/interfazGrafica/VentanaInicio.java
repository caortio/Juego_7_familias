package interfazGrafica;

import javax.swing.*;
import java.awt.*;

public class VentanaInicio extends JFrame 
{	
    public VentanaInicio() 
	{
		setTitle("7 FAMILIAS");
	    setSize(800, 600);
	    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	    setLocationRelativeTo(null);
	    setLayout(new GridBagLayout());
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
	
	    // === ICONO ===
	    setIconImage(new ImageIcon(getClass().getResource("/cartas/oros.jpg")).getImage());
	    GridBagConstraints c = new GridBagConstraints();
	    c.insets = new Insets(20, 20, 20, 20);
	
	    // === TÍTULO ===
	    JLabel titulo = new JLabel("LAS 7 FAMILIAS", SwingConstants.CENTER);
	    titulo.setFont(new Font("Arial Black", Font.BOLD, 60));
	    titulo.setForeground(Color.WHITE);
	    titulo.setOpaque(true);
	    titulo.setBackground(new Color(0, 0, 0, 200));
	    titulo.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
	    c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
	    c.anchor = GridBagConstraints.CENTER;
	    c.fill = GridBagConstraints.BOTH;
	    c.weightx = 1.0;
	    c.weighty = 0.3;
	    panelFondo.add(titulo, c);
	
	    // === JUGADORES ===
	    JPanel panel = crearPanelTexto("Jugadores:", 32);
	    c.gridwidth = 1; c.gridy = 1; c.gridx = 0;
	    c.anchor = GridBagConstraints.EAST;
	    c.fill = GridBagConstraints.BOTH;
	    c.weightx = 0.5; c.weighty = 0.1;
	    panelFondo.add(panel, c);
	
	    JSpinner spin = new JSpinner(new SpinnerNumberModel(2, 1, 4, 1));
	    configurarSpinnerGrande(spin);
	    c.gridx = 1; c.anchor = GridBagConstraints.WEST;
	    panelFondo.add(spin, c);
	
	    // === BOTONES JUGAR Y REGLAS ===
	    JPanel panelBotones = new JPanel(new GridLayout(1, 2, 20, 0));
	    JButton btnJugar = new JButton("¡JUGAR!");
	    btnJugar.setFont(new Font("Arial Black", Font.BOLD, 48));
	    btnJugar.setBackground(new Color(0, 180, 0));
	    btnJugar.setForeground(Color.WHITE);
	    btnJugar.setFocusPainted(false);
	    btnJugar.setCursor(new Cursor(Cursor.HAND_CURSOR));
	    
	    JButton btnReglas = new JButton("REGLAS");
	    btnReglas.setFont(new Font("Arial Black", Font.BOLD, 48));
	    btnReglas.setBackground(new Color(0, 180, 0));
	    btnReglas.setForeground(Color.WHITE);
	    btnReglas.setFocusPainted(false);
	    btnReglas.setCursor(new Cursor(Cursor.HAND_CURSOR));
	
	    panelBotones.add(btnJugar);
	    panelBotones.add(btnReglas);
	
	    c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
	    c.fill = GridBagConstraints.BOTH;
	    c.weightx = 1.0; c.weighty = 0.2;
	    c.insets = new Insets(40, 40, 40, 40);
	    panelFondo.add(panelBotones, c);
	
	    // === ACCIONES BOTONES ===
	    btnJugar.addActionListener(e -> {
	        int humanos = (Integer) spin.getValue();
	        dispose();
	        new ClienteInterfaz(humanos);
	    });
	    
	    btnReglas.addActionListener(e -> {
	        new VentanaReglas(this);
	        setVisible(false);
	    });
	
	    setVisible(true);
	}

    private JPanel crearPanelTexto(String texto, int tamano)
    {
        JPanel panel = new JPanel();
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Arial", Font.BOLD, tamano));
        label.setForeground(Color.WHITE);
        label.setHorizontalAlignment(SwingConstants.CENTER);

        panel.setLayout(new BorderLayout());
        panel.add(label, BorderLayout.CENTER);
        panel.setOpaque(true);
        panel.setBackground(new Color(0, 0, 0, 180));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return panel;
    }

    private void configurarSpinnerGrande(JSpinner spinner)
    {
        spinner.setFont(new Font("Arial", Font.BOLD, 36));

        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) 
        {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setHorizontalAlignment(JTextField.CENTER);
            tf.setBackground(Color.WHITE);
            tf.setFont(new Font("Arial", Font.BOLD, 36));

            tf.setEditable(false);
            tf.setFocusable(false); 
        }
    }

    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(VentanaInicio::new);
    }
}