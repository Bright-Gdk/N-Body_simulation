package nbody;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.*;


import java.io.IOException;
import java.io.File;


import java.util.*;
import nbody.model.*;
import nbody.sim.SimulationNbody;
import nbody.sim.algos.*;
import nbody.sim.init.*;
import nbody.sim.integrator.EulerIntegrator;
import nbody.sim.integrator.Integrator;
import nbody.sim.metrics.*;
import nbody.sim.output.WritterCsvMetrics;
import nbody.utils.SimulationController;
import nbody.utils.SimulationGUI;
import nbody.utils.SimulationPanel;

public class Main {

    private static final Logger logger = Logger.getLogger("nbody");

    /**
     * Méthode pour la creation des fichiers de logs
     * @param runID, l'identifiant de la simulation courante.
     */
    public static void setupLogger(String runID) {
        try {
            //récuperation du chemin envoyé par build.xml.
            String logDirPath = System.getProperty("log.directory", "output/logs");
            logger.setUseParentHandlers(false); // desactivation des logs dans la console.
            
            File logDir = new File(logDirPath);
            if (!logDir.exists()) {
                logDir.mkdirs();
            }

            // Création d'un gestionnaire de fichier , Le "true" à la fin permet d'ajouter à la suite du fichier s'il existe déjà
            FileHandler fileHandler = new FileHandler(logDirPath + "/simulation_"+runID+".log", true);
            fileHandler.setFormatter(new SimpleFormatter()); // pour la lisibilité.

            logger.addHandler(fileHandler);
            logger.setLevel(Level.INFO);

            logger.info("---NOUVELLE SIMULATION LANCÉE ---");

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Impossible de créer le fichier de logs.", e);
        }
    }


    /**
     * Affiche le menu d'aide avec un encadrement propre pour l'utilisateur.
     */
    private static void printHelp() {
        System.out.println("╔═════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                === SIMULATION N-CORPS : MENU D'AIDE ===                 ║");
        System.out.println("╠═════════════════════════════════════════════════════════════════════════╣");
        System.out.println("║ Utilisation : ./scripts/run.sh [OPTIONS]                                ║");
        System.out.println("║ PENSER À LANCER LA COMMANDE DEPUIS JAVA-SIM                             ║");
        System.out.println("║                                                                         ║");
        System.out.println("║ Options disponibles pour le mode simulation et analyse :                ║");
        System.out.println("║   -n, --nbody <entier>    Ajouter un nombre de corps (ex: 5000)         ║");
        System.out.println("║   -i, --iterations <entier> Nombre d'itérations                         ║");
        System.out.println("║   -t, --theta <réel>      Ajouter une valeur Theta (ex: 0.8)            ║");
        System.out.println("║   -c, --capacity <entier> nb corps avant subdivision d'une feuille.     ║");
        System.out.println("║   -p, --precision <entier> Ajouter un degré de précision FMM (ex: 8)    ║");
        System.out.println("║                                                                         ║");
        System.out.println("║ Exemple :                                                               ║");
        System.out.println("║   ./scripts/run.sh -n 2500 -i 10 -t 0.75 -c 2 -p 3                      ║");
        System.out.println("╠═════════════════════════════════════════════════════════════════════════╣");
        System.out.println("║   -v, --visual  Lancer la visualisation graphique de (Algo Naïf)        ║");
        System.out.println("║                                                                         ║");
        System.out.println("║ Exemple :                                                               ║");
        System.out.println("║   ./scripts/run.sh -n 250 -v                                            ║");
        System.out.println("╚═════════════════════════════════════════════════════════════════════════╝");
        System.out.println("║   -h, --help              Afficher ce menu d'aide                       ║");
        System.out.println("║                                                                         ║");
        System.out.println("║ Exemple :                                                               ║");
        System.out.println("║   ./scripts/run.sh -h                                                   ║");
        System.out.println("╚═════════════════════════════════════════════════════════════════════════╝");
    }



