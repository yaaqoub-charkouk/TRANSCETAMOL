package transcetamol.medical.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import transcetamol.medical.clients.UserServiceClient;




@Configuration
public class UserServiceClientConfig {

    @Value("${services.user.url}")
    private String userServiceUrl;

    @Bean
    public UserServiceClient userServiceClient(
            RestClient.Builder restClientBuilder) {

        RestClient restClient = restClientBuilder
                .baseUrl(userServiceUrl)
                .build();

        RestClientAdapter adapter =
                RestClientAdapter.create(restClient);

        HttpServiceProxyFactory factory =
                HttpServiceProxyFactory.builderFor(adapter)
                        .build();

        return factory.createClient(UserServiceClient.class);
    }


}