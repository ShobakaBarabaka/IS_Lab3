import { createContext, useContext } from 'react'

export type ToastKind = 'info' | 'success' | 'error'
export type PushToast = (message: string, kind?: ToastKind) => void

export const ToastContext = createContext<PushToast>(() => {})

export function useToast(): PushToast {
    return useContext(ToastContext)
}