package nbody.sim.integrator;

import java.util.List;

import nbody.model.Body;

/**
 * Interface definissant les contrats communs pour les differents intégrateurs que nous utiliserons.
 */
public interface Integrator {

    /**
     * comporte le nom de l'integrateur utilisée.
     * @return le nom de l'integrateur(Type : une chaine de caractere)
     */
    String integratorName();
    
    /**
     * la méthode step, met à jour les positions des corps et les vitesses dans le temps
     * @param bodies, les corps à mettre à jour.
     * @param deltaT, le pas de temps.
     */
    void step(List<Body> bodies, double deltaT);
}
