package nbody.sim.spatial;

import java.util.ArrayList;
import java.util.List;

import java.util.logging.Level;
import java.util.logging.Logger;

import nbody.model.Body;
import nbody.model.Vector2D;

/**
 * Classe representant à la fois un quadtree et son noeud parent.
 * Un Noeud de Quadtree possède une capacité maximale de corps qu'il peut contenir.
 * 
 * Il possède une reference sur ses enfants et contient un cellule representant une region de l'espace.
 */
public class QuadTree {
    private static final Logger logger = Logger.getLogger(QuadTree.class.getName());
    private QuadBox box;
    private int capacity;
    private List<Body> bodies;
    private QuadTree northWest;
    private QuadTree northEast;
    private QuadTree southWest;
    private QuadTree southEast;

    // Liste des feuilles voisines pour le calcul du champ proche
    private List<QuadTree> adjacentNeighbors = new ArrayList<>();

    /** pour BH */

    /** Masse totale contenue dans le noeud */
    private double totalMass;

    /** Centre de masse du noeud 
     * une position (x,y) qui resume à peu pres le point d'equilibre de la boite.
     * 
    */
    private Vector2D centerOfMass;

    // Données pour FAST MULTIPOLE METHOD
    private int level; // Profondeur d'un noeud.
    private int precision; // la précision que nous voulons. À quel point nous voulons que l'algo soit précis. 
    /**
     * Analogie de la précision : 
     * a0 nous dit que la masse totale est telle, a1 nous dit qu'on a cette masse totale mais en plus de ca, elle est distribuée comme ceci. ainsi de suite.
     */

    private double[] outerReal;
    private double[] outerImag;
    private double[] innerReal;
    private double[] innerImag;

    

    /**
     * Constructeur d'un quadtree
     * @param box
     * @param capacity
     */
    public QuadTree(QuadBox box, int capacity){
        /*this.box = box; 
        this.capacity = capacity;
        this.bodies = new ArrayList<>();
        this.totalMass = 0.0;
        this.centerOfMass = new Vector2D(0.0, 0.0);*/
        this(box, capacity, 0,0);
    }

    /**
     * Constructeur d'un quadtree incluant le niveau.
     * @param box, la boîte representant le quadtree.
     * @param capacity, la capacité limite de corps que sa boite correspondante peut contenir avant subdivisiion.
     * @param level, le niveau de ce quadtree.
     */
    public QuadTree(QuadBox box, int capacity, int level, int precision){
        this.box = box; 
        this.capacity = capacity;
        this.bodies = new ArrayList<>();
        this.totalMass = 0.0;
        this.precision = precision; 
        this.centerOfMass = new Vector2D(0.0, 0.0);
        this.level = level;

        if (this.level == 50) {
            logger.warning("L'arbre a atteint une profondeur de 50, Peut-etre que plusieurs corps ont les meme coords ?.");
        }

        // Les coeffs complexes : Partie réelle et partie imaginaire
        this.outerReal = new double[precision + 1];
        this.outerImag = new double[precision + 1];
        this.innerReal = new double[precision + 1];
        this.innerImag = new double[precision + 1];

        this.adjacentNeighbors = new ArrayList<>();

        /**
         * Par défaut n'apparaitront pas. Utiliser pour le debogage si un jour, on veut verifier.
         */
        if (logger.isLoggable(Level.FINE)) {
            logger.fine("Création d'un noeud QuadTree au niveau " + level);
        }
    }

  
    /**
     * Retourne une region de l'espace.
     * @return this.box, la region de l'espace.
     */
    public QuadBox getBox() {
        return this.box;
    }

    /**
     * Retourne le nombre de corps que peut contenir une feuille.
     * @return this.capacity, de type entier.
     */
    public int getCapacity() {
        return this.capacity;
    }


    public List<Body> getBodies() {
        return bodies;
    }


    /**
     * Renvoie le contenu de la region NorthWest du quadtree.
     * @return this.northWest.
     */
    public QuadTree getNorthWest() {
        return northWest;
    }



