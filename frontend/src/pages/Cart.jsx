import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api from '../services/api'
import { useShop } from '../context/ShopContext'

const UPI_APPS = ['Google Pay', 'PhonePe', 'Paytm', 'BHIM UPI']
const BANKS = ['HDFC Bank', 'State Bank of India', 'ICICI Bank', 'Axis Bank', 'Kotak Mahindra']

export default function Cart() {
  const [items, setItems] = useState([])
  const [addresses, setAddresses] = useState([])
  const [selectedAddressId, setSelectedAddressId] = useState('custom')
  const [customAddress, setCustomAddress] = useState('')
  const [customerPhone, setCustomerPhone] = useState('')
  const [coupons, setCoupons] = useState([])
  const [couponInput, setCouponInput] = useState('')
  const [appliedCoupon, setAppliedCoupon] = useState(null)
  const [couponError, setCouponError] = useState('')
  const [paymentMethod, setPaymentMethod] = useState('UPI')
  const [upiApp, setUpiApp] = useState('Google Pay')
  const [upiId, setUpiId] = useState('')
  const [cardNumber, setCardNumber] = useState('')
  const [cardExpiry, setCardExpiry] = useState('')
  const [netBank, setNetBank] = useState('HDFC Bank')
  const [msg, setMsg] = useState('')
  const [placing, setPlacing] = useState(false)
  const nav = useNavigate()
  const { refreshCounts, showToast } = useShop()

  async function load() {
    try {
      const [cRes, aRes, cpRes, profRes] = await Promise.all([
        api.get('/cart'),
        api.get('/addresses'),
        api.get('/coupons/active'),
        api.get('/profile'),
      ])
      setItems(cRes.data || [])
      const addrList = aRes.data || []
      setAddresses(addrList)
      if (addrList.length > 0 && selectedAddressId === 'custom') {
        const def = addrList.find(a => a.defaultAddress) || addrList[0]
        setSelectedAddressId(String(def.id))
        if (!customerPhone) setCustomerPhone(def.phone || profRes.data?.phone || '')
      } else if (!customerPhone && profRes.data?.phone) {
        setCustomerPhone(profRes.data.phone)
      }
      setCoupons(cpRes.data || [])
    } catch {
      setItems([])
    }
  }

  useEffect(() => {
    load()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  function handleSelectAddress(id) {
    setSelectedAddressId(id)
    if (id !== 'custom') {
      const found = addresses.find(a => String(a.id) === id)
      if (found?.phone) setCustomerPhone(found.phone)
    }
  }

  async function quantity(productId, qty) {
    try {
      await api.put(`/cart/items/${productId}`, { productId, quantity: qty })
      await refreshCounts()
      const r = await api.get('/cart')
      setItems(r.data || [])
      setAppliedCoupon(null)
    } catch (e) {
      setMsg(e.response?.data?.message || 'Could not update cart')
    }
  }

  async function remove(id) {
    await api.delete(`/cart/items/${id}`)
    await refreshCounts()
    const r = await api.get('/cart')
    setItems(r.data || [])
    setAppliedCoupon(null)
  }

  const subtotal = items.reduce((s, i) => s + Number(i.product.price) * i.quantity, 0)
  const discount = appliedCoupon ? Number(appliedCoupon.discount) : 0
  const afterDiscount = Math.max(0, subtotal - discount)
  const shippingFee = afterDiscount >= 999 || items.length === 0 ? 0 : 79
  const total = afterDiscount + shippingFee

  async function applyCoupon(codeOverride) {
    const code = (codeOverride ?? couponInput).trim().toUpperCase()
    if (!code) return
    setCouponError('')
    try {
      const r = await api.post('/coupons/validate', { code, subtotal })
      setAppliedCoupon(r.data)
      setCouponInput(r.data.code)
      showToast(`Coupon ${r.data.code} applied! Saved ₹${Number(r.data.discount).toLocaleString('en-IN')}`)
    } catch (e) {
      setAppliedCoupon(null)
      setCouponError(e.response?.data?.message || 'Invalid coupon code')
    }
  }

  async function checkout() {
    if (!customerPhone.trim()) {
      setMsg('Please enter your mobile number for SMS order confirmation alerts.')
      return
    }
    if (paymentMethod === 'UPI' && !/^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+$/.test(upiId.trim())) {
      setMsg('Please enter a valid UPI ID (for example: name@okaxis or 9876543210@ybl).')
      return
    }
    if (paymentMethod === 'CARD' && cardNumber.replace(/\D/g, '').length < 4) {
      setMsg('Please enter valid card details (at least last 4 digits).')
      return
    }

    setPlacing(true)
    setMsg('')
    try {
      const digits = cardNumber.replace(/\D/g, '')
      const paymentProvider =
        paymentMethod === 'UPI' ? upiApp
          : paymentMethod === 'CARD' ? 'Card Gateway'
            : paymentMethod === 'NETBANKING' ? netBank
              : 'Cash on Delivery'

      const payload = {
        addressId: selectedAddressId !== 'custom' ? Number(selectedAddressId) : null,
        shippingAddress: selectedAddressId === 'custom' ? customAddress : null,
        couponCode: appliedCoupon ? appliedCoupon.code : null,
        paymentMethod,
        paymentProvider,
        upiId: paymentMethod === 'UPI' ? upiId.trim() : null,
        cardLast4: paymentMethod === 'CARD' && digits.length >= 4 ? digits.slice(-4) : null,
        customerPhone: customerPhone.trim(),
      }
      const r = await api.post('/orders/checkout', payload)
      await refreshCounts()
      const statusMsg = paymentMethod === 'COD'
        ? `Order #${r.data.id} placed! SMS & Email alert dispatched.`
        : `Order #${r.data.id} confirmed & saved to DB! SMS & Email sent.`
      showToast(statusMsg)
      nav(`/track-order/${r.data.id}`)
    } catch (e) {
      setMsg(e.response?.data?.message || 'Checkout failed')
    } finally {
      setPlacing(false)
    }
  }

  const canPlace =
    items.length > 0 &&
    !placing &&
    customerPhone.trim().length > 0 &&
    (selectedAddressId !== 'custom' || customAddress.trim().length > 0)

  return (
    <section className="section">
      <div className="section-heading">
        <div>
          <p className="eyebrow">YOUR SELECTION</p>
          <h2>Shopping cart</h2>
        </div>
        {items.length > 0 && (
          <Link to="/products" className="btn btn-outline small">Continue shopping</Link>
        )}
      </div>

      {msg && <p className="notice">{msg}</p>}

      {!items.length ? (
        <div className="panel empty-box">
          <p className="empty">Your cart is empty.</p>
          <Link className="btn" to="/products">Browse products</Link>
        </div>
      ) : (
        <div className="cart-layout">
          <div className="cart-left">
            <div className="cart-list">
              {items.map(i => (
                <div className="cart-item" key={i.id}>
                  <img src={i.product.imageUrl} alt={i.product.name} />
                  <div className="cart-desc">
                    <Link to={`/products/${i.product.id}`}><b>{i.product.name}</b></Link>
                    <small className="muted">
                      {i.product.brand || i.product.category?.name}
                      {i.selectedSize ? ` · Size: ${i.selectedSize}` : ''}
                    </small>
                    <span>₹{Number(i.product.price).toLocaleString('en-IN')}</span>
                    <div className="qty">
                      <button onClick={() => quantity(i.product.id, i.quantity - 1)} disabled={i.quantity <= 1}>−</button>
                      <span>{i.quantity}</span>
                      <button onClick={() => quantity(i.product.id, i.quantity + 1)}>+</button>
                      <button className="link-btn" onClick={() => remove(i.product.id)}>Remove</button>
                    </div>
                  </div>
                </div>
              ))}
            </div>

            <div className="panel checkout-block">
              <div className="order-top">
                <h3>Delivery Address &amp; SMS Contact</h3>
                <Link to="/profile" className="link-accent">Manage addresses</Link>
              </div>
              {addresses.length > 0 && (
                <div className="address-picker">
                  {addresses.map(a => (
                    <label
                      key={a.id}
                      className={`address-option ${selectedAddressId === String(a.id) ? 'selected' : ''}`}
                    >
                      <input
                        type="radio"
                        name="addr"
                        checked={selectedAddressId === String(a.id)}
                        onChange={() => handleSelectAddress(String(a.id))}
                      />
                      <div>
                        <strong>{a.label} · {a.fullName}</strong> ({a.phone})
                        <small className="muted">
                          {a.street}, {a.city}, {a.state} - {a.postalCode}
                        </small>
                      </div>
                    </label>
                  ))}
                  <label className={`address-option ${selectedAddressId === 'custom' ? 'selected' : ''}`}>
                    <input
                      type="radio"
                      name="addr"
                      checked={selectedAddressId === 'custom'}
                      onChange={() => handleSelectAddress('custom')}
                    />
                    <div><strong>Use a different address</strong></div>
                  </label>
                </div>
              )}

              {(selectedAddressId === 'custom' || addresses.length === 0) && (
                <label>
                  Shipping address
                  <textarea
                    value={customAddress}
                    onChange={e => setCustomAddress(e.target.value)}
                    placeholder="Full name, house/street, city, state, PIN code"
                    required
                  />
                </label>
              )}

              <label>
                Mobile number for SMS &amp; delivery updates
                <input
                  type="tel"
                  required
                  value={customerPhone}
                  onChange={e => setCustomerPhone(e.target.value)}
                  placeholder="+91 98765 43210"
                />
              </label>
            </div>
          </div>

          <aside className="summary">
            <h3>Order summary</h3>

            <div className="coupon-box">
              <label>Apply Coupon Code</label>
              <div className="coupon-input-row">
                <input
                  placeholder="Enter code (e.g. WELCOME10)"
                  value={couponInput}
                  onChange={e => setCouponInput(e.target.value.toUpperCase())}
                />
                {appliedCoupon ? (
                  <button
                    type="button"
                    className="btn btn-outline small"
                    onClick={() => { setAppliedCoupon(null); setCouponInput('') }}
                  >
                    Remove
                  </button>
                ) : (
                  <button type="button" className="btn small" onClick={() => applyCoupon()}>
                    Apply
                  </button>
                )}
              </div>
              {couponError && <small className="error">{couponError}</small>}
              {appliedCoupon && (
                <small className="in-stock">
                  ✓ {appliedCoupon.code} applied (−₹{discount.toLocaleString('en-IN')})
                </small>
              )}
              {coupons.length > 0 && (
                <div className="available-coupons">
                  <small className="muted">Available offers (click to apply):</small>
                  <div className="mini-coupons">
                    {coupons.map(c => (
                      <button
                        key={c.id}
                        type="button"
                        className="mini-coupon-btn"
                        onClick={() => applyCoupon(c.code)}
                        title={c.description}
                      >
                        {c.code}
                      </button>
                    ))}
                  </div>
                </div>
              )}
            </div>

            <div className="payment-box">
              <label>Payment Method</label>
              <div className="payment-options">
                {[
                  ['UPI', 'UPI (GPay/PhonePe/Paytm)'],
                  ['CARD', 'Credit / Debit Card'],
                  ['NETBANKING', 'Net Banking'],
                  ['COD', 'Cash on Delivery'],
                ].map(([val, label]) => (
                  <button
                    key={val}
                    type="button"
                    className={`chip ${paymentMethod === val ? 'active' : ''}`}
                    onClick={() => setPaymentMethod(val)}
                  >
                    {label}
                  </button>
                ))}
              </div>

              {paymentMethod === 'UPI' && (
                <div className="payment-detail-box">
                  <small className="muted">Select UPI App</small>
                  <div className="upi-apps">
                    {UPI_APPS.map(app => (
                      <button
                        key={app}
                        type="button"
                        className={`mini-coupon-btn ${upiApp === app ? 'upi-selected' : ''}`}
                        onClick={() => setUpiApp(app)}
                      >
                        {app}
                      </button>
                    ))}
                  </div>
                  <label>
                    Enter UPI ID
                    <input
                      placeholder="yourname@okaxis or 9876543210@ybl"
                      value={upiId}
                      onChange={e => setUpiId(e.target.value)}
                    />
                  </label>
                  <small className="in-stock">
                    Instant UPI verification · Order confirms &amp; saves to DB immediately
                  </small>
                </div>
              )}

              {paymentMethod === 'CARD' && (
                <div className="payment-detail-box">
                  <label>
                    Card Number (Demo)
                    <input
                      placeholder="4111 1111 1111 4242"
                      value={cardNumber}
                      onChange={e => setCardNumber(e.target.value)}
                    />
                  </label>
                  <label>
                    Expiry (MM/YY)
                    <input
                      placeholder="12/28"
                      value={cardExpiry}
                      onChange={e => setCardExpiry(e.target.value)}
                    />
                  </label>
                </div>
              )}

              {paymentMethod === 'NETBANKING' && (
                <div className="payment-detail-box">
                  <label>
                    Select Bank
                    <select value={netBank} onChange={e => setNetBank(e.target.value)}>
                      {BANKS.map(b => <option key={b} value={b}>{b}</option>)}
                    </select>
                  </label>
                </div>
              )}

              {paymentMethod === 'COD' && (
                <div className="payment-detail-box">
                  <small className="muted">
                    Pay with cash or UPI upon delivery. Order awaits store confirmation.
                  </small>
                </div>
              )}
            </div>

            <div className="summary-lines">
              <p><span>Subtotal</span><b>₹{subtotal.toLocaleString('en-IN')}</b></p>
              {discount > 0 && (
                <p className="discount-line">
                  <span>Coupon Discount</span><b>−₹{discount.toLocaleString('en-IN')}</b>
                </p>
              )}
              <p>
                <span>Delivery</span>
                <b>{shippingFee === 0 ? 'FREE' : `₹${shippingFee}`}</b>
              </p>
              {shippingFee > 0 && (
                <small className="muted">Add ₹{(999 - afterDiscount).toLocaleString('en-IN')} more for FREE delivery</small>
              )}
              <hr className="divider" />
              <p className="total-line">
                <span>Total</span><b>₹{total.toLocaleString('en-IN')}</b>
              </p>
            </div>

            <button className="btn full" disabled={!canPlace} onClick={checkout}>
              {placing
                ? 'Processing payment...'
                : paymentMethod === 'COD'
                  ? `Place COD order · ₹${total.toLocaleString('en-IN')}`
                  : `Pay via ${paymentMethod} & Confirm · ₹${total.toLocaleString('en-IN')}`}
            </button>
            <small>SMS &amp; Email confirmation will be sent immediately upon confirmation.</small>
          </aside>
        </div>
      )}
    </section>
  )
}
