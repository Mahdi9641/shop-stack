import { useState } from 'react'
import { api, setAuthToken } from '../lib/api'
import { useAtom } from 'jotai'
import { authAtom } from '../store/auth'
import { useNavigate } from 'react-router-dom'

export function Login(){
  const [username, setUsername] = useState('admin@shop.local')
  const [password, setPassword] = useState('admin123')
  const [error, setError] = useState('')
  const [, setAuth] = useAtom(authAtom)
  const nav = useNavigate()

  async function submit(e: React.FormEvent){
    e.preventDefault()
    setError('')
    try{
      const res = await api.post('/api/auth/login', { username, password })
      const token = res.data.token as string
      const payload = JSON.parse(atob(token.split('.')[1]))
      const role = payload.role
      setAuth({ token, role })
      setAuthToken(token)
      nav('/shop')
    }catch(err:any){
      setError(err?.response?.data?.message || 'ورود ناموفق بود')
    }
  }

  return (
    <div className="max-w-md mx-auto card space-y-4">
      <h1 className="text-xl font-semibold text-brand-700">ورود</h1>
      <form className="space-y-3" onSubmit={submit}>
        <div>
          <label className="label">ایمیل</label>
          <input className="input" value={username} onChange={e=>setUsername(e.target.value)} />
        </div>
        <div>
          <label className="label">رمز عبور</label>
          <input className="input" type="password" value={password} onChange={e=>setPassword(e.target.value)} />
        </div>
        {error && <div className="text-red-600 text-sm">{error}</div>}
        <button className="btn w-full">ورود</button>
      </form>
      <div className="text-xs text-gray-500">ادمین: admin@shop.local / admin123 | کاربر: user@shop.local / user123</div>
    </div>
  )
}
