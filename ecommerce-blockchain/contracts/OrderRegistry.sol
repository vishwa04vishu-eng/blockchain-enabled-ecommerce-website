// SPDX-License-Identifier: MIT
pragma solidity ^0.8.24;

/// @title OrderRegistry
/// @notice Stores a fingerprint (hash) of each confirmed order.
///         NO personal or payment data is ever stored here.
contract OrderRegistry {

    struct OrderRecord {
        bytes32 orderHash;   // SHA-256 fingerprint calculated by our backend
        uint256 timestamp;   // block time when it was stored
        bool exists;         // lets us tell "not found" apart from an empty record
    }

    // Only this address (our backend wallet) may write records
    address public immutable owner;

    uint256 public totalOrders;

    // orderNumber (e.g. "ORD-20261101-K7M3QX9A") => record
    mapping(string => OrderRecord) private records;

    // Events are cheap, searchable logs that explorers and apps can read
    event OrderHashStored(string orderNumber, bytes32 orderHash, uint256 timestamp);

    modifier onlyOwner() {
        require(msg.sender == owner, "Only owner");
        _;
    }

    constructor() {
        owner = msg.sender; // whoever deploys the contract becomes the owner
    }

    /// @notice Store the hash of a confirmed order. A record can never be overwritten.
    function storeOrderHash(string calldata orderNumber, bytes32 orderHash) external onlyOwner {
        require(bytes(orderNumber).length > 0, "Order number required");
        require(orderHash != bytes32(0), "Hash required");
        require(!records[orderNumber].exists, "Order already recorded");

        records[orderNumber] = OrderRecord(orderHash, block.timestamp, true);
        totalOrders += 1;

        emit OrderHashStored(orderNumber, orderHash, block.timestamp);
    }

    /// @notice Read the stored record. "view" = free to call, changes nothing.
    function getOrderRecord(string calldata orderNumber)
        external
        view
        returns (bytes32 orderHash, uint256 timestamp, bool exists)
    {
        OrderRecord storage r = records[orderNumber];
        return (r.orderHash, r.timestamp, r.exists);
    }

    /// @notice Does the given hash match what was stored for this order?
    function verifyOrderHash(string calldata orderNumber, bytes32 candidateHash)
        external
        view
        returns (bool)
    {
        OrderRecord storage r = records[orderNumber];
        return r.exists && r.orderHash == candidateHash;
    }
}