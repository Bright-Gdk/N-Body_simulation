package nbody.sim;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import nbody.model.Body;
//import nbody.sim.algos.NaiveAlgorithm;
import nbody.sim.algos.NbodyAlgorithm;
import nbody.sim.integrator.Integrator;
import nbody.sim.metrics.Metrics;
import nbody.sim.metrics.Timer;
import nbody.utils.AbstractEcouteurModel;
import nbody.sim.init.*;


/**
 * Classe centrale qui execute une simulation avec un nombre d'itérations donnée.
 * Elle centralise, tous les algorithmes de simulations et d'intégrations.
 */
public class SimulationNbody extends AbstractEcouteurModel {
    private final NbodyAlgorithm algorithm; 
    private final Integrator integrator;
    private static final Logger logger = Logger.getLogger(SimulationNbody.class.getName());
    //private List<Body> bodies;


    /**
     * Constructeur d'une simulation de N corps. Elle prend un algorithme de simulation ainsi qu'un intégrateur et execute une simulation un certain nombre de fois.
     * @param algorithm, L'algorithme de simulation à appliquée.
     * @param integrator L'intégrateur appliquée à l'algorithme.
     */
    public SimulationNbody(NbodyAlgorithm algorithm, Integrator integrator){
        this.algorithm = algorithm;
        this.integrator = integrator; 
        logger.info("Simulation initialisé avec l'algorithme : " + algorithm.algorithmName());
    }

    /**
     * Lance la simulation et retourne les métriques.
     * @param runId, (Type: Une chaine de caractere) un id pour reconnaitre la simulation.
     * @param bodies, les corps à simuler.
     * @param iterations, le nombre d'itérations.
     * @param deltaT, le pas de temps.
     * @return les mésures de la simulation.
     */
    /*public Metrics run(String runId, List<Body> bodies, int iterations, double deltaT){
        Timer timer = new Timer();
        timer.start();

        // Remise à zero du nombre d'interaction propre à chaque algorithme.
        algorithm.resetNbInteraction();

        // Lancement des itérations, calculs des forces et mise à jour des vitesses, positions.
        for (int i = 0; i < iterations; i++){
            algorithm.computeForce(bodies);
            integrator.step(bodies, deltaT);
        }

        // Temps total d'execution en NanoSecond
        long totalTime = timer.elapsedTimeInNanoSecond();

        int nbBody = bodies.size(); 
        // Récuperation du nombre d'interactions pour chaque algorithme.
        long nbInteraction = algorithm.getNbInteraction();

        return new Metrics(runId, algorithm.algorithmName(), nbBody, iterations, deltaT, totalTime, nbInteraction);

    }*/


 /**
     * Lance la simulation et retourne les métriques.
     *
     * @param runId identifiant de la simulation
     * @param bodies corps à simuler
     * @param capacityOfBodyInLeaf, le nombre de corps à avoir dans une feuille
     * @param iterations nombre d'itérations
     * @param deltaT pas de temps
     * @param spatialType type de distribution spatiale utilisée pour générer les corps
     * @param massType type de distribution de masses utilisée
     */
    public Metrics run2(String runId, List<Body> bodies, int capacityOfBodyinLeaf, int iterations, double deltaT,
                       SpatialDistributionType spatialType, MassDistributionType massType, 
                       double currentError, double param) {

        //  Initialisation
        algorithm.resetNbInteraction();
        Timer timer = new Timer();
        
        //  Mesure du temps d'exécution
        timer.start();

        logger.info(String.format("Début de la simulation [%s] avec %d corps (%d itérations).", runId, bodies.size(), iterations));

        for (int i = 0; i < iterations; i++) {
            try {
                algorithm.computeForce(bodies);
                integrator.step(bodies, deltaT);

                if (iterations >= 10 && i > 0 && i % (iterations / 10) == 0) {
                    if (logger.isLoggable(Level.FINE)) {
                        logger.fine("Progression [" + runId + "] : " + i + "/" + iterations + " étapes terminées.");
                    }
                }

            } catch (Exception e) {
            
                logger.log(Level.SEVERE, "Il y a un BUG ENORME dans la simulation [" + runId + "] à l'itération " + i, e);
                break;
            }
        }
        double totalTime = timer.elapsedTimeInMilliSecond();
        logger.info("Simulation [" + runId + "] terminée avec succès en " + totalTime + " ms.");

        return new Metrics(
                runId,
                algorithm.algorithmName(),
                bodies.size(),
                capacityOfBodyinLeaf,
                iterations,
                deltaT,
                totalTime,
                algorithm.getNbInteraction(),
                spatialType,
                massType,
                currentError,
                param
        );
    }


    /**
     * Responsable du lancement de la partie graphique
     * @param Name
     * @param bodies
     * @param iterations
     * @param deltaT
     */
    public void runGUI(String Name, List<Body> bodies, int iterations, double deltaT ){

        logger.info("Lancement de la simulation en mode Graphique (GUI) : " + Name);
        // Lancement des itérations, calculs des forces et mise à jour des vitesses, positions.
        for (int i = 0; i < iterations; i++){
            try {
                    launch(bodies, deltaT);
            } catch (Exception e) {
                logger.log(Level.SEVERE, "BUG ENORMISSIME de calcul dans l'interface graphique à l'itération " + i, e);
                break;
            }
                }
            logger.info("Fin de la simulation graphique : " + Name);
        }


    /**
     * Lance les méthodes qui calcules les forces et mets en place les intégrations
     * @param bodies, la liste des corps
     * @param deltaT, le pas de temps.
     */
    public void launch(List<Body> bodies, double deltaT) {
        algorithm.computeForce(bodies);
        integrator.step(bodies, deltaT);
        fireChangement();
        //System.out.println("bod " + bodies);
    }
}
