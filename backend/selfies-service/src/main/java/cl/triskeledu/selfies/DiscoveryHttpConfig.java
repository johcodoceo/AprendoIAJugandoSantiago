package cl.triskeledu.selfies;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class DiscoveryHttpConfig {
    @Bean
    @LoadBalanced
    RestClient.Builder progressRestClientBuilder() {
        return RestClient.builder();
    }
}
