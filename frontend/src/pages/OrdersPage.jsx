import { useEffect, useState } from 'react'
import { apiFetch } from '../api/client'
import { useAuth } from '../context/AuthContext'

export default function OrdersPage() {
  const { token } = useAuth()
  const [orders, setOrders] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    apiFetch('/orders', {}, token).then(setOrders).catch((e) => setError(e.message))
  }, [token])

  return (
    <div className="mx-auto max-w-5xl p-4">
      <h1 className="mb-4 text-2xl font-bold">Orders</h1>
      {error && <p className="text-red-400">{error}</p>}
      <div className="space-y-4">
        {orders.map((o) => (
          <div className="card" key={o.id}>
            <div className="mb-2 flex flex-wrap items-center justify-between gap-2">
              <p className="font-semibold">Order #{o.id}</p>
              <p className="text-sm">{o.status} / {o.paymentStatus}</p>
            </div>
            <p className="mb-2 text-sm text-slate-400">Razorpay Order: {o.razorpayOrderId}</p>
            <ul className="mb-2 list-disc pl-5 text-sm">
              {o.items?.map((i) => <li key={`${o.id}-${i.productId}`}>{i.productName} × {i.quantity}</li>)}
            </ul>
            <p className="font-bold">Total: ₹{Number(o.totalAmount).toFixed(2)}</p>
          </div>
        ))}
      </div>
    </div>
  )
}