    /**
     * Renvoie le contenu de la region NorthEast du quadtree.
     * @return this.northEast.
     */
    public QuadTree getNorthEast() {
        return northEast;
    }



    /**
     * Renvoie le contenu de la region southWest du quadtree.
     * @return this.southWest.
     */
    public QuadTree getSouthWest() {
        return southWest;
    }



    /**
     * Renvoie le contenu de la region southEast du quadtree.
     * @return this.southEast.
     */
    public QuadTree getSouthEast() {
        return southEast;
    }

    /**
     * Methode permettant de savoir si le noeud du quadtree est une feuille
     * @return un boolean, True si une feuille et false sinon.
     */
    public boolean isLeaf(){
        return this.northWest == null && this.southEast== null && this.southWest==null && this.northEast==null;
    }

    /**
     * Retourne le niveau du noeud
     * @return this.level, le niveau du noeud, de type entier.
     */
    public int getLevel(){
        return this.level;
    }

    /**
     * Méthode pour récuperer la masse totale du noeud correspondant du quadtre.
     * @return totalMass, double, la masse.
     */
    public double getTotalMass() {
        return totalMass;
    }

    /**
     * Renvoie les coordonnées (x,y) du centre de masse du noeud( de la boîte)
     * @return this.centerOfMass, un vecteur 2D.
     */
    public Vector2D getCenterOfMass() {
        return centerOfMass;
    }


    /**
     * Recupere la partie Reelle du coefficient local à l'indice K.
     * @param k
     * @return la valeur de la partie réelle du nombre complexe.
     */
    public double getInnerReal(int k) {
        return this.innerReal[k];
    }

    /**
     * Recupere la partie Imaginaire du coefficient local à l'indice K.
     * @param k
     * @return la valeur de la partie imaginaire du nombre complexe.
     */
    public double getInnerImag(int k) {
        return this.innerImag[k];
    }

    public double getOuterReal(int k) {
        return this.outerReal[k];
    }

    public double getOuterImag(int k) {
        return this.outerImag[k];
    }


    public void resetMultipoles() {
        for (int k = 0; k <= precision; k++) {
            outerReal[k] = 0.0;
            outerImag[k] = 0.0;
            innerReal[k] = 0.0;
            innerImag[k] = 0.0;
        }

        if (!isLeaf()) {
            northWest.resetMultipoles();
            northEast.resetMultipoles();
            southWest.resetMultipoles();
            southEast.resetMultipoles();
        }
    }

    
    /**
     * Insere un corps dans le quadtree.
     * @param body, le corps à inserer.
     * @return True, si le corps a eté inseré et false, si un probleme de capacité survient.
     */
    public boolean insert(Body body){
        Vector2D bodyCoord = body.getPosition();

        // Si les coordonnées du point n'appartient pas à ce quadtree
        if(!this.box.contains(bodyCoord)){
            return false;
        }

        // si le nombre de corps stockées est inferieure à la capacité définie
        if (isLeaf() && this.bodies.size() < this.capacity) {
            this.bodies.add(body);
            return true;
        }

        if (this.isLeaf()) {
            this.subdivise();
        }

        // Insertion dans le bon enfant
        QuadTree child = getChild(bodyCoord);
        return child.insert(body);
    }


    /**
     * Permet de subdiviser la region en Quatre autres.
     * à chaque subdivision, le niveau de chaque noeud est augmentée de 1.
     */
    private void subdivise() {

        this.northWest = new QuadTree(this.box.NW(), capacity, this.level +1, this.precision);
        this.northEast = new QuadTree(this.box.NE(), capacity, this.level +1, this.precision);
        this.southWest = new QuadTree(this.box.SW(), capacity, this.level +1, this.precision);
        this.southEast = new QuadTree(this.box.SE(), capacity, this.level +1, this.precision);

        // Redistribution des anciens corps
        List<Body> oldBodies = new ArrayList<>(this.bodies);
        this.bodies.clear();

        for (Body body : oldBodies) {
            QuadTree child = getChild(body.getPosition());
            child.insert(body);
        }
    }


