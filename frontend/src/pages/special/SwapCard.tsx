import { useState, type FormEvent } from 'react'
import { useSwapRings } from '../../api/special'
import Field from '../../components/Field'
import { POSITIVE_INT, blockKeys } from '../../lib/inputs'
import { useToast } from '../../toast/context'
import CreatureResultTable from './CreatureResultTable'

function parseId(text: string): number | null {
    const t = text.trim()
    if (t === '') return null
    const n = Number(t)
    return Number.isSafeInteger(n) && n > 0 ? n : null
}

interface Errors {
    first?: string
    second?: string
}

export default function SwapCard() {
    const toast = useToast()
    const swap = useSwapRings()
    const [first, setFirst] = useState('')
    const [second, setSecond] = useState('')
    const [errors, setErrors] = useState<Errors>({})

    function submit(e: FormEvent) {
        e.preventDefault()
        const firstId = parseId(first)
        const secondId = parseId(second)

        const next: Errors = {}
        if (firstId === null) next.first = 'Укажите целый id больше 0'
        if (secondId === null) next.second = 'Укажите целый id больше 0'
        else if (secondId === firstId) next.second = 'Нужны два разных персонажа'
        setErrors(next)
        if (firstId === null || secondId === null || next.second) return

        swap.mutate(
            { firstId, secondId },
            { onSuccess: () => toast('Кольца обменяны', 'success') },
        )
    }

    return (
        <article className="card">
            <h2>Обмен кольцами</h2>
            <p className="hint">Два персонажа меняются кольцами. ID можно посмотреть в таблице существ.</p>

            <form className="op-form" noValidate onSubmit={submit}>
                <Field label="ID первого" error={errors.first}>
                    <input
                        type="number" step="1" min="1"
                        value={first}
                        onKeyDown={blockKeys(POSITIVE_INT)}
                        onChange={e => {
                            setFirst(e.target.value)
                            setErrors(prev => ({ ...prev, first: undefined }))
                        }}
                    />
                </Field>
                <Field label="ID второго" error={errors.second}>
                    <input
                        type="number" step="1" min="1"
                        value={second}
                        onKeyDown={blockKeys(POSITIVE_INT)}
                        onChange={e => {
                            setSecond(e.target.value)
                            setErrors(prev => ({ ...prev, second: undefined }))
                        }}
                    />
                </Field>
                <button type="submit" className="primary" disabled={swap.isPending}>Обменять</button>
            </form>

            <div className="op-result">
                {swap.error && <div className="banner error">{swap.error.message}</div>}
                {swap.data && (
                    <>
                        <div className="banner success">Обмен выполнен. Кольца теперь такие:</div>
                        <CreatureResultTable items={swap.data} />
                    </>
                )}
            </div>
        </article>
    )
}