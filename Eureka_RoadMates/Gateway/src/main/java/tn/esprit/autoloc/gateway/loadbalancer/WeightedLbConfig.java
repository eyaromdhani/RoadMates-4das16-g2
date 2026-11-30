package tn.esprit.autoloc.gateway.loadbalancer;

import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

// PAS de @Configuration ici non plus
public class WeightedLbConfig {

    // Le poids est lu dans les metadata Eureka de chaque instance : "weight" (défaut = 1)
    @Bean
    public ServiceInstanceListSupplier weightedSupplier(ConfigurableApplicationContext ctx) {
        return ServiceInstanceListSupplier.builder()
                .withDiscoveryClient()
                .withWeighted()
                .build(ctx);
    }
}