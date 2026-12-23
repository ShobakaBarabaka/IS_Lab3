import type { ReactNode } from 'react'

interface Props {
    label: string
    error?: string
    wide?: boolean
    children: ReactNode
}

export default function Field({ label, error, wide, children }: Props) {
    return (
        <label className={`field${wide ? ' wide' : ''}${error ? ' invalid' : ''}`}>
            {label}
            {children}
            <span className="error">{error}</span>
        </label>
    )
}