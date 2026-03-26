package nbody.sim.init;

import java.util.*;
import nbody.model.*;

/**
 * création d'une copies profondes de listes de Body.
 */
public class DeepCloneBody {

    public DeepCloneBody() {
    }

    /**
     * Crée une copie profonde d'une liste de corps.
     * Chaque Body et ses Vector2D sont recopiés.
     */
    public List<Body> cloneBodies(List<Body> initial) {
        List<Body> copie = new ArrayList<>(initial.size());
        for (Body b : initial) {
            Vector2D pos = b.getPosition();
            Vector2D vel = b.getVelocity();
            Body clone = new Body(b.getId(),b.getMass(),new Vector2D(pos.getX(), pos.getY()),new Vector2D(vel.getX(), vel.getY()));
            copie.add(clone);
        }
        return copie;
    }
}
