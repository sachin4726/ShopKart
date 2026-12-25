import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../services/api'
import ProductCard from '../components/ProductCard'
import { useShop } from '../context/ShopContext'

export default function Home({ addToCart }) {
  const [products, setProducts] = useState([])
  const [categories, setCategories] = useState([])
  const [coupons, setCoupons] = useState([])
  const { showToast } = useShop()

  useEffect(() => {
    api.get('/products', { params: { featured: true } })
      .then(r => {
        if (r.data?.length) setProducts(r.data.slice(0, 8))
        else api.get('/products').then(all => setProducts(all.data.slice(0, 8)))
      })
      .catch(() => {})
    api.get('/categories').then(r => setCategories(r.data || [])).catch(() => {})
    api.get('/coupons/active').then(r => setCoupons(r.data || [])).catch(() => {})
  }, [])

  function copyCoupon(code) {
    navigator.clipboard?.writeText(code)
    showToast(`Copied coupon code: ${code}`)
  }

  return (
    <>
      <section className="hero">
        <div>
          <p className="eyebrow">YOUR EVERYDAY MARKETPLACE</p>
          <h1>
            Find what you love.<br />
            <em>Love what you find.</em>
          </h1>
          <p className="hero-copy">
            Shop curated Men&apos;s Wear, Women&apos;s Wear, Electronics, Footwear, Home &amp; Living and more — with instant coupon savings and live order tracking.
          </p>
          <div className="hero-actions">
            <Link className="btn" to="/products">Explore products →</Link>
            <Link className="btn btn-outline hero-btn-secondary" to="/track">Track an order</Link>
          </div>
        </div>
        <div className="hero-art">
          <div className="hero-circle">SHOP<br />SMARTER</div>
          <span className="float-tag">Free delivery above ₹999</span>
        </div>
      </section>

      {coupons.length > 0 && (
        <section className="coupon-strip">
          <div className="coupon-strip-inner">
            <span className="coupon-label">🏷️ ACTIVE OFFERS</span>
            <div className="coupon-pills">
              {coupons.map(c => (
                <button
                  key={c.id}
                  type="button"
                  className="coupon-pill"
                  onClick={() => copyCoupon(c.code)}
                  title="Click to copy coupon code"
                >
                  <strong>{c.code}</strong>
                  <span>{c.description}</span>
                </button>
              ))}
            </div>
          </div>
        </section>
      )}

      {categories.length > 0 && (
        <section className="section">
          <div className="section-heading">
            <div>
              <p className="eyebrow">BROWSE DEPARTMENTS</p>
              <h2>Shop by category</h2>
            </div>
            <Link to="/products">All categories →</Link>
          </div>
          <div className="category-grid">
            {categories.map(cat => (
              <Link
                key={cat.id}
                to={`/products?categoryId=${cat.id}`}
                className="category-card"
              >
                <img
                  src={cat.imageUrl || 'https://images.unsplash.com/photo-1441986300917-64674bd600d8?auto=format&fit=crop&w=600&q=80'}
                  alt={cat.name}
                />
                <div className="category-overlay">
                  <strong>{cat.name}</strong>
                  <span>{cat.description}</span>
                </div>
              </Link>
            ))}
          </div>
        </section>
      )}

      <section className="section section-tight">
        <div className="section-heading">
          <div>
            <p className="eyebrow">CURATED FOR YOU</p>
            <h2>Trending &amp; popular</h2>
          </div>
          <Link to="/products">View all →</Link>
        </div>
        <div className="product-grid">
          {products.map(p => (
            <ProductCard key={p.id} product={p} onAdd={addToCart} />
          ))}
        </div>
      </section>

      <section className="benefits">
        <div>🚚 <b>Free delivery ₹999+</b><span>Fast dispatch &amp; real-time tracking</span></div>
        <div>🎟️ <b>Instant coupon codes</b><span>Extra savings at checkout</span></div>
        <div>🔒 <b>Secure account</b><span>Saved addresses &amp; wishlist sync</span></div>
      </section>
    </>
  )
}
