import { useAtom } from 'jotai'
import { cartAtom, cartTotalAtom } from '../store/cart'

export function Cart(){
  const [cart, setCart] = useAtom(cartAtom)
  const [total] = useAtom(cartTotalAtom)

  function inc(i:number){ setCart(prev => prev.map((x,idx)=> idx===i? {...x, qty:x.qty+1}:x)) }
  function dec(i:number){ setCart(prev => prev.map((x,idx)=> idx===i? {...x, qty: Math.max(1, x.qty-1)}:x)) }
  function remove(i:number){ setCart(prev => prev.filter((_,idx)=> idx!==i)) }

  return (
    <div className="card space-y-4">
      <h1 className="text-xl font-semibold text-brand-700">سبد خرید</h1>
      {cart.length===0? <div className="text-gray-500">سبد شما خالی است.</div> : (
        <ul className="space-y-3">
          {cart.map((it, i)=>(
            <li key={i} className="flex items-center justify-between border rounded-xl p-3">
              <div>
                <div className="font-semibold">{it.title}</div>
                <div className="text-gray-500 text-sm">${it.price} × {it.qty}</div>
              </div>
              <div className="flex items-center gap-2">
                <button className="btn-outline" onClick={()=>dec(i)}>-</button>
                <span className="badge">{it.qty}</span>
                <button className="btn-outline" onClick={()=>inc(i)}>+</button>
                <button className="btn" onClick={()=>remove(i)}>حذف</button>
              </div>
            </li>
          ))}
        </ul>
      )}
      <div className="flex items-center justify-between">
        <div className="text-gray-600">جمع کل</div>
        <div className="text-brand-700 font-bold">${total.toFixed(2)}</div>
      </div>
    </div>
  )
}
