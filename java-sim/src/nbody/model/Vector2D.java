package nbody.model;

/**
 * Vector2D est une classe qui représente un vecteur 2D (x,y).
 * Il est utilisé pour representer ce qu'est une position, une vitesse, et une force.
 */
public class Vector2D {
    private double x; 
    private double y; 

    /**
     * Constructeur du vecteur à 2 dimensions.
     * 
     * @param x de type réel, il représente la composante sur l'axe des abscisses. 
     * @param y de type réel, il représente la composante sur l'axe des ordonnées. 
     */
    public Vector2D(double x, double y){
        this.x = x; 
        this.y = y; 
    }

    /**
     * Permet d'obtenir la composante X du vecteur. 
     * @return x,  un réel, la composante sur l'abscisse du vecteur. 
     */
    public double getX(){
        return this.x; 
    }


    /**
     * Permet d'obtenir la composante Y du vecteur.
     * @return y, un réel, la composante sur l'ordonée du vecteur.
     */
    public double getY(){
        return this.y; 
    }

    /**
     * Permet de modifier la composante X du vecteur.
     * @param dx, la nouvelle valeur de la composante x.
     */
    public void setX(double dx){
        this.x = dx;
    }

    /**
     * Permet de modifier la valeur de la composante Y du vecteur.
     * @param dy, de type réel, la nouvelle valeur de la composante y.
     */
    public void setY(double dy){
        this.y = dy; 
    }


    /**
     * Permet de modifer tout le vecteur en une seule fois. On change les valeurs de x et de y.
     * @param x, de type réel, la nouvelle valeur de la composante x
     * @param y, de type réel, la nouvelle valeur de la composante y. 
     */
    public void set(double x, double y){
        this.x = x; 
        this.y = y; 
        
    }

    /**
     * La méthode add est celle qui permet de modifier les coordonnées du vecteur courant en lui ajoutant de nouvelles valeur.
     * 
     * @param dx, de type réel, la valeur de la composante x à ajouter. 
     * @param dy, de type réel, la valeur de la composante sur y à ajouter.
     */
    public void add(double dx, double dy){
        this.x += dx; 
        this.y += dy;
    }

    /**
     * Methode seconde permettant d'ajouter un vecteur à un autre en passant directement le vecteur plutot que les coordonnées.
     * @param v
     */
    public void add(Vector2D v) {
        this.x += v.x;
        this.y += v.y;
    }


    /**
     * Permet de remettre le vecteur à O 
     * @return une vecteur 2D remis à 0.
     */
    public Vector2D zero(){
        this.x = 0.0; 
        this.y = 0.0; 
        return this; 
    }

    /**
     *  Addition vectorielle.
     * 
     * @param v, vecteurà ajouter. 
     * @return un nouveau vecteur 2D.
     */
    public Vector2D add2(Vector2D v){
        return new Vector2D(this.x+v.getX() , this.y+v.getY());
    }
   

    /**
     * Soustraction vectorielle.
     * 
     * @param v, vecteur à soustraire.
     * @return un nouveau vecteur 2D.
     */
    public Vector2D minus(Vector2D v){
        return new Vector2D(this.x - v.getX(), this.y - v.getY());
    }

    /**
     * Multiplication par un scalaire.
     * 
     * @param nombre, le nombre réel, pour la multiplication scalaire. 
     * @return un nouveau vecteur 2D.
     */
    public Vector2D multiply(double nombre){
        return new Vector2D((this.x * nombre),(this.y * nombre));
    }


    /**
     * Norme euclidienne au carré du vecteur.
     * 
     * @return ||this||² , un nombre réel.
     */
    public double normeCarre() {
        return (this.x * this.x) + (this.y * this.y);
    }


    /**
     * Calcul la norme euclidienne du vecteur.
     * 
     * @return la valeur de la norme d'un vecteur.
     */
    public double norm(){
        return Math.sqrt(normeCarre());
    }

  
    @Override
    public String toString(){
        return "Vecteur2D(" + x + ", " + y + ")";
    }


}