    /**
     * Permet d'obtenir le bon enfant dans lequel mettre un corps donné.
     * @param position, la position du corps dans l'espace.
     * @return la région de l'espace souhaitée.
     */
    private QuadTree getChild(Vector2D position) {

        double x = position.getX();
        double y = position.getY();

        double centerX = this.box.getCenter().getX();
        double centerY = this.box.getCenter().getY();

        if (x <= centerX && y >= centerY) {
            return this.northWest;
        } else if (x > centerX && y >= centerY) {
            return this.northEast;
        } else if (x <= centerX && y < centerY) {
            return this.southWest;
        } else {
            return this.southEast;
        }
    }


    /**
     * Permet la construction pour la representation d'une quadtree.
     * @param prefix, pour faciliter la lecture
     * @return une representation textuelle.
     */
    private String buildTree(String prefix){
        StringBuilder sb = new StringBuilder();
        if(this.isLeaf()){
            sb.append(prefix).append("Feuille [").append(this.box).append("] : \n").append(this.bodies).append("\n");
        }else{
            sb.append(prefix).append("Nœud interne [").append(box).append("]\n");
            sb.append(northWest.buildTree(prefix + "  NW> "));
            sb.append(northEast.buildTree(prefix + "  NE> "));
            sb.append(southWest.buildTree(prefix + "  SW> "));
            sb.append(southEast.buildTree(prefix + "  SE> "));
        }
        return sb.toString();
    }

    /**
     * Ajoute un voisin direct à ce nœud (utilisé pendant la descente FMM).
     */
    public void addAdjacentNeighbor(QuadTree neighbor) {
        if (neighbor != null && !this.adjacentNeighbors.contains(neighbor)) {
            this.adjacentNeighbors.add(neighbor);
        }
    }

    /**
     * Retourne la liste des voisins directs pour le calcul du champ proche.
     */
    public List<QuadTree> getAdjacentNeighbors() {
        return this.adjacentNeighbors;
    }


    /**
     * Calcule la masse totale et le centre de masse pour chaque noeud.
     * 
     */
    public void computeMass() {
        // Si le noeud est une feuille
        if (isLeaf()) {
            double mTotal = 0.0; // valeur initiale de la masse totale du noeud.
            double cx = 0.0, cy = 0.0; // valeur initiale du centre de masse du noeud.

            for (Body b : bodies) {
                double m = b.getMass();
                mTotal += m;
                cx += m * b.getPosition().getX();
                cy += m * b.getPosition().getY();
            }

            totalMass = mTotal;
            
            // calcul des coordonnées du centre de masse.
            centerOfMass = mTotal > 0 ? new Vector2D((cx / mTotal), (cy / mTotal)) : new Vector2D(0,0);
        }else{
            // C'est un noeud interne.
            totalMass = 0.0;
            double cx = 0.0, cy = 0.0;
            for (QuadTree child : new QuadTree[]{northWest, northEast, southWest, southEast}) {
                if (child != null) {
                    // calcul de la masse pour chaque enfant.
                    child.computeMass();
                    double m = child.totalMass;
                    totalMass += m;
                    cx += m * child.centerOfMass.getX();
                    cy += m * child.centerOfMass.getY();
                }
            }
            centerOfMass = totalMass > 0 ? new Vector2D((cx / totalMass), (cy / totalMass)) : new Vector2D(0,0);
        }  
    }


