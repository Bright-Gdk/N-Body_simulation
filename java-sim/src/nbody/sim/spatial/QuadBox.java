package nbody.sim.spatial;

import nbody.model.Vector2D;

/**
 * Représente une région carrée de l’espace 2D.
 * Sert de fondation spatiale au Quadtree (BH et FMM).
 * 
 * Dans toute la classe boîte correspond à un noeud de l'arbre
 */
public class QuadBox {

    /** position centrale de l'espace. */
    private final Vector2D center;

    /** longueur du côté de la boîte */
    private final double size;

    /** Demi-côté de la boîte (évite de recalculer tout le temps) */
    private final double halfSize;

    /**
     * Quart de côté de la boîte (pour positionner les sous-boîtes sans recalculer tout le temps)
     */
    private final double quarterSize;

    /**
     * Une boîte représente un carré dans l'espace à 2D, elle est notamment utile lorsque le noeud du quadtree devront se decomposé.
     * @param center de type Vecteur2D, il s'agit du centre de la boîte.
     * @param size de type réel, il s'agit de la valeur d'un coté.
     */
    public QuadBox(Vector2D center, double size) {
        this.center = center;
        this.size = size;
        this.halfSize = size / 2.0;
        this.quarterSize = size / 4.0;
    }

    /**
     * Permet de récupérer le vecteur représentant le centre de la boîte
     * 
     * @return Vecteur position du centre
     */
    public Vector2D getCenter() {
        return this.center;
    }

    /**
     * Renvoie la valeur du coté d'une boîte.
     * @return, le coté d'un carré de type double.
     */
    public double getSize() {
        return this.size;
    }


    /**
     * Obtenir la moitié du coté de la boîte.
     * @return halfsize de type reel.
     */
    public double getHalfSize(){
        return this.halfSize;
    }


    /**
     * Renvoie la coordonnée minimale de la boîte sur l'abscisse 
     * @return la valeur minimale de x.
     */
    public double getMinX(){
        return this.center.getX() - this.halfSize;
    }

    /**
     * Renvoie la coordonnée maximale de la boîte sur l'abscisse 
     * @return la valeur maximale de x.
     */
    public double getMaxX(){
        return this.center.getX() + this.halfSize;
    }


     /**
     * Renvoie la coordonnée minimale de la boîte sur l'ordonnée
     * @return la valeur minimale de y.
     */
    public double getMinY(){
        return this.center.getY() - this.halfSize;
    }


    /**
     * Renvoie la coordonnée maximale de la boîte sur l'ordonnée
     * @return la valeur maximale de y.
     */
    public double getMaxY(){
        return this.center.getY() + this.halfSize;
    }


    /**
     * Permet de savoir si un corps se trouve dans la boîte.
     * @param body, les coordonnées du corps
     * @return, vrai si le corps est dans la boîte et faux sinon.
     */
    public boolean contains(Vector2D body){
        double x = body.getX();
        double y = body.getY();

        if( (x >= this.getMinX() && x <= this.getMaxX()) && (y >= this.getMinY() && y <= this.getMaxY())){
            return true; 
        }else{
            return false; 
        }
    }

    /**
     * permet de créer la boîte correspondant à la sous-boîte Nord-Ouest.
     * 
     * @return Noeud au Nord-Ouest
     */
    public QuadBox NW() {
        return new QuadBox(new Vector2D(this.center.getX() - quarterSize, this.center.getY() + quarterSize), halfSize);
    }

    /**
     * permet de créer la boîte correspondant au sous-boîte Nord-Est
     * 
     * @return Noeud au Sud-Ouest
     */
    public QuadBox NE() {
        return new QuadBox(new Vector2D(this.center.getX() + quarterSize, this.center.getY() + quarterSize), halfSize);
    }

    /**
     * permet de créer la boîte correspondant au sous-boîte Sud-Ouest
     * 
     * @return Noeud au Sud-Ouest
     */
    public QuadBox SW() {
        return new QuadBox(new Vector2D(this.center.getX() - quarterSize, this.center.getY() - quarterSize), halfSize);
    }

    /**
     * permet de créer la boîte correspondant au sous-boîte Sous-boîte Sud-Est
     * 
     * @return Noeud au Sud-Est
     */
    public QuadBox SE() {
        return new QuadBox(new Vector2D(this.center.getX() + quarterSize, this.center.getY() - quarterSize), halfSize);
    }

    /**
     * Détermine si cette boîte est voisine d'une autre boîte de même taille.
     * Deux boîtes sont voisines si elles partagent un bord ou un coin.
     * Une boîte N'EST PAS voisine d'elle-même.
     */
    public boolean isNeighbor(QuadBox other) {
    double epsilon = 1e-9;
    
    
    double dx = Math.abs(this.center.getX() - other.center.getX());
    double dy = Math.abs(this.center.getY() - other.center.getY());
    
    
    double sumHalfWidths = this.halfSize + other.halfSize;
    
    return (dx <= sumHalfWidths + epsilon) && (dy <= sumHalfWidths + epsilon);
}


    @Override
    public String toString(){
        return "QuadBox : [Center= " + this.center + " and halfsize = "+ this.halfSize +"]";
    }
}