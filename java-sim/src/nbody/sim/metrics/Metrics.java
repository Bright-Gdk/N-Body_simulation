package nbody.sim.metrics;

import nbody.sim.init.MassDistributionType;
import nbody.sim.init.SpatialDistributionType;

public class Metrics {
    private String runId;
    private String algorithm; 
    private int nbBody;
    private int capacityOfBodyInLeaf;
    private int nbStep;
    private double deltaT;
    private double totalRealTimeExecution;
    private long nbInteraction;
    private SpatialDistributionType spatialType;
    private MassDistributionType massType;
    private double sumPosError;
    private double algoParameter;

    public Metrics(String runId, String algorithm, int nbBody, int capacityOfBodyInLeaf, int nbStep, double deltaT, 
                   double totalTime, long nbInt, SpatialDistributionType sType, 
                   MassDistributionType mType, double error, double param) {
        this.runId = runId;
        this.algorithm = algorithm;
        this.nbBody = nbBody;
        this.capacityOfBodyInLeaf = capacityOfBodyInLeaf;
        this.nbStep = nbStep;
        this.deltaT = deltaT;
        this.totalRealTimeExecution = totalTime;
        this.nbInteraction = nbInt;
        this.spatialType = sType;
        this.massType = mType;
        this.sumPosError = error;
        this.algoParameter = param;
    }

    public String getRunId() { 
        return runId; 
    }

    public String getAlgorithm() { 
        return algorithm; 
    }

    public int getNumberOfBody() { 
        return nbBody; 
    }

    public int getcapacityOfBodyInLeaf(){
        return this.capacityOfBodyInLeaf;
    }

    public int getNumberOfStep() { 
        return nbStep; 
    }

    public double getDeltaT() { 
        return deltaT; 
    }

    public double getTotalRealTimeExecution() { 
        return totalRealTimeExecution; 
    }

    public long getnbInteraction() { 
        return nbInteraction; 
    }

    public SpatialDistributionType getSpatialType() { 
        return spatialType; 
    }

    public MassDistributionType getMassType() { 
        return massType; 
    }

    public double getSumPosError() { 
        return sumPosError; 
    }

    public double getAlgoParameter() { 
        return algoParameter; 
    }
}