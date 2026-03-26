package nbody.sim.output;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import nbody.sim.metrics.Metrics;

/**
 * Cette classe est un writter CSV qui récupère les mésures obtenus lors d'une simulation et qui les mets dans un fichier csv dédiés pour l'analyse.
 * - Dans cette classe, chaque execution de simulation ajoute une ligne.
 */
public class WritterCsvMetrics {

    private final Path csvFilePath;

    /**
     * Constructeur pour le parsing des données.
     * @param csvFilePath, le chemin du fichier csv vers lequel les données doivent être dirigés.
     */
    public WritterCsvMetrics(Path csvFilePath){
        this.csvFilePath = csvFilePath; 
    }

    /**
     * Méthode principale qui ecrit une ligne csv dans le fichier dédié à partir des mesures lui ayant été fournis.
     * 
     * 
     * Description : Cette Méthode est responsable de la verification, de la création et de l'ajout de nouvelles lignes csv, à son lancement, elle s'assure de verifier que le dossier devant contenir le fichier résultat existe, sinon elle le créé, ensuite, elle écrit les entêtes du fichier csv si elle n'existe pas, puis ajoute les lignes de mesures.
     * 
     * 
     * @param metrics, les mesures à fournir.
     */
    public void write(Metrics metrics){
        try {
            
            createParentDirectoryIfNotExists(); 
            writeHeaderIfFileIsNew(); 
            appendMetricsLine(metrics);

        } catch (IOException exception) {
            throw new RuntimeException("Erreur d'écriture du fichier CSV : "+ csvFilePath, exception);
        }
    }


    /**
     * Méthode permettant de creer le dossier devant contenir le fichier, si elle n'existe pas.
     * 
     * Elle est private parce qu'elle n'a pas besoin d'etre connu par les autres, elle est directement appelé dans la méthode write.
     */
    private void createParentDirectoryIfNotExists() throws IOException{
        Path parentFolder = csvFilePath.getParent();

        if(parentFolder != null && !Files.exists(parentFolder)){
            Files.createDirectories(parentFolder);
        }
    }


    /**
     * Méthode permettant d'ecrire les entetes(le nom des colonnes) du fichier csv, si bien evidement, le fichier est vide ou si c'est la premiere fois qu'il est crée.
     */
    private void writeHeaderIfFileIsNew() throws IOException{
        if(!Files.exists(csvFilePath) || Files.size(csvFilePath) == 0){
            String columnName = "runId,algorithm,nbBody,capacityOfBodyInLeaf,nbStep,deltaT,timeMs,nbInteraction,distrSpacial,distMass,sumPosError,param";

            Files.writeString(
                csvFilePath,  
                columnName + System.lineSeparator(),
                StandardCharsets.UTF_8, 
                StandardOpenOption.CREATE, 
                StandardOpenOption.TRUNCATE_EXISTING
            );
        }
    }


    /**
     * Ajoute la ligne correspondant à une mesure.
     */
    private void appendMetricsLine(Metrics metrics) throws IOException{
        String line = 
                quote(metrics.getRunId()) + "," +
                quote(metrics.getAlgorithm()) + "," +
                metrics.getNumberOfBody() + "," +
                metrics.getcapacityOfBodyInLeaf()+ ","+
                metrics.getNumberOfStep() + "," +
                metrics.getDeltaT() + "," +
                metrics.getTotalRealTimeExecution() + ","+
                metrics.getnbInteraction() + ","+
                quote(metrics.getSpatialType().toString()) + "," + 
                quote(metrics.getMassType().toString()) + "," +
                metrics.getSumPosError() + "," +
                metrics.getAlgoParameter(); // Contiendra theta ou precision.


                Files.writeString(
                    csvFilePath, 
                    line + System.lineSeparator(), 
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
                );
    }




    /**
     * Cette méthode permet d'echapper correctement les caracteres dans le csv
     * @param characters
     * @return une version compatible avec un bon csv
     */
    private String quote(String characters){
        if(characters == null){
            return "\"\"";
        }
        return "\"" + characters.replace("\"", "\"\"") + "\"";
    }



}
