import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import api from '../services/api'
import { useAuth } from './AuthContext'

const ShopContext = createContext(null)

export function ShopProvider({ children }) {
  const { user } = useAuth()
  const [cartCount, setCartCount] = useState(0)
  const [wishlistIds, setWishlistIds] = useState(new Set())
  const [toast, setToast] = useState(null)

  const showToast = useCallback((message, type = 'success') => {
    setToast({ message, type, id: Date.now() })
    setTimeout(() => {
      setToast(curr => (curr && curr.message === message ? null : curr))
    }, 3000)
  }, [])

  const refreshCounts = useCallback(async () => {
    if (!user) {
      setCartCount(0)
      setWishlistIds(new Set())
      return
    }
    try {
      const [cartRes, wishRes] = await Promise.all([
        api.get('/cart'),
        api.get('/wishlist'),
      ])
      const totalItems = (cartRes.data || []).reduce((sum, item) => sum + (item.quantity || 1), 0)
      setCartCount(totalItems)
      setWishlistIds(new Set((wishRes.data || []).map(w => w.product?.id).filter(Boolean)))
    } catch {
      // Ignore transient errors on initial load
    }
  }, [user])

  useEffect(() => {
    refreshCounts()
  }, [refreshCounts])

  async function addToCart(product, quantity = 1, selectedSize = null) {
    if (!user) {
      showToast('Please login to add products to your cart.', 'error')
      return false
    }
    try {
      const defaultSize = selectedSize || (product.sizes ? product.sizes.split(',')[0].trim() : null)
      await api.post('/cart/items', { productId: product.id, quantity, selectedSize: defaultSize })
      await refreshCounts()
      showToast(`Added "${product.name}" to cart`)
      return true
    } catch (e) {
      showToast(e.response?.data?.message || 'Could not add to cart', 'error')
      return false
    }
  }

  async function toggleWishlist(product) {
    if (!user) {
      showToast('Please login to save items to your wishlist.', 'error')
      return false
    }
    try {
      if (wishlistIds.has(product.id)) {
        await api.delete(`/wishlist/${product.id}`)
        setWishlistIds(prev => {
          const next = new Set(prev)
          next.delete(product.id)
          return next
        })
        showToast(`Removed "${product.name}" from wishlist`)
      } else {
        await api.post(`/wishlist/${product.id}`)
        setWishlistIds(prev => new Set(prev).add(product.id))
        showToast(`Saved "${product.name}" to wishlist`)
      }
      return true
    } catch (e) {
      showToast(e.response?.data?.message || 'Could not update wishlist', 'error')
      return false
    }
  }

  return (
    <ShopContext.Provider
      value={{
        cartCount,
        wishlistIds,
        wishlistCount: wishlistIds.size,
        refreshCounts,
        addToCart,
        toggleWishlist,
        toast,
        showToast,
      }}
    >
      {children}
      {toast && (
        <div className={`toast toast-${toast.type}`} role="status">
          <span>{toast.type === 'error' ? '⚠' : '✓'}</span>
          <span>{toast.message}</span>
        </div>
      )}
    </ShopContext.Provider>
  )
}

export const useShop = () => useContext(ShopContext)
