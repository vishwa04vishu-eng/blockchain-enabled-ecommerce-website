package com.vishwa.ecommerce.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vishwa.ecommerce.blockchain.BlockchainProperties;
import com.vishwa.ecommerce.blockchain.OrderRegistryClient;
import com.vishwa.ecommerce.dto.BlockchainTransactionResponse;
import com.vishwa.ecommerce.dto.BlockchainVerificationResponse;
import com.vishwa.ecommerce.service.BlockchainService;

@RestController
@RequestMapping("/api/admin/blockchain")
public class AdminBlockchainController {

    private final BlockchainService blockchainService;
    private final OrderRegistryClient client;
    private final BlockchainProperties props;

    public AdminBlockchainController(BlockchainService blockchainService,
                                     OrderRegistryClient client,
                                     BlockchainProperties props) {
        this.blockchainService = blockchainService;
        this.client = client;
        this.props = props;
    }

    // Is the blockchain connection healthy?
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("enabled", props.enabled());
        if (props.enabled()) {
            body.put("network", props.networkName());
            body.put("contractAddress", props.contractAddress());
            body.put("walletAddress", client.getWalletAddress());
            body.put("latestBlock", client.getLatestBlockNumber()); // fails with 503 if the node is down
        }
        return ResponseEntity.ok(body);
    }

    @GetMapping("/orders/{orderNumber}")
    public ResponseEntity<BlockchainTransactionResponse> getTransaction(@PathVariable String orderNumber) {
        return ResponseEntity.ok(blockchainService.getTransaction(orderNumber));
    }

    @GetMapping("/orders/{orderNumber}/verify")
    public ResponseEntity<BlockchainVerificationResponse> verify(@PathVariable String orderNumber) {
        return ResponseEntity.ok(blockchainService.verifyForAdmin(orderNumber));
    }

    // Retry a FAILED record, or record an older order for the first time
    @PostMapping("/orders/{orderNumber}/retry")
    public ResponseEntity<BlockchainTransactionResponse> retry(@PathVariable String orderNumber) {
        return ResponseEntity.ok(blockchainService.retry(orderNumber));
    }
}