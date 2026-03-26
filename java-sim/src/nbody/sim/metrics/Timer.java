package nbody.sim.metrics;


/**
 * La classe Timer a pour objectif de mesurer le temps réel d'execution d'une simulation.
 */
public class Timer {
    
    private double startTime;

    /**
     * la méthode start a pour objectif de demarrer le chronometre en enregistrant l'instant courant en nanoSecond.
     */
    public void start(){
        startTime = System.nanoTime();
    }

    /**
     * elapsedTimeInNanoSecond permet d'obtenir le temps écoulé depuis le dernier start lancé.
     * @return timeElapsed.
     */
    public double elapsedTimeInNanoSecond(){
        double timeElapsed = System.nanoTime() - startTime;
        return timeElapsed; 
    }

    /**
     * Permet d'obtenir le temps en Milliseconds.
     * @return timeMs(Type: double)
     */
    public double elapsedTimeInMilliSecond(){
        double timeMs = elapsedTimeInNanoSecond() / 1_000_000.0;
        return timeMs;
    }

    
    /**
     * Permet d'obtenir le temps en Seconds.
     * @return timeS(Type: double)
     */
    public double elapsedTimeInSecond(){
        double timeS = elapsedTimeInNanoSecond() / 1_000_000_000.0;
        return timeS;
    }

    /**
     * Permet d'obtenir le temps en Minutes.
     * @return timeM(Type: double)
     */
    public double elapsedTimeInMinutes(){
        double timeM = elapsedTimeInSecond() / 60.0;
        return timeM;
    }

}
