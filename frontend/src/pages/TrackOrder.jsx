import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import api from '../services/api'

const STEPS = [
  { key: 'PLACED', label: 'Order Placed' },
  { key: 'CONFIRMED', label: 'Confirmed' },
  { key: 'PACKED', label: 'Packed' },
  { key: 'SHIPPED', label: 'Shipped' },
  { key: 'OUT_FOR_DELIVERY', label: 'Out for Delivery' },
  { key: 'DELIVERED', label: 'Delivered' },
]

function stepIndex(status) {
  if (status === 'PROCESSING') return 1
  const idx = STEPS.findIndex(s => s.key === status)
  return idx >= 0 ? idx : 0
}

export default function TrackOrder() {
  const { id } = useParams()
  const [trackingInput, setTrackingInput] = useState('')
  const [order, setOrder] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (id) {
      setLoading(true)
      api.get(`/orders/${id}/track`)
        .then(r => {
          setOrder(r.data)
          setTrackingInput(r.data.trackingNumber || '')
          setError('')
        })
        .catch(e => {
          setOrder(null)
          setError(e.response?.data?.message || 'Could not load order tracking details')
        })
        .finally(() => setLoading(false))
    }
  }, [id])

  async function searchTracking(e) {
    e.preventDefault()
    if (!trackingInput.trim()) return
    setLoading(true)
    setError('')
    try {
      const r = await api.get(`/orders/track/${encodeURIComponent(trackingInput.trim())}`)
      setOrder(r.data)
    } catch (err) {
      setOrder(null)
      setError(err.response?.data?.message || 'No order found with that tracking number')
    } finally {
      setLoading(false)
    }
  }

  const currentIdx = order ? stepIndex(order.status) : 0
  const isCancelled = order?.status === 'CANCELLED'

  return (
    <section className="section">
      <div className="section-heading">
        <div>
          <p className="eyebrow">REAL-TIME SHIPMENT STATUS</p>
          <h2>Track your order</h2>
        </div>
        <form className="track-search" onSubmit={searchTracking}>
          <input
            className="search"
            placeholder="Enter Tracking ID (e.g. SK-TRK-100001)"
            value={trackingInput}
            onChange={e => setTrackingInput(e.target.value)}
          />
          <button className="btn" type="submit" disabled={loading}>
            {loading ? 'Searching...' : 'Track'}
          </button>
        </form>
      </div>

      {error && <p className="error">{error}</p>}

      {!order && !error && !loading && (
        <div className="panel empty-box">
          <p className="muted">
            Enter your ShopKart tracking number above (for example <code>SK-TRK-100001</code>) or view tracking directly from <Link to="/orders">My Orders</Link>.
          </p>
        </div>
      )}

      {order && (
        <div className="track-layout">
          <div className="panel">
            <div className="track-header">
              <div>
                <p className="eyebrow">TRACKING NUMBER</p>
                <h3>{order.trackingNumber}</h3>
                <small className="muted">
                  Order #{order.id} · Placed on {new Date(order.createdAt).toLocaleString()}
                </small>
              </div>
              <div className="track-meta-right">
                <span className={`status ${isCancelled ? 'status-cancelled' : ''}`}>
                  {order.status.replaceAll('_', ' ')}
                </span>
                {!isCancelled && order.estimatedDelivery && (
                  <small className="muted">
                    Estimated delivery: <b>{new Date(order.estimatedDelivery).toLocaleDateString()}</b>
                  </small>
                )}
              </div>
            </div>

            {isCancelled ? (
              <div className="notice cancel-banner">
                This order was cancelled. Any stock reserved has been restored.
              </div>
            ) : (
              <div className="stepper">
                {STEPS.map((s, idx) => (
                  <div
                    key={s.key}
                    className={`step ${idx < currentIdx ? 'done' : ''} ${idx === currentIdx ? 'current' : ''}`}
                  >
                    <div className="step-dot">{idx <= currentIdx ? '✓' : idx + 1}</div>
                    <span>{s.label}</span>
                  </div>
                ))}
              </div>
            )}

            <h4 className="timeline-title">Shipment Updates</h4>
            <div className="timeline">
              {(order.events || []).slice().reverse().map((ev, idx) => (
                <div className="timeline-item" key={ev.id || idx}>
                  <div className="timeline-marker" />
                  <div className="timeline-content">
                    <div className="order-top">
                      <strong>{ev.title}</strong>
                      <small className="muted">
                        {ev.timestamp ? new Date(ev.timestamp).toLocaleString() : ''}
                      </small>
                    </div>
                    <p>{ev.description}</p>
                    {ev.location && <small className="muted">📍 {ev.location}</small>}
                  </div>
                </div>
              ))}
            </div>
          </div>

          <aside className="panel track-sidebar">
            <h3>Order Summary</h3>
            <div className="track-items">
              {(order.items || []).map(item => (
                <div className="track-item-row" key={item.id}>
                  <div>
                    <b>{item.productName}</b>
                    <small className="muted">
                      Qty {item.quantity}{item.selectedSize ? ` · Size ${item.selectedSize}` : ''}
                    </small>
                  </div>
                  <span>₹{(Number(item.unitPrice) * item.quantity).toLocaleString('en-IN')}</span>
                </div>
              ))}
            </div>
            <hr className="divider" />
            <div className="summary-lines">
              <p><span>Subtotal</span><b>₹{Number(order.subtotal || order.total).toLocaleString('en-IN')}</b></p>
              {Number(order.discountAmount) > 0 && (
                <p className="discount-line">
                  <span>Coupon ({order.couponCode})</span>
                  <b>−₹{Number(order.discountAmount).toLocaleString('en-IN')}</b>
                </p>
              )}
              <p>
                <span>Delivery</span>
                <b>{Number(order.shippingFee) === 0 ? 'FREE' : `₹${Number(order.shippingFee).toLocaleString('en-IN')}`}</b>
              </p>
              <p className="total-line">
                <span>Total</span>
                <b>₹{Number(order.total).toLocaleString('en-IN')}</b>
              </p>
            </div>
            <hr className="divider" />
            <div>
              <small className="eyebrow">DELIVERY ADDRESS</small>
              <p className="muted address-block">{order.shippingAddress}</p>
              <small className="muted">Payment: {order.paymentMethod || 'CARD'} ({order.paymentStatus})</small>
            </div>
          </aside>
        </div>
      )}
    </section>
  )
}
