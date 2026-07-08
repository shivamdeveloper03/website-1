import { Link } from 'react-router-dom'
import { useCart } from '../context/CartContext'

export default function CartPage() {
  const { cart, updateCartItem, removeCartItem } = useCart()

  return (
    <div className="mx-auto max-w-4xl p-4">
      <h1 className="mb-4 text-2xl font-bold">Cart</h1>
      <div className="space-y-3">
        {cart.items?.map((item) => (
          <div className="card flex items-center justify-between" key={item.id}>
            <div>
              <h3 className="font-semibold">{item.productName}</h3>
              <p className="text-sm text-slate-400">₹{Number(item.price).toFixed(2)} each</p>
            </div>
            <div className="flex items-center gap-2">
              <input
                type="number"
                min="1"
                value={item.quantity}
                className="w-16 rounded border border-slate-700 bg-slate-950 p-1"
                onChange={(e) => updateCartItem(item.id, Number(e.target.value))}
              />
              <button className="btn bg-rose-600 hover:bg-rose-500" onClick={() => removeCartItem(item.id)}>Remove</button>
            </div>
          </div>
        ))}
      </div>
      <div className="mt-6 flex items-center justify-between">
        <p className="text-lg font-bold">Total: ₹{Number(cart.total || 0).toFixed(2)}</p>
        <Link className="btn" to="/checkout">Proceed to Checkout</Link>
      </div>
    </div>
  )
}
