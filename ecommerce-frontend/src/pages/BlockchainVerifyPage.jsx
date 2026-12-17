import { useEffect, useState, useCallback } from 'react'
import { useParams, Link } from 'react-router-dom'
import api from '../api/axios'
import './BlockchainVerifyPage.css'

export default function BlockchainVerifyPage() {
  const { orderNumber } = useParams()
  const [result, setResult]   = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError]     = useState(null)

  const fetchVerification = useCallback(() => {
    setLoading(true)
    setError(null)
    api.get(`/orders/${encodeURIComponent(orderNumber)}/verify`)
      .then((r) => setResult(r.data))
      .catch((e) => setError(e.response?.data?.message || 'Verification request failed.'))
      .finally(() => setLoading(false))
  }, [orderNumber])

  useEffect(() => {
    fetchVerification()
  }, [fetchVerification])

  const isVerified = result?.verified
  const isPending  = result?.status === 'PENDING'
  const isFailed   = result?.status === 'FAILED'

  return (
    <div className="verify-page">
      <div className="verify-container">
        <div className="verify-header">
          <div className="verify-chain-icon">⛓️</div>
          <h1>Blockchain Verification</h1>
          <p>Order <strong>{orderNumber}</strong></p>
        </div>

        {loading && (
          <div className="verify-loading">
            <div className="spinner" />
            <p>Querying the blockchain...</p>
          </div>
        )}

        {error && (
          <div className="verify-error">
            <div className="verify-icon fail">✕</div>
            <h3>Verification Error</h3>
            <p>{error}</p>
          </div>
        )}

        {!loading && result && (
          <div className={`verify-result ${isVerified ? 'verified' : isPending ? 'pending' : 'failed'}`}>
            <div className={`verify-icon ${isVerified ? 'pass' : isPending ? 'pending' : 'fail'}`}>
              {isVerified ? '✓' : isPending ? '⏳' : '✕'}
            </div>

            <h2>
              {isVerified
                ? 'Order Verified!'
                : isPending
                ? 'Recording in Progress...'
                : 'Verification Failed'}
            </h2>

            <p className="verify-subtitle">
              {result.message || (isVerified
                ? "This order's integrity is confirmed on the Ethereum blockchain."
                : "Could not verify this order on the blockchain.")}
            </p>

            {/* If failed because node wasn't running, show helpful developer tip */}
            {isFailed && (
              <div className="node-down-hint">
                <strong>💡 Why did this happen?</strong>
                <p>
                  The local Hardhat blockchain node (port 8545) was offline when this order was placed.
                </p>
                <code>npx hardhat node</code>
              </div>
            )}

            {/* Details table */}
            <div className="verify-details">
              <div className="verify-row">
                <span>Verification Status</span>
                <strong style={{ color: isVerified ? '#4cd137' : isPending ? '#fbc531' : '#e74c3c' }}>
                  {result.status}
                </strong>
              </div>

              {(result.blockchainHash || result.calculatedHash) && (
                <div className="verify-row">
                  <span>SHA-256 Fingerprint</span>
                  <code>{result.blockchainHash || result.calculatedHash}</code>
                </div>
              )}

              {result.recordedOnChainAt && (
                <div className="verify-row">
                  <span>Recorded On-Chain</span>
                  <code>{new Date(result.recordedOnChainAt).toLocaleString('en-IN')}</code>
                </div>
              )}

              {result.transactionHash && (
                <div className="verify-row">
                  <span>Transaction Hash</span>
                  <code>{result.transactionHash}</code>
                </div>
              )}

              {result.contractAddress && (
                <div className="verify-row">
                  <span>Smart Contract</span>
                  <code>{result.contractAddress}</code>
                </div>
              )}

              {result.network && (
                <div className="verify-row">
                  <span>Network</span>
                  <code>{result.network}</code>
                </div>
              )}
            </div>
          </div>
        )}

        <div className="verify-footer">
          <button type="button" onClick={fetchVerification} className="btn-refresh-verify">
            ↻ Refresh Status
          </button>
          <Link to={`/orders/${encodeURIComponent(orderNumber)}`} className="btn-back-order">
            ← Back to Order
          </Link>
        </div>
      </div>
    </div>
  )
}
