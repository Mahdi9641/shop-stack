import { useEffect, useState } from 'react'
import { api } from '../lib/api'
import { useAtom } from 'jotai'
import { cartAtom } from '../store/cart'
import { ProductCard } from '../components/ProductCard'

type Product = { id:number, title:string, price:number }

export function Shop(){
  const [items, setItems] = useState<Product[]>([])
  const [, setCart] = useAtom(cartAtom)

  useEffect(()=>{
    api.get('/api/products').then(r => {
      const data = r.data
      const list: Product[] = Array.isArray(data) ? data : (data?.content ?? [])
      setItems(list)
    }).catch(err=>{
      console.error("خطا در گرفتن محصولات:", err)
      setItems([])
    })
  },[])

  function add(p: Product){
    setCart(prev => {
      const idx = prev.findIndex(i => i.productId === p.id)
      if(idx >= 0){
        const copy = [...prev]
        copy[idx].qty += 1
        return copy
      }
      return [...prev, { productId: p.id, title: p.title, price: p.price, qty: 1 }]
    })
  }

  return (
      <div className="grid-cards">
        {items.length === 0 && <div>محصولی یافت نشد</div>}
        {items.map(p => (
            <ProductCard
                key={p.id}
                productId={p.id}
                title={p.title}
                price={p.price}
                footer={
                  <button className="btn w-full" onClick={()=>add(p)}>
                    افزودن به سبد
                  </button>
                }
            />
        ))}
      </div>
  )
}