    /**
     * Méthode permettant à calculer le dévéloppement multipolaire : L'information qui sort d'une boîte( l'info de la boîte vu de l'exterieur)
     * plus précisment le résumé complexe du noeud en question.
     * 
     */
    public void computeOuter(){
       
        /**
         * Chaque indice k représente un moment de la distribution de masse. Nous préparons 11 tiroirs (de 0 à 10) pour stocker notre résumé complexe.
         * 
         * Initialisation des valeurs ds nombres cmplex.
         * on a normalement z(k) = ak + i bk
         */
        for(int k = 0; k <= precision; k++){
            outerReal[k] = 0.0; // est la partie réelle 
            outerImag[k] = 0.0; // est la partie imaginaire.
        }
        

        /**
         * cas d'une feuille: Particle to multipole: 
         * L'objectif, c'est de prendre les positions réelles et les masses de chaque corps, et d'en produire le resumé complexe qui définit ce qu'est une boite contenant des corps vu de l'exterieur. 
         * 
         * Les coefficients calculés ne servent qu'aux objets qui se trouvent en dehors de la boîte. Pour eux, la boîte n'est plus un groupe de particules, mais une source de force unique et globale.
         * 
         */
        if(this.isLeaf()){

            // coordonnées du centre de masse.
            double cx = centerOfMass.getX();
            double cy = centerOfMass.getY();

            for(Body body : bodies){
                double mass = body.getMass(); // récuperation de la masse du corps.

                // Distance complexe du corps par rapport au centre de la boîte. (dx + i*dy)

                double dx = body.getPosition().getX() - cx;
                double dy = body.getPosition().getY() - cy;

                // C'est a0, le monopole : c'est la somme des masses. Nous simplifions tous les corps en une seule masse totale.
                outerReal[0] += mass;

                /**
                 * Nous projectons la formes sur les harmoniques ( ak) et appliquer la formule : 
                 * 
                 * ak = (- m * z exp(k) ) / k 
                 * 
                 * nous savons que pour z = dx + i dy où dx et dy sont les coordonnées, 
                 * 
                 * zk = zkx + i zky où zkx( resp. zky) represente les coordonnées sur l'abscisse ( resp. sur l'ordonnée ) de z à la precision k 
                 */
                double zkx = dx;
                double zky = dy;

                for (int k = 1; k <= precision; k++){

                    // application de la formule de ak
                    outerReal[k] += (-mass * zkx) / k;
                    outerImag[k] += (-mass * zky) / k;

                    // préparation du prochain tour de boucle et On calcule zexp(k+1)= zk * z, 
                
                    double next_zkx = (zkx * dx) - (zky * dy);
                    double next_zky = (zkx * dy) + (zky * dx);

                    zkx = next_zkx;
                    zky = next_zky;
                }
            }
        }else{
            /**
             * Cas d'un noeud interne : M2M (Multipole to Multipole): 
             * on adopte une approche récursive en recuperant le resumé des 4 enfants.
            */
            QuadTree[] children = {northWest, northEast, southWest, southEast};
            for (QuadTree child : children) {
                if (child != null) {
                    child.computeOuter();
                    shiftOuterToParent(child);
                }
            }
        }
    }


