import { useEffect, useState } from 'react'
import { getProductImageDataUrl } from '../lib/api'

type Props = {
    productId: number
    title: string
    price: number
    footer?: React.ReactNode
}

export function ProductCard({ productId, title, price, footer }: Props) {
    const [src, setSrc] = useState<string | null>(null)
    const [loading, setLoading] = useState(true)

    useEffect(() => {
        let on = true
        setLoading(true)
        getProductImageDataUrl(productId).then((url) => {
            if (!on) return
            setSrc(url)
            setLoading(false)
        })
        return () => { on = false }
    }, [productId])

    return (
        <div className="card">
            <div className="w-full h-44 rounded-xl mb-3 overflow-hidden border bg-gray-50">
                {loading ? (
                    <div className="w-full h-full animate-pulse bg-gray-200" />
                ) : src ? (
                    <img
                        alt={title}
                        src={src}
                        className="w-full h-full object-cover"
                        loading="lazy"
                    />
                ) : (
                    <div className="w-full h-full flex items-center justify-center text-gray-400">
                        تصویر موجود نیست
                    </div>
                )}
            </div>

            <div className="flex items-center justify-between">
                <div className="font-semibold">{title}</div>
                <div className="text-brand-700 font-bold">${price}</div>
            </div>

            {footer && <div className="mt-3">{footer}</div>}
        </div>
    )
}
