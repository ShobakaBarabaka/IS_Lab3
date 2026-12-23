import { useEffect, useRef, type ReactNode } from 'react'

interface Props {
    onClose: () => void
    busy?: boolean
    children: ReactNode
}

export default function Modal({ onClose, busy = false, children }: Props) {
    const ref = useRef<HTMLDialogElement>(null)
    const onCloseRef = useRef(onClose)
    const busyRef = useRef(busy)

    useEffect(() => {
        onCloseRef.current = onClose
        busyRef.current = busy
    })

    useEffect(() => {
        const dialog = ref.current
        if (!dialog) return

        const handleClose = () => onCloseRef.current()
        const handleCancel = (e: Event) => {
            if (busyRef.current) e.preventDefault()
        }

        dialog.addEventListener('close', handleClose)
        dialog.addEventListener('cancel', handleCancel)
        if (!dialog.open) dialog.showModal()

        return () => {
            dialog.removeEventListener('close', handleClose)
            dialog.removeEventListener('cancel', handleCancel)
            if (dialog.open) dialog.close()
        }
    }, [])

    return <dialog ref={ref}>{children}</dialog>
}