package tn.esprit.autoloc.gateway.loadbalancer;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@LoadBalancerClients({
        @LoadBalancerClient(name = "trajets",     configuration = RandomLbConfig.class),
        @LoadBalancerClient(name = "reservation", configuration = WeightedLbConfig.class)
})
public class LoadBalancerConfig {
}