    /**
     * Translate l'expansion multipolaire ( le résumé ) de l'enfant vers le centre de ce nœud (le parent).
     * 
     * Il s'agira de récuperer les informations de l'enfant et de les translater vers le centre de masse du parent.
     * 
     * @param child, l'enfant.
     */
    private void shiftOuterToParent(QuadTree child) {

        // Calcul du vecteur de décalage (z_shift) entre l'enfant et le parent. Vecteur qui va du centre du parent vers celui de l'enfant.

        double dx = child.getBox().getCenter().getX() - this.box.getCenter().getX();
        double dy = child.getBox().getCenter().getY() - this.box.getCenter().getY();

        // Le terme a0 qui eqvaut à la masse totale) ne change jamais, on l'additionne directement
        double massChild = child.outerReal[0];
        this.outerReal[0] += massChild;

        // les puissances du décalage.
        /**
         * On stocke les puissances du décalage dans un tableau pour eviter de les recalculer à chaque fois lors des boucles suivantes.
         */
        double[] shiftReal = new double[precision + 1];
        double[] shiftImag = new double[precision + 1];

        shiftReal[0] = 1.0; 
        shiftImag[0] = 0.0;
        shiftReal[1] = dx;  
        shiftImag[1] = dy;

        for (int l = 2; l <= precision; l++) {
            shiftReal[l] = shiftReal[l-1] * dx - shiftImag[l-1] * dy;
            shiftImag[l] = shiftReal[l-1] * dy + shiftImag[l-1] * dx;
        }

        // Application de la formule de translation M2M
        for (int l = 1; l <= precision; l++) {
            
            // Premier morceau de la formule : -(masse * z_shift^l) / l
            double term1Real = (-massChild * shiftReal[l]) / l;
            double term1Imag = (-massChild * shiftImag[l]) / l;
            
            this.outerReal[l] += term1Real;
            this.outerImag[l] += term1Imag;

            // Deuxième morceau : La somme qui utilise le Triangle de Pascal
            for (int k = 1; k <= l; k++) {
                int binom = binomialCoefficient(l - 1, k - 1);
                
                // On récupère le coefficient a_k de l'enfant
                double ak_real = child.outerReal[k];
                double ak_imag = child.outerImag[k];
                
                // On récupère le décalage à la puissance (l - k)
                double sh_real = shiftReal[l - k];
                double sh_imag = shiftImag[l - k];
                
                // Multiplication complexe : a_k * (z_shift)^(l-k)
                double multReal = (ak_real * sh_real) - (ak_imag * sh_imag);
                double multImag = (ak_real * sh_imag) + (ak_imag * sh_real);
                
                // On multiplie par le coefficient binomial et on ajoute au parent
                this.outerReal[l] += multReal * binom;
                this.outerImag[l] += multImag * binom;
            }
        }
    }



    /**
     * Calcule le coefficient binomial "k parmi n" (pour le Triangle de Pascal).
     */
    private int binomialCoefficient(int n, int k) {
        if (k == 0 || k == n) return 1;
        if (k > n) return 0;
        int res = 1;
        for (int i = 1; i <= k; i++) {
            res = res * (n - i + 1) / i;
        }
        return res;
    }


    /**
     * M2L (Multipole to Local) : Phase descendante.
     * Cette méthode, prends ce qui sort d'une boite exterieure à la notre ( l'expansion outer d'une boîte ) et nous le transforme en ce qui entre dasn la notre( expansion inner)
     * @param source, le quadtree dans lequel l'info sort.
     */
    public void applyM2L(QuadTree source) {
        //System.out.println("M2L est entrain tourner");
        double dx = source.getBox().getCenter().getX() - this.box.getCenter().getX();
        double dy = source.getBox().getCenter().getY() - this.box.getCenter().getY();

        double distSq = dx * dx + dy * dy;

        if (distSq != 0) {
            double invX = dx / distSq;
            double invY = -dy / distSq;

            double[] invPowerReal = new double[precision + 1];
            double[] invPowerImag = new double[precision + 1];
            
            invPowerReal[1] = invX;
            invPowerImag[1] = invY;
            
            for (int k = 2; k <= precision; k++) {
                invPowerReal[k] = invPowerReal[k-1] * invX - invPowerImag[k-1] * invY;
                invPowerImag[k] = invPowerReal[k-1] * invY + invPowerImag[k-1] * invX;
            }

            
            double massSource = source.outerReal[0];
            for (int l = 1; l <= precision; l++) {
               
                this.innerReal[l] -= (massSource * invPowerReal[l]) / l;
                this.innerImag[l] -= (massSource * invPowerImag[l]) / l;
            }

            
            for (int l = 1; l <= precision; l++) {
                for (int k = 1; k <= precision - l; k++) {
                    int binom = binomialCoefficient(l + k - 1, k - 1);
                    
                    double ak_real = source.outerReal[k];
                    double ak_imag = source.outerImag[k];
                    
                    double inv_real = invPowerReal[l + k];
                    double inv_imag = invPowerImag[l + k];
                    
                    double multReal = (ak_real * inv_real - ak_imag * inv_imag);
                    double multImag = (ak_real * inv_imag + ak_imag * inv_real);
                    
                    double sign = (k % 2 == 0) ? 1.0 : -1.0;

                    this.innerReal[l] += sign * multReal * binom;
                    this.innerImag[l] += sign * multImag * binom;
                }
            }
        }
    }



