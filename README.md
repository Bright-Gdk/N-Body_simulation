# Simulation du Problème à N-Corps
Ce projet est une plateforme d'étude physique permettant de simuler et de comparer trois algorithmes de calcul gravitationnel : Naïf (complexité quadratique), Barnes-Hut (complexité quasi-linéaire) et la Méthode Fast Multipole (complexité linéaire)

Le projet combine un moteur de simulation haute performance en Java et un outil d'analyse de données en Python.


.
├── java-sim/                # Dossier principal du moteur Java (Quartier Général)
│   ├── src/                 # Code source Java (.java)
│   ├── build/               # Fichiers compilés (.class)
│   ├── dist/                # Archive exécutable (nbody.jar)
│   ├── lib/                 # Bibliothèques externes (ex: commons-math3)
│   ├── output/              # Résultats produits
│   │   ├── logs/            # Journaux de suivi (simulation_DATE.log)
│   │   └── runs/            # Dossiers de résultats (CSV)
│   ├── scripts/             
│   │   └── run.sh           # Script de lancement automatisé
│   └── build.xml            # Configuration Ant
└── python-analysis/         # Scripts d'analyse statistique et graphique
│  └── scripts/
│       └── analyse-Ncorps.py
└── results/             # resultats d'analyses


## Prérequis
- Java JDK 17 ou supérieur. 
- Apache Ant (installé et configuré dans votre PATH).
- Python 3.10+ (avec pandas et matplotlib).


# Guide de Lancement

## 1. Se positionner au bon endroit
Toutes les commandes doivent être exécutées depuis le dossier java-sim/. C'est ici que se trouvent les configurations de compilation et les accès aux bibliothèques. depuis le repertoire probleme-a-n-corps, taper la commande ---> cd java-sim


## 2. Afficher l'aide
Pour découvrir comment passer des paramètres personnalisés, utilisez le flag -h : ---> sh scripts/run.sh -h
Le menu d'aide encadré s'affichera, vous indiquant les options disponibles.


       ╔═════════════════════════════════════════════════════════════════════════════════════════════════════════╗
       ║                === SIMULATION N-CORPS : MENU D'AIDE ===                                                 ║
       ╠═════════════════════════════════════════════════════════════════════════════════════════════════════════╣
       ║ Utilisation : ./scripts/run.sh [OPTIONS]                                                                ║
       ║ PENSER À LANCER LA COMMANDE DEPUIS LE REPERTOIRE JAVA-SIM                                               ║
       ║                                                                                                         ║
       ║ Options disponibles pour le mode simulation et analyse :                                                ║
       ║   -n, --nbody <entier>    Ajouter un nombre de corps (ex: 5000)                                         ║
       ║   -i, --iterations <entier> Nombre d'itérations                                                         ║
       ║   -t, --theta <réel>      Ajouter une valeur Theta (ex: 0.8)                                            ║
       ║   -c, --capacity <entier> capacité de corps avant subdivision d'une feuille (ex: 4)                     ║
       ║   -p, --precision <entier> Ajouter un degré de précision FMM (ex: 8)                                    ║
       ║                                                                                                         ║
       ║ Exemple :                                                                                               ║
       ║   ./scripts/run.sh -n 2500 -i 10 -t 0.75 -c 2 -p 3                                                      ║
       ╠═════════════════════════════════════════════════════════════════════════════════════════════════════════╣
       ║   -v, --visual  Lancer la visualisation graphique de (Algo Naïf)                                        ║
       ║                                                                                                         ║
       ║ Exemple :                                                                                               ║
       ║   ./scripts/run.sh -n 250 -v                                                                            ║
       ╚═════════════════════════════════════════════════════════════════════════════════════════════════════════╝
       ║   -h, --help              Afficher ce menu d'aide                                                       ║
       ║                                                                                                         ║
       ║ Exemple :                                                                                               ║
       ║   ./scripts/run.sh -h                                                                                   ║
       ╚═════════════════════════════════════════════════════════════════════════════════════════════════════════╝


## 3. Lancer une simulation avec analyse
Le script run.sh compile automatiquement votre code, lance la simulation Java, puis déclenche l'analyse Python. Vous pouvez ajouter des valeurs aux listes de test par défaut

Note : Si vous lancez sh scripts/run.sh sans aucun argument, le programme affichera l'aide et ne lancera aucune simulation.

## 4. Lancer depuis le jar
Si vous souhaitez lancer depuis le jar, rendez vous tjrs dans java-sim et lancer -->  java -cp "dist/nbody.jar:lib/*" nbody.Main les-differents-parametres. 

Si cela ne marche pas du premier coup, lancer les commandes suivantes : ant clean && ant compile && ant dist 
puis reessayer.

NB : cette commande ne lance pas automatiquement les analyses, referer vous à la commande de l'etape 3 pour lancer une simulations et avoir les analyses

# Suivi et Résultats

## Journaux (Logs)
Pour ne pas polluer votre terminal, les détails techniques de chaque itération sont écrits dans :
java-sim/output/logs/simulation_YYYY-MM-DD_HH-mm-ss.log
Ces fichiers sont indispensables pour vérifier si un algorithme a rencontré des erreurs numériques ou des crashs.

## Analyse Graphique
Les résultats des performances (temps d'exécution, erreurs de précision) sont sauvegardés en CSV dans output/runs/. Le script Python utilise ces fichiers pour générer des courbes de comparaison entre les trois algorithmes.


## Projet réalisé dans le cadre de l'UE Projet 2 de la Licence3 Informatique - Université de Caen Normandie.

## Contributeurs : 
Saybou KONE : saybou.kone@etu.unicaen.fr
Bright GLE : donne-bright-komi.gle@etu.unicaen.fr