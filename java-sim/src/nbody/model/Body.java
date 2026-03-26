package nbody.model;

public class Body {

    private String id;
    private double mass;
    private Vector2D position;
    private Vector2D velocity;
    private Vector2D force;

    /**
     * Construit un corps.
     *
     * @param id (Type= String) identifiant / nom du corps (non nul et non vide)
     * @param mass (Type= double) masse du corps en kg (doit être > 0)
     * @param position un objet de type Vector2D, vecteur position initiale du corps
     * @param velocity un objet de type Vector2D, vecteur vitesse du corps.
     * 
     * Note pour documentation : La force ne faisant pas partie des variables à introduire dans le constructeur, elle represente la force appliquée sur le corps à un instant t, ce qui voudrait dire qu'à la création du corps, aucune force ne lui ai appliqué. C'est au travers des iterations que la force qu'elle reçoit viendra à changer.
     * 
     * Le vecteur Force indique la direction potentielle que prendra le corps à sa prochaine itération.
     */
    public Body(String id, double mass, Vector2D position, Vector2D velocity) {

        this.id = id;
        this.mass = mass;
        this.position = position;
        this.velocity = velocity;
        this.force = new Vector2D(0.0, 0.0);
    }

    /**
     * Retourne le nom du corps.
     * @return id, une chaine de caracteres.
     */
    public String getId() {
        return id;
    }

    /**
     * Modifie le nom du corps.
     * @param id nouveau nom (non nul et non vide)
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Retourne la masse du corps.
     * @return masse en kg
     */
    public double getMass() {
        return mass;
    }

    /**
     * Modifie la masse du corps.
     * @param mass de type réel.
     */
    public void setMass(double mass) {
        this.mass = mass;
    }

    /**
     * Retourne la position du corps.
     * @return position, un objet de type vecteur.
     */
    public Vector2D getPosition() {
        return position;
    }

    /**
     * Modifie la position du corps.
     * @param position
     */
    public void setPosition(Vector2D position) {
        this.position = position;
    }

    /**
     * Retourne la composante vitesse du corps.
     * Note pour documentation : Le vecteur vitesse (vx, vy) est composé de deux champs, vx qui represente la variation sur l'axe x et vy la variation sur l'axe y, 
     * 
     * Pour obtenir la valeur de la vitesse au sens metre par seconde, il faudra calculer la norme du vecteur vitesse.
     * 
     * @return velocity, la composante vectorielle de la vitessse.
     */
    public Vector2D getVelocity() {
        return velocity;
    }

    /**
     * Modifie la composante vitesse du corps.
     * @param velocity de type vecteur.
     */
    public void setVelocity(Vector2D velocity) {
        this.velocity = velocity;
    }
    

    /**
     * Retourne la force vectorielle d'un corps.
     * 
     * Pour pouvoir calculer la force totale appliquée en Newton, il faudrait calculer la norme de cette force.
     * @return force, un vecteur2D, 
     */
    public Vector2D getForce() {
        return force;
    }

    public void setForce(Vector2D force) {
        this.force = force;
    }

    /**
     * Remet la force à (0,0).
     */
    public void resetForce() {
        this.force.zero();
    }

    /**
     * Permet d'ajouter une force à une autre
     * @param fx, la composante sur l'abscisse.
     * @param fy, la composante sur l'ordonnée.
     */
    public void addForce(double fx, double fy) {
        force.add(fx, fy);
    }

    /**
     * Permet d'ajouter une force à une autre en entrant directement le vecteur et non les composants sur les axes.
     * @param f, la force à entrer.
     */
    public void addForce(Vector2D f) {
        force.add(f);
    }

    @Override
    public String toString() {
        return "Body{" +
                "id='" + id + '\'' +
                //", mass=" + mass +
                ", position=" + position +
                //", velocity=" + velocity +
                "}\n";
    }

}
