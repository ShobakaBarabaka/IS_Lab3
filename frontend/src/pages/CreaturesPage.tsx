import { useEffect, useState } from 'react'
import { EMPTY_FILTER, useCreatures, type CreatureFilter, type SortDirection } from '../api/creatures'
import type { Creature } from '../api/types'
import Pager from '../components/Pager'
import { formatDate } from '../lib/format'
import CreatureDeleteDialog from './CreatureDeleteDialog'
import CreatureFilterForm from './CreatureFilterForm'
import CreatureFormDialog from './CreatureFormDialog'
import CreatureViewDialog from './CreatureViewDialog'

interface Column {
    label: string
    sort: string // ключ из белого списка SORTABLE в BookCreatureService
    value: (c: Creature) => string | number | null | undefined
}

const COLUMNS: Column[] = [
    { label: 'ID', sort: 'id', value: c => c.id },
    { label: 'Имя', sort: 'name', value: c => c.name },
    { label: 'X', sort: 'coordinates.x', value: c => c.coordinates.x },
    { label: 'Y', sort: 'coordinates.y', value: c => c.coordinates.y },
    { label: 'Дата создания', sort: 'creationDate', value: c => formatDate(c.creationDate) },
    { label: 'Возраст', sort: 'age', value: c => c.age },
    { label: 'Тип', sort: 'creatureType', value: c => c.creatureType },
    { label: 'Город', sort: 'creatureLocation', value: c => c.creatureLocation?.name },
    { label: 'Атака', sort: 'attackLevel', value: c => c.attackLevel },
    { label: 'Защита', sort: 'defenseLevel', value: c => c.defenseLevel },
    { label: 'Кольцо', sort: 'ring', value: c => c.ring?.name },
]

type DialogState =
    | { kind: 'create' }
    | { kind: 'view'; id: number }
    | { kind: 'edit'; id: number }
    | { kind: 'delete'; id: number }
    | null

export default function CreaturesPage() {
    const [page, setPage] = useState(0)
    const [size, setSize] = useState(10)
    const [sortBy, setSortBy] = useState('id')
    const [direction, setDirection] = useState<SortDirection>('asc')
    const [filter, setFilter] = useState<CreatureFilter>(EMPTY_FILTER)
    const [dialog, setDialog] = useState<DialogState>(null)

    const { data, error, isFetching, isPlaceholderData } = useCreatures({
        page, size, sortBy, direction, filter,
    })

    // удалили последнюю строку на последней странице: переходим на предыдущую
    useEffect(() => {
        if (data && !isPlaceholderData && data.content.length === 0
            && data.totalPages > 0 && page >= data.totalPages) {
            setPage(data.totalPages - 1)
        }
    }, [data, isPlaceholderData, page])

    function toggleSort(key: string) {
        if (key === sortBy) {
            setDirection(d => (d === 'asc' ? 'desc' : 'asc'))
        } else {
            setSortBy(key)
            setDirection('asc')
        }
        setPage(0)
    }

    function applyFilter(next: CreatureFilter) {
        setFilter(next)
        setPage(0)
    }

    function changeSize(next: number) {
        setSize(next)
        setPage(0)
    }

    const closeDialog = () => setDialog(null)
    const rows = data?.content ?? []

    return (
        <section>
            <div className="toolbar">
                <CreatureFilterForm onApply={applyFilter} />
                <button type="button" className="primary" onClick={() => setDialog({ kind: 'create' })}>
                    + Добавить существо
                </button>
            </div>

            {error && <div className="banner error">{error.message}</div>}

            <div className={`table-wrap${isFetching ? ' loading' : ''}`}>
                <table>
                    <thead>
                    <tr>
                        {COLUMNS.map(col => {
                            const active = sortBy === col.sort
                            return (
                                <th
                                    key={col.sort}
                                    className={`sortable${active ? ' sorted' : ''}`}
                                    aria-sort={active ? (direction === 'asc' ? 'ascending' : 'descending') : undefined}
                                    onClick={() => toggleSort(col.sort)}
                                >
                                    {col.label}
                                    {active ? (direction === 'asc' ? ' ▲' : ' ▼') : ''}
                                </th>
                            )
                        })}
                        <th>Действия</th>
                    </tr>
                    </thead>
                    <tbody>
                    {!data && !error && (
                        <tr><td className="empty" colSpan={COLUMNS.length + 1}>Загрузка…</td></tr>
                    )}
                    {data && rows.length === 0 && (
                        <tr><td className="empty" colSpan={COLUMNS.length + 1}>Ничего не найдено</td></tr>
                    )}
                    {rows.map(c => (
                        <tr key={c.id}>
                            {COLUMNS.map(col => (
                                <td key={col.sort}>{col.value(c) ?? ''}</td>
                            ))}
                            <td>
                                <div className="actions">
                                    <button type="button" onClick={() => setDialog({ kind: 'view', id: c.id })}>Просмотр</button>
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

            <Pager
                page={page}
                totalPages={data?.totalPages ?? 0}
                totalElements={data?.totalElements ?? 0}
                size={size}
                onPage={setPage}
                onSize={changeSize}
            />

            {dialog?.kind === 'create' && <CreatureFormDialog id={null} onClose={closeDialog} />}
            {dialog?.kind === 'edit' && <CreatureFormDialog id={dialog.id} onClose={closeDialog} />}
            {dialog?.kind === 'view' && (
                <CreatureViewDialog
                    id={dialog.id}
                    onClose={closeDialog}
                    onEdit={() => setDialog({ kind: 'edit', id: dialog.id })}
                />
            )}
            {dialog?.kind === 'delete' && <CreatureDeleteDialog id={dialog.id} onClose={closeDialog} />}
        </section>
    )
}