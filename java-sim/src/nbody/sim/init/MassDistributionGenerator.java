package nbody.sim.init;

import java.util.Random;

/**
 * Génère des masses selon différents types de distributions.
 */
public class MassDistributionGenerator {

    private MassDistributionType type;
    private double massMin;
    private double massMax;
    private double constantMass;
    private Random random;

    /**
     * @param type type de distribution (CONSTANT, UNIFORM)
     * @param massMin masse minimale
     * @param massMax masse maximale
     * @param constantMass masse utilisée pour CONSTANT
     * @param seed graine du générateur aléatoire 
     */
    public MassDistributionGenerator(MassDistributionType type,double massMin,double massMax,double constantMass,long seed) {
        this.type = type;
        this.massMin = massMin;
        this.massMax = massMax;
        this.constantMass = constantMass;
        this.random = new Random(seed);
    }

    /**
     * Génère une nouvelle masse selon la distribution choisie.
     */
    public double nextMass() {
        switch (type) {
            //case CONSTANT:
                //return constantMass;

            case UNIFORM:
                return massMin + random.nextDouble() * (massMax - massMin);

            default:
                return constantMass;
        }
    }

    public MassDistributionType getType() {
        return type;
    }
}
