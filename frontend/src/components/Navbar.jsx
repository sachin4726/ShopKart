import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useShop } from '../context/ShopContext'

export default function Navbar() {
  const { user, logout } = useAuth()
  const { cartCount, wishlistCount } = useShop()
  const navigate = useNavigate()

  return (
    <header className="nav">
      <Link className="brand" to="/">ShopKart<span>.</span></Link>
      <nav>
        <NavLink to="/" end>Home</NavLink>
        <NavLink to="/products">Products</NavLink>
        <NavLink to="/track">Track Order</NavLink>
        {user && (
          <NavLink to="/wishlist">
            Wishlist {wishlistCount > 0 && <span className="nav-badge">{wishlistCount}</span>}
          </NavLink>
        )}
        {user && (
          <NavLink to="/cart">
            Cart {cartCount > 0 && <span className="nav-badge">{cartCount}</span>}
          </NavLink>
        )}
        {user && <NavLink to="/orders">My Orders</NavLink>}
        {user && <NavLink to="/profile">Profile</NavLink>}
        {user?.role === 'ADMIN' && <NavLink to="/admin">Admin</NavLink>}
      </nav>
      <div className="nav-right">
        {user ? (
          <>
            <Link to="/profile" className="welcome">Hi, {user.name.split(' ')[0]}</Link>
            <button
              className="btn btn-outline small"
              onClick={() => {
                logout()
                navigate('/')
              }}
            >
              Logout
            </button>
          </>
        ) : (
          <>
            <Link to="/login">Login</Link>
            <Link className="btn small" to="/register">Sign up</Link>
          </>
        )}
      </div>
    </header>
  )
}
