import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import api from '../services/api'
import { useAuth } from '../context/AuthContext'
import { useShop } from '../context/ShopContext'

export default function ProductDetails({ addToCart }) {
  const { id } = useParams()
  const { user } = useAuth()
  const { wishlistIds, toggleWishlist, showToast } = useShop()
  const [p, setP] = useState(null)
  const [reviews, setReviews] = useState([])
  const [selectedSize, setSelectedSize] = useState('')
  const [qty, setQty] = useState(1)
  const [rating, setRating] = useState(5)
  const [comment, setComment] = useState('')
  const [err, setErr] = useState('')

  useEffect(() => {
    api.get(`/products/${id}`)
      .then(r => {
        setP(r.data)
        if (r.data.sizes) {
          setSelectedSize(r.data.sizes.split(',')[0].trim())
        } else {
          setSelectedSize('')
        }
      })
      .catch(() => setErr('Product not found'))
    api.get(`/products/${id}/reviews`)
      .then(r => setReviews(r.data || []))
      .catch(() => {})
  }, [id])

  async function submitReview(e) {
    e.preventDefault()
    try {
      const r = await api.post(`/products/${id}/reviews`, { rating: Number(rating), comment })
      setReviews(prev => [r.data, ...prev])
      setComment('')
      const updated = await api.get(`/products/${id}`)
      setP(updated.data)
      showToast('Review submitted!')
    } catch (e2) {
      showToast(e2.response?.data?.message || 'Could not post review', 'error')
    }
  }

  if (err) return <p className="section error">{err}</p>
  if (!p) return <p className="section">Loading...</p>

  const sizes = p.sizes ? p.sizes.split(',').map(s => s.trim()).filter(Boolean) : []
  const mrp = p.mrp ? Number(p.mrp) : null
  const price = Number(p.price)
  const discountPct = mrp && mrp > price ? Math.round(((mrp - price) / mrp) * 100) : 0
  const isWishlisted = wishlistIds.has(p.id)

  return (
    <section className="section">
      <div className="detail">
        <div className="detail-media">
          <img src={p.imageUrl} alt={p.name} />
        </div>
        <div className="detail-info">
          <p className="eyebrow">
            {p.category?.name} {p.brand ? `· ${p.brand}` : ''}
          </p>
          <h1>{p.name}</h1>
          <div className="detail-rating">
            <span className="rating-pill">★ {Number(p.rating || 4.5).toFixed(1)}</span>
            <span className="muted">{p.reviewCount || reviews.length} reviews</span>
            <span className={p.stock > 0 ? 'in-stock' : 'out-stock'}>
              {p.stock > 0 ? `${p.stock} in stock` : 'Out of stock'}
            </span>
          </div>

          <div className="detail-price-row">
            <h2>₹{price.toLocaleString('en-IN')}</h2>
            {mrp && mrp > price && (
              <>
                <s className="mrp">₹{mrp.toLocaleString('en-IN')}</s>
                <span className="save-tag">{discountPct}% OFF</span>
              </>
            )}
          </div>

          <p className="detail-desc">{p.description}</p>

          {sizes.length > 0 && (
            <div className="size-picker">
              <span>Select Size</span>
              <div className="size-options">
                {sizes.map(s => (
                  <button
                    key={s}
                    type="button"
                    className={`size-btn ${selectedSize === s ? 'active' : ''}`}
                    onClick={() => setSelectedSize(s)}
                  >
                    {s}
                  </button>
                ))}
              </div>
            </div>
          )}

          <div className="detail-actions">
            <div className="qty">
              <button type="button" onClick={() => setQty(q => Math.max(1, q - 1))}>−</button>
              <span>{qty}</span>
              <button type="button" onClick={() => setQty(q => Math.min(p.stock || 1, q + 1))}>+</button>
            </div>
            <button
              className="btn"
              disabled={!p.stock}
              onClick={() => addToCart(p, qty, selectedSize || null)}
            >
              Add to Cart
            </button>
            <button
              type="button"
              className={`btn btn-outline ${isWishlisted ? 'wishlisted-btn' : ''}`}
              onClick={() => toggleWishlist(p)}
            >
              {isWishlisted ? '♥ Wishlisted' : '♡ Save to Wishlist'}
            </button>
          </div>
        </div>
      </div>

      <div className="reviews-section">
        <h3>Customer Reviews ({reviews.length})</h3>
        <div className="reviews-grid">
          <div className="panel">
            <h4>Write a review</h4>
            {user ? (
              <form onSubmit={submitReview} className="review-form">
                <label>
                  Rating
                  <select value={rating} onChange={e => setRating(e.target.value)}>
                    <option value={5}>★★★★★ (5 - Excellent)</option>
                    <option value={4}>★★★★☆ (4 - Good)</option>
                    <option value={3}>★★★☆☆ (3 - Average)</option>
                    <option value={2}>★★☆☆☆ (2 - Fair)</option>
                    <option value={1}>★☆☆☆☆ (1 - Poor)</option>
                  </select>
                </label>
                <label>
                  Your feedback
                  <textarea
                    required
                    value={comment}
                    onChange={e => setComment(e.target.value)}
                    placeholder="Share how this product fits, performs, or looks..."
                  />
                </label>
                <button className="btn small" type="submit">Post Review</button>
              </form>
            ) : (
              <p className="muted">
                Please <Link to="/login">login</Link> to write a product review.
              </p>
            )}
          </div>

          <div className="reviews-list">
            {reviews.length === 0 ? (
              <div className="panel muted">No reviews yet. Be the first to review this product!</div>
            ) : (
              reviews.map(rv => (
                <article className="panel review-card" key={rv.id}>
                  <div className="order-top">
                    <strong>{rv.user?.name || 'Customer'}</strong>
                    <span className="rating-pill">{'★'.repeat(rv.rating)}</span>
                  </div>
                  <p>{rv.comment}</p>
                  <small className="muted">{new Date(rv.createdAt).toLocaleDateString()}</small>
                </article>
              ))
            )}
          </div>
        </div>
      </div>
    </section>
  )
}
