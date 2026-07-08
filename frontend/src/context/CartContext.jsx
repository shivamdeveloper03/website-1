import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { apiFetch } from '../api/client'
import { useAuth } from './AuthContext'

const CartContext = createContext(null)

export function CartProvider({ children }) {
  const { token, isAuthenticated } = useAuth()
  const [cart, setCart] = useState({ items: [], total: 0 })

  const fetchCart = async () => {
    if (!isAuthenticated) {
      setCart({ items: [], total: 0 })
      return
    }
    const data = await apiFetch('/cart', {}, token)
    setCart(data)
  }

  useEffect(() => {
    fetchCart().catch(() => {})
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [token, isAuthenticated])

  const addToCart = async (productId, quantity = 1) => {
    const data = await apiFetch('/cart/items', {
      method: 'POST',
      body: JSON.stringify({ productId, quantity }),
    }, token)
    setCart(data)
  }

  const updateCartItem = async (cartItemId, quantity) => {
    const data = await apiFetch(`/cart/items/${cartItemId}`, {
      method: 'PUT',
      body: JSON.stringify({ quantity }),
    }, token)
    setCart(data)
  }

  const removeCartItem = async (cartItemId) => {
    const data = await apiFetch(`/cart/items/${cartItemId}`, { method: 'DELETE' }, token)
    setCart(data)
  }

  const value = useMemo(() => ({ cart, fetchCart, addToCart, updateCartItem, removeCartItem }), [cart])
  return <CartContext.Provider value={value}>{children}</CartContext.Provider>
}

export function useCart() {
  return useContext(CartContext)
}
