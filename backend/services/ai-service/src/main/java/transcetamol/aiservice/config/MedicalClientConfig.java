package transcetamol.aiservice.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import transcetamol.aiservice.clients.MedicalServiceClient;

@Configuration
public class MedicalClientConfig {

    @Bean
    public MedicalServiceClient medicalServiceClient(
            RestClient.Builder builder,
            @Value("${services.medical.base-url}") String baseUrl
    ) {
        RestClient restClient = builder
                .baseUrl(baseUrl)
                .build();

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(MedicalServiceClient.class);
    }
}