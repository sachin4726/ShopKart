import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../services/api'
import { useShop } from '../context/ShopContext'

export default function Orders() {
  const [orders, setOrders] = useState([])
  const [err, setErr] = useState('')
  const { showToast } = useShop()

  async function load() {
    try {
      const r = await api.get('/orders/my')
      setOrders(r.data || [])
      setErr('')
    } catch {
      setErr('Could not load orders')
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function cancelOrder(id) {
    if (!confirm('Cancel this order?')) return
    try {
      await api.post(`/orders/${id}/cancel`)
      showToast(`Order #${id} cancelled`)
      load()
    } catch (e) {
      showToast(e.response?.data?.message || 'Cannot cancel this order', 'error')
    }
  }

  return (
    <section className="section">
      <div className="section-heading">
        <div>
          <p className="eyebrow">YOUR PURCHASES</p>
          <h2>My orders</h2>
        </div>
        <Link to="/track" className="btn btn-outline small">Track by Tracking ID</Link>
      </div>

      {err && <p className="error">{err}</p>}
      {!orders.length && !err && (
        <div className="panel empty-box">
          <p className="empty">No orders yet.</p>
          <Link className="btn" to="/products">Start shopping</Link>
        </div>
      )}

      <div className="orders">
        {orders.map(o => {
          const canCancel = ['PLACED', 'CONFIRMED', 'PROCESSING'].includes(o.status)
          return (
            <article className="order-card" key={o.id}>
              <div className="order-top">
                <div>
                  <b>Order #{o.id}</b>{' '}
                  {o.trackingNumber && <span className="tracking-chip">{o.trackingNumber}</span>}
                </div>
                <span className={`status ${o.status === 'CANCELLED' ? 'status-cancelled' : ''}`}>
                  {o.status.replaceAll('_', ' ')}
                </span>
              </div>

              <p className="muted">Placed on {new Date(o.createdAt).toLocaleString()}</p>

              <div className="order-items-list">
                {o.items.map(i => (
                  <div className="order-line-row" key={i.id}>
                    <span>
                      {i.productName} × {i.quantity}
                      {i.selectedSize ? ` (Size ${i.selectedSize})` : ''}
                    </span>
                    <span>₹{(Number(i.unitPrice) * i.quantity).toLocaleString('en-IN')}</span>
                  </div>
                ))}
              </div>

              <div className="order-top order-footer">
                <div>
                  <span className="muted">
                    Payment: {o.paymentMethod || 'CARD'} ({o.paymentStatus})
                  </span>
                  {o.couponCode && (
                    <span className="coupon-used-tag">
                      🎟️ {o.couponCode} (−₹{Number(o.discountAmount || 0).toLocaleString('en-IN')})
                    </span>
                  )}
                </div>
                <b>Total: ₹{Number(o.total).toLocaleString('en-IN')}</b>
              </div>

              <div className="order-top order-actions-row">
                <small className="muted">📍 {o.shippingAddress}</small>
                <div className="row-actions">
                  <Link className="btn btn-outline small" to={`/track-order/${o.id}`}>
                    Track Order →
                  </Link>
                  {canCancel && (
                    <button className="btn btn-danger small" onClick={() => cancelOrder(o.id)}>
                      Cancel
                    </button>
                  )}
                </div>
              </div>
            </article>
          )
        })}
      </div>
    </section>
  )
}
