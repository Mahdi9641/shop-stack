import {Navigate, NavLink, Route, Routes, useNavigate} from 'react-router-dom'
import {Login} from './pages/Login'
import {Register} from './pages/Register'
import {ProductsAdmin} from './pages/ProductsAdmin'
import {Orders} from './pages/Orders'
import {useAtom} from 'jotai'
import {authAtom} from './store/auth'
import {Protected} from './components/Protected'
import {Shop} from './pages/Shop'
import {Cart} from './pages/Cart'
import {InventoryAdmin} from "./pages/InventoryAdmin";

export default function App() {
    const [auth, setAuth] = useAtom(authAtom)
    const isAdmin = auth.role === 'ADMIN'


    const nav = useNavigate()
    return (
        <div className="max-w-7xl mx-auto p-4 space-y-4">
            <nav className="nav card flex items-center justify-between">
                <div className="flex items-center gap-3">
                    <NavLink to="/" className="font-bold text-brand-700">ShopStack</NavLink>
                    <NavLink to="/shop" className="link">فروشگاه</NavLink>
                    {auth.token && <NavLink to="/orders" className="link">سفارش</NavLink>}
                    {isAdmin && <NavLink to="/admin/products" className="link">مدیریت محصولات</NavLink>}
                    {isAdmin && <NavLink to="/admin/inventory" className="link">مدیریت موجودی محصولات</NavLink>}
                    {/*{isAdmin && <NavLink to="/upload" className="link">آپلود</NavLink>}*/}
                </div>
                <div className="flex items-center gap-2">
                    <NavLink to="/cart" className="badge">🛒 سبد</NavLink>
                    {auth.token ? (
                        <>
                            <span className="badge">نقش: {auth.role}</span>
                            <button
                                className="btn-outline"
                                onClick={() => {
                                    setAuth({token: '', role: ''})
                                    localStorage.removeItem('auth')
                                    nav('/login')
                                }}
                            >
                                خروج
                            </button>
                        </>
                    ) : (
                        <div className="flex items-center gap-2">
                            <NavLink className="btn-outline" to="/login">ورود</NavLink>
                            <NavLink className="btn" to="/register">ثبت‌نام</NavLink>
                        </div>
                    )}
                </div>
            </nav>

            <Routes>
                <Route path="/" element={<Navigate to="/shop"/>}/>
                <Route path="/login" element={<Login/>}/>
                <Route path="/register" element={<Register/>}/>
                <Route path="/shop" element={<Shop/>}/>
                <Route path="/cart" element={<Cart/>}/>
                <Route path="/admin/products" element={<Protected adminOnly><ProductsAdmin/></Protected>}/>
                <Route path="/orders" element={<Protected><Orders/></Protected>}/>
                <Route path="/admin/inventory" element={<Protected adminOnly><InventoryAdmin/></Protected>} />
                {/*<Route path="/upload" element={<Protected adminOnly><Upload /></Protected>} />*/}
            </Routes>
        </div>
    )
}
