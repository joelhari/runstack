package ch.joelbytes.runstack.connectapi;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(ConnectApiProperties.class)
public class ConnectApiConfiguration {
    @Bean
    RestClient connectApiRestClient(ConnectApiProperties properties) {
        return RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }

    @Bean
    Clock connectApiClock() {
        return Clock.systemUTC();
    }
}
