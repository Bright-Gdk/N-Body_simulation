package nbody.sim.algos;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;


import nbody.model.Body;
import nbody.sim.spatial.BuildRootBox;
import nbody.sim.spatial.QuadBox;
import nbody.sim.spatial.QuadTree;

/**
 * Implémentation de l'algorithme du FastMultipole method.
 */
public class FastMultipleMethod implements NbodyAlgorithm {

    private static final Logger logger = Logger.getLogger(FastMultipleMethod.class.getName());

    private final double G;
    private int precision;
    private int capacityMax ; 
    private long nbInteraction = 0;

    /**
     * Constructeur du FMM
     * @param G, la constance gravitationelle.
     */
    public FastMultipleMethod(double G, int capacityMax, int precision) {
        this.G = G;
        this.capacityMax = capacityMax;
        this.precision = precision; 

        logger.info(String.format("Initialisation Fast Multipole Method (G: %s, Capacité max: %d, Précision: %d)", G, capacityMax, precision));
    }

    @Override
    public String algorithmName() {
        return "Fast Multipole Method";
    }

    @Override
    public void resetNbInteraction() {
        this.nbInteraction = 0;
    }

    @Override
    public long getNbInteraction() {
        return this.nbInteraction;
    }

    /** 
     * 
     * Calcule des force exercée dans le FastMultipole
    */
    public void computeForce(List<Body> bodies) {

        if (bodies == null || bodies.isEmpty()) {
            logger.warning("Pour FMM : La liste des corps est vide, aucun calcul n'est possible.");
            return;
        }

        logger.fine("FMM : Début du calcul des forces et construction de l'arbre pour " + bodies.size() + " corps.");

        for (Body body : bodies) {
            body.resetForce();
        }

        BuildRootBox builder = new BuildRootBox(bodies);
        QuadBox rootBox = builder.buildInitialBox();
        QuadTree root = new QuadTree(rootBox, this.capacityMax, 0, this.precision);

        for (Body body : bodies) {
            root.insert(body);
        }

        //System.out.println("resetMultipole");
        root.resetMultipoles();
       // System.out.println("compute mass");
        root.computeMass();
        //System.out.println("execution de computeOuter");
        root.computeOuter();
       // System.out.println("execution de computedownwardpass");
        computeDownwardPass(root, null);
        evaluateFinalForces(root, bodies);
       // System.out.println("evaluate force ok");

        logger.fine("FMM : Calcul des forces terminé. Interactions : " + this.nbInteraction);
    }


    public int getPrecision(){
        return this.precision;
    }

    public int getCapacityOfBodyInFleaf(){
        return this.capacityMax; 
    }

    /**
     * Parcours descendant pour gérer M2L (Interaction) et L2L (Héritage).
     */
    private void computeDownwardPass(QuadTree node, List<QuadTree> parentNeighbors) {
        if (node == null) return;

        List<QuadTree> myNeighbors = new ArrayList<>();
        List<QuadTree> myInteractionSet = new ArrayList<>();

        if (parentNeighbors != null) {
            for (QuadTree pNeighbor : parentNeighbors) {
                
                // Les cousins potentiels sont les enfants du voisin du parent
                QuadTree[] cousins = {
                    pNeighbor.getNorthWest(), pNeighbor.getNorthEast(),
                    pNeighbor.getSouthWest(), pNeighbor.getSouthEast()
                };

                for (QuadTree cousin : cousins) {
                    if (cousin != null) {
                        if (node.getBox().isNeighbor(cousin.getBox())) {
                            // C'est un voisin direct (Near Field)
                            myNeighbors.add(cousin);
                            if (node.isLeaf() && cousin.isLeaf() && cousin != node) {
                                node.addAdjacentNeighbor(cousin); 
                            }
                        } else {
                            // C'est un voisin lointain (Far Field), Interaction Set !
                            myInteractionSet.add(cousin);
                        }
                    }
                }
            }
        } else {
            myNeighbors.add(node);
        }

        // Application de M2L
        for (QuadTree interactionNode : myInteractionSet) {
            if (interactionNode != node) {
                node.applyM2L(interactionNode);
                this.nbInteraction += 1;
            }
        }

        // Descente vers les enfants (avec L2L)
        if (!node.isLeaf()) {
            QuadTree[] children = {
                node.getNorthWest(), node.getNorthEast(),
                node.getSouthWest(), node.getSouthEast()
            };

            for (QuadTree child : children) {
                if (child != null) {
                    // L2L : Le parent donne son savoir à l'enfant
                    child.applyL2L(node);
                    computeDownwardPass(child, myNeighbors);
                }
            }
        }
    }

    /**
     * Étape finale : Pour chaque feuille, on applique la force locale (Inner) 
     * et on ajoute la force directe des voisins très proches.
     */
    private void evaluateFinalForces(QuadTree node, List<Body> allBodies) {
        if (node == null) return;

        if (node.isLeaf()) {
            //  Force Lointaine (Far Field) : On délègue au QuadTree !
            node.applyLocalForceToBodies(G);

            //  Force Proche (Near Field) : Calcul direct Naïf
            computeDirectForceInLeaf(node);
        } else {
            // Parcours récursif
            evaluateFinalForces(node.getNorthWest(), allBodies);
            evaluateFinalForces(node.getNorthEast(), allBodies);
            evaluateFinalForces(node.getSouthWest(), allBodies);
            evaluateFinalForces(node.getSouthEast(), allBodies);
        }
    }

    
    private void computeDirectForceInLeaf(QuadTree leaf) {
        List<Body> localBodies = leaf.getBodies();
        double epsilon = 1e-4; // Cohérence avec ton code

        // Interaction entre les corps de la mm feuille
        for (int i = 0; i < localBodies.size(); i++) {
            Body b1 = localBodies.get(i);
            for (int j = i + 1; j < localBodies.size(); j++) {
                Body b2 = localBodies.get(j);
                applyDirectGravity(b1, b2, G, epsilon);
            }
        }

        //  Interaction avec les corps des feuilles voisines
        for (QuadTree neighbor : leaf.getAdjacentNeighbors()) {
            
            if (System.identityHashCode(neighbor) > System.identityHashCode(leaf)) { 
                for (Body b1 : localBodies) {
                    for (Body b2 : neighbor.getBodies()) {
                        applyDirectGravity(b1, b2, G, epsilon);
                    }
                }
            }
        }
    }

    /**
     * Applique la loi de gravitation de Newton et incrémente le compteur.
     */
    private void applyDirectGravity(Body b1, Body b2, double G, double epsilon) {
        double dx = b2.getPosition().getX() - b1.getPosition().getX();
        double dy = b2.getPosition().getY() - b1.getPosition().getY();
        
        double distSq = dx * dx + dy * dy;
        double forceMag = (G * b1.getMass() * b2.getMass()) / (distSq + epsilon * epsilon);
        
        double fx = forceMag * dx;
        double fy = forceMag * dy;

        b1.addForce(fx, fy);
        b2.addForce(-fx, -fy);
        
        this.nbInteraction++;
    }
}