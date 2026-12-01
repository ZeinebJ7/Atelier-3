
package esprit.canditature.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CandidatureRequest(

        @NotNull(message = "candidateId est obligatoire")
        Long candidateId,

        @NotNull(message = "jobId est obligatoire")
        Long jobId,

        @NotBlank(message = "La motivation est obligatoire")
        @Size(max = 1000, message = "La motivation ne doit pas depasser 1000 caracteres")
        String motivation,

        LocalDate applicationDate

) {
}
