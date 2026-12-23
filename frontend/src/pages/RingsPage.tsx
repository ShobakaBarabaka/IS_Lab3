import { useState } from 'react'
import { useDeleteRing, useRings } from '../api/rings'
import ReplaceDeleteDialog, { type ReplaceDeleteTexts } from '../components/ReplaceDeleteDialog'
import RingFormDialog from './RingFormDialog'

const DELETE_TEXTS: ReplaceDeleteTexts = {
    title: 'Удаление кольца',
    question: id => `Удалить кольцо #${id}? Это действие нельзя отменить.`,
    inUse: 'Это кольцо есть у существ. Выберите кольцо, которое они получат вместо него:',
    replaceLabel: 'Новое кольцо для существ',
    noOthers: 'Других колец нет. Сначала создайте кольцо, которое можно выдать этим существам.',
    deleted: 'Кольцо удалено',
    gone: 'Это кольцо уже удалено',
}

type DialogState =
    | { kind: 'create' }
    | { kind: 'edit'; id: number }
    | { kind: 'delete'; id: number }
    | null

export default function RingsPage() {
    const { data, error } = useRings()
    const del = useDeleteRing()
    const [dialog, setDialog] = useState<DialogState>(null)
    const close = () => setDialog(null)

    return (
        <section>
            <div className="toolbar end">
                <button type="button" className="primary" onClick={() => setDialog({ kind: 'create' })}>
                    + Добавить кольцо
                </button>
            </div>

            {error && <div className="banner error">{error.message}</div>}

            <div className="table-wrap">
                <table>
                    <thead>
                    <tr><th>ID</th><th>Название</th><th>Вес</th><th>Действия</th></tr>
                    </thead>
                    <tbody>
                    {!data && !error && <tr><td className="empty" colSpan={4}>Загрузка…</td></tr>}
                    {data && data.length === 0 && <tr><td className="empty" colSpan={4}>Пока ничего нет</td></tr>}
                    {data?.map(r => (
                        <tr key={r.id}>
                            <td>{r.id}</td>
                            <td>{r.name}</td>
                            <td>{r.weight}</td>
                            <td>
                                <div className="actions">
                                    <button type="button" onClick={() => setDialog({ kind: 'edit', id: r.id })}>Изменить</button>
                                    <button type="button" className="danger" onClick={() => setDialog({ kind: 'delete', id: r.id })}>
                                        Удалить
                                    </button>
                                </div>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>

            {dialog?.kind === 'create' && <RingFormDialog id={null} onClose={close} />}
            {dialog?.kind === 'edit' && <RingFormDialog id={dialog.id} onClose={close} />}
            {dialog?.kind === 'delete' && (
                <ReplaceDeleteDialog
                    id={dialog.id}
                    items={data}
                    texts={DELETE_TEXTS}
                    describe={r => `${r.name}, вес ${r.weight} (id ${r.id})`}
                    remove={replaceWith => del.mutateAsync({ id: dialog.id, replaceWith })}
                    onClose={close}
                />
            )}
        </section>
    )
}