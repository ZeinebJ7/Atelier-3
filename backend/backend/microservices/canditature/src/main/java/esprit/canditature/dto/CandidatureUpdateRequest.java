package esprit.canditature.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CandidatureUpdateRequest(

        @Size(max = 1000, message = "La motivation ne doit pas dépasser 1000 caractères")
        String motivation,

        LocalDate applicationDate

) {}