package com.healthtrack.dto;

import com.healthtrack.model.RendezVous;
import java.util.List;

public record RendezVousClassificationDto(
        List<RendezVous> aVenir,
        List<RendezVous> passes,
        List<RendezVous> termines,
        List<RendezVous> annules
) {}
