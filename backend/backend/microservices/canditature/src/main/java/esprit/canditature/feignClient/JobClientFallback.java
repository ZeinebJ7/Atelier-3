package esprit.canditature.feignClient;

import esprit.canditature.dto.JobResponse;
import org.springframework.stereotype.Component;

@Component
public class JobClientFallback implements JobClient {

    @Override
    public JobResponse findById(Long id) {
        throw new RemoteServiceUnavailableException(
                "Le service JOB est indisponible. Réessayez plus tard."
        );
    }
}