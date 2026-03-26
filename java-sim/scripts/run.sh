#!/bin/bash

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
JAVA_SIM_DIR="$( cd "$SCRIPT_DIR/.." && pwd )"
PROJECT_ROOT="$( cd "$JAVA_SIM_DIR/.." && pwd )"
PYTHON_SCRIPT="$PROJECT_ROOT/python-analysis/scripts/analyse-Ncorps.py"

# On se place dans java-sim pour compiler et lancer Java
cd "$JAVA_SIM_DIR"

ant compile > /dev/null

# --- Détection des modes qui doivent ignorer l'analyse du Python ---
SKIP_PYTHON=false
for arg in "$@"; do
    if [ "$arg" == "-v" ] || [ "$arg" == "--visual" ] || [ "$arg" == "-h" ] || [ "$arg" == "--help" ]; then
        SKIP_PYTHON=true
        break
    fi
done

# Lancement de Java
# On vérifie si l'utilisateur a passé des arguments
if [ "$#" -eq 0 ]; then
    # Si pas d'arguments, on lance Java sans rien
    java -cp "build:dist/nbody.jar:lib/*" nbody.Main
    exit 0
fi

# Sinon, on lance la simulation
java -cp "build:dist/nbody.jar:lib/*" nbody.Main "$@"
JAVA_EXIT_CODE=$?

# --- Logique du lancement de l'analyse python ---
# si le code java a fonctionné, qu'on n'est pas en mode visuel et que le script python existe
if [ $JAVA_EXIT_CODE -eq 0 ]; then
    if [ "$SKIP_PYTHON" = true ]; then
        exit 0
    else
        if [ -f "$PYTHON_SCRIPT" ]; then
            echo -e "\nLancement de l'analyse Python."
            python3 "$PYTHON_SCRIPT"
        else
            echo -e "\nErreur : Script Python introuvable !"
            echo "Chemin : $PYTHON_SCRIPT"
            exit 1
        fi
    fi
else
    exit $JAVA_EXIT_CODE
fi