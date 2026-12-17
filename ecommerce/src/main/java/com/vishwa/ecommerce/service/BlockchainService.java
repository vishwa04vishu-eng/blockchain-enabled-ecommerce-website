package com.vishwa.ecommerce.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.web3j.utils.Numeric;

import com.vishwa.ecommerce.blockchain.BlockchainProperties;
import com.vishwa.ecommerce.blockchain.OrderAnchorRequestedEvent;
import com.vishwa.ecommerce.blockchain.OrderHasher;
import com.vishwa.ecommerce.blockchain.OrderRegistryClient;
import com.vishwa.ecommerce.blockchain.RegistryRecord;
import com.vishwa.ecommerce.blockchain.StoreResult;
import com.vishwa.ecommerce.dto.BlockchainTransactionResponse;
import com.vishwa.ecommerce.dto.BlockchainVerificationResponse;
import com.vishwa.ecommerce.dto.VerificationStatus;
import com.vishwa.ecommerce.entity.BlockchainStatus;
import com.vishwa.ecommerce.entity.BlockchainTransaction;
import com.vishwa.ecommerce.entity.Order;
import com.vishwa.ecommerce.exception.ResourceNotFoundException;
import com.vishwa.ecommerce.repository.BlockchainTransactionRepository;
import com.vishwa.ecommerce.repository.OrderRepository;

@Service
public class BlockchainService {

    private static final Logger log = LoggerFactory.getLogger(BlockchainService.class);

    private final BlockchainProperties props;
    private final OrderRegistryClient client;
    private final BlockchainTransactionRepository txRepository;
    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final TransactionTemplate transactionTemplate;

    public BlockchainService(BlockchainProperties props,
                             OrderRegistryClient client,
                             BlockchainTransactionRepository txRepository,
                             OrderRepository orderRepository,
                             ApplicationEventPublisher eventPublisher,
                             TransactionTemplate transactionTemplate) {
        this.props = props;
        this.client = client;
        this.txRepository = txRepository;
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
        this.transactionTemplate = transactionTemplate;
    }

    // =====================================================================
    //  1) Called INSIDE the checkout transaction (MANDATORY = must join it)
    // =====================================================================
    @Transactional(propagation = Propagation.MANDATORY)
    public void recordPending(Order order) {
        if (!props.enabled()) {
            return;
        }
        createPendingRecord(order);
        // The listener reacts only AFTER the checkout transaction has committed
        eventPublisher.publishEvent(new OrderAnchorRequestedEvent(order.getOrderNumber()));
    }

    // =====================================================================
    //  2) Sends the hash to the blockchain. NOT transactional on purpose:
    //     we never hold a database transaction open while waiting for the network.
    // =====================================================================
    public void anchor(String orderNumber) {
        if (!props.enabled()) {
            return;
        }
        BlockchainTransaction bt = txRepository.findByOrderNumber(orderNumber).orElse(null);
        if (bt == null || bt.getStatus() == BlockchainStatus.CONFIRMED) {
            return;
        }

        try {
            byte[] hash = Numeric.hexStringToByteArray(bt.getOrderHash());

            // Safe retries: if the hash is already on-chain (e.g. the DB update failed last time), don't send again
            RegistryRecord existing = client.getRecord(orderNumber);
            if (existing.exists()) {
                if (Arrays.equals(existing.hash(), hash)) {
                    bt.markConfirmed(bt.getTxHash(), bt.getBlockNumber());
                } else {
                    bt.markFailed("A different hash is already stored on the blockchain for this order");
                }
            } else {
                StoreResult result = client.storeOrderHash(orderNumber, hash);
                bt.markConfirmed(result.transactionHash(), result.blockNumber());
                log.info("Order {} recorded on blockchain, tx {}", orderNumber, result.transactionHash());
            }
        } catch (Exception e) {
            log.warn("Could not record order {} on the blockchain: {}", orderNumber, e.getMessage());
            bt.markFailed(shorten(e.getMessage()));
        }
        txRepository.save(bt);
    }

