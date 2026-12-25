import { Link } from 'react-router-dom'
import { useShop } from '../context/ShopContext'

export default function ProductCard({ product, onAdd }) {
  const { wishlistIds, toggleWishlist, addToCart } = useShop()
  const isWishlisted = wishlistIds.has(product.id)
  const mrp = product.mrp ? Number(product.mrp) : null
  const price = Number(product.price)
  const discountPct = mrp && mrp > price ? Math.round(((mrp - price) / mrp) * 100) : 0
  const handleAdd = onAdd || addToCart

  return (
    <article className="product-card">
      <div className="product-media">
        <Link to={`/products/${product.id}`}>
          <img
            src={product.imageUrl || 'https://placehold.co/600x400?text=ShopKart'}
            alt={product.name}
          />
        </Link>
        {discountPct > 0 && <span className="discount-badge">{discountPct}% OFF</span>}
        <button
          type="button"
          className={`wish-btn ${isWishlisted ? 'active' : ''}`}
          title={isWishlisted ? 'Remove from wishlist' : 'Add to wishlist'}
          onClick={() => toggleWishlist(product)}
        >
          {isWishlisted ? '♥' : '♡'}
        </button>
      </div>
      <div className="product-info">
        <div className="product-meta">
          <small>{product.category?.name || 'ShopKart'}</small>
          {product.rating > 0 && (
            <span className="rating-pill">★ {Number(product.rating).toFixed(1)}</span>
          )}
        </div>
        <Link className="product-name" to={`/products/${product.id}`}>
          {product.name}
        </Link>
        {product.brand && <div className="product-brand">{product.brand}</div>}
        <div className="price-row">
          <div className="price-stack">
            <strong>₹{price.toLocaleString('en-IN')}</strong>
            {mrp && mrp > price && (
              <s className="mrp">₹{mrp.toLocaleString('en-IN')}</s>
            )}
          </div>
          <span className={product.stock > 0 ? 'in-stock' : 'out-stock'}>
            {product.stock > 0 ? 'In stock' : 'Out of stock'}
          </span>
        </div>
        <button
          className="btn full"
          disabled={!product.stock}
          onClick={() => handleAdd(product)}
        >
          {product.stock > 0 ? 'Add to cart' : 'Unavailable'}
        </button>
      </div>
    </article>
  )
}
