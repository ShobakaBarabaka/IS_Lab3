import { useState, type FormEvent } from 'react'
import { useRings } from '../../api/rings'
import { useRingCount } from '../../api/special'
import Field from '../../components/Field'

export default function CountCard() {
    const rings = useRings()
    const [ringId, setRingId] = useState('')
    const [submitted, setSubmitted] = useState<number | null>(null)
    const [validation, setValidation] = useState<string>()

    const list = rings.data
    const selected = list?.some(r => String(r.id) === ringId) ? ringId : ''
    const submittedRing = list?.find(r => r.id === submitted)
    const ringGone = submitted !== null && list !== undefined && !submittedRing

    const count = useRingCount(submittedRing ? submitted : null)

    function submit(e: FormEvent) {
        e.preventDefault()
        if (!selected) {
            setValidation('Выберите кольцо')
            return
        }
        const id = Number(selected)
        if (id === submitted) void count.refetch()
        else setSubmitted(id)
    }

    return (
        <article className="card">
            <h2>Количество существ с заданным кольцом</h2>
            <p className="hint">Считаются существа, у которых выбрано именно это кольцо.</p>

            <form className="op-form" noValidate onSubmit={submit}>
                <Field label="Кольцо" error={validation}>
                    <select
                        value={selected}
                        onChange={e => {
                            setRingId(e.target.value)
                            setValidation(undefined)
                        }}
                    >
                        <option value="">— выберите кольцо —</option>
                        {list?.map(r => (
                            <option key={r.id} value={String(r.id)}>
                                {r.name}, вес {r.weight} (id {r.id})
                            </option>
                        ))}
                    </select>
                </Field>
                <button type="submit" className="primary">Посчитать</button>
            </form>

            <div className="op-result">
                {ringGone && <p className="muted">Выбранное кольцо удалено</p>}
                {!ringGone && count.error && <div className="banner error">{count.error.message}</div>}
                {!ringGone && count.data && submittedRing && (
                    <div className="banner success">
                        Существ с кольцом «{submittedRing.name} (id {submittedRing.id})»: {count.data.count}
                    </div>
                )}
            </div>
        </article>
    )
}