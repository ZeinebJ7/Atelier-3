package esprit.canditature.feignClient;

import esprit.canditature.exception.ResourceNotFoundException;
import feign.FeignException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class CandidatClientFallbackFactory
        implements FallbackFactory<CandidatClient> {

    @Override
    public CandidatClient create(Throwable cause) {

        return id -> {
            Throwable current = cause;

            while (current != null) {

                if (current instanceof ResourceNotFoundException) {
                    throw (ResourceNotFoundException) current;
                }

                if (current instanceof FeignException.NotFound) {
                    throw new ResourceNotFoundException(
                            "Ressource distante introuvable."
                    );
                }

                current = current.getCause();
            }

            throw new RemoteServiceUnavailableException(
                    "Le service CANDIDAT est indisponible. Réessayez plus tard."
            );
        };
    }
}