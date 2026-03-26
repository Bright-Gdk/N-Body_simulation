package nbody.sim.init;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import nbody.model.Body;
import nbody.model.Vector2D;

/**
 * Génère des listes de corps selon un  :
 * - distribution spatiale
 * - distribution de masse
 */
public class TestGenerator {

    private SpatialDistributionGenerator spatialGenerator;
    private MassDistributionGenerator massGenerator;

    public TestGenerator(SpatialDistributionGenerator spatialGenerator,MassDistributionGenerator massGenerator) {
        this.spatialGenerator = spatialGenerator;
        this.massGenerator = massGenerator;
    }

    /**
     * Génère n corps avec positions et masses selon les générateurs.
     */
    public List<Body> generateBodies(int n) {

        List<Body> bodies = new ArrayList<>(n);

        Random rand = new Random(0);
        for (int i = 0; i < n; i++) {
            double[] pos = spatialGenerator.nextPosition();
            double mass = massGenerator.nextMass();

            Vector2D position = new Vector2D(pos[0], pos[1]);

            Vector2D velocity = new Vector2D(0.0, 0.0); 

            Body body = new Body("B" + i, mass, position, velocity);
            bodies.add(body);
        }

        return bodies;
    }

    public SpatialDistributionType getSpatialType() {
        return spatialGenerator.getType();
    }

    public MassDistributionType getMassType() {
        return massGenerator.getType();
    }
}
