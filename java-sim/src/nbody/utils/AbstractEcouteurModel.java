package nbody.utils;

import java.util.*;

public abstract class AbstractEcouteurModel {
    protected List<EcouteurModel> listeEcouteur = new ArrayList<>();

    public void ajoutEcouteur(EcouteurModel e) {
        listeEcouteur.add(e);
    }

    public void retraitEcouteur(EcouteurModel e) {
        listeEcouteur.remove(e);
    }

    public void fireChangement() {
        for (EcouteurModel ecouteur : listeEcouteur) {
            //System.out.println("oui");
            ecouteur.modelMiseAjour(this);

        }
    }
}