const assert = require("node:assert");
const { ethers } = require("hardhat");

describe("OrderRegistry", function () {
  let registry, owner, stranger;

  const hashOf = (text) => ethers.keccak256(ethers.toUtf8Bytes(text));

  // Fails the test unless the promise is rejected with the expected reason
  async function expectRevert(promise, reason) {
    let error = null;
    try {
      await promise;
    } catch (e) {
      error = e;
    }
    assert.ok(error, "Expected the transaction to revert, but it succeeded");
    assert.ok(error.message.includes(reason),
      `Expected reason "${reason}" but got: ${error.message}`);
  }

  // A fresh contract before every test
  beforeEach(async function () {
    [owner, stranger] = await ethers.getSigners();
    registry = await ethers.deployContract("OrderRegistry");
    await registry.waitForDeployment();
  });

  it("sets the deployer as owner", async function () {
    assert.strictEqual(await registry.owner(), owner.address);
  });

  it("stores and returns an order hash", async function () {
    const hash = hashOf("order-1");
    await (await registry.storeOrderHash("ORD-1", hash)).wait();

    const [storedHash, timestamp, exists] = await registry.getOrderRecord("ORD-1");
    assert.strictEqual(storedHash, hash);
    assert.strictEqual(exists, true);
    assert.ok(timestamp > 0n);
    assert.strictEqual(await registry.totalOrders(), 1n);
  });

  it("reports an unknown order as not existing", async function () {
    const [hash, timestamp, exists] = await registry.getOrderRecord("NOPE");
    assert.strictEqual(exists, false);
    assert.strictEqual(hash, ethers.ZeroHash);
    assert.strictEqual(timestamp, 0n);
  });

  it("verifies a correct hash and rejects a tampered one", async function () {
    const hash = hashOf("order-2");
    await (await registry.storeOrderHash("ORD-2", hash)).wait();

    assert.strictEqual(await registry.verifyOrderHash("ORD-2", hash), true);
    assert.strictEqual(await registry.verifyOrderHash("ORD-2", hashOf("tampered")), false);
    assert.strictEqual(await registry.verifyOrderHash("UNKNOWN", hash), false);
  });

  it("never allows a record to be overwritten", async function () {
    await (await registry.storeOrderHash("ORD-3", hashOf("first"))).wait();
    await expectRevert(
      registry.storeOrderHash("ORD-3", hashOf("second")),
      "Order already recorded");
  });

  it("rejects writes from anyone except the owner", async function () {
    await expectRevert(
      registry.connect(stranger).storeOrderHash("ORD-4", hashOf("x")),
      "Only owner");
  });

  it("rejects an empty order number or an empty hash", async function () {
    await expectRevert(registry.storeOrderHash("", hashOf("x")), "Order number required");
    await expectRevert(registry.storeOrderHash("ORD-5", ethers.ZeroHash), "Hash required");
  });
});