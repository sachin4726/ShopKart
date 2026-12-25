import { useEffect, useState } from 'react'
import api from '../services/api'
import { useShop } from '../context/ShopContext'

const BLANK_PRODUCT = {
  name: '',
  description: '',
  brand: '',
  price: '',
  mrp: '',
  sizes: '',
  imageUrl: '',
  stock: 10,
  categoryId: '',
  featured: false,
}

const BLANK_COUPON = {
  code: '',
  description: '',
  discountType: 'PERCENT',
  discountValue: '',
  minOrderAmount: '',
  maxDiscountAmount: '',
  expiryDate: '',
  usageLimit: '',
}

const ORDER_STATUSES = [
  'PLACED',
  'CONFIRMED',
  'PROCESSING',
  'PACKED',
  'SHIPPED',
  'OUT_FOR_DELIVERY',
  'DELIVERED',
  'CANCELLED',
]

export default function Admin() {
  const { showToast } = useShop()
  const [tab, setTab] = useState('products')
  const [stats, setStats] = useState(null)
  const [products, setProducts] = useState([])
  const [categories, setCategories] = useState([])
  const [orders, setOrders] = useState([])
  const [coupons, setCoupons] = useState([])

  const [pForm, setPForm] = useState(BLANK_PRODUCT)
  const [editingProductId, setEditingProductId] = useState(null)

  const [catForm, setCatForm] = useState({ name: '', description: '', imageUrl: '' })
  const [cpForm, setCpForm] = useState(BLANK_COUPON)
  const [trackingNotes, setTrackingNotes] = useState({})
  const [message, setMessage] = useState('')

  async function load() {
    try {
      const [s, p, c, o, cp] = await Promise.all([
        api.get('/admin/dashboard'),
        api.get('/admin/products'),
        api.get('/categories'),
        api.get('/admin/orders'),
        api.get('/admin/coupons'),
      ])
      setStats(s.data)
      setProducts(p.data || [])
      setCategories(c.data || [])
      setOrders(o.data || [])
      setCoupons(cp.data || [])
      setMessage('')
    } catch {
      setMessage('Admin access required. Please sign in as the seeded administrator.')
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function saveProduct(e) {
    e.preventDefault()
    try {
      const payload = {
        ...pForm,
        price: Number(pForm.price),
        mrp: pForm.mrp ? Number(pForm.mrp) : null,
        stock: Number(pForm.stock),
        categoryId: pForm.categoryId ? Number(pForm.categoryId) : null,
      }
      if (editingProductId) {
        await api.put(`/admin/products/${editingProductId}`, payload)
        showToast('Product updated')
      } else {
        await api.post('/admin/products', payload)
        showToast('Product created')
      }
      setPForm(BLANK_PRODUCT)
      setEditingProductId(null)
      load()
    } catch (err) {
      showToast(err.response?.data?.message || 'Could not save product', 'error')
    }
  }

  function editProduct(p) {
    setEditingProductId(p.id)
    setPForm({
      name: p.name || '',
      description: p.description || '',
      brand: p.brand || '',
      price: p.price || '',
      mrp: p.mrp || '',
      sizes: p.sizes || '',
      imageUrl: p.imageUrl || '',
      stock: p.stock ?? 0,
      categoryId: p.category?.id ? String(p.category.id) : '',
      featured: Boolean(p.featured),
    })
  }

  async function toggleProduct(p) {
    if (p.active) {
      if (!confirm(`Deactivate "${p.name}"?`)) return
      await api.delete(`/admin/products/${p.id}`)
      showToast('Product deactivated')
    } else {
      await api.patch(`/admin/products/${p.id}/restore`)
      showToast('Product restored')
    }
    load()
  }

  async function saveCategory(e) {
    e.preventDefault()
    try {
      await api.post('/categories', catForm)
      setCatForm({ name: '', description: '', imageUrl: '' })
      showToast('Category created')
      load()
    } catch (err) {
      showToast(err.response?.data?.message || 'Could not create category', 'error')
    }
  }

  async function saveCoupon(e) {
    e.preventDefault()
    try {
      await api.post('/admin/coupons', {
        code: cpForm.code,
        description: cpForm.description,
        discountType: cpForm.discountType,
        discountValue: Number(cpForm.discountValue),
        minOrderAmount: cpForm.minOrderAmount ? Number(cpForm.minOrderAmount) : 0,
        maxDiscountAmount: cpForm.maxDiscountAmount ? Number(cpForm.maxDiscountAmount) : null,
        expiryDate: cpForm.expiryDate || null,
        usageLimit: cpForm.usageLimit ? Number(cpForm.usageLimit) : null,
        active: true,
      })
      setCpForm(BLANK_COUPON)
      showToast('Coupon created')
      load()
    } catch (err) {
      showToast(err.response?.data?.message || 'Could not create coupon', 'error')
    }
  }

  async function toggleCoupon(id) {
    await api.patch(`/admin/coupons/${id}/toggle`)
    showToast('Coupon status updated')
    load()
  }

  async function deleteCoupon(id) {
    if (!confirm('Delete this coupon?')) return
    await api.delete(`/admin/coupons/${id}`)
    showToast('Coupon deleted')
    load()
  }

  async function updateOrderStatus(id, status) {
    const extra = trackingNotes[id] || {}
    await api.patch(`/admin/orders/${id}/status`, {
      status,
      note: extra.note || null,
      location: extra.location || null,
    })
    showToast(`Order #${id} updated to ${status}`)
    load()
  }

  return (
    <section className="section">
      <p className="eyebrow">STORE CONTROL</p>
      <h2>Admin dashboard</h2>
      {message && <p className="notice">{message}</p>}

      {stats && (
        <div className="stats stats-six">
          {Object.entries(stats).map(([k, v]) => (
            <div className="stat" key={k}>
              <span>{k}</span>
              <b>{typeof v === 'number' && k === 'revenue' ? `₹${v.toLocaleString('en-IN')}` : v}</b>
            </div>
          ))}
        </div>
      )}

      <div className="tabs">
        <button className={`chip ${tab === 'products' ? 'active' : ''}`} onClick={() => setTab('products')}>
          Products ({products.length})
        </button>
        <button className={`chip ${tab === 'categories' ? 'active' : ''}`} onClick={() => setTab('categories')}>
          Categories ({categories.length})
        </button>
        <button className={`chip ${tab === 'orders' ? 'active' : ''}`} onClick={() => setTab('orders')}>
          Orders ({orders.length})
        </button>
        <button className={`chip ${tab === 'coupons' ? 'active' : ''}`} onClick={() => setTab('coupons')}>
          Coupons ({coupons.length})
        </button>
      </div>

      {tab === 'products' && (
        <div className="admin-grid">
          <form className="panel" onSubmit={saveProduct}>
            <h3>{editingProductId ? 'Edit Product' : 'Add Product'}</h3>
            <label>
              Product Name
              <input required value={pForm.name} onChange={e => setPForm({ ...pForm, name: e.target.value })} />
            </label>
            <label>
              Brand
              <input value={pForm.brand} onChange={e => setPForm({ ...pForm, brand: e.target.value })} placeholder="e.g. UrbanThread" />
            </label>
            <label>
              Category
              <select value={pForm.categoryId} onChange={e => setPForm({ ...pForm, categoryId: e.target.value })}>
                <option value="">Select category</option>
                {categories.map(c => (
                  <option key={c.id} value={c.id}>{c.name}</option>
                ))}
              </select>
            </label>
            <div className="two-col">
              <label>
                Selling Price (₹)
                <input required type="number" step="0.01" value={pForm.price} onChange={e => setPForm({ ...pForm, price: e.target.value })} />
              </label>
              <label>
                MRP (₹ optional)
                <input type="number" step="0.01" value={pForm.mrp} onChange={e => setPForm({ ...pForm, mrp: e.target.value })} />
              </label>
              <label>
                Stock
                <input required type="number" value={pForm.stock} onChange={e => setPForm({ ...pForm, stock: e.target.value })} />
              </label>
              <label>
                Sizes (optional)
                <input value={pForm.sizes} onChange={e => setPForm({ ...pForm, sizes: e.target.value })} placeholder="S,M,L,XL" />
              </label>
            </div>
            <label>
              Image URL
              <input value={pForm.imageUrl} onChange={e => setPForm({ ...pForm, imageUrl: e.target.value })} />
            </label>
            <label>
              Description
              <textarea value={pForm.description} onChange={e => setPForm({ ...pForm, description: e.target.value })} />
            </label>
            <label className="checkbox-row">
              <input type="checkbox" checked={pForm.featured} onChange={e => setPForm({ ...pForm, featured: e.target.checked })} />
              Show in Trending / Featured on Home
            </label>
            <div className="row-actions">
              <button className="btn" type="submit">{editingProductId ? 'Update Product' : 'Create Product'}</button>
              {editingProductId && (
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={() => { setEditingProductId(null); setPForm(BLANK_PRODUCT) }}
                >
                  Cancel
                </button>
              )}
            </div>
          </form>

          <div className="panel">
            <h3>Catalog ({products.length})</h3>
            <div className="admin-scroll">
              {products.map(p => (
                <div className="admin-row" key={p.id}>
                  <span>
                    <b>{p.name}</b> {!p.active && <span className="status status-cancelled">INACTIVE</span>}
                    <small>
                      {p.category?.name || 'Uncategorized'} · ₹{p.price} · stock {p.stock}
                    </small>
                  </span>
                  <div className="row-actions">
                    <button className="btn btn-outline small" onClick={() => editProduct(p)}>Edit</button>
                    <button
                      className={`btn small ${p.active ? 'btn-danger' : 'btn-outline'}`}
                      onClick={() => toggleProduct(p)}
                    >
                      {p.active ? 'Deactivate' : 'Restore'}
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {tab === 'categories' && (
        <div className="admin-grid">
          <form className="panel" onSubmit={saveCategory}>
            <h3>Add Category</h3>
            <label>
              Category Name
              <input required value={catForm.name} onChange={e => setCatForm({ ...catForm, name: e.target.value })} />
            </label>
            <label>
              Description
              <input value={catForm.description} onChange={e => setCatForm({ ...catForm, description: e.target.value })} />
            </label>
            <label>
              Cover Image URL
              <input value={catForm.imageUrl} onChange={e => setCatForm({ ...catForm, imageUrl: e.target.value })} />
            </label>
            <button className="btn full" type="submit">Create Category</button>
          </form>

          <div className="panel">
            <h3>All Categories</h3>
            {categories.map(c => (
              <div className="admin-row" key={c.id}>
                <span>
                  <b>{c.name}</b>
                  <small>{c.description}</small>
                </span>
                <span className="muted">ID #{c.id}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      {tab === 'orders' && (
        <div className="panel">
          <h3>Manage Orders &amp; Tracking</h3>
          {orders.map(o => (
            <div className="admin-order-row" key={o.id}>
              <div>
                <b>Order #{o.id}</b> · {o.trackingNumber} · {o.user?.name || o.user?.email}
                <small>
                  ₹{Number(o.total).toLocaleString('en-IN')} · {o.paymentMethod || 'CARD'} ({o.paymentStatus})
                  {o.couponCode ? ` · Coupon: ${o.couponCode}` : ''}
                </small>
                <small>📍 {o.shippingAddress}</small>
              </div>
              <div className="admin-order-controls">
                <input
                  placeholder="Location (e.g. Mumbai Hub)"
                  value={trackingNotes[o.id]?.location || ''}
                  onChange={e => setTrackingNotes({
                    ...trackingNotes,
                    [o.id]: { ...trackingNotes[o.id], location: e.target.value },
                  })}
                />
                <input
                  placeholder="Tracking note (optional)"
                  value={trackingNotes[o.id]?.note || ''}
                  onChange={e => setTrackingNotes({
                    ...trackingNotes,
                    [o.id]: { ...trackingNotes[o.id], note: e.target.value },
                  })}
                />
                <select value={o.status} onChange={e => updateOrderStatus(o.id, e.target.value)}>
                  {ORDER_STATUSES.map(s => <option key={s} value={s}>{s}</option>)}
                </select>
              </div>
            </div>
          ))}
        </div>
      )}

      {tab === 'coupons' && (
        <div className="admin-grid">
          <form className="panel" onSubmit={saveCoupon}>
            <h3>Create Coupon</h3>
            <label>
              Coupon Code
              <input required value={cpForm.code} onChange={e => setCpForm({ ...cpForm, code: e.target.value.toUpperCase() })} placeholder="SAVE15" />
            </label>
            <label>
              Description
              <input value={cpForm.description} onChange={e => setCpForm({ ...cpForm, description: e.target.value })} placeholder="15% off on orders above ₹999" />
            </label>
            <div className="two-col">
              <label>
                Discount Type
                <select value={cpForm.discountType} onChange={e => setCpForm({ ...cpForm, discountType: e.target.value })}>
                  <option value="PERCENT">Percentage (%)</option>
                  <option value="FLAT">Flat Amount (₹)</option>
                </select>
              </label>
              <label>
                Discount Value
                <input required type="number" step="0.01" value={cpForm.discountValue} onChange={e => setCpForm({ ...cpForm, discountValue: e.target.value })} />
              </label>
              <label>
                Min Order (₹)
                <input type="number" step="0.01" value={cpForm.minOrderAmount} onChange={e => setCpForm({ ...cpForm, minOrderAmount: e.target.value })} />
              </label>
              <label>
                Max Discount Cap (₹)
                <input type="number" step="0.01" value={cpForm.maxDiscountAmount} onChange={e => setCpForm({ ...cpForm, maxDiscountAmount: e.target.value })} />
              </label>
              <label>
                Expiry Date
                <input type="date" value={cpForm.expiryDate} onChange={e => setCpForm({ ...cpForm, expiryDate: e.target.value })} />
              </label>
              <label>
                Usage Limit
                <input type="number" value={cpForm.usageLimit} onChange={e => setCpForm({ ...cpForm, usageLimit: e.target.value })} />
              </label>
            </div>
            <button className="btn full" type="submit">Create Coupon</button>
          </form>

          <div className="panel">
            <h3>Active &amp; Past Coupons</h3>
            {coupons.map(c => (
              <div className="admin-row" key={c.id}>
                <span>
                  <b>{c.code}</b> {!c.active && <span className="status status-cancelled">PAUSED</span>}
                  <small>
                    {c.description} · Used {c.usedCount}{c.usageLimit ? `/${c.usageLimit}` : ''}
                  </small>
                </span>
                <div className="row-actions">
                  <button className="btn btn-outline small" onClick={() => toggleCoupon(c.id)}>
                    {c.active ? 'Pause' : 'Activate'}
                  </button>
                  <button className="btn btn-danger small" onClick={() => deleteCoupon(c.id)}>
                    Delete
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </section>
  )
}
