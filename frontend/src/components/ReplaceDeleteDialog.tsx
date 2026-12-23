import { useState } from 'react'
import { ApiError, isNotFound } from '../api/client'
import { useToast } from '../toast/context'
import Modal from './Modal'

export interface ReplaceDeleteTexts {
    title: string
    question: (id: number) => string
    inUse: string
    replaceLabel: string
    noOthers: string
    deleted: string
    gone: string
}

interface Props<T extends { id: number }> {
    id: number
    items: T[] | undefined
    texts: ReplaceDeleteTexts
    describe: (item: T) => string
    remove: (replaceWith?: number) => Promise<unknown>
    onClose: () => void
}

export default function ReplaceDeleteDialog<T extends { id: number }>({
                                                                          id, items, texts, describe, remove, onClose,
                                                                      }: Props<T>) {
    const toast = useToast()
    const [needReplacement, setNeedReplacement] = useState(false)
    const [replaceId, setReplaceId] = useState('')
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState<string | null>(null)

    const options = (items ?? []).filter(i => i.id !== id)
    // выбранную замену могли удалить: тогда выбор сбрасывается сам
    const selected = options.some(o => String(o.id) === replaceId) ? replaceId : ''
    // сам удаляемый объект исчез (его удалил кто-то другой)
    const missing = items !== undefined && !items.some(i => i.id === id)
    const noOthers = needReplacement && items !== undefined && options.length === 0

    async function confirm() {
        setError(null)
        if (needReplacement && !selected) {
            setError('Выберите вариант из списка')
            return
        }

        setBusy(true)
        try {
            await remove(needReplacement ? Number(selected) : undefined)
            toast(texts.deleted, 'success')
            onClose()
        } catch (e) {
            if (isNotFound(e)) {
                toast(texts.gone)
                onClose()
            } else if (e instanceof ApiError && e.status === 409 && e.message.includes('replaceWith')) {
                setNeedReplacement(true)
            } else {
                setError(e instanceof Error ? e.message : 'Не удалось удалить')
            }
        } finally {
            setBusy(false)
        }
    }

    return (
        <Modal onClose={onClose} busy={busy}>
            <div className="dialog-head"><h2>{texts.title}</h2></div>

            <div className="dialog-body">
                <p>{needReplacement ? texts.inUse : texts.question(id)}</p>

                {needReplacement && (
                    <label className="field replace-box">
                        {texts.replaceLabel}
                        <select value={selected} onChange={e => setReplaceId(e.target.value)}>
                            <option value="">— выберите —</option>
                            {options.map(o => (
                                <option key={o.id} value={String(o.id)}>{describe(o)}</option>
                            ))}
                        </select>
                    </label>
                )}

                {noOthers && <div className="banner error">{texts.noOthers}</div>}
                {missing && <div className="banner error">{texts.gone}</div>}
                {error && <div className="banner error">{error}</div>}
            </div>

            <div className="dialog-foot">
                <button type="button" className="secondary" onClick={onClose}>Отмена</button>
                <button
                    type="button"
                    className="danger"
                    disabled={busy || missing || noOthers}
                    onClick={confirm}
                >
                    Удалить
                </button>
            </div>
        </Modal>
    )
}