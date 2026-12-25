import { useEffect, useState } from 'react'
import api from '../services/api'
import { useAuth } from '../context/AuthContext'
import { useShop } from '../context/ShopContext'

const EMPTY_ADDRESS = {
  label: 'Home',
  fullName: '',
  phone: '',
  street: '',
  city: '',
  state: '',
  postalCode: '',
  country: 'India',
  defaultAddress: false,
}

export default function Profile() {
  const { updateUser } = useAuth()
  const { showToast } = useShop()
  const [tab, setTab] = useState('details')
  const [profile, setProfile] = useState(null)
  const [form, setForm] = useState({ name: '', phone: '', gender: '', dateOfBirth: '' })
  const [pwForm, setPwForm] = useState({ currentPassword: '', newPassword: '', confirmPassword: '' })
  const [addresses, setAddresses] = useState([])
  const [addrForm, setAddrForm] = useState(EMPTY_ADDRESS)
  const [editingAddrId, setEditingAddrId] = useState(null)

  async function load() {
    try {
      const [pRes, aRes] = await Promise.all([api.get('/profile'), api.get('/addresses')])
      setProfile(pRes.data)
      setForm({
        name: pRes.data.name || '',
        phone: pRes.data.phone || '',
        gender: pRes.data.gender || '',
        dateOfBirth: pRes.data.dateOfBirth || '',
      })
      setAddresses(aRes.data || [])
    } catch {
      showToast('Could not load profile details', 'error')
    }
  }

  useEffect(() => {
    load()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  async function saveProfile(e) {
    e.preventDefault()
    try {
      const r = await api.put('/profile', {
        name: form.name,
        phone: form.phone || null,
        gender: form.gender || null,
        dateOfBirth: form.dateOfBirth || null,
      })
      setProfile(r.data)
      updateUser({ name: r.data.name })
      showToast('Profile details saved')
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to update profile', 'error')
    }
  }

  async function changePassword(e) {
    e.preventDefault()
    if (pwForm.newPassword !== pwForm.confirmPassword) {
      showToast('New passwords do not match', 'error')
      return
    }
    try {
      await api.put('/profile/password', {
        currentPassword: pwForm.currentPassword,
        newPassword: pwForm.newPassword,
      })
      setPwForm({ currentPassword: '', newPassword: '', confirmPassword: '' })
      showToast('Password updated successfully')
    } catch (err) {
      showToast(err.response?.data?.message || 'Could not update password', 'error')
    }
  }

  async function saveAddress(e) {
    e.preventDefault()
    try {
      if (editingAddrId) {
        await api.put(`/addresses/${editingAddrId}`, addrForm)
        showToast('Address updated')
      } else {
        await api.post('/addresses', addrForm)
        showToast('Address added')
      }
      setAddrForm(EMPTY_ADDRESS)
      setEditingAddrId(null)
      load()
    } catch (err) {
      showToast(err.response?.data?.message || 'Could not save address', 'error')
    }
  }

  function startEditAddress(a) {
    setEditingAddrId(a.id)
    setAddrForm({
      label: a.label,
      fullName: a.fullName,
      phone: a.phone,
      street: a.street,
      city: a.city,
      state: a.state,
      postalCode: a.postalCode,
      country: a.country || 'India',
      defaultAddress: a.defaultAddress,
    })
  }

  async function setDefaultAddress(id) {
    await api.patch(`/addresses/${id}/default`)
    showToast('Default address updated')
    load()
  }

  async function deleteAddress(id) {
    if (!confirm('Delete this address?')) return
    await api.delete(`/addresses/${id}`)
    showToast('Address deleted')
    load()
  }

  return (
    <section className="section">
      <div className="profile-header panel">
        <div>
          <p className="eyebrow">MY ACCOUNT</p>
          <h2>{profile?.name || 'Loading...'}</h2>
          <p className="muted">{profile?.email} · {profile?.role}</p>
        </div>
        {profile && (
          <div className="profile-stats">
            <div><b>{profile.ordersCount}</b><span>Orders</span></div>
            <div><b>{profile.wishlistCount}</b><span>Wishlist</span></div>
            <div><b>{profile.addressesCount}</b><span>Addresses</span></div>
          </div>
        )}
      </div>

      <div className="tabs">
        <button className={`chip ${tab === 'details' ? 'active' : ''}`} onClick={() => setTab('details')}>
          User Details
        </button>
        <button className={`chip ${tab === 'addresses' ? 'active' : ''}`} onClick={() => setTab('addresses')}>
          Saved Addresses ({addresses.length})
        </button>
        <button className={`chip ${tab === 'security' ? 'active' : ''}`} onClick={() => setTab('security')}>
          Change Password
        </button>
      </div>

      {tab === 'details' && (
        <form className="panel form-grid" onSubmit={saveProfile}>
          <h3>Personal Information</h3>
          <div className="two-col">
            <label>
              Full Name
              <input required value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} />
            </label>
            <label>
              Email Address
              <input disabled value={profile?.email || ''} />
            </label>
            <label>
              Phone Number
              <input placeholder="+91 98765 43210" value={form.phone} onChange={e => setForm({ ...form, phone: e.target.value })} />
            </label>
            <label>
              Gender
              <select value={form.gender} onChange={e => setForm({ ...form, gender: e.target.value })}>
                <option value="">Select</option>
                <option value="Male">Male</option>
                <option value="Female">Female</option>
                <option value="Other">Other</option>
                <option value="Prefer not to say">Prefer not to say</option>
              </select>
            </label>
            <label>
              Date of Birth
              <input type="date" value={form.dateOfBirth} onChange={e => setForm({ ...form, dateOfBirth: e.target.value })} />
            </label>
          </div>
          <div>
            <button className="btn" type="submit">Save Changes</button>
          </div>
        </form>
      )}

      {tab === 'addresses' && (
        <div className="admin-grid">
          <form className="panel" onSubmit={saveAddress}>
            <h3>{editingAddrId ? 'Edit Address' : 'Add New Address'}</h3>
            <label>
              Address Label
              <select value={addrForm.label} onChange={e => setAddrForm({ ...addrForm, label: e.target.value })}>
                <option value="Home">Home</option>
                <option value="Work">Work</option>
                <option value="Other">Other</option>
              </select>
            </label>
            <label>
              Recipient Full Name
              <input required value={addrForm.fullName} onChange={e => setAddrForm({ ...addrForm, fullName: e.target.value })} />
            </label>
            <label>
              Phone Number
              <input required value={addrForm.phone} onChange={e => setAddrForm({ ...addrForm, phone: e.target.value })} />
            </label>
            <label>
              House / Street / Landmark
              <input required value={addrForm.street} onChange={e => setAddrForm({ ...addrForm, street: e.target.value })} />
            </label>
            <div className="two-col">
              <label>
                City
                <input required value={addrForm.city} onChange={e => setAddrForm({ ...addrForm, city: e.target.value })} />
              </label>
              <label>
                State
                <input required value={addrForm.state} onChange={e => setAddrForm({ ...addrForm, state: e.target.value })} />
              </label>
              <label>
                PIN / Postal Code
                <input required value={addrForm.postalCode} onChange={e => setAddrForm({ ...addrForm, postalCode: e.target.value })} />
              </label>
              <label>
                Country
                <input required value={addrForm.country} onChange={e => setAddrForm({ ...addrForm, country: e.target.value })} />
              </label>
            </div>
            <label className="checkbox-row">
              <input
                type="checkbox"
                checked={addrForm.defaultAddress}
                onChange={e => setAddrForm({ ...addrForm, defaultAddress: e.target.checked })}
              />
              Set as default delivery address
            </label>
            <div className="row-actions">
              <button className="btn" type="submit">{editingAddrId ? 'Update Address' : 'Save Address'}</button>
              {editingAddrId && (
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={() => { setEditingAddrId(null); setAddrForm(EMPTY_ADDRESS) }}
                >
                  Cancel
                </button>
              )}
            </div>
          </form>

          <div className="panel">
            <h3>Your Address Book</h3>
            {addresses.length === 0 ? (
              <p className="muted">No saved addresses yet. Add one on the left for faster checkout.</p>
            ) : (
              <div className="address-list">
                {addresses.map(a => (
                  <div className={`address-card ${a.defaultAddress ? 'is-default' : ''}`} key={a.id}>
                    <div className="order-top">
                      <div>
                        <span className="status">{a.label}</span>{' '}
                        {a.defaultAddress && <span className="default-pill">Default</span>}
                      </div>
                      <div className="row-actions">
                        {!a.defaultAddress && (
                          <button className="btn btn-outline small" onClick={() => setDefaultAddress(a.id)}>
                            Set Default
                          </button>
                        )}
                        <button className="btn btn-outline small" onClick={() => startEditAddress(a)}>
                          Edit
                        </button>
                        <button className="btn btn-danger small" onClick={() => deleteAddress(a.id)}>
                          Delete
                        </button>
                      </div>
                    </div>
                    <strong>{a.fullName} · {a.phone}</strong>
                    <p className="muted">
                      {a.street}, {a.city}, {a.state} - {a.postalCode}, {a.country}
                    </p>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {tab === 'security' && (
        <form className="panel auth-card" onSubmit={changePassword}>
          <h3>Update Password</h3>
          <label>
            Current Password
            <input
              required
              type="password"
              value={pwForm.currentPassword}
              onChange={e => setPwForm({ ...pwForm, currentPassword: e.target.value })}
            />
          </label>
          <label>
            New Password (min 8 characters)
            <input
              required
              minLength={8}
              type="password"
              value={pwForm.newPassword}
              onChange={e => setPwForm({ ...pwForm, newPassword: e.target.value })}
            />
          </label>
          <label>
            Confirm New Password
            <input
              required
              minLength={8}
              type="password"
              value={pwForm.confirmPassword}
              onChange={e => setPwForm({ ...pwForm, confirmPassword: e.target.value })}
            />
          </label>
          <button className="btn" type="submit">Update Password</button>
        </form>
      )}
    </section>
  )
}