    private static void visualizationMode(double G, double deltaT, Integrator integrator, long seedBase, Set<Integer> userSizes){
        String runId = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        setupLogger(runId);
        System.out.println("\n--- LANCEMENT DE LA VISUALISATION GRAPHIQUE ---");
        int n = userSizes.iterator().next();
                
        SpatialDistributionGenerator spatialGen = new SpatialDistributionGenerator(SpatialDistributionType.BETA_UNIFORM, 1e11, seedBase);
        MassDistributionGenerator massGen = new MassDistributionGenerator(MassDistributionType.UNIFORM, 1e20, 1e25, 1e24, seedBase + 1);
        List<Body> bodies = new TestGenerator(spatialGen, massGen).generateBodies(n);

            
        NbodyAlgorithm algoNaive = new NaiveAlgorithm(G, 1e-3);
        SimulationNbody sim = new SimulationNbody(algoNaive, integrator);
        SimulationPanel panel = new SimulationPanel(sim, bodies);
        new SimulationGUI(panel);
        SimulationController controller = new SimulationController(sim, bodies,  deltaT);
        controller.start();
    }


    private static void analyzeMode(double G, double deltaT, Integrator integrator, long seedBase, int iterations, Set<Integer> userSizes,Set<Integer> userCapacities,Set<Double> userThetas,Set<Integer> userPrecisions ){
        //Set<Integer> sizes = new TreeSet<>(Arrays.asList(100, 500, 1345, 2026, 5000));

        int maxN = 1000;
        if (!userSizes.isEmpty()) {
            int temporaireMax = Integer.MIN_VALUE;
            for (Integer size : userSizes) {
                if (size > temporaireMax) {
                    temporaireMax = size;
                }
            }
            maxN = temporaireMax;
        }
        Set<Integer> sizes = new TreeSet<>();
        for (int i = 1; i <= 5; i++) {
            sizes.add((maxN / 5) * i); 
        }
        sizes.add(maxN);

        //sizes.addAll(userSizes);

        int maxC = userCapacities.stream().max(Integer::compare).orElse(1);
        Set<Integer> listOfCapacity = new TreeSet<>();
        
        // Test par pas selon la valeur saisi. 
        /**
         * Si l'utilisateur saisit -c 30
         * Le pas est 30 / 3 = 10.
         * le csv contiendra les capacités {1, 11, 21, 30}
         */
        for (int c = 1; c <= maxC; c += Math.max(1, maxC / 3)) {
            listOfCapacity.add(c);
        }
        listOfCapacity.add(maxC);


        int maxP = userPrecisions.stream().max(Integer::compare).orElse(1);
        Set<Integer> fmmPrecisions = new TreeSet<>();
        for (int p = 1; p <= maxP; p++) {
            fmmPrecisions.add(p);
        }
                
        int finalIterations = iterations;

                
        String runId = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String dirPath = "output/runs/Simulation_" + runId;
        setupLogger(runId);

        System.out.println("\n------ CONFIGURATION VALIDÉE -----------");
        System.out.println("Itérations         : " + finalIterations);
        System.out.println("Tailles (N)        : " + sizes);
        System.out.println("Thetas (θ)         : " + userThetas);
        System.out.println("Capacités feuilles : " + listOfCapacity);
        System.out.println("Précisions FMM     : " + fmmPrecisions);
        System.out.println("----------------------------------------\n");

        logger.info(String.format("Lancement de l'analyse avec les corps "+ sizes +" et " +finalIterations + " itérations"+ ", theta : "+userThetas+", capacités feuilles " + listOfCapacity + ", fmm précisions " + fmmPrecisions));

            
         List<SpatialDistributionType> spatialTypes = Arrays.asList(
             SpatialDistributionType.BETA_UNIFORM, 
             SpatialDistributionType.BETA_RIGHT, 
             SpatialDistributionType.BETA_LEFT, 
             SpatialDistributionType.BETA_SYMETRIC
         );

         List<MassDistributionType> massTypes = Arrays.asList(
             MassDistributionType.UNIFORM
         );

        PositionVectorErrorAnalyzer posErrorAnalyzer = new PositionVectorErrorAnalyzer();
        DeepCloneBody cloner = new DeepCloneBody();


        try {
            Files.createDirectories(Paths.get(dirPath));
        } catch (Exception e) {
            System.err.println("Erreur lors de la création du dossier de sortie : " + e.getMessage());
        }

        WritterCsvMetrics csvWriter = new WritterCsvMetrics(Paths.get(dirPath + "/sim.csv"));

        System.out.println("Démarrage des simulations");
            
        for (int n : sizes) {
            System.out.println("\n--- Simulation avec " + n + " corps ---");

            for (SpatialDistributionType sd : spatialTypes) {
                for (MassDistributionType md : massTypes) {

                    SpatialDistributionGenerator spatialGen = new SpatialDistributionGenerator(sd, 1e11, seedBase + 1);
                    MassDistributionGenerator massGen = new MassDistributionGenerator(md, 1e20, 1e25, 1e24, seedBase + 2);
                    TestGenerator scenarioGen = new TestGenerator(spatialGen, massGen);

                    List<Body> initialBodies = scenarioGen.generateBodies(n);

                    // Exécution de l'Algo Naïf
                    List<Body> bodiesNaive = cloner.cloneBodies(initialBodies);
                    NbodyAlgorithm algoNaive = new NaiveAlgorithm(G, 1e-3);
                    SimulationNbody simNaive = new SimulationNbody(algoNaive, integrator);
                    //Metrics mNaive = simNaive.run2(runId, bodiesNaive, iterations, deltaT, sd, md, 0.0, 0.0);
                    Metrics mNaive = simNaive.run2(runId, bodiesNaive, 0, iterations,  deltaT, sd, md, 0, 0);
                    csvWriter.write(mNaive);


                    // Exécution de FMM 
                    for (int precision : fmmPrecisions) {
                        List<Body> fmmBodies = cloner.cloneBodies(initialBodies);
                                    

                        for(int capacity : listOfCapacity){
                            NbodyAlgorithm algofmm = new FastMultipleMethod(G, capacity, precision);
                            SimulationNbody simfmm = new SimulationNbody(algofmm, integrator);
                            Metrics mFMM = simfmm.run2(runId + "_FMM_" +precision,  fmmBodies, capacity, iterations, deltaT, sd, md, 0.0, (double)precision);

                            double errorfmm = posErrorAnalyzer.computeSumOfDistances(bodiesNaive, fmmBodies);
                            Metrics mFMM_with_error = new Metrics(
                                mFMM.getRunId(), mFMM.getAlgorithm(), mFMM.getNumberOfBody(), mFMM.getcapacityOfBodyInLeaf(),
                                mFMM.getNumberOfStep(), mFMM.getDeltaT(), mFMM.getTotalRealTimeExecution(),
                                mFMM.getnbInteraction(), mFMM.getSpatialType(), mFMM.getMassType(),
                                errorfmm, precision 
                            );
                            csvWriter.write(mFMM_with_error);
                        }
                    }



                    // Exécution de Barnes-Hut pour chaque valeur de theta
                    for (double theta : userThetas) {
                        List<Body> bodiesBH = cloner.cloneBodies(initialBodies);

                        for(int capacity : listOfCapacity){

                            NbodyAlgorithm algoBH = new BarnesHut(G, capacity, theta);
                            SimulationNbody simBH = new SimulationNbody(algoBH, integrator);
                            Metrics mBH = simBH.run2(runId + "_THETA_" + theta, bodiesBH, capacity, iterations, deltaT, sd, md, 0.0, theta);

                            double errorBH = posErrorAnalyzer.computeSumOfDistances(bodiesNaive, bodiesBH);
                            Metrics mBH_with_error = new Metrics(
                                mBH.getRunId(), mBH.getAlgorithm(), mBH.getNumberOfBody(), mBH.getcapacityOfBodyInLeaf(),
                                mBH.getNumberOfStep(), mBH.getDeltaT(), mBH.getTotalRealTimeExecution(),
                                mBH.getnbInteraction(), mBH.getSpatialType(), mBH.getMassType(),
                                errorBH, theta 
                            );
                            csvWriter.write(mBH_with_error);
                        } 
                    }
                }
            }
        }
        System.out.println("\n Simulation terminée!");
        System.out.println("Les résultats seront sauvegardés dans : " + dirPath);
    }

