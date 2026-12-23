import { useState, type FormEvent } from 'react'
import { useNameSearch } from '../../api/special'
import Field from '../../components/Field'
import CreatureResultTable from './CreatureResultTable'

export default function SearchCard() {
    const [text, setText] = useState('')
    const [submitted, setSubmitted] = useState<string | null>(null)
    const [validation, setValidation] = useState<string>()

    const search = useNameSearch(submitted)

    function submit(e: FormEvent) {
        e.preventDefault()
        if (!text.trim()) {
            setValidation('Введите подстроку')
            return
        }
        if (text === submitted) void search.refetch()
        else setSubmitted(text)
    }

    return (
        <article className="card wide">
            <h2>Поиск по подстроке в имени</h2>
            <p className="hint">Регистр учитывается: подстрока «fro» не найдёт «Frodo».</p>

            <form className="op-form" noValidate onSubmit={submit}>
                <Field label="Подстрока" error={validation}>
                    <input
                        type="text"
                        autoComplete="off"
                        value={text}
                        onChange={e => {
                            setText(e.target.value)
                            setValidation(undefined)
                        }}
                    />
                </Field>
                <button type="submit" className="primary">Найти</button>
            </form>

            <div className="op-result">
                {search.error && <div className="banner error">{search.error.message}</div>}
                {search.data && search.data.length === 0 && <p className="muted">Ничего не найдено</p>}
                {search.data && search.data.length > 0 && (
                    <>
                        <CreatureResultTable items={search.data} />
                        <p className="total">Найдено: {search.data.length}</p>
                    </>
                )}
            </div>
        </article>
    )
}