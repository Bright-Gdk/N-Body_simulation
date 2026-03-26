package nbody.sim.integrator;

import java.util.List;

import nbody.model.Body;
import nbody.model.Vector2D;


/**
 * implémente la logique de l'integrateur d'euler qui dit que : 
 * l'acceleration a = Force / masse
 * la vitesse v = v + a * deltaT
 * la position p = p + v * deltaT
 */
public class EulerIntegrator implements Integrator{

    @Override
    public String integratorName() {
        return "Euler Integrator";
    }

    @Override
    public void step(List<Body> bodies, double deltaT) {
        for(Body body : bodies){
            double inverseMass = 1.0 / body.getMass();
            
            // calcul de la force
            Vector2D force = body.getForce();
            
            // calcul de l'accéleration.
            double ax = force.getX() * inverseMass; 
            double ay = force.getY() * inverseMass;

            // mise à jour de la vitesse.
            Vector2D velocity = body.getVelocity();
            velocity.add(ax * deltaT, ay * deltaT);

            // mise à jour de la position.
            Vector2D position = body.getPosition();
            position.add(velocity.getX() * deltaT, velocity.getY() * deltaT);

        }
    }
    
}
