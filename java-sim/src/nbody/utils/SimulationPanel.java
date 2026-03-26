package nbody.utils;

import nbody.model.*;
import nbody.sim.SimulationNbody;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.util.*;
import java.util.List;

/**
 * Classe responsable du dessin des corps sur l'interface graphique.
 */
public class SimulationPanel extends JPanel implements EcouteurModel,MouseListener,MouseWheelListener,MouseMotionListener {

    private SimulationNbody sim;
    private Map<Body, Deque<Point>> trajectories = new HashMap<>();
    private Map<Body, Color> bodyColors = new HashMap<>();

    private List<Body> bodies;
    private double zoomScale = 1.0;
    private double translateX = 0;
    private double translateY = 0;
    private Point lastMousePosition = null;

    // échelle : mètres vers pixels
    private double scale = 1e-9;

    // longueur de la trainée
    private final int MAX_TRAIL_SIZE = 100;

    public SimulationPanel(SimulationNbody sim, List<Body> bodies) {
        this.sim = sim;
        this.bodies = bodies;
        this.addMouseListener(this);
        this.addMouseMotionListener(this);
        this.addMouseWheelListener(this);
        sim.ajoutEcouteur(this);
        Random rand = new Random();

        for (Body b : this.bodies ) {
            trajectories.put(b, new LinkedList<>());
            float hue = rand.nextFloat(); 
            bodyColors.put(b, Color.getHSBColor(hue, 0.8f, 1.0f));
        }

        setBackground(Color.BLACK);
    }

    public SimulationNbody getSim(){
        return this.sim;
    }

    @Override
    public void modelMiseAjour(Object source) {
        for (Body b : bodies) {
            LinkedList<Point> trail = (LinkedList<Point>) trajectories.get(b);  
            
            // Calcul de la position actuelle en pixels
            int x = (int) (b.getPosition().getX() * scale);
            int y = (int) (-b.getPosition().getY() * scale);
            
            // On ajoute le nouveau point au début
            trail.addFirst(new Point(x, y));
            
            // Si la fumée est trop longue, on retire le bout de la queue
            if (trail.size() > MAX_TRAIL_SIZE) {
                trail.removeLast();
            }
        }
        repaint();
    }

   @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cx = getWidth() / 2;
        int cy = getHeight() / 2;

        g2.translate(cx + translateX, cy + translateY);
        g2.scale(zoomScale, zoomScale);

        for (Body b : bodies) {
            Deque<Point> trail = trajectories.get(b);

            if (trail == null) continue;
            Color baseColor = bodyColors.get(b);
            if (baseColor == null) baseColor = Color.GREEN;

            Point[] trailArray = trail.toArray(new Point[0]);
            
            if (trailArray.length > 1) {
                for (int i = 0; i < trailArray.length - 1; i++) {
                    Point p1 = trailArray[i];
                    Point p2 = trailArray[i + 1];
                    
                
                    if (p1 == null || p2 == null) continue; 

                    float alpha = 1.0f - ((float) i / trailArray.length);
                    if (alpha < 0) alpha = 0;

                    g2.setColor(new Color(
                        baseColor.getRed() / 255f, 
                        baseColor.getGreen() / 255f, 
                        baseColor.getBlue() / 255f, 
                        alpha
                    ));
                    g2.setStroke(new BasicStroke(Math.max(1.0f, 3.0f * alpha)));
                    
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                }
            }

            // Dessin du corps 
            if (trailArray.length > 0 && trailArray[0] != null) {
                Point head = trailArray[0];
                g2.setColor(Color.WHITE);
                g2.fillOval(head.x - 4, head.y - 4, 8, 8);
                g2.drawString(b.getId(), head.x + 6, head.y - 6);
            }
        }

        g2.dispose();
    }

        

    @Override
    public void mouseDragged(MouseEvent e) {
        if (lastMousePosition != null) {
            Point current = e.getPoint();
            translateX += (current.x - lastMousePosition.x);
            translateY += (current.y - lastMousePosition.y);
            lastMousePosition = current;
            repaint();
        }
    }


    @Override
    public void mouseMoved(MouseEvent e) {}

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        double zoomFactor = (e.getPreciseWheelRotation() < 0) ? 1.1 : 0.9;
        zoomScale *= zoomFactor;
        repaint();
    }


    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void mousePressed(MouseEvent e) {
        this.lastMousePosition = e.getPoint();
    }

    @Override
    public void mouseReleased(MouseEvent e) {}

}
