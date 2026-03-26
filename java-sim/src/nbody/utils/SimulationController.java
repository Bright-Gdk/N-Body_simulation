package nbody.utils;

import java.util.List;

import nbody.model.Body;
import nbody.sim.SimulationNbody;


public class SimulationController extends Thread {

    private SimulationNbody simulation;
    //private String name;
    private List<Body> bodies;
    //private int iterations;
    private double deltaT;

    public SimulationController(SimulationNbody sim,/*String name,*/ List<Body> bodies, /*int iterations,*/ double deltaT) {
        this.simulation = sim;
        //this.name = name;
        this.bodies = bodies;
        //this.iterations = iterations;
        this.deltaT = deltaT;
    }


    @Override
    public void run() {
        while(true){
            simulation.launch(bodies, deltaT);
            try {
                Thread.sleep(20);
            } catch (Exception e) {
                System.out.println("Erreur : "+ e);
            }
        }



}

}
