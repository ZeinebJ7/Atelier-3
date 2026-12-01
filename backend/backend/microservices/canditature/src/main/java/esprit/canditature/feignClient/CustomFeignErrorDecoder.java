package esprit.canditature.feignClient;

import feign.Response;
import feign.codec.ErrorDecoder;
import esprit.canditature.exception.ResourceNotFoundException;

public class CustomFeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {

        System.out.println("CUSTOM ERROR DECODER APPELE !");
        System.out.println("HTTP STATUS : " + response.status());

        if (response.status() == 404) {
            return new ResourceNotFoundException(
                    "Ressource distante introuvable."
            );
        }

        if (response.status() == 503) {
            return new RemoteServiceUnavailableException(
                    "Le microservice distant est indisponible."
            );
        }

        return defaultDecoder.decode(methodKey, response);
    }
}