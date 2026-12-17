package com.vishwa.ecommerce.blockchain;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthCall;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.response.PollingTransactionReceiptProcessor;

import com.vishwa.ecommerce.exception.BlockchainException;

@Component
public class OrderRegistryClient {

    private static final Logger log = LoggerFactory.getLogger(OrderRegistryClient.class);

    private final BlockchainProperties props;
    private final Web3j web3j;                  // connection to the blockchain node
    private final Credentials credentials;      // our wallet (private key)
    private final RawTransactionManager txManager; // signs and sends transactions

    public OrderRegistryClient(BlockchainProperties props) {
        this.props = props;

        if (props.enabled()) {
            require(props.rpcUrl(), "blockchain.rpc-url");
            require(props.contractAddress(), "blockchain.contract-address");
            require(props.privateKey(), "blockchain.private-key");

            this.web3j = Web3j.build(new HttpService(props.rpcUrl())); // does not connect yet
            this.credentials = Credentials.create(props.privateKey());
            this.txManager = new RawTransactionManager(web3j, credentials, props.chainId());
            log.info("Blockchain enabled: network={}, contract={}, wallet={}",
                    props.networkName(), props.contractAddress(), credentials.getAddress());
        } else {
            this.web3j = null;
            this.credentials = null;
            this.txManager = null;
            log.info("Blockchain integration is disabled (blockchain.enabled=false)");
        }
    }

    public boolean isEnabled() {
        return props.enabled();
    }

    public String getWalletAddress() {
        ensureEnabled();
        return credentials.getAddress();
    }

    public long getLatestBlockNumber() {
        ensureEnabled();
        try {
            return web3j.ethBlockNumber().send().getBlockNumber().longValue();
        } catch (Exception e) {
            throw new BlockchainException("Cannot reach the blockchain node: " + e.getMessage(), e);
        }
    }

    // WRITE: sends a transaction that calls storeOrderHash(orderNumber, hash)
    public StoreResult storeOrderHash(String orderNumber, byte[] hash) {
        ensureEnabled();
        try {
            Function function = new Function(
                    "storeOrderHash",
                    Arrays.<Type>asList(new Utf8String(orderNumber), new Bytes32(hash)),
                    Collections.<TypeReference<?>>emptyList());
            String data = FunctionEncoder.encode(function);

            // 20% above the suggested gas price so a rising base fee cannot reject the transaction
            BigInteger gasPrice = web3j.ethGasPrice().send().getGasPrice()
                    .multiply(BigInteger.valueOf(12)).divide(BigInteger.TEN);

            EthSendTransaction sent = txManager.sendTransaction(
                    gasPrice, BigInteger.valueOf(props.gasLimit()),
                    props.contractAddress(), data, BigInteger.ZERO);

            if (sent.hasError()) {
                throw new BlockchainException("Node rejected the transaction: " + sent.getError().getMessage());
            }

            String txHash = sent.getTransactionHash();
            // Wait until the transaction is mined (checks every second, up to 30 times)
            TransactionReceipt receipt =
                    new PollingTransactionReceiptProcessor(web3j, 1000L, 30).waitForTransactionReceipt(txHash);

            if (!receipt.isStatusOK()) {
                throw new BlockchainException("Transaction was reverted by the contract (status "
                        + receipt.getStatus() + ")");
            }
            return new StoreResult(txHash, receipt.getBlockNumber().longValue());

        } catch (BlockchainException e) {
            throw e;
        } catch (Exception e) {
            throw new BlockchainException("Could not send transaction: " + e.getMessage(), e);
        }
    }

    // READ: calls getOrderRecord(orderNumber). Free, nothing is written.
    public RegistryRecord getRecord(String orderNumber) {
        ensureEnabled();
        try {
            Function function = new Function(
                    "getOrderRecord",
                    Arrays.<Type>asList(new Utf8String(orderNumber)),
                    Arrays.<TypeReference<?>>asList(
                            new TypeReference<Bytes32>() { },
                            new TypeReference<Uint256>() { },
                            new TypeReference<Bool>() { }));

            EthCall response = web3j.ethCall(
                    Transaction.createEthCallTransaction(
                            credentials.getAddress(), props.contractAddress(), FunctionEncoder.encode(function)),
                    DefaultBlockParameterName.LATEST).send();

            if (response.hasError()) {
                throw new BlockchainException("Contract call failed: " + response.getError().getMessage());
            }

            List<Type> out = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
            if (out.size() < 3) {
                // "0x" came back: there is no contract at this address (e.g. the local chain was restarted)
                throw new BlockchainException("No contract found at " + props.contractAddress()
                        + ". Was the blockchain node restarted? Redeploy the contract.");
            }

            byte[] hash = ((Bytes32) out.get(0)).getValue();
            long timestamp = ((Uint256) out.get(1)).getValue().longValue();
            boolean exists = ((Bool) out.get(2)).getValue();
            return new RegistryRecord(hash, timestamp, exists);

        } catch (BlockchainException e) {
            throw e;
        } catch (Exception e) {
            throw new BlockchainException("Could not read from the blockchain: " + e.getMessage(), e);
        }
    }

    private void ensureEnabled() {
        if (!props.enabled()) {
            throw new BlockchainException("Blockchain integration is disabled");
        }
    }

    private static void require(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(name + " must be set (blockchain.enabled=true). "
                    + "Add it to application-local.properties");
        }
    }
}