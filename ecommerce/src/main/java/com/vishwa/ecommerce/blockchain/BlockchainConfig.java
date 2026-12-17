package com.vishwa.ecommerce.blockchain;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync // lets @Async methods run on a background thread
@EnableConfigurationProperties(BlockchainProperties.class)
public class BlockchainConfig {
}