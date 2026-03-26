package nbody.sim.algos;

import java.util.List;

import nbody.model.Body;

/**
 * Interface commmune pour les différents algorithmes à utiliser.
 * Apres appel, chaque body contient la force resultante de l'iteration courante.
 */
public interface NbodyAlgorithm {

    /**
     * Methode contenant le nom de l'algorithme utilisée.
     * @return le nom de l'algo, de type chaine de caracteres.
     */
    String algorithmName();

    /**
     * computeForces a pour but de calculer et d'accumuler les forces gravitationnelles, sur chaque corps. Elle remet tout d'abord les forces à zero pour chaque corps avant tout calcul.
     * 
     * @param bodies, un liste de corps de taille n
     */
    void computeForce(List<Body> bodies);


    /**
     * Cette méthode a pour objectif de remettre à zéro le compteur d'interaction avant une simulation. 
     * 
     * Description : Cette remise à zero est nécessaire afin de permettre à chaque algorithme de calculer son nombre d'interaction.
     */
    void resetNbInteraction();


    /**
     * Cette méthode renvoie le nombre total d'interactions effectuées depuis la derniere mise à zero.
     * @return le nombre d'interaction de type long.
     */
    long getNbInteraction();
    
    
}
