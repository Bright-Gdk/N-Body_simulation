package nbody.utils;

import javax.swing.*;

public class SimulationGUI extends JFrame {

    public SimulationGUI(SimulationPanel panel) {
        setTitle("Simulation naïve N-Corps");
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        add(panel);
        setVisible(true);
    }
}
