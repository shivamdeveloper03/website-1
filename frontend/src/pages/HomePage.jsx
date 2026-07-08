import { useEffect, useState } from 'react'
import { motion } from 'framer-motion'
import { apiFetch } from '../api/client'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'

export default function HomePage() {
  const [products, setProducts] = useState([])
  const [error, setError] = useState('')
  const { addToCart } = useCart()
  const { isAuthenticated } = useAuth()

  useEffect(() => {
    apiFetch('/products').then(setProducts).catch((e) => setError(e.message))
  }, [])

  return (
    <div className="mx-auto max-w-5xl p-4">
      <h1 className="mb-4 text-2xl font-bold">Products</h1>
      {error && <p className="mb-4 text-red-400">{error}</p>}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
        {products.map((p) => (
          <motion.div key={p.id} whileHover={{ scale: 1.02 }} className="card">
            <img src={p.imageUrl || 'https://placehold.co/600x400'} alt={p.name} className="mb-3 h-40 w-full rounded-lg object-cover" />
            <h3 className="font-semibold">{p.name}</h3>
            <p className="mb-3 text-sm text-slate-400">{p.description}</p>
            <p className="mb-3 text-lg font-bold">₹{Number(p.price).toFixed(2)}</p>
            <button disabled={!isAuthenticated} className="btn w-full" onClick={() => addToCart(p.id, 1)}>
              {isAuthenticated ? 'Add to Cart' : 'Login to Add'}
            </button>
          </motion.div>
        ))}
      </div>
    </div>
  )
}
