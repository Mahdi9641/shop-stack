import { useEffect, useState } from 'react'
import { api } from '../lib/api'
import { useAtom } from 'jotai'
import { cartAtom } from '../store/cart'

type Product = { id:number, title:string, price:number }

export function Orders(){
  const [products, setProducts] = useState<Product[]>([])
  const [items, setItems] = useState<{productId:number, quantity:number}[]>([])
  const [message, setMessage] = useState('')
  const [cart, setCart] = useAtom(cartAtom)

  useEffect(()=>{
    api.get('/api/products').then(res => setProducts(res.data.content || res.data))
  }, [])

  useEffect(()=>{
    if(cart.length){
      setItems(cart.map(c => ({ productId: c.productId, quantity: c.qty })))
    }
  }, [cart])

  function addItem(pid:number){ setItems(prev => [...prev, { productId: pid, quantity: 1 }]) }
  function changeQty(idx:number, q:number){ setItems(prev => prev.map((p,i)=> i===idx? {...p, quantity:q}:p)) }
  function remove(idx:number){ setItems(prev => prev.filter((_,i)=>i!==idx)) }

  async function submit(){
    setMessage('')
    await api.post('/api/orders', { items })
    setItems([]); setCart([])
    setMessage('سفارش ثبت شد.')
  }

  return (
    <div className="grid md:grid-cols-2 gap-4">
      <div className="card space-y-3">
        <h2 className="text-lg font-semibold text-brand-700">ثبت سفارش</h2>
        <div className="space-y-2">
          <div className="font-semibold">محصولات</div>
          {products.map(p => (
            <div key={p.id} className="flex items-center justify-between border rounded-xl p-2">
              <div>{p.title} - ${p.price}</div>
              <button className="btn" onClick={()=>addItem(p.id)}>افزودن</button>
            </div>
          ))}
        </div>
        <button className="btn" onClick={submit}>ثبت نهایی سفارش</button>
        {message && <div className="text-green-700">{message}</div>}
      </div>
      <div className="card">
        <h2 className="text-lg font-semibold mb-2">اقلام سفارش</h2>
        <ul className="space-y-2">
          {items.map((it, idx) => (
            <li key={idx} className="flex items-center gap-2">
              <span>Product #{it.productId}</span>
              <input className="input w-24" type="number" min={1} value={it.quantity} onChange={e=>changeQty(idx, Number(e.target.value))} />
              <button className="btn-outline" onClick={()=>remove(idx)}>حذف</button>
            </li>
          ))}
        </ul>
      </div>
    </div>
  )
}
