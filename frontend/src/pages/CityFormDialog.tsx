import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { useCity, useSaveCity } from '../api/cities'
import { ApiError } from '../api/client'
import { CREATURE_TYPES, type City } from '../api/types'
import Field from '../components/Field'
import Modal from '../components/Modal'
import { POSITIVE_INT, blockKeys } from '../lib/inputs'
import { applyServerError } from '../lib/serverErrors'
import { useEditSnapshot, type ExternalState } from '../lib/useEditSnapshot'
import { useToast } from '../toast/context'
import {
    CITY_FIELDS,
    citySchema,
    toCityFormValues,
    toCityRequest,
    type CityFormValues,
} from './cityFormSchema'

interface DialogProps {
    id: number | null // null: создание
    onClose: () => void
}

export default function CityFormDialog({ id, onClose }: DialogProps) {
    const city = useCity(id)
    const { initial, external } = useEditSnapshot(id !== null, city.data, city.error)

    const title = id === null ? 'Новый город' : `Изменение города #${id}`
    const ready = id === null || initial !== null

    return (
        <Modal onClose={onClose}>
            {ready ? (
                <CityForm id={id} title={title} initial={initial} external={external} onClose={onClose} />
            ) : (
                <>
                    <div className="dialog-head"><h2>{title}</h2></div>
                    <div className="dialog-body">
                        {city.error ? (
                            <div className="banner error">{city.error.message}</div>
                        ) : (
                            <p className="muted">Загрузка…</p>
                        )}
                    </div>
                    <div className="dialog-foot">
                        <button type="button" className="secondary" onClick={onClose}>Закрыть</button>
                    </div>
                </>
            )}
        </Modal>
    )
}

interface FormProps {
    id: number | null
    title: string
    initial: City | null
    external: ExternalState
    onClose: () => void
}

function CityForm({ id, title, initial, external, onClose }: FormProps) {
    const toast = useToast()
    const save = useSaveCity(id)
    const [banner, setBanner] = useState<string | null>(null)
    const [gone, setGone] = useState(false)

    const { register, handleSubmit, setError, setFocus, formState: { errors } } =
        useForm<CityFormValues>({
            resolver: zodResolver(citySchema),
            defaultValues: toCityFormValues(initial),
        })

    const onSubmit = handleSubmit(async values => {
        setBanner(null)
        try {
            await save.mutateAsync({ ...toCityRequest(values), version: initial?.version ?? null })
            toast(id === null ? 'Город создан' : 'Город обновлён', 'success')
            onClose()
        } catch (err) {
            if (id !== null && err instanceof ApiError && err.status === 404) {
                setGone(true)
                return
            }
            setBanner(applyServerError(err, CITY_FIELDS, setError, setFocus))
        }
    })

    const deleted = external === 'deleted' || gone

    return (
        <form noValidate onSubmit={onSubmit}>
            <div className="dialog-head"><h2>{title}</h2></div>

            <div className="dialog-body">
                {deleted && (
                    <div className="banner error">Этот город уже удалён. Сохранение невозможно.</div>
                )}
                {!deleted && banner && <div className="banner error">{banner}</div>}
                {!deleted && !save.isPending && external === 'changed' && (
                    <div className="banner warn">
                        Данные изменены другим пользователем. Если сохранить форму, их изменения будут перезаписаны.
                    </div>
                )}

                <div className="form-grid">
                    <Field label="Название *" wide error={errors.name?.message}>
                        <input type="text" maxLength={255} autoComplete="off" {...register('name')} />
                    </Field>

                    <Field label="Площадь * (больше 0)" error={errors.area?.message}>
                        <input type="number" step="1" {...register('area')} onKeyDown={blockKeys(POSITIVE_INT)} />
                    </Field>
                    <Field label="Население * (больше 0)" error={errors.population?.message}>
                        <input type="number" step="1" {...register('population')} onKeyDown={blockKeys(POSITIVE_INT)} />
                    </Field>

                    <Field label="Дата основания" error={errors.establishmentDate?.message}>
                        <input type="datetime-local" {...register('establishmentDate')} />
                    </Field>
                    <Field label="Правитель *" error={errors.governor?.message}>
                        <select {...register('governor')}>
                            <option value="">— выберите —</option>
                            {CREATURE_TYPES.map(t => (
                                <option key={t} value={t}>{t}</option>
                            ))}
                        </select>
                    </Field>

                    <Field label="Плотность населения (больше 0)" error={errors.populationDensity?.message}>
                        <input type="number" step="1" {...register('populationDensity')} onKeyDown={blockKeys(POSITIVE_INT)} />
                    </Field>
                    <label className="field check">
                        <input type="checkbox" {...register('capital')} />
                        Столица
                    </label>
                </div>
            </div>

            <div className="dialog-foot">
                <button type="button" className="secondary" onClick={onClose}>Отмена</button>
                <button type="submit" className="primary" disabled={save.isPending || deleted}>
                    Сохранить
                </button>
            </div>
        </form>
    )
}