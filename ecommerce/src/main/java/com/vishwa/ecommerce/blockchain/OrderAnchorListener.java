package com.vishwa.ecommerce.blockchain;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.vishwa.ecommerce.service.BlockchainService;

@Component
public class OrderAnchorListener {

    private final BlockchainService blockchainService;

    public OrderAnchorListener(BlockchainService blockchainService) {
        this.blockchainService = blockchainService;
    }

    // AFTER_COMMIT: runs only if checkout really committed. @Async: on a background thread,
    // so the customer's checkout response never waits for the blockchain.
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAnchorRequested(OrderAnchorRequestedEvent event) {
        blockchainService.anchor(event.orderNumber());
    }
}