import { useState } from 'react'
import { useCities, useDeleteCity } from '../api/cities'
import ReplaceDeleteDialog, { type ReplaceDeleteTexts } from '../components/ReplaceDeleteDialog'
import { formatDate } from '../lib/format'
import CityFormDialog from './CityFormDialog'

const DELETE_TEXTS: ReplaceDeleteTexts = {
    title: 'Удаление города',
    question: id => `Удалить город #${id}? Это действие нельзя отменить.`,
    inUse: 'В этом городе есть существа. Выберите город, в который они переедут:',
    replaceLabel: 'Новый город для существ',
    noOthers: 'Других городов нет. Сначала создайте город, в который можно перенести существ.',
    deleted: 'Город удалён',
    gone: 'Этот город уже удалён',
}

const HEADERS = [
    'ID', 'Название', 'Площадь', 'Население', 'Дата основания', 'Правитель', 'Столица', 'Плотность',
]

type DialogState =
    | { kind: 'create' }
    | { kind: 'edit'; id: number }
    | { kind: 'delete'; id: number }
    | null

export default function CitiesPage() {
    const { data, error } = useCities()
    const del = useDeleteCity()
    const [dialog, setDialog] = useState<DialogState>(null)
    const close = () => setDialog(null)
    const colSpan = HEADERS.length + 1

    return (
        <section>
            <div className="toolbar end">
                <button type="button" className="primary" onClick={() => setDialog({ kind: 'create' })}>
                    + Добавить город
                </button>
            </div>

            {error && <div className="banner error">{error.message}</div>}

            <div className="table-wrap">
                <table>
                    <thead>
                    <tr>
                        {HEADERS.map(h => <th key={h}>{h}</th>)}
                        <th>Действия</th>
                    </tr>
                    </thead>
                    <tbody>
                    {!data && !error && <tr><td className="empty" colSpan={colSpan}>Загрузка…</td></tr>}
                    {data && data.length === 0 && <tr><td className="empty" colSpan={colSpan}>Пока ничего нет</td></tr>}
                    {data?.map(c => (
                        <tr key={c.id}>
                            <td>{c.id}</td>
                            <td>{c.name}</td>
                            <td>{c.area}</td>
                            <td>{c.population}</td>
                            <td>{formatDate(c.establishmentDate)}</td>
                            <td>{c.governor}</td>
                            <td>{c.capital ? 'да' : 'нет'}</td>
                            <td>{c.populationDensity}</td>
                            <td>
                                <div className="actions">
                                    <button type="button" onClick={() => setDialog({ kind: 'edit', id: c.id })}>Изменить</button>
                                    <button type="button" className="danger" onClick={() => setDialog({ kind: 'delete', id: c.id })}>
                                        Удалить
                                    </button>
                                </div>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>

            {dialog?.kind === 'create' && <CityFormDialog id={null} onClose={close} />}
            {dialog?.kind === 'edit' && <CityFormDialog id={dialog.id} onClose={close} />}
            {dialog?.kind === 'delete' && (
                <ReplaceDeleteDialog
                    id={dialog.id}
                    items={data}
                    texts={DELETE_TEXTS}
                    describe={c => `${c.name} (id ${c.id})`}
                    remove={replaceWith => del.mutateAsync({ id: dialog.id, replaceWith })}
                    onClose={close}
                />
            )}
        </section>
    )
}