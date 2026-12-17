package com.vishwa.ecommerce.blockchain;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Maps every "blockchain.*" setting from the properties files into one typed object
@ConfigurationProperties(prefix = "blockchain")
public record BlockchainProperties(
        boolean enabled,
        String networkName,
        String rpcUrl,
        long chainId,
        String contractAddress,
        String privateKey,
        long gasLimit) {
}