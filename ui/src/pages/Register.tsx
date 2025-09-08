import { useState } from 'react'
import { api, setAuthToken } from '../lib/api'
import { useAtom } from 'jotai'
import { authAtom } from '../store/auth'
import { useNavigate } from 'react-router-dom'

export function Register(){
  const [email, setEmail] = useState('')
  const [fullName, setFullName] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [, setAuth] = useAtom(authAtom)
  const nav = useNavigate()

  async function submit(e: React.FormEvent){
    e.preventDefault()
    setError('')
    try{
      const res = await api.post('/api/auth/register', { email, fullName, password })
      const token = res.data.token as string
      const payload = JSON.parse(atob(token.split('.')[1]))
      const role = payload.role
      setAuth({ token, role })
      setAuthToken(token)
      nav('/shop')
    }catch(err:any){
      setError(err?.response?.data?.message || 'ثبت‌نام ناموفق بود')
    }
  }

  return (
    <div className="max-w-md mx-auto card space-y-4">
      <h1 className="text-xl font-semibold text-brand-700">ثبت‌نام</h1>
      <form className="space-y-3" onSubmit={submit}>
        <div>
          <label className="label">ایمیل</label>
          <input className="input" value={email} onChange={e=>setEmail(e.target.value)} />
        </div>
        <div>
          <label className="label">نام کامل</label>
          <input className="input" value={fullName} onChange={e=>setFullName(e.target.value)} />
        </div>
        <div>
          <label className="label">رمز عبور</label>
          <input className="input" type="password" value={password} onChange={e=>setPassword(e.target.value)} />
        </div>
        {error && <div className="text-red-600 text-sm">{error}</div>}
        <button className="btn w-full">ایجاد حساب</button>
      </form>
      <div className="text-xs text-gray-500">پس از ثبت‌نام، به‌صورت خودکار وارد می‌شوید.</div>
    </div>
  )
}
