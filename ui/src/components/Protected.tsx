import { PropsWithChildren, useEffect } from 'react'
import { useAtom } from 'jotai'
import { authAtom } from '../store/auth'
import { useNavigate } from 'react-router-dom'

export function Protected({ children, adminOnly }: PropsWithChildren<{ adminOnly?: boolean }>) {
  const [auth] = useAtom(authAtom); const nav = useNavigate()
  useEffect(()=>{
    if(!auth.token){ nav('/login') }
    if(adminOnly && auth.role !== 'ADMIN'){ nav('/shop') }
  }, [auth, adminOnly, nav])
  return <>{children}</>
}
