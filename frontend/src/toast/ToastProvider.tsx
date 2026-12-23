import { useCallback, useRef, useState, type ReactNode } from 'react'
import { ToastContext, type PushToast, type ToastKind } from './context'

interface ToastItem {
    id: number
    message: string
    kind: ToastKind
}

export default function ToastProvider({ children }: { children: ReactNode }) {
    const [items, setItems] = useState<ToastItem[]>([])
    const nextId = useRef(0)

    const push = useCallback<PushToast>((message, kind = 'info') => {
        const id = nextId.current++
        setItems(prev => [...prev, { id, message, kind }])
        setTimeout(() => setItems(prev => prev.filter(t => t.id !== id)), 4500)
    }, [])

    return (
        <ToastContext.Provider value={push}>
            {children}
            <div className="toasts">
                {items.map(t => (
                    <div key={t.id} className={`toast ${t.kind}`}>{t.message}</div>
                ))}
            </div>
        </ToastContext.Provider>
    )
}