import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../services/api'
import { useShop } from '../context/ShopContext'

export default function Wishlist() {
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const { refreshCounts, showToast } = useShop()

  async function load() {
    setLoading(true)
    try {
      const r = await api.get('/wishlist')
      setItems(r.data || [])
    } catch {
      setItems([])
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function moveToCart(productId, name) {
    try {
      await api.post(`/wishlist/${productId}/move-to-cart`)
      await refreshCounts()
      await load()
      showToast(`Moved "${name}" to cart`)
    } catch (e) {
      showToast(e.response?.data?.message || 'Could not move item to cart', 'error')
    }
  }

  async function remove(productId, name) {
    try {
      await api.delete(`/wishlist/${productId}`)
      await refreshCounts()
      await load()
      showToast(`Removed "${name}" from wishlist`)
    } catch {
      showToast('Could not remove item', 'error')
    }
  }

  return (
    <section className="section">
      <div className="section-heading">
        <div>
          <p className="eyebrow">SAVED FOR LATER</p>
          <h2>My Wishlist</h2>
        </div>
        <Link to="/products" className="btn btn-outline small">Browse more →</Link>
      </div>

      {loading ? (
        <p className="muted">Loading wishlist...</p>
      ) : !items.length ? (
        <div className="panel empty-box">
          <p className="empty">Your wishlist is empty. Tap the ♥ icon on any product to save it here.</p>
          <Link className="btn" to="/products">Discover products</Link>
        </div>
      ) : (
        <div className="product-grid">
          {items.map(({ id, product }) => (
            <article className="product-card" key={id}>
              <div className="product-media">
                <Link to={`/products/${product.id}`}>
                  <img
                    src={product.imageUrl || 'https://placehold.co/600x400?text=ShopKart'}
                    alt={product.name}
                  />
                </Link>
              </div>
              <div className="product-info">
                <small>{product.category?.name || 'ShopKart'}</small>
                <Link className="product-name" to={`/products/${product.id}`}>
                  {product.name}
                </Link>
                <div className="price-row">
                  <strong>₹{Number(product.price).toLocaleString('en-IN')}</strong>
                  <span className={product.stock > 0 ? 'in-stock' : 'out-stock'}>
                    {product.stock > 0 ? 'In stock' : 'Out of stock'}
                  </span>
                </div>
                <div className="wishlist-actions">
                  <button
                    className="btn small full"
                    disabled={!product.stock}
                    onClick={() => moveToCart(product.id, product.name)}
                  >
                    Move to Cart
                  </button>
                  <button
                    className="btn btn-danger small"
                    onClick={() => remove(product.id, product.name)}
                  >
                    Remove
                  </button>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  )
}
