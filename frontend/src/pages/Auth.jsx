import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Auth({ mode }) {
  const isRegister = mode === 'register'
  const { login, register } = useAuth()
  const nav = useNavigate()
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [phone, setPhone] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submit(e) {
    e.preventDefault()
    setError('')
    setBusy(true)
    try {
      isRegister ? await register(name, email, password, phone) : await login(email, password)
      nav('/')
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to authenticate. Check your details and try again.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="auth-wrap">
      <form className="auth-card" onSubmit={submit}>
        <p className="eyebrow">WELCOME TO SHOPKART</p>
        <h1>{isRegister ? 'Create account' : 'Welcome back'}</h1>
        <p className="muted">{isRegister ? 'Join us and start exploring.' : 'Sign in to continue shopping.'}</p>
        {isRegister && (
          <label>
            Full name
            <input required value={name} onChange={e => setName(e.target.value)} />
          </label>
        )}
        <label>
          Email address
          <input required type="email" value={email} onChange={e => setEmail(e.target.value)} />
        </label>
        {isRegister && (
          <label>
            Mobile number (for SMS order alerts)
            <input type="tel" placeholder="+91 98765 43210" value={phone} onChange={e => setPhone(e.target.value)} />
          </label>
        )}
        <label>
          Password
          <input required minLength="8" type="password" value={password} onChange={e => setPassword(e.target.value)} />
        </label>
        {error && <p className="error">{error}</p>}
        <button className="btn full" disabled={busy}>
          {busy ? 'Please wait...' : isRegister ? 'Create account' : 'Login'}
        </button>
        <p className="muted">
          {isRegister ? 'Already have an account? ' : 'New to ShopKart? '}
          <Link to={isRegister ? '/login' : '/register'}>
            {isRegister ? 'Login' : 'Create an account'}
          </Link>
        </p>
      </form>
    </section>
  )
}