    public static void main(String[] args) {

        if (args.length == 0) {
            printHelp();
        }else{
            // Conteneurs pour la saisie de l'user.
            Set<Integer> userSizes = new TreeSet<>();
            Set<Integer> userCapacities = new TreeSet<>();
            Set<Double> userThetas = new TreeSet<>();
            Set<Integer> userPrecisions = new TreeSet<>();
            int iterations = -1;
            boolean visualMode = false;

            double G = 6.67430e-11;
            double deltaT = 30.0;
            long seedBase = 3214L;
            EulerIntegrator integrator = new EulerIntegrator();


            // Lecture des paramètres
            try {
                for (int i = 0; i < args.length; i++) {
                    switch (args[i]) {
                        case "-v":
                        case "--visual":
                            visualMode = true;
                            break;
                        case "-h":
                        case "--help":
                            printHelp();
                            return;
                        case "-n":
                        case "--nbody":
                            if (i + 1 < args.length) userSizes.add(Integer.parseInt(args[++i]));
                            else throw new IllegalArgumentException("Valeur manquante pour -n");
                            break;
                        case "-i":
                        case "--iterations":
                            if (i + 1 < args.length) iterations = Integer.parseInt(args[++i]);
                            else throw new IllegalArgumentException("Valeur manquante pour -i");
                            break;
                        case "-t":
                        case "--theta":
                            if (i + 1 < args.length){
                                double usT = Double.parseDouble(args[++i]);
                                for (double t = 0.0; t < usT ; t += 0.25) {
                                    userThetas.add(t);
                                }
                                userThetas.add(usT);                           
                            }else {
                                throw new IllegalArgumentException("Valeur manquante pour -t");
                            }
                            break;
                        case "-c":
                        case "--capacity":
                            if (i + 1 < args.length){
                                userCapacities.add(Integer.parseInt(args[++i]));
                            } 
                            else{
                                throw new IllegalArgumentException("Valeur manquante pour -c");
                            } 
                            break;
                        case "-p":
                        case "--precision":
                            if (i + 1 < args.length){
                                userPrecisions.add(Integer.parseInt(args[++i]));
                            }
                            else{
                                throw new IllegalArgumentException("Valeur manquante pour -p");
                            }
                            break;
                        default:
                            System.err.println("Paramètre inconnu : " + args[i]);
                            System.exit(1);
                    }
                }

                if (visualMode) {
                    if (userSizes.isEmpty()) {
                        System.err.println(" CHER UTILISATEUR, En Mode visuel : -n est OBLIGATOIRE, SINON PAS DE CORPS :) ");
                         System.out.println(" lancer la commande --> ant run ou --> sh scripts/run.sh -h  pour avoir le menu d'aide   ");
                        System.exit(1);
                    }else{
                        visualizationMode(G, deltaT, integrator,seedBase,userSizes);
                    }
                } else {
                    
                    if (userSizes.isEmpty() || userCapacities.isEmpty() || userThetas.isEmpty() || userPrecisions.isEmpty() || iterations == -1) {
                        System.err.println("╔════════════════════════════════════════════════════════════════════╗");
                        System.err.println("║ TOUS LES PARAMÈTRES SONT OBLIGATOIRES ( POUR L'ANALYSE )           ║");
                        System.err.println("║ Vous devez fournir au moins une valeur pour : -n, -i, -t, -c, -p   ║");
                        System.err.println("╚════════════════════════════════════════════════════════════════════╝");
                        System.exit(1);
                    }else{
                        analyzeMode(G, deltaT, integrator,seedBase,iterations,userSizes,userCapacities,userThetas,userPrecisions);
                    }
                }
                

            } catch (Exception e) {
                System.err.println("Erreur de saisie : " + e.getMessage());
                System.exit(1);
            }
            System.out.println("===================A BIENTÔT====================");
        }   
    }
}