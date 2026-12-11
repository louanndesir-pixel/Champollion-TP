package champollion;

/**
 * Classe-association entre un Enseignant et une UE : le volume horaire
 * que cet enseignant doit faire dans cette UE.
 */
public class ServicePrevu {
    private final Enseignant enseignant;
    private final UE ue;
    private int volumeCM;
    private int volumeTD;
    private int volumeTP;

    public ServicePrevu(Enseignant enseignant, UE ue) {
        this.enseignant = enseignant;
        this.ue = ue;
    }

    public Enseignant getEnseignant() { return enseignant; }
    public UE getUe() { return ue; }
    public int getVolumeCM() { return volumeCM; }
    public int getVolumeTD() { return volumeTD; }
    public int getVolumeTP() { return volumeTP; }

    /** Ajoute des heures à ce service */
    public void ajouteVolumes(int cm, int td, int tp) {
        volumeCM += cm;
        volumeTD += td;
        volumeTP += tp;
    }

    /** Le volume prévu pour un type donné (CM, TD ou TP) */
    public int getVolume(TypeIntervention type) {
        return switch (type) {
            case CM -> volumeCM;
            case TD -> volumeTD;
            case TP -> volumeTP;
        };
    }

    /** Le volume en "heures équivalent TD" : CM x 1,5, TD x 1, TP x 0,75 */
    public double equivalentTD() {
        return 1.5 * volumeCM + volumeTD + 0.75 * volumeTP;
    }
}
