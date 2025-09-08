import { useEffect, useState } from 'react'
import { api } from '../lib/api'

type Product = {
    id: number
    title: string
    sku: string
    price: number
}

type Inventory = {
    productId: number
    quantity: number
    reserved: number
}

export function InventoryAdmin() {
    const [products, setProducts] = useState<Product[]>([])
    const [inventories, setInventories] = useState<Record<number, Inventory>>({})
    const [amount, setAmount] = useState<Record<number, number>>({})

    useEffect(() => {
        load()
    }, [])

    async function load() {
        const res = await api.get('/api/products')
        const list: Product[] = Array.isArray(res.data) ? res.data : res.data.content || []
        setProducts(list)

        const invRes = await api.get('/api/inventory')
        const invList: Inventory[] = Array.isArray(invRes.data) ? invRes.data : []
        const map: Record<number, Inventory> = {}
        invList.forEach(i => { map[i.productId] = i })
        setInventories(map)
    }

    async function addStock(productId: number) {
        const qty = amount[productId] || 0
        if (qty <= 0) {
            window.alert('مقدار نامعتبر است')
            return
        }
        await api.post(`/api/inventory/${productId}/add?qty=${qty}`)
        window.alert('موجودی اضافه شد')
        setAmount({ ...amount, [productId]: 0 })
        load()
    }

    return (
        <div className="space-y-4">
            <h2 className="text-lg font-bold text-brand-700">مدیریت موجودی انبار</h2>
            <div className="grid gap-3">
                {products.map(p => {
                    const inv = inventories[p.id] || { quantity: 0, reserved: 0 }
                    return (
                        <div key={p.id} className="card">
                            <div className="font-semibold">{p.title}</div>
                            <div className="text-sm text-gray-500">SKU: {p.sku}</div>
                            <div className="text-sm">قیمت: {p.price} تومان</div>
                            <div className="text-sm">موجودی کل: {inv.quantity}</div>
                            <div className="text-sm">رزروشده: {inv.reserved}</div>

                            <div className="flex gap-2 mt-2">
                                <input
                                    type="number"
                                    className="input"
                                    placeholder="افزودن موجودی"
                                    value={amount[p.id] || ''}
                                    onChange={e => setAmount({ ...amount, [p.id]: Number(e.target.value) })}
                                />
                                <button className="btn" onClick={() => addStock(p.id)}>ثبت</button>
                            </div>
                        </div>
                    )
                })}
            </div>
        </div>
    )
}
