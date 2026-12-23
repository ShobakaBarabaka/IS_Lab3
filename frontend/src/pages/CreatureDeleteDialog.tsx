import { useState } from 'react'
import { isNotFound } from '../api/client'
import { useDeleteCreature } from '../api/creatures'
import Modal from '../components/Modal'
import { useToast } from '../toast/context'

interface Props {
    id: number
    onClose: () => void
}

export default function CreatureDeleteDialog({ id, onClose }: Props) {
    const toast = useToast()
    const remove = useDeleteCreature()
    const [error, setError] = useState<string | null>(null)

    async function confirm() {
        setError(null)
        try {
            await remove.mutateAsync(id)
            toast('Существо удалено', 'success')
            onClose()
        } catch (e) {
            if (isNotFound(e)) {
                toast('Существо уже удалено')
                onClose()
            } else {
                setError(e instanceof Error ? e.message : 'Не удалось удалить')
            }
        }
    }

    return (
        <Modal onClose={onClose} busy={remove.isPending}>
            <div className="dialog-head"><h2>Удаление существа</h2></div>
            <div className="dialog-body">
                <p>Удалить существо #{id}? Это действие нельзя отменить.</p>
                {error && <div className="banner error">{error}</div>}
            </div>
            <div className="dialog-foot">
                <button type="button" className="secondary" onClick={onClose}>Отмена</button>
                <button type="button" className="danger" disabled={remove.isPending} onClick={confirm}>
                    Удалить
                </button>
            </div>
        </Modal>
    )
}