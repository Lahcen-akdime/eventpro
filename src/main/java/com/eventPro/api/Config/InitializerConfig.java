package com.eventPro.api.Config;

import com.eventPro.api.Service.DataInitializer.AdminInitializerService;
import com.eventPro.api.Service.DataInitializer.AgentInitializerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "eventpro.initializer.enabled", havingValue = "true")
public class InitializerConfig {

    @Bean
    public ApplicationRunner initializeAdmin(AdminInitializerService service,
                                             @Value("${eventPro.admin.name}")String name,
                                             @Value("${eventPro.admin.email}")String email,
                                             @Value("${eventPro.admin.password}")String password){
        return (args) ->  service.createOneAdmin(name,email,password);
    }

    @Bean
    public ApplicationRunner initializeAgent(AgentInitializerService service,
                                             @Value("${eventPro.agent.name}")String name,
                                             @Value("${eventPro.agent.email}")String email,
                                             @Value("${eventPro.agent.password}")String password){
        return (args) ->  service.createOneAgent(name,email,password);
    }
}
