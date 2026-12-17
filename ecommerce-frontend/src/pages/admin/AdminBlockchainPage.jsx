import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../../api/axios'
import './AdminBlockchainPage.css'

export default function AdminBlockchainPage() {
  const [status, setStatus] = useState(null)
  const [loading, setLoading] = useState(true)
  const [orderQuery, setOrderQuery] = useState('')
  const [lookupResult, setLookupResult] = useState(null)
  const [searching, setSearching] = useState(false)
  const [actionMsg, setActionMsg] = useState('')

  const fetchStatus = () => {
    setLoading(true)
    api.get('/admin/blockchain/status')
      .then((res) => setStatus(res.data))
      .catch((err) => {
        setStatus({
          enabled: false,
          error: err.response?.data?.message || 'Could not connect to blockchain node.',
        })
      })
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    fetchStatus()
  }, [])

  const handleLookup = async (e) => {
    e.preventDefault()
    if (!orderQuery.trim()) return

    setSearching(true)
    setLookupResult(null)
    setActionMsg('')

    try {
      const [txRes, verifyRes] = await Promise.allSettled([
        api.get(`/admin/blockchain/orders/${orderQuery.trim()}`),
        api.get(`/admin/blockchain/orders/${orderQuery.trim()}/verify`),
      ])

      setLookupResult({
        tx: txRes.status === 'fulfilled' ? txRes.value.data : null,
        verify: verifyRes.status === 'fulfilled' ? verifyRes.value.data : null,
      })
    } catch (err) {
      setActionMsg('Failed to fetch order blockchain data.')
    } finally {
      setSearching(false)
    }
  }

  const handleRetry = async () => {
    if (!orderQuery.trim()) return
    try {
      const res = await api.post(`/admin/blockchain/orders/${orderQuery.trim()}/retry`)
      setLookupResult((prev) => ({ ...prev, tx: res.data }))
      setActionMsg('✓ Anchoring triggered successfully on node.')
    } catch (err) {
      setActionMsg('✕ Failed: ' + (err.response?.data?.message || 'Error executing retry'))
    }
  }

  return (
    <div className="admin-blockchain-page">
      <div className="admin-bc-container">
        <Link to="/admin" className="back-link">← Dashboard</Link>
        <h1>⛓️ Blockchain Explorer & Status</h1>

        {/* Node Status Card */}
        <div className="bc-node-status-card">
          <div className="bc-status-title-row">
            <div>
              <h2>Ethereum Node Connection</h2>
              <p>Hardhat / EVM RPC status & OrderRegistry contract</p>
            </div>
            <button type="button" className="btn-refresh-status" onClick={fetchStatus}>
              ↻ Refresh Node Status
            </button>
          </div>

          {loading ? (
            <div className="bc-loading">Checking RPC connection...</div>
          ) : (
            <div className="bc-node-grid">
              <div className="node-metric">
                <span className="metric-label">Status</span>
                <span className={`node-health-pill ${status?.enabled ? 'online' : 'offline'}`}>
                  {status?.enabled ? 'ONLINE' : 'OFFLINE'}
                </span>
              </div>
              <div className="node-metric">
                <span className="metric-label">Network</span>
                <strong>{status?.network || 'Local Hardhat (31337)'}</strong>
              </div>
              <div className="node-metric">
                <span className="metric-label">Latest Block Number</span>
                <strong>#{status?.latestBlock ?? '—'}</strong>
              </div>
              <div className="node-metric full">
                <span className="metric-label">OrderRegistry Contract</span>
                <code>{status?.contractAddress || 'Not deployed'}</code>
              </div>
              <div className="node-metric full">
                <span className="metric-label">Deployer / Signer Wallet</span>
                <code>{status?.walletAddress || '—'}</code>
              </div>
            </div>
          )}
        </div>

        {/* Lookup and Verify Section */}
        <div className="bc-lookup-card">
          <h2>Inspect / Verify Order Hash</h2>
          <p>Search any order number to inspect its SHA-256 fingerprint on-chain or retry a dropped transaction.</p>

          <form onSubmit={handleLookup} className="bc-search-form">
            <input
              type="text"
              placeholder="e.g. ORD-20261101-K7M3QX9A"
              value={orderQuery}
              onChange={(e) => setOrderQuery(e.target.value)}
            />
            <button type="submit" disabled={searching}>
              {searching ? 'Querying...' : 'Inspect Order'}
            </button>
          </form>

          {actionMsg && <div className="action-feedback-msg">{actionMsg}</div>}

          {lookupResult && (
            <div className="bc-lookup-results-box">
              <h3>Lookup Results for {orderQuery}</h3>

              {lookupResult.verify && (
                <div className={`lookup-verify-bar ${lookupResult.verify.verified ? 'success' : 'warn'}`}>
                  <span>{lookupResult.verify.verified ? '✓ Blockchain Verified' : '✕ Verification Failed'}</span>
                  <small>{lookupResult.verify.statusMessage}</small>
                </div>
              )}

              {lookupResult.tx ? (
                <div className="lookup-tx-details">
                  <div className="tx-row">
                    <span>Transaction Status:</span>
                    <strong>{lookupResult.tx.status}</strong>
                  </div>
                  <div className="tx-row">
                    <span>SHA-256 Order Hash:</span>
                    <code>{lookupResult.tx.orderHash}</code>
                  </div>
                  <div className="tx-row">
                    <span>Tx Hash:</span>
                    <code>{lookupResult.tx.transactionHash || 'Pending'}</code>
                  </div>
                  <div className="tx-row">
                    <span>Block Height:</span>
                    <span>{lookupResult.tx.blockNumber || 'Unconfirmed'}</span>
                  </div>

                  <div className="tx-retry-bar">
                    <button type="button" onClick={handleRetry} className="btn-retry-action">
                      Re-anchor to Blockchain
                    </button>
                  </div>
                </div>
              ) : (
                <div className="no-tx-found">
                  No transaction recorded for this order yet.
                  <button type="button" onClick={handleRetry} className="btn-retry-action" style={{ marginLeft: '1rem' }}>
                    Anchor Now
                  </button>
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

