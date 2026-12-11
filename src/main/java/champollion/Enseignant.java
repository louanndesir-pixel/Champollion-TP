package champollion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Un enseignant est caractérisé par son nom, son email, son service prévu
 * et son emploi du temps (interventions planifiées).
 */
public class Enseignant extends Personne {

    /** En dessous de 192h équivalent TD, l'enseignant est en sous-service */
    public static final int SERVICE_STATUTAIRE = 192;

    // Le service prévu : pour chaque UE, un ServicePrevu
    private final Map<UE, ServicePrevu> enseignements = new LinkedHashMap<>();

    // Les interventions planifiées (on s'en sert à l'étape suivante)
    private final List<Intervention> interventionsPlanifiees = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Total des heures prévues, en "équivalent TD", arrondi à l'entier le plus proche.
     */
    public int heuresPrevues() {
        double total = 0;
        for (ServicePrevu s : enseignements.values()) {
            total += s.equivalentTD();
        }
        return (int) Math.round(total);
    }

    /**
     * Heures prévues dans une UE, en "équivalent TD", arrondi.
     */
    public int heuresPrevuesPourUE(UE ue) {
        ServicePrevu s = enseignements.get(ue);
        if (s == null) {
            return 0; // aucun service dans cette UE
        }
        return (int) Math.round(s.equivalentTD());
    }

    /**
     * Ajoute un enseignement au service prévu.
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        if (volumeCM < 0 || volumeTD < 0 || volumeTP < 0) {
            throw new IllegalArgumentException("Les volumes horaires doivent être positifs ou nuls");
        }
        ServicePrevu s = enseignements.get(ue);
        if (s == null) {
            s = new ServicePrevu(this, ue);
            enseignements.put(ue, s);
        }
        s.ajouteVolumes(volumeCM, volumeTD, volumeTP);
    }

    /**
     * Sous-service si moins de 192h prévues.
     */
    public boolean enSousService() {
        return heuresPrevues() < SERVICE_STATUTAIRE;
    }

        /**
     * Ajoute une intervention planifiée, en vérifiant qu'on ne dépasse pas
     * le service prévu pour cette UE et ce type d'intervention.
     */
    public void ajouteIntervention(Intervention inter) {
        if (inter.getIntervenant() != this) {
            throw new IllegalArgumentException("Cette intervention concerne un autre enseignant");
        }
        if (!enseignements.containsKey(inter.getMatiere())) {
            throw new IllegalArgumentException("Pas de service prévu dans l'UE "
                + inter.getMatiere().getIntitule());
        }
        if (inter.getDuree() > resteAPlanifier(inter.getMatiere(), inter.getType())) {
            throw new IllegalStateException("Dépassement du service prévu en " + inter.getType()
                + " pour l'UE " + inter.getMatiere().getIntitule());
        }
        interventionsPlanifiees.add(inter);
    }

    /**
     * Heures déjà planifiées (hors interventions annulées) pour une UE et un type.
     */
    private int heuresPlanifiees(UE ue, TypeIntervention type) {
        int total = 0;
        for (Intervention i : interventionsPlanifiees) {
            if (!i.isAnnulee() && i.getMatiere() == ue && i.getType() == type) {
                total += i.getDuree();
            }
        }
        return total;
    }

    /**
     * Heures prévues - heures planifiées, pour une UE et un type (en heures réelles).
     */
    public int resteAPlanifier(UE ue, TypeIntervention type) {
        ServicePrevu s = enseignements.get(ue);
        int prevu = (s == null) ? 0 : s.getVolume(type);
        return prevu - heuresPlanifiees(ue, type);
    }

    /**
     * La liste des interventions planifiées (en lecture seule).
     */
    public List<Intervention> getInterventionsPlanifiees() {
        return Collections.unmodifiableList(interventionsPlanifiees);
    }
}

