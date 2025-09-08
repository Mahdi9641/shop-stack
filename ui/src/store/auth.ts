import { atom } from 'jotai'
import { atomWithStorage } from 'jotai/utils'
export type AuthState = { token: string, role: 'ADMIN'|'USER'|'' }
export const authAtom = atomWithStorage('auth', { token: '', role: '' })
