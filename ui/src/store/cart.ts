import { atom } from 'jotai'

export type CartItem = { productId:number, title:string, price:number, qty:number }
export const cartAtom = atom<CartItem[]>([])
export const cartTotalAtom = atom((get)=> get(cartAtom).reduce((s,i)=> s + i.price*i.qty, 0))
