import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiFetch } from '../api/client'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'

function loadRazorpayScript() {
  return new Promise((resolve) => {
    if (window.Razorpay) return resolve(true)
    const script = document.createElement('script')
    script.src = 'https://checkout.razorpay.com/v1/checkout.js'
    script.onload = () => resolve(true)
    script.onerror = () => resolve(false)
    document.body.appendChild(script)
  })
}

export default function CheckoutPage() {
  const [shippingAddress, setShippingAddress] = useState('')
  const [message, setMessage] = useState('')
  const [loading, setLoading] = useState(false)
  const { token } = useAuth()
  const { cart, fetchCart } = useCart()
  const navigate = useNavigate()

  const handlePay = async () => {
    setLoading(true)
    setMessage('')
    try {
      const loaded = await loadRazorpayScript()
      if (!loaded) throw new Error('Unable to load Razorpay checkout')

      const order = await apiFetch('/orders', {
        method: 'POST',
        body: JSON.stringify({
          shippingAddress,
          expectedTotal: cart.total,
        }),
      }, token)

      const options = {
        key: order.keyId,
        amount: order.amount,
        currency: order.currency,
        name: 'Website-1',
        description: 'Order payment',
        order_id: order.razorpayOrderId,
        handler: async (response) => {
          await apiFetch('/payments/verify', {
            method: 'POST',
            body: JSON.stringify(response),
          }, token)
          await fetchCart()
          navigate('/orders')
        },
        theme: { color: '#6366f1' },
      }

      const rzp = new window.Razorpay(options)
      rzp.open()
    } catch (e) {
      setMessage(e.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="mx-auto max-w-3xl p-4">
      <h1 className="mb-4 text-2xl font-bold">Checkout</h1>
      <div className="card space-y-3">
        <textarea
          value={shippingAddress}
          onChange={(e) => setShippingAddress(e.target.value)}
          className="w-full rounded border border-slate-700 bg-slate-950 p-2"
          rows="4"
          placeholder="Shipping address"
        />
        <p className="text-lg font-bold">Pay ₹{Number(cart.total || 0).toFixed(2)}</p>
        <button className="btn" disabled={loading || !shippingAddress} onClick={handlePay}>
          {loading ? 'Processing...' : 'Pay with Razorpay'}
        </button>
        {message && <p className="text-red-400">{message}</p>}
      </div>
    </div>
  )
}
