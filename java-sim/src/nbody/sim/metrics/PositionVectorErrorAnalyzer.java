package nbody.sim.metrics;

import java.util.ArrayList;
import java.util.List;

import nbody.model.Body;
import nbody.model.Vector2D;

/**
 * Calcule pour chaque corps le vecteur d'erreur de position
 * delta_x_i = x_i^BH - x_i^Naif.
 */
public class PositionVectorErrorAnalyzer {

    public PositionVectorErrorAnalyzer() {
    }

    /**
     * Retourne une liste de vecteurs d'erreur, un par corps :
     * erreur[i] = positionBH[i] - positionNaive[i].
     *
     * @param naiveBodies liste de corps après la simulation naïve
     * @param bhBodies    liste de corps après la simulation BH
     *           note  important :      (même taille, même ordre)
     */
    public List<Vector2D> computeVectorErrors(List<Body> naiveBodies,List<Body> bhBodies) {

        int n = naiveBodies.size();
        List<Vector2D> errors = new ArrayList<>(n);

        for (int i = 0; i < n; i++) {
            Vector2D xNaiv = naiveBodies.get(i).getPosition();
            Vector2D xBH  = bhBodies.get(i).getPosition();

            double dx = xBH.getX() - xNaiv.getX();
            double dy = xBH.getY() - xNaiv.getY();

            errors.add(new Vector2D(dx, dy));
        }

        return errors;
    }

    public double computeSumOfDistances(List<Body> naiveBodies,List<Body> bhBodies) {

        int n = naiveBodies.size();
        double sum = 0.0; // somme des distances pour tous les corps

        for (int i = 0; i < n; i++) {
            Vector2D xNaiv = naiveBodies.get(i).getPosition();
            Vector2D xBH  = bhBodies.get(i).getPosition();

            double dx = xBH.getX() - xNaiv.getX();
            double dy = xBH.getY() - xNaiv.getY();

            double di = Math.sqrt(dx * dx + dy * dy); // distance(x_i^BH, x_i^Naif)
            sum += di;
        }

        return sum; 
    }


    public double meanError(List<Body> naiveBodies,List<Body> bhBodies){
        double resultSum = this.computeSumOfDistances(naiveBodies,bhBodies);
        int sizeBodie = naiveBodies.size();
        double meanError = resultSum/sizeBodie;
        return meanError;
    }


}
