import axios from 'axios'

// ✅ در Dev بهتره از پروکسی Vite استفاده کنیم (vite.config.ts)
//    تا CORS نخوریم؛ بنابراین baseURL خالی باشه.
const isDev = import.meta.env.DEV
const envBase = import.meta.env.VITE_API_BASE
const baseURL = isDev ? '' : (envBase || 'http://localhost:8080')

export const api = axios.create({ baseURL })

/** توکن را به‌صورت global روی axios ست/پاک می‌کند */
export function setAuthToken(token?: string) {
  if (token) {
    api.defaults.headers.common['Authorization'] = `Bearer ${token}`
    localStorage.setItem('auth', JSON.stringify({ token, role: parseRole(token) }))
  } else {
    delete api.defaults.headers.common['Authorization']
    localStorage.removeItem('auth')
  }
}

/** اگر در localStorage توکن داریم، روی axios ست کن (برای پایداری بعد از رفرش) */
(function bootstrapAuthFromStorage() {
  const saved = localStorage.getItem('auth')
  if (saved) {
    try {
      const { token } = JSON.parse(saved)
      if (token) setAuthToken(token)
    } catch { /* ignore */ }
  }
})()

/** اینترسپتور درخواست: اگر توکن در localStorage آپدیت شد، هدر را سینک می‌کنیم */
api.interceptors.request.use((config) => {
  if (!config.headers?.Authorization) {
    const saved = localStorage.getItem('auth')
    if (saved) {
      try {
        const { token } = JSON.parse(saved)
        if (token) {
          config.headers = config.headers || {}
          config.headers['Authorization'] = `Bearer ${token}`
        }
      } catch { /* ignore */ }
    }
  }
  return config
})

/** اینترسپتور پاسخ: اگر 401 بود → هدایت به لاگین */
api.interceptors.response.use(
    (r) => r,
    (error) => {
      if (error?.response?.status === 401) {
        // توکن نامعتبر/منقضی → پاک و هدایت
        setAuthToken(undefined)
        // اگر در Shop هستی می‌تونی همونجا بمونی،
        // ولی برای پنل‌های محافظت‌شده بهتره ببری به /login:
        if (location.pathname !== '/shop') {
          window.location.replace('/login')
        }
      }
      return Promise.reject(error)
    }
)

/** استخراج role از JWT (اختیاری) */
function parseRole(token: string): string {
  try {
    const payload = JSON.parse(atob(token.split('.')[1] || ''))
    return payload?.role || ''
  } catch { return '' }
}

/** دانلود تصویر محصول به‌صورت data:URL */
export async function getProductImageDataUrl(id: number): Promise<string | null> {
  try {
    const res = await api.get(`/api/products/${id}/image`, { responseType: 'arraybuffer' })
    const base64 = btoa(String.fromCharCode(...new Uint8Array(res.data as ArrayBuffer)))
    return `data:image/*;base64,${base64}`
  } catch {
    return null
  }
}
