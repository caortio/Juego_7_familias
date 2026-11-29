package interfazGrafica;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import componentes.Jugador;

public class VentanaResultados extends JFrame 
{

    private JPanel panelResultados;
    private ConfettiPanel confettiPanel;

    public VentanaResultados(List<Jugador> jugadores)
    {
        setTitle("Resultados Finales");
        setSize(600, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // ===== CABECERA CON TROFEO GRANDE =====
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(20, 20, 10, 20));

        // Imagen de trofeo grande
        JLabel iconLabel = new JLabel();
        ImageIcon baseIcon = new ImageIcon(getClass().getResource("/trofeo.png"));
        Image img = baseIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
        iconLabel.setIcon(new ImageIcon(img));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel titulo = new JLabel("Clasificación Final", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 32));
        titulo.setForeground(new Color(40, 40, 40));

        header.add(iconLabel, BorderLayout.WEST);
        header.add(titulo, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ===== PANEL CENTRAL CON RESULTADOS =====
        panelResultados = new JPanel();
        panelResultados.setLayout(new BoxLayout(panelResultados, BoxLayout.Y_AXIS));
        panelResultados.setOpaque(false);
        panelResultados.setBorder(new EmptyBorder(10, 20, 10, 20));

        JScrollPane scroll = new JScrollPane(panelResultados);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);

        mostrarResultados(jugadores);

        // ===== BOTÓN CERRAR =====
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Arial", Font.BOLD, 16));
        btnCerrar.setBackground(new Color(220, 53, 69));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setPreferredSize(new Dimension(140, 40));

        JPanel panelBoton = new JPanel();
        panelBoton.setOpaque(false);
        panelBoton.add(btnCerrar);
        panelBoton.setBorder(new EmptyBorder(10, 0, 20, 0));
        add(panelBoton, BorderLayout.SOUTH);

        btnCerrar.addActionListener(e -> dispose());

        // ===== PANEL DE CONFETI POR ENCIMA =====
        confettiPanel = new ConfettiPanel();
        confettiPanel.setOpaque(false);
        setGlassPane(confettiPanel);
        confettiPanel.setVisible(true);     
        confettiPanel.startAnimation();     

        setVisible(true);
    }

    private void mostrarResultados(List<Jugador> jugadores) {
        panelResultados.removeAll();

        // Copia y ordena por familias completadas desc
        List<Jugador> ordenados = new ArrayList<>(jugadores);
        ordenados.sort((a, b) -> Integer.compare(b.getFamiliasCompletadas(), a.getFamiliasCompletadas()));

        ImageIcon baseTrofeo = new ImageIcon(getClass().getResource("/trofeo.png"));
        Image imgSmall = baseTrofeo.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
        ImageIcon iconTrofeoPeque = new ImageIcon(imgSmall);

        int puesto = 1;
        for (Jugador j : ordenados) {
            JPanel fila = new JPanel(new BorderLayout());
            fila.setOpaque(false);
            fila.setBorder(new EmptyBorder(10, 10, 10, 10));

            // Panel de texto
            JLabel lblTexto = new JLabel(
                    puesto + ". " + j.getNombre() + "  —  " + j.getFamiliasCompletadas() + " familias");
            lblTexto.setFont(new Font("Arial", Font.BOLD, 20));
            lblTexto.setForeground(new Color(30, 30, 30));

            // Fondo de la fila (contenedor con color)
            JPanel fondo = new JPanel(new BorderLayout());
            fondo.setBorder(new EmptyBorder(8, 12, 8, 12));
            fondo.add(lblTexto, BorderLayout.CENTER);

            // Color según ranking
            switch (puesto) {
                case 1 -> fondo.setBackground(new Color(255, 235, 120));   // oro suave
                case 2 -> fondo.setBackground(new Color(220, 220, 220));   // plata
                case 3 -> fondo.setBackground(new Color(230, 200, 170));   // bronce
                default -> fondo.setBackground(new Color(245, 245, 245));   // resto
            }

            // Trofeo para top 3
            if (puesto <= 3) {
                JLabel lblCopa = new JLabel(iconTrofeoPeque);
                lblCopa.setBorder(new EmptyBorder(0, 0, 0, 10));
                fondo.add(lblCopa, BorderLayout.WEST);
            }

            fila.add(fondo, BorderLayout.CENTER);

            panelResultados.add(fila);
            panelResultados.add(Box.createRigidArea(new Dimension(0, 8)));

            puesto++;
        }

        panelResultados.revalidate();
        panelResultados.repaint();
    }

    // ==== PANEL DE CONFETI ANIMADO ====
    private static class ConfettiPanel extends JComponent {

        private static class Particle {
            float x, y;
            float vx, vy;
            Color color;
            int size;
        }

        private final List<Particle> particles = new ArrayList<>();
        private final Random random = new Random();
        private Timer timer;

        public ConfettiPanel() {
            // nada especial en el constructor
        }

        public void startAnimation() {
            // Crear partículas iniciales
            createParticles(200);

            timer = new Timer(30, e -> {
                updateParticles();
                repaint();
            });
            timer.start();

            // Parar el confeti después de unos segundos
            new Timer(5000, e -> {
                if (timer != null) timer.stop();
                ((Timer) e.getSource()).stop();
                setVisible(false); // ocultar glassPane
            }).start();
        }

        private void createParticles(int count) {
            int w = getParent() != null ? getParent().getWidth() : getWidth();
            int h = getParent() != null ? getParent().getHeight() : getHeight();

            // Valores por defecto si todavía es 0
            if (w <= 0) w = 800;
            if (h <= 0) h = 600;

            Color[] colors = {
                    new Color(255, 99, 132),
                    new Color(54, 162, 235),
                    new Color(255, 206, 86),
                    new Color(75, 192, 192),
                    new Color(153, 102, 255),
                    new Color(255, 159, 64)
            };
            particles.clear();
            for (int i = 0; i < count; i++) {
                Particle p = new Particle();
                p.x = random.nextInt(w);            // ahora w > 0
                p.y = random.nextInt(h / 2 + 1);    // asegurar bound > 0
                p.vx = (random.nextFloat() - 0.5f) * 3f;
                p.vy = 2f + random.nextFloat() * 3f;
                p.size = 6 + random.nextInt(6);
                p.color = colors[random.nextInt(colors.length)];
                particles.add(p);
            }
        }


        private void updateParticles() {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0) w = 800;
            if (h <= 0) h = 600;

            for (Particle p : particles) {
                p.x += p.vx;
                p.y += p.vy;
                p.vx += (random.nextFloat() - 0.5f) * 0.2f;

                if (p.y > h + 20) {
                    p.y = -10;
                    p.x = random.nextInt(w);  // w > 0
                }
            }
        }


        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            for (Particle p : particles) {
                g2.setColor(p.color);
                g2.fillRect(Math.round(p.x), Math.round(p.y), p.size, p.size);
            }

            g2.dispose();
        }
    }
}
