# Analyse Python Pour la Simulation du problème à N-Corps

Ce package est dédié à l'analyse de données et à la visualisation des résultats générés par notre simulateur Java à N-Corps. Il permet de comparer automatiquement les performances et la précision des différents algorithmes (Naïf, Barnes-Hut et Fast Multipole Method).

## Architecture du répertoire

* `scripts/` : Ce répertoire contient les scripts Python qui serviront à l'analyse.
* `results/` : Répertoire qui contiendra les graphiques et les différents rapports.
* `requirements.txt` : Liste des dépendances nécessaires pour votre environnement Python.

NB : Les données brutes, c'est à dire les fichiers csv ne sont pas stockées ici, elles sont lues de manière dynamique depuis le dossier de sortie du simulateur Java (`../java-sim/output/runs/`).*

## Prérequis et Installations

Assurez-vous d'avoir [Python 3](https://www.python.org/downloads/) installé sur votre machine.

**1. Ouvrez un terminal dans le dossier `python-analysis/`**

**2. Créez un environnement virtuel :**
Nous vous recommandons de creer un environnement virtuel qui vous permettra d'isoler les bibliothèques de ce projet du reste de votre ordinateur.

```bash
# Pour créer votre environnement virtuel, taper la commande
python3 -m venv venv

# Pour l'activation de l'environnement virtuel sur Windows :
venv\Scripts\activate
# Pour l'activation de l'environnement virtuel sur macOS / Linux :
source venv/bin/activate

# Pour quitter l'environnement virtuel apres voir lancer les analyses. :**
```bash
# Taper la commande ci-dessous. Elle est valable sur tous les systèmes Windows, macOS et Linux :
deactivate

# Taper la commande ci-dessous pour installer les bibliotheques dans votre environnement :
pip3 install -r requirements.txt

# Taper la commande ci-dessous pour voir les bibliotheques installés :
pip3 list

