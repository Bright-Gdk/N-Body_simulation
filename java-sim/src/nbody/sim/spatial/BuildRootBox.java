package nbody.sim.spatial;

import java.util.List;
import java.util.logging.Logger;

import nbody.model.Body;
import nbody.model.Vector2D;


/**
 * Utilitaire pour la construction de la boite racine.
 * On lui donne la liste des corps de notre systeme, il determine les coordonnées minimales et maximales et construit la boîte racine en conséquence.
 */
public class BuildRootBox {

    private List<Body> bodies;

    private static final Logger logger = Logger.getLogger(BuildRootBox.class.getName());

    /**
     * Constructeur de la boite racine.
     * @param bodies, la liste des corps.
     */
    public BuildRootBox(List<Body> bodies){
        this.bodies = bodies; 
    }

    /**
     * Recuperer la liste des corps ayant servi à construire la boîte racine.
     * @return, la liste des corps.
    */
    public List<Body> getBodies() {
        return bodies;
    }

    public void setBodies(List<Body> bodies) {
        this.bodies = bodies;
    }

    /**
     * Methode principale servant à construire le quadbox initalise.
     * Elle récupere les coordonnées de tous les corps et cherche coordonnées minimales et maximales de ces corps. 
     * Elle construit alors le quadbox intiale en fonction de la coordonnée la plus minimale et la plus maximale, ce qui permettra de conserver tous les corps dans la boite.
     * @return, le quadbox initiale.
     */
    public QuadBox buildInitialBox() {

        if (bodies == null || bodies.isEmpty()) {
            logger.warning("Warning de Tentative de construction d'une boîte racine avec une liste de corps vide !");
            return null;
        }

        logger.info("Recherche des dimensions de la boîte racine pour " + bodies.size() + " corps.");

        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;

        for (Body b : this.bodies) {
            Vector2D pos = b.getPosition();
            minX = Math.min(minX, pos.getX());
            maxX = Math.max(maxX, pos.getX());
            minY = Math.min(minY, pos.getY());
            maxY = Math.max(maxY, pos.getY());
        }

        double centerX = (minX + maxX) / 2.0;
        double centerY = (minY + maxY) / 2.0;
        
        // * 1.1 pour agrandir un peu la taille de la boîte afin que le corps ayant les coordonnées minimales et maximales ne se collent pas à la boite où ne soit pas à la frontière.
        double size = Math.max(maxX - minX, maxY - minY) * 1.1;


        logger.info(String.format("Boîte racine créée avec un Centre: (%.2f, %.2f) et de Taille: %.2f", centerX, centerY, size));

        return new QuadBox(new Vector2D(centerX, centerY), size);
    }
}
