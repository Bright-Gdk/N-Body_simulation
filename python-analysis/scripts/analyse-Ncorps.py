from pathlib import Path
import pandas as pd
import matplotlib.pyplot as plt

# chargement des chemins
script_dir = Path(__file__).parent
project_root = script_dir.parent.parent
root = project_root / "java-sim" / "output" / "runs"
results_folder = project_root / "results"

# chercher les fichiers CSV dans le root récursivement
csv_files = list(root.rglob("*.csv"))
nb_simulations = len(csv_files)

if not csv_files:
    print("Aucun CSV n'a été trouvé dans", root)
    exit()
print(f"Recherche des CSV dans : {root.absolute()}")
print(f"Début de l'analyse des : {nb_simulations} simulation(s) trouvée(s).")

# lecture et concaténation de tous les CSV
dfs = []
for file in csv_files:
    sim_name = file.parent.name
    out_dir = results_folder / sim_name
    out_dir.mkdir(parents=True, exist_ok=True)


    print(f"\n Traitement de la simulation: {sim_name}")

    df = pd.read_csv(file)


    # analyse par distribution unique
    distributions = df["distrSpacial"].unique()

    for dist_spacial in distributions:
        # récuperation de toutes les données d'une distribution donnée
        data = df[df["distrSpacial"] == dist_spacial]

        algoNaif = data[data["algorithm"] == "Algo Naïf"]
        barnesHut = data[data["algorithm"] == "Barnes-Hut"]
        fmm = data[data["algorithm"] == "Fast Multipole Method"]


        # traitement du nombre d'interaction dans chaque algorithme par rapport au nombre de corps.

        naif_interaction = algoNaif.groupby("nbBody")["nbInteraction"].median()
        barnesHut_interaction = barnesHut.groupby("nbBody")["nbInteraction"].median()
        fmm_interaction = fmm.groupby("nbBody")["nbInteraction"].median()

        # Courbe du nombre d'interaction moyen par rapport au nombre de corps.
        plt.figure(figsize=(14,12))
        plt.plot(naif_interaction.index, naif_interaction.values, marker='o', label="Algo naïf")
        plt.plot(barnesHut_interaction.index, barnesHut_interaction.values, marker="o", label="Barnes-hut")
        plt.plot(fmm_interaction.index, fmm_interaction.values, marker="o", label="Fast Multipole Method")
        plt.xlabel("nombres de corps")
        plt.ylabel("Nombre moyen d'interaction des corps")
        plt.legend()
        plt.title(f"Complexité asymptotique pour {dist_spacial} pour {sim_name}")
        plt.savefig(out_dir/f"An1_complexite_asympotique_{dist_spacial}.png")
        plt.close()


        toutes_les_tailles = sorted(set(fmm["nbBody"].unique()) | set(barnesHut["nbBody"].unique()))

        for n_value in toutes_les_tailles:
        
            fig, (ax1_bh ,ax1_fmm) = plt.subplots(1, 2, figsize=(20, 8))
            plt.subplots_adjust(wspace=0.3) 


            # Pour Barnes-Hut
           
            subset_bh = barnesHut[barnesHut["nbBody"] == n_value]
            if not subset_bh.empty:
                ax1_bh.set_xlabel('theta (θ) pour Barnes-Hut')
                ax1_bh.set_ylabel('Nombre d\'interactions')
                
                caps_bh = sorted(subset_bh["capacityOfBodyInLeaf"].unique())
                colors_bh = plt.cm.Set1(range(len(caps_bh)))

                for i, cap in enumerate(caps_bh):
                    data_plot = subset_bh[subset_bh["capacityOfBodyInLeaf"] == cap].sort_values("param")
                    ax1_bh.plot(data_plot["param"], data_plot["nbInteraction"], marker='s', 
                            linestyle='-', label=f'Interactions (cap={cap})', color=colors_bh[i])

                ax1_bh.grid(True, which="both", ls="-", alpha=0.3)
                ax2_bh = ax1_bh.twinx() 
                error_bh = subset_bh.groupby("param")["sumPosError"].median().sort_index()
                ax2_bh.plot(error_bh.index, error_bh.values, color='tab:cyan', marker='o', 
                        linestyle='--', linewidth=2, label='Erreur Moyenne')
                ax2_bh.set_ylabel('Erreur d\'approximation (Log scale)', color='tab:cyan')
                ax2_bh.set_yscale('log')
                ax2_bh.tick_params(axis='y', labelcolor='tab:cyan')
                ax1_bh.set_title(f"Barnes-Hut : N = {n_value}")

            
                l1, lab1 = ax1_bh.get_legend_handles_labels()
                l2, lab2 = ax2_bh.get_legend_handles_labels()
                ax1_bh.legend(l1 + l2, lab1 + lab2, loc='upper center', bbox_to_anchor=(0.5, -0.15), ncol=2, fontsize='x-small')


            # Pour l'algo de FMM
            subset_fmm = fmm[fmm["nbBody"] == n_value]
            if not subset_fmm.empty:
                ax1_fmm.set_xlabel('Degré de précision FMM (p)')
                ax1_fmm.set_ylabel('Nombre d\'interactions')
                
                caps_fmm = sorted(subset_fmm["capacityOfBodyInLeaf"].unique())
                colors_fmm = plt.cm.Set1(range(len(caps_fmm)))

                for i, cap in enumerate(caps_fmm):
                    data_plot = subset_fmm[subset_fmm["capacityOfBodyInLeaf"] == cap].sort_values("param")
                    ax1_fmm.plot(data_plot["param"], data_plot["nbInteraction"], marker='s', 
                                linestyle='-', label=f'Interactions (cap={cap})', color=colors_fmm[i])

                ax1_fmm.grid(True, which="both", ls="-", alpha=0.3)
                ax2_fmm = ax1_fmm.twinx() 
                error_fmm = subset_fmm.groupby("param")["sumPosError"].median().sort_index()
                ax2_fmm.plot(error_fmm.index, error_fmm.values, color='tab:cyan', marker='o', 
                            linestyle='--', linewidth=2, label='Erreur Moyenne')
                ax2_fmm.set_ylabel('Erreur d\'approximation (Log scale)', color='tab:cyan')
                ax2_fmm.set_yscale('log')
                ax2_fmm.tick_params(axis='y', labelcolor='tab:cyan')
                ax1_fmm.set_title(f"FMM : N = {n_value}")

                l1, lab1 = ax1_fmm.get_legend_handles_labels()
                l2, lab2 = ax2_fmm.get_legend_handles_labels()
                ax1_fmm.legend(l1 + l2, lab1 + lab2, loc='upper center', bbox_to_anchor=(0.5, -0.15), ncol=2, fontsize='x-small')

            fig.suptitle(f"Analyse Comparée Précision/Coût - {dist_spacial} (N = {n_value})", fontsize=16)
            plt.tight_layout(rect=[0, 0.05, 1, 0.95])
            plt.savefig(out_dir / f"An2_Comp_Erreur_FMM_BH_N{n_value}_{dist_spacial}.png", dpi=200)
            plt.close()


        # courbe du nombre d'interactions par rapport à la capacité des corps dans une feuille.

        #naif_interaction_capacity = algoNaif.groupby("capacityOfBodyInLeaf")["nbInteraction"].median()
        barnesHut_interaction_capacity = barnesHut.groupby("capacityOfBodyInLeaf")["nbInteraction"].median()
        fmm_interaction_capacity = fmm.groupby("capacityOfBodyInLeaf")["nbInteraction"].median()

        # Courbe du nombre d'interaction moyen par rapport au nombre de corps.
        plt.figure(figsize=(14,12))
        #plt.plot(naif_interaction_capacity.index, naif_interaction_capacity.values, marker='o', label="Algo naïf")
        plt.plot(barnesHut_interaction_capacity.index, barnesHut_interaction_capacity.values, marker="o", label="Barnes-hut")
        plt.plot(fmm_interaction_capacity.index, fmm_interaction_capacity.values, marker="o", label="Fast Multipole Method")
        plt.xlabel("Nombre maximal de la capacité d'une feuille")
        plt.ylabel("Nombre d'interaction")
        plt.legend()
        plt.title(f"Complexité asymptotique en fonction de la capacité d'une feuille pour {dist_spacial} pour {sim_name}")
        plt.savefig(out_dir/f"An3_complexite_capacity_{dist_spacial}.png")
        plt.close()


print(f"Analyse terminée. Fichiers enregistrés dans {results_folder.resolve()}")