    // =====================================================================
    //  3) Admin: retry a FAILED record, or create one for an older order
    // =====================================================================
    public BlockchainTransactionResponse retry(String orderNumber) {
        // Load the order and create the record (if missing) inside a short transaction
        transactionTemplate.executeWithoutResult(status -> {
            if (txRepository.findByOrderNumber(orderNumber).isEmpty()) {
                Order order = orderRepository.findByOrderNumber(orderNumber)
                        .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
                createPendingRecord(order);
            }
        });

        anchor(orderNumber);

        return txRepository.findByOrderNumber(orderNumber)
                .map(BlockchainTransactionResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Blockchain record not found: " + orderNumber));
    }

    @Transactional(readOnly = true)
    public BlockchainTransactionResponse getTransaction(String orderNumber) {
        return txRepository.findByOrderNumber(orderNumber)
                .map(BlockchainTransactionResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No blockchain record for order " + orderNumber));
    }

    // =====================================================================
    //  4) Verification
    // =====================================================================
    @Transactional(readOnly = true)
    public BlockchainVerificationResponse verifyForCustomer(String email, String orderNumber) {
        // Filtering by email: customers can only verify their OWN orders
        Order order = orderRepository.findByOrderNumberAndUserEmail(orderNumber, email)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
        return verify(order);
    }

    @Transactional(readOnly = true)
    public BlockchainVerificationResponse verifyForAdmin(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
        return verify(order);
    }

    private BlockchainVerificationResponse verify(Order order) {
        String orderNumber = order.getOrderNumber();
        String calculatedHash = OrderHasher.hash(order); // rebuilt from MySQL right now

        BlockchainVerificationResponse r = new BlockchainVerificationResponse();
        r.setOrderNumber(orderNumber);
        r.setCalculatedHash(calculatedHash);
        r.setNetwork(props.networkName());

        BlockchainTransaction bt = txRepository.findByOrderNumber(orderNumber).orElse(null);

        if (bt == null) {
            return finish(r, VerificationStatus.NOT_RECORDED,
                    "This order has no blockchain record. It was placed before blockchain verification was enabled.");
        }

        r.setTransactionHash(bt.getTxHash());
        r.setBlockNumber(bt.getBlockNumber());
        r.setContractAddress(bt.getContractAddress());

        if (bt.getStatus() == BlockchainStatus.PENDING) {
            return finish(r, VerificationStatus.PENDING,
                    "Your order is being recorded on the blockchain. Please check again in a few moments.");
        }
        if (bt.getStatus() == BlockchainStatus.FAILED) {
            return finish(r, VerificationStatus.FAILED,
                    "Recording this order on the blockchain did not complete. Our team can retry it.");
        }

        // CONFIRMED: now ask the blockchain what it stored
        RegistryRecord record = client.getRecord(orderNumber);
        if (!record.exists()) {
            return finish(r, VerificationStatus.NOT_FOUND_ON_CHAIN,
                    "The blockchain has no record for this order. The test network may have been reset.");
        }

        String onChainHash = Numeric.toHexStringNoPrefix(record.hash());
        r.setBlockchainHash(onChainHash);
        r.setRecordedOnChainAt(LocalDateTime.ofInstant(
                Instant.ofEpochSecond(record.timestamp()), ZoneId.systemDefault()));

        if (onChainHash.equalsIgnoreCase(calculatedHash)) {
            return finish(r, VerificationStatus.VERIFIED,
                    "Authentic: this order matches the record stored on the blockchain.");
        }
        return finish(r, VerificationStatus.TAMPERED,
                "Warning: this order's data does not match the blockchain record. It was changed after confirmation.");
    }

    private BlockchainVerificationResponse finish(BlockchainVerificationResponse r,
                                                  VerificationStatus status, String message) {
        r.setStatus(status);
        r.setVerified(status == VerificationStatus.VERIFIED);
        r.setMessage(message);
        return r;
    }

    // =====================================================================
    //  Helpers
    // =====================================================================
    private void createPendingRecord(Order order) {
        String hash = OrderHasher.hash(order);
        txRepository.save(new BlockchainTransaction(
                order, hash, props.contractAddress(), props.networkName()));
    }

    private String shorten(String message) {
        if (message == null) {
            return "Unknown error";
        }
        return message.length() > 480 ? message.substring(0, 480) : message;
    }
}