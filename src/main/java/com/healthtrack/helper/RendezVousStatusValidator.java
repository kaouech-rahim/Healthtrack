package com.healthtrack.helper;

import java.util.Arrays;
import java.util.List;

public final class RendezVousStatusValidator {

    public static final String EN_ATTENTE = "En attente";
    public static final String CONFIRME   = "Confirmé";
    public static final String ANNULE     = "Annulé";
    public static final String TERMINE    = "Terminé";

    private static final List<String> VALID_STATUSES =
            Arrays.asList(EN_ATTENTE, CONFIRME, ANNULE, TERMINE);

    private RendezVousStatusValidator() {}

    public static boolean isValidStatus(String status) {
        if (status == null || status.isBlank()) return false;
        return VALID_STATUSES.stream()
                .anyMatch(s -> s.equalsIgnoreCase(status.trim()));
    }
}