    /**
     * L2L (Local to Local) : Phase Descendante.
     * Transmet l'expansion locale (Inner) du Parent vers notre noeud qui est alos l'enfant.
     * @param parent Le nœud parent qui transmet son héritage.
     */
    public void applyL2L(QuadTree parent) {

        //System.out.println("AP2L est entrain tourner");

        //  Vecteur de décalage z (du parent vers l'enfant)
        double dx = this.box.getCenter().getX() - parent.box.getCenter().getX();
        double dy = this.box.getCenter().getY() - parent.box.getCenter().getY();

        
        double[] shiftReal = new double[precision + 1];
        double[] shiftImag = new double[precision + 1];
        shiftReal[0] = 1.0; 
        shiftImag[0] = 0.0;
        
        // calcul de z exp 1, prog dynamique
        shiftReal[1] = dx; 
        shiftImag[1] = dy;

        for (int k = 2; k <= precision; k++) {
            shiftReal[k] = shiftReal[k-1] * dx - shiftImag[k-1] * dy;
            shiftImag[k] = shiftReal[k-1] * dy + shiftImag[k-1] * dx;
        }

        // Application de la formule de translation L2L pour chaque coefficient l de l'enfant 
        for (int l = 0; l <= precision; l++) {
            
            // on somme les contributions des coefficients k du parent (k >= l)
            for (int k = l; k <= precision; k++) {
                
                int binom = binomialCoefficient(k, l);
                
                // On récupère le coeff Inner du parent
                double bk_real = parent.innerReal[k];
                double bk_imag = parent.innerImag[k];
                
                // On récupère le décalage z exp (k-l)
                int shiftIndex = k - l;
                double sh_real = shiftReal[shiftIndex];
                double sh_imag = shiftImag[shiftIndex];
                
                // Multiplication complexe : Parent[k] * Shift exp (k-l)
                double multReal = bk_real * sh_real - bk_imag * sh_imag;
                double multImag = bk_real * sh_imag + bk_imag * sh_real;
                
                // On ajoute à l'expansion locale de l'enfant
                this.innerReal[l] += binom * multReal;
                this.innerImag[l] += binom * multImag;
            }
        }
    }


    /**
     * L2P (Local to Particle) : Évaluation finale.
     * Calcule et applique la force issue de l'expansion locale (Inner) sur tous les corps contenus dans cette feuille.
     * * @param G La constante gravitationnelle
     */
    public void applyLocalForceToBodies(double G) {
        if (isLeaf()){
            double cx = this.box.getCenter().getX();
            double cy = this.box.getCenter().getY();

            for (Body b : this.bodies) {
                double dx = b.getPosition().getX() - cx;
                double dy = b.getPosition().getY() - cy;

                double fx = 0.0;
                double fy = 0.0;
                
                double z_pow_x = 1.0;
                double z_pow_y = 0.0;

                for (int k = 1; k <= precision; k++) {
                    double bk_real = this.innerReal[k];
                    double bk_imag = this.innerImag[k];

                    double term_real = bk_real * z_pow_x - bk_imag * z_pow_y;
                    double term_imag = bk_real * z_pow_y + bk_imag * z_pow_x;

                    fx += k * term_real;
                    fy += k * term_imag;

                    double next_z_x = z_pow_x * dx - z_pow_y * dy;
                    double next_z_y = z_pow_x * dy + z_pow_y * dx;
                    z_pow_x = next_z_x;
                    z_pow_y = next_z_y;
                }
                
                // CORRECTION 2 ET 3 : Signe du Fx, et multiplication par la masse du corps b !
                double forceX = -fx * G * b.getMass();
                double forceY =  fy * G * b.getMass();
                
                b.addForce(forceX, forceY);
            }
        }
    }


    
        

    @Override
    public String toString() {
        return buildTree(" ");
    }

}
