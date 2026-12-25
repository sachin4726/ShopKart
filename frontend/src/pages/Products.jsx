import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import api from '../services/api'
import ProductCard from '../components/ProductCard'

export default function Products({ addToCart }) {
  const [searchParams, setSearchParams] = useSearchParams()
  const [items, setItems] = useState([])
  const [categories, setCategories] = useState([])
  const [search, setSearch] = useState(searchParams.get('search') || '')
  const [categoryId, setCategoryId] = useState(searchParams.get('categoryId') || '')
  const [sort, setSort] = useState(searchParams.get('sort') || '')
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api.get('/categories').then(r => setCategories(r.data || [])).catch(() => {})
  }, [])

  useEffect(() => {
    const paramCat = searchParams.get('categoryId') || ''
    const paramSearch = searchParams.get('search') || ''
    setCategoryId(paramCat)
    setSearch(paramSearch)
    load({ q: paramSearch, cat: paramCat, sortVal: sort, min: minPrice, max: maxPrice })
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [searchParams])

  async function load({ q = search, cat = categoryId, sortVal = sort, min = minPrice, max = maxPrice } = {}) {
    setLoading(true)
    try {
      const params = {}
      if (q && q.trim()) params.search = q.trim()
      if (cat) params.categoryId = cat
      if (sortVal) params.sort = sortVal
      if (min !== '') params.minPrice = min
      if (max !== '') params.maxPrice = max
      const r = await api.get('/products', { params })
      setItems(r.data || [])
      setError('')
    } catch {
      setError('Unable to load products. Is the backend running?')
    } finally {
      setLoading(false)
    }
  }

  function selectCategory(id) {
    const next = new URLSearchParams(searchParams)
    if (id) next.set('categoryId', String(id))
    else next.delete('categoryId')
    setSearchParams(next)
  }

  function handleSearchSubmit(e) {
    e.preventDefault()
    load({ q: search, cat: categoryId, sortVal: sort, min: minPrice, max: maxPrice })
  }

  function clearFilters() {
    setSearch('')
    setMinPrice('')
    setMaxPrice('')
    setSort('')
    setSearchParams({})
    load({ q: '', cat: '', sortVal: '', min: '', max: '' })
  }

  const activeCatName = categories.find(c => String(c.id) === String(categoryId))?.name

  return (
    <section className="section">
      <div className="section-heading">
        <div>
          <p className="eyebrow">THE SHOP</p>
          <h2>{activeCatName || 'All products'}</h2>
        </div>
        <form className="filter-bar" onSubmit={handleSearchSubmit}>
          <input
            className="search"
            placeholder="Search products, brands..."
            value={search}
            onChange={e => setSearch(e.target.value)}
          />
          <input
            className="price-input"
            type="number"
            min="0"
            placeholder="Min ₹"
            value={minPrice}
            onChange={e => setMinPrice(e.target.value)}
          />
          <input
            className="price-input"
            type="number"
            min="0"
            placeholder="Max ₹"
            value={maxPrice}
            onChange={e => setMaxPrice(e.target.value)}
          />
          <select
            className="sort-select"
            value={sort}
            onChange={e => {
              setSort(e.target.value)
              load({ q: search, cat: categoryId, sortVal: e.target.value, min: minPrice, max: maxPrice })
            }}
          >
            <option value="">Sort: Featured</option>
            <option value="price_asc">Price: Low to High</option>
            <option value="price_desc">Price: High to Low</option>
            <option value="rating">Top Rated</option>
            <option value="newest">Newest</option>
          </select>
          <button className="btn" type="submit">Apply</button>
        </form>
      </div>

      <div className="category-chips">
        <button
          type="button"
          className={`chip ${!categoryId ? 'active' : ''}`}
          onClick={() => selectCategory('')}
        >
          All Categories
        </button>
        {categories.map(cat => (
          <button
            key={cat.id}
            type="button"
            className={`chip ${String(categoryId) === String(cat.id) ? 'active' : ''}`}
            onClick={() => selectCategory(cat.id)}
          >
            {cat.name}
          </button>
        ))}
      </div>

      {error && <p className="error">{error}</p>}

      {loading ? (
        <p className="muted">Loading products...</p>
      ) : (
        <>
          <p className="muted results-count">{items.length} product{items.length === 1 ? '' : 's'} found</p>
          <div className="product-grid">
            {items.map(p => (
              <ProductCard key={p.id} product={p} onAdd={addToCart} />
            ))}
          </div>
          {!items.length && !error && (
            <div className="empty">
              <p>No products matched your filters.</p>
              <button className="btn btn-outline small" onClick={clearFilters}>Reset filters</button>
            </div>
          )}
        </>
      )}
    </section>
  )
}
