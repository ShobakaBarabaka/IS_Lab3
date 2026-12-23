import { Fragment } from 'react'
import { isNotFound } from '../api/client'
import { useCreature } from '../api/creatures'
import type { Creature } from '../api/types'
import Modal from '../components/Modal'
import { formatDate } from '../lib/format'

type Value = string | number | null | undefined

function Rows({ rows }: { rows: [string, Value][] }) {
    return (
        <dl className="details">
            {rows.map(([label, value]) => (
                <Fragment key={label}>
                    <dt>{label}</dt>
                    <dd>{value ?? '—'}</dd>
                </Fragment>
            ))}
        </dl>
    )
}

function Details({ c }: { c: Creature }) {
    const city = c.creatureLocation
    const ring = c.ring
    return (
        <>
            <h3>Существо</h3>
            <Rows rows={[
                ['ID', c.id],
                ['Имя', c.name],
                ['Координата X', c.coordinates.x],
                ['Координата Y', c.coordinates.y],
                ['Дата создания', formatDate(c.creationDate)],
                ['Возраст', c.age],
                ['Тип', c.creatureType],
                ['Уровень атаки', c.attackLevel],
                ['Уровень защиты', c.defenseLevel],
            ]} />

            <h3>Город</h3>
            {city ? (
                <Rows rows={[
                    ['ID', city.id],
                    ['Название', city.name],
                    ['Площадь', city.area],
                    ['Население', city.population],
                    ['Дата основания', formatDate(city.establishmentDate) || null],
                    ['Правитель', city.governor],
                    ['Столица', city.capital ? 'да' : 'нет'],
                    ['Плотность населения', city.populationDensity],
                ]} />
            ) : (
                <p className="muted">Не привязан</p>
            )}

            <h3>Кольцо</h3>
            {ring ? (
                <Rows rows={[
                    ['ID', ring.id],
                    ['Название', ring.name],
                    ['Вес', ring.weight],
                ]} />
            ) : (
                <p className="muted">Нет кольца</p>
            )}
        </>
    )
}

interface Props {
    id: number
    onClose: () => void
    onEdit: () => void
}

export default function CreatureViewDialog({ id, onClose, onEdit }: Props) {
    const { data, error } = useCreature(id)
    const gone = isNotFound(error)

    return (
        <Modal onClose={onClose}>
            <div className="dialog-head"><h2>Существо #{id}</h2></div>

            <div className="dialog-body">
                {gone && <div className="banner error">Это существо удалено</div>}
                {!gone && error && <div className="banner error">{error.message}</div>}
                {!data && !error && <p className="muted">Загрузка…</p>}
                {data && !gone && <Details c={data} />}
            </div>

            <div className="dialog-foot">
                <button type="button" disabled={!data || gone} onClick={onEdit}>Изменить</button>
                <button type="button" className="secondary" onClick={onClose}>Закрыть</button>
            </div>
        </Modal>
    )
}