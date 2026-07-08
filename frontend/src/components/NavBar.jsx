import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'

export default function NavBar() {
  const { isAuthenticated, logout } = useAuth()
  const { cart } = useCart()
  const itemCount = cart?.items?.reduce((a, i) => a + i.quantity, 0) || 0

  return (
    <header className="border-b border-slate-800 bg-slate-900/80 backdrop-blur">
      <nav className="mx-auto flex max-w-5xl items-center justify-between p-4">
        <Link to="/" className="text-xl font-semibold text-indigo-300">Website-1</Link>
        <div className="flex items-center gap-4 text-sm">
          <Link to="/orders">Orders</Link>
          <Link to="/cart">Cart ({itemCount})</Link>
          {isAuthenticated ? (
            <button className="btn" onClick={logout}>Logout</button>
          ) : (
            <>
              <Link to="/login">Login</Link>
              <Link to="/register">Register</Link>
            </>
          )}
        </div>
      </nav>
    </header>
  )
}
