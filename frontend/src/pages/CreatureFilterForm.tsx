import { useState, type FormEvent } from 'react'
import { EMPTY_FILTER, type CreatureFilter } from '../api/creatures'
import { CREATURE_TYPES, type CreatureType } from '../api/types'

interface Props {
    onApply: (filter: CreatureFilter) => void
}

export default function CreatureFilterForm({ onApply }: Props) {
    const [draft, setDraft] = useState<CreatureFilter>(EMPTY_FILTER)

    function set<K extends keyof CreatureFilter>(key: K, value: CreatureFilter[K]) {
        setDraft(d => ({ ...d, [key]: value }))
    }

    function submit(e: FormEvent) {
        e.preventDefault()
        onApply({
            name: draft.name.trim(),
            creatureType: draft.creatureType,
            creatureLocationName: draft.creatureLocationName.trim(),
            ringName: draft.ringName.trim(),
        })
    }

    function reset() {
        setDraft(EMPTY_FILTER)
        onApply(EMPTY_FILTER)
    }

    return (
        <form className="filter" onSubmit={submit}>
            <label>
                Имя
                <input
                    type="text"
                    placeholder="точное совпадение"
                    value={draft.name}
                    onChange={e => set('name', e.target.value)}
                />
            </label>
            <label>
                Тип
                <select
                    value={draft.creatureType}
                    onChange={e => set('creatureType', e.target.value as CreatureType | '')}
                >
                    <option value="">любой</option>
                    {CREATURE_TYPES.map(t => (
                        <option key={t} value={t}>{t}</option>
                    ))}
                </select>
            </label>
            <label>
                Город
                <input
                    type="text"
                    placeholder="точное совпадение"
                    value={draft.creatureLocationName}
                    onChange={e => set('creatureLocationName', e.target.value)}
                />
            </label>
            <label>
                Кольцо
                <input
                    type="text"
                    placeholder="точное совпадение"
                    value={draft.ringName}
                    onChange={e => set('ringName', e.target.value)}
                />
            </label>
            <button type="submit">Применить</button>
            <button type="button" className="secondary" onClick={reset}>Сбросить</button>
        </form>
    )
}