import { useEffect, useState } from 'react'
import { api } from '../lib/api'

type Product = {
  id?: number
  sku: string
  title: string
  description?: string
  price: number
  image?: string
}

export function ProductsAdmin(){
  const [items, setItems] = useState<Product[]>([])
  const [q, setQ] = useState('')
  const [msg, setMsg] = useState('')
  const [form, setForm] = useState<{
    sku: string
    title: string
    price: number
    description?: string
    image?: string
  }>({ sku:'', title:'', price: 0, description: '', image: undefined })

  async function load(){
    const res = await api.get('/api/products', { params: { q } })
    setItems(res.data.content || res.data) // پشتیبانی از Page یا آرایه
  }
  useEffect(()=>{ load() }, [])

  // تبدیل فایل به Base64 (بدون prefix)
  async function onFileChange(e: React.ChangeEvent<HTMLInputElement>){
    const file = e.target.files?.[0]
    if (!file) {
      setForm(f => ({ ...f, image: undefined }))
      return
    }
    const base64 = await fileToBase64NoPrefix(file)
    setForm(f => ({ ...f, image: base64 }))
  }

  async function create(){
    setMsg('')
    try{
      const payload: Product = {
        sku: form.sku,
        title: form.title,
        price: form.price,
        description: form.description,
        image: form.image, // ← مهم: به‌جای imageUrl
      }
      await api.post('/api/products', payload)
      setForm({ sku:'', title:'', price: 0, description:'', image: undefined })
      await load()
      setMsg('محصول با موفقیت ثبت شد.')
    }catch(e:any){
      setMsg(e?.response?.data?.message || 'خطا در ثبت محصول')
    }
  }

  return (
      <div className="space-y-6">
        <div className="card space-y-3">
          <h2 className="text-lg font-semibold text-brand-700">تعریف محصول (ادمین)</h2>

          <div className="grid md:grid-cols-2 gap-3">
            <input
                className="input"
                placeholder="SKU"
                value={form.sku}
                onChange={e=>setForm({...form, sku:e.target.value})}
            />

            <input
                className="input"
                placeholder="عنوان"
                value={form.title}
                onChange={e=>setForm({...form, title:e.target.value})}
            />

            <input
                className="input"
                placeholder="قیمت"
                type="number"
                value={form.price}
                onChange={e=>setForm({...form, price:Number(e.target.value)})}
            />

            <textarea
                className="input"
                placeholder="توضیحات"
                rows={3}
                value={form.description||''}
                onChange={e=>setForm({...form, description:e.target.value})}
            />

            <div className="md:col-span-2">
              <label className="label">تصویر محصول</label>
              <input type="file" accept="image/*" onChange={onFileChange} />
              {form.image && (
                  <div className="mt-2">
                    <img
                        alt="preview"
                        className="w-40 h-40 object-cover rounded-xl border"
                        src={`data:image/*;base64,${form.image}`}
                    />
                  </div>
              )}
            </div>
          </div>

          <button className="btn w-full" onClick={create}>ثبت محصول</button>
          {msg && <div className="text-sm text-brand-700">{msg}</div>}
        </div>

        <div className="card">
          <div className="flex items-center gap-2 mb-3">
            <input className="input" placeholder="جستجو..." value={q} onChange={e=>setQ(e.target.value)} />
            <button className="btn" onClick={load}>جستجو</button>
          </div>

          <div className="grid md:grid-cols-2 gap-3">
            {items.map(p => (
                <div key={p.id} className="border rounded-xl p-3">
                  <div className="font-semibold">{p.title}</div>
                  <div className="text-sm text-gray-500">{p.sku}</div>
                  <div>${p.price}</div>
                  {p.image && (
                      <img
                          alt={p.title}
                          className="w-full h-40 object-cover rounded-xl mt-2"
                          src={`data:image/*;base64,${p.image}`}
                      />
                  )}
                </div>
            ))}
          </div>
        </div>
      </div>
  )
}

// ---------- helpers ----------
function fileToBase64NoPrefix(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => {
      const dataUrl = String(reader.result || '')
      // data:image/png;base64,XXXX → فقط XXXX
      const base64 = dataUrl.includes(',') ? dataUrl.split(',')[1] : dataUrl
      resolve(base64)
    }
    reader.onerror = reject
    reader.readAsDataURL(file)
  })
}
