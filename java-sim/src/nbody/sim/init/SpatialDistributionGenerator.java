package nbody.sim.init;

import java.util.Random;
import org.apache.commons.math3.distribution.BetaDistribution; // bibliothèque externe (librairie jar placée dans le dossier lib/) pour avoir la loi de distribution beta


/**
 * Génère des positions 2D selon différentes distributions spatiales.
 * Les positions sont centrées autour de (0,0) et contrôlées par boxSize.
 */
public class SpatialDistributionGenerator {

    private SpatialDistributionType type;
    private double boxSize;
    private Random random;

    // Paramètres pour les lois bêta
    private double alpha_x;
    private double beta_x;
    private double alpha_y;
    private double beta_y;

    private BetaDistribution betaX;
    private BetaDistribution betaY;


    /**
     * @param type type de distribution spatiale
     * @param boxSize taille caractéristique de la zone (largeur du carré)
     * @param seed graine du générateur aléatoire
     */
    public SpatialDistributionGenerator(SpatialDistributionType type,double boxSize,long seed) {
        this(type,boxSize, seed,2.0, 2.0,   0.5, 0.5);  
    }


    public SpatialDistributionGenerator(SpatialDistributionType type,double boxSize,long seed,double alpha_x,double beta_x,double alpha_y,double beta_y) {
        this.type = type;
        this.boxSize = boxSize;
        this.random = new Random(seed);
        this.alpha_x = alpha_x;
        this.beta_x = beta_x;
        this.alpha_y = alpha_y;
        this.beta_y = beta_y;
        this.setParams(alpha_x,beta_x,alpha_y,beta_y);
    }
    
    public SpatialDistributionType getType() {
        return type;
    }

    public void setType(SpatialDistributionType type) {
        this.type = type;
    }

    public  void setParams(double newAlphaX, double newBetaX,double newAlphaY, double newBetaY) {
        this.betaX = new BetaDistribution(newAlphaX, newBetaX);
        this.betaY = new BetaDistribution(newAlphaY, newBetaY);
    }


    /**
     * Génère une position (x,y) sous forme de double[2].
     */
    public double[] nextPosition() {
        double x;
        double y;
        double ux;
        double uy;

        switch (type) {
            case BETA_UNIFORM:
                // x = (random.nextDouble() - 0.5) * boxSize;
                // y = (random.nextDouble() - 0.5) * boxSize;
                this.setParams(1.0,1.0,1.0,1.0);
                ux = this.betaX.sample();
                uy = this.betaY.sample();
                x = (ux - 0.5) * boxSize;
                y = (uy - 0.5) * boxSize;
                break;

            case BETA_LEFT:
                this.setParams(2.0,5.0,2.0,5.0);
                // x = this.betaX.sample();
                // y = this.betaY.sample();
                ux = this.betaX.sample();
                uy = this.betaY.sample();
                x = (ux - 0.5) * boxSize;
                y = (uy - 0.5) * boxSize;               
                break;

            case BETA_RIGHT:
                this.setParams(5.0,2.0,5.0,2.0);
                // x = this.betaX.sample();
                // y = this.betaY.sample();
                ux = this.betaX.sample();
                uy = this.betaY.sample();
                x = (ux - 0.5) * boxSize;
                y = (uy - 0.5) * boxSize;                
                break;

            case BETA_SYMETRIC:
                this.setParams(4.0,4.0,4.0,4.0);
                // x = this.betaX.sample();
                // y = this.betaY.sample();
                ux = this.betaX.sample();
                uy = this.betaY.sample();
                x = (ux - 0.5) * boxSize;
                y = (uy - 0.5) * boxSize;               
                break;          


            default:
                x = 0.0;
                y = 0.0;
        }

        return new double[]{x, y};
    }


}
