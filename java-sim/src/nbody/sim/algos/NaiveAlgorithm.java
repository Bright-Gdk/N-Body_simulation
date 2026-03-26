package nbody.sim.algos;

import java.util.List;
import java.util.logging.Logger;

import nbody.model.Body;
import nbody.model.Vector2D;

/**
 * Classe Implémentant l'algorithme naïf.
 * Description : Pour chaque paire (i, j) avec j < i, on calcule la force.
 * 
 * Complexité algorithmique : O(n^2) par itération.
 */
public class NaiveAlgorithm  implements NbodyAlgorithm{

    // Création d'un logger pour l'algo naïf.
    private static final Logger logger = Logger.getLogger(NaiveAlgorithm.class.getName());

    private final double G; 
    private final double epsilon2;
    private long nbInteraction; 


    /**
     * Constructeur implémentant l'algorithme naïf. 
     * @param G, il s'agit de la constante gravitationnelle.
     * @param epislon, valeur numérique permettant d'eviter des problèmes numeriques Nan quand deeux corps sont proches
     */
    public NaiveAlgorithm(double G, double epsilon){
        this.G = G;
        this.epsilon2 = epsilon * epsilon;
        this.nbInteraction = 0L;

        logger.info("Algo Naïf initialisé avec G = " + G + " et epsilon = " + epsilon);
    }
    

   @Override
   public void resetNbInteraction(){
    this.nbInteraction = 0L;
   } 

    @Override
    public String algorithmName() {
        return "Algo Naïf";
    }

    @Override
    public void computeForce(List<Body> bodies) {

        logger.info("Début du calcul des forces pour " + bodies.size() + " corps.");

        // Mise à zero de toutes les forces.
       for(Body body : bodies){
            body.resetForce();
       }

       //accumulation des forces pour chaque corps i qui represente la somme sur tous les corps j.
       final int nbBody = bodies.size();
       
       for(int i = 0; i < nbBody; i++){

            Body i_body = bodies.get(i); 
            Vector2D i_body_position = i_body.getPosition();
            double i_body_mass = i_body.getMass();

            for(int j = 0; j < i ; j++){
                
                Body j_body = bodies.get(j); 
                
                Vector2D j_body_position = j_body.getPosition();
                double j_body_mass = j_body.getMass();

                // Calcul du vecteur séparation : Qui représente le vecteur qui va du corps i vers le corps j

                double dx = j_body_position.getX() - i_body_position.getX();
                double dy = j_body_position.getY() - i_body_position.getY();

                double distanceCarre = dx * dx + dy * dy;
                
                double distanceCarreEpsilon = distanceCarre + epsilon2;
                
                double inverseDistanceCarre = 1.0 / distanceCarreEpsilon; 

                // calcul de la force gravitationnelle 2D
                double coefficient = G * i_body_mass * j_body_mass * inverseDistanceCarre; 

                double fx = coefficient * dx; 
                double fy = coefficient * dy;

                i_body.addForce(fx, fy);
                j_body.addForce(-fx, -fy);
                this.nbInteraction++;
            }
       }

       logger.info("Calcul des forces terminé. Nombre total d'interactions : " + this.nbInteraction);
       
    }

    @Override
    public long getNbInteraction() {
        return this.nbInteraction;
    }
    
}
