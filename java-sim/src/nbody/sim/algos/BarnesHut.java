package nbody.sim.algos;

import java.util.List;
import java.util.logging.Logger;

import nbody.model.Body;
import nbody.model.Vector2D;
import nbody.sim.spatial.BuildRootBox;
import nbody.sim.spatial.QuadBox;
import nbody.sim.spatial.QuadTree;


public class BarnesHut implements NbodyAlgorithm {

    private double G;
    private double theta;
    private int capacityMax;
    private double epsilon = 1e-9;
    private long nbInteraction;

    private static final Logger logger = Logger.getLogger(BarnesHut.class.getName());

    public BarnesHut(double G, int capacityMax, double theta) {
        this.G = G;
        this.theta = theta;
        this.capacityMax = capacityMax;
        this.nbInteraction = 0;

        logger.info(String.format("Initialisation Barnes-Hut (G: %s, Capacité max: %d, Theta: %.2f)", G, capacityMax, theta));
    }
    

    @Override
    public String algorithmName() {
        return "Barnes-Hut";
    }

    @Override
    public void resetNbInteraction() {
        nbInteraction = 0;
    }

    @Override
    public long getNbInteraction() {
        return nbInteraction;
    }

    public int getCapacityOfBodyInFleaf(){
        return this.capacityMax; 
    }

    /**
     *
     * BuildTree
     * ComputeMass
     * For each body ---> Traverse
     */
    @Override
    public void computeForce(List<Body> bodies) {

        if (bodies.isEmpty()) {
            logger.warning("Barnes-Hut : La liste de corps est vide. Calcul annulé.");
            return;
        }

        for (Body b : bodies) {
            b.resetForce();
        }

        if (bodies.isEmpty()) return;

        //  BuildTree

        logger.fine("Construction de l'arbre QuadTree pour " + bodies.size() + " corps...");

        // Appel au builder
        BuildRootBox builder = new BuildRootBox(bodies);

        // Utilisation du builder pour constuire la boîte racine.
        QuadBox rootBox = builder.buildInitialBox();
        QuadTree tree = new QuadTree(rootBox, this.capacityMax);

        for (Body b : bodies) {
            tree.insert(b);
        }
   
        // ComputeMass

        tree.computeMass();

        // Traverse

        for (Body b : bodies) {
            traverse(b, tree);
        }

        logger.fine("Calculs Barnes-Hut terminés avec nb Interactions : " + this.nbInteraction);
    }

    /**

     * Décide si il faut faire:
     * - ApproximateForce
     * - ExactForce
     * - Descendre récursivement
     */
    private void traverse(Body body, QuadTree node) {

        if (node == null || node.getTotalMass() == 0) return;

        // Cas feuille
        if (node.isLeaf()) {

            // Si la feuille contient uniquement le corps lui-meme ---> on l'ignore
            if (node.getBodies().size() == 1 && node.getBodies().get(0) == body)return;

            exactForce(body, node);
        }else
        {
            Vector2D diff = node.getCenterOfMass().minus(body.getPosition());
            double dist2 = diff.normeCarre() + epsilon;
            double dist = Math.sqrt(dist2);

            double s = node.getBox().getSize();

            // Critère Barnes–Hut
            if ((s / dist) < theta) {
                approximateForce(body, node);
            } else {
                traverse(body, node.getNorthWest());
                traverse(body, node.getNorthEast());
                traverse(body, node.getSouthWest());
                traverse(body, node.getSouthEast());
            }          
        }


    }

    /**
     * Correspond à l’approximation monopolaire :
     * tout le noeud est remplacé par sa masse totale
     * située en son centre de masse.
     */
    private void approximateForce(Body body, QuadTree node) {

        Vector2D diff = node.getCenterOfMass().minus(body.getPosition());

        double dist2 = diff.normeCarre() + epsilon;
        double dist = Math.sqrt(dist2);

        double force = G * body.getMass() * node.getTotalMass() / dist2;

        body.addForce(diff.multiply(force / dist));

        nbInteraction++;
    }   

    /**
     * Calcul exact pour les feuilles.
     * Interaction directe corps-à-corps.
     */
    private void exactForce(Body body, QuadTree node) {

        for (Body other : node.getBodies()) {

            if (other == body) continue;

            Vector2D diff =
                    other.getPosition().minus(body.getPosition());

            double dist2 = diff.normeCarre() + epsilon;
            double dist = Math.sqrt(dist2);

            double force = G * body.getMass() * other.getMass() / dist2;

            body.addForce(diff.multiply(force / dist));

            nbInteraction++;
        }
    }

}
