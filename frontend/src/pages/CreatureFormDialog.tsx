import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { useCities } from '../api/cities'
import { ApiError, isNotFound } from '../api/client'
import { useCreature, useSaveCreature } from '../api/creatures'
import { useRings } from '../api/rings'
import { CREATURE_TYPES, type City, type Creature, type Ring } from '../api/types'
import Field from '../components/Field'
import Modal from '../components/Modal'
import { POSITIVE_FLOAT, POSITIVE_INT, SIGNED_INT, blockKeys } from '../lib/inputs'
import { useToast } from '../toast/context'
import {
    SERVER_FIELD,
    creatureSchema,
    toFormValues,
    toRequest,
    type CreatureFormValues,
} from './creatureFormSchema'

type ExternalState = 'none' | 'changed' | 'deleted'

interface DialogProps {
    id: number | null
    onClose: () => void
}

export default function CreatureFormDialog({ id, onClose }: DialogProps) {
    const cities = useCities()
    const rings = useRings()
    const creature = useCreature(id)

    const [initial, setInitial] = useState<Creature | null>(null)
    if (id !== null && initial === null && creature.data) setInitial(creature.data)

    const title = id === null ? 'Новое существо' : `Изменение существа #${id}`

    const cityList = cities.data
    const ringList = rings.data
    const ready = cityList !== undefined && ringList !== undefined && (id === null || initial !== null)

    let external: ExternalState = 'none'
    if (id !== null && initial !== null) {
        if (isNotFound(creature.error)) external = 'deleted'
        else if (creature.data && JSON.stringify(creature.data) !== JSON.stringify(initial)) {
            external = 'changed'
        }
    }

    return (
        <Modal onClose={onClose}>
            {ready ? (
                <CreatureForm
                    id={id}
                    title={title}
                    initial={initial}
                    cities={cityList}
                    rings={ringList}
                    external={external}
                    onClose={onClose}
                />
            ) : (
                <>
                    <div className="dialog-head"><h2>{title}</h2></div>
                    <div className="dialog-body">
                        {cities.error ?? rings.error ?? creature.error ? (
                            <div className="banner error">
                                {(cities.error ?? rings.error ?? creature.error)?.message}
                            </div>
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
    initial: Creature | null
    cities: City[]
    rings: Ring[]
    external: ExternalState
    onClose: () => void
}

function CreatureForm({ id, title, initial, cities, rings, external, onClose }: FormProps) {
    const toast = useToast()
    const save = useSaveCreature(id)
    const [banner, setBanner] = useState<string | null>(null)
    const [gone, setGone] = useState(false) // сервер ответил 404 при сохранении

    const {
        register, handleSubmit, setError, setFocus, setValue, getValues,
        formState: { errors },
    } = useForm<CreatureFormValues>({
        resolver: zodResolver(creatureSchema),
        defaultValues: toFormValues(initial),
    })

    // выбранный город или кольцо удалили, пока форма открыта: сбрасываем выбор
    useEffect(() => {
        const current = getValues('creatureLocationId')
        if (current && !cities.some(c => String(c.id) === current)) {
            setValue('creatureLocationId', '')
            setError('creatureLocationId', { type: 'lookup', message: 'Выбранный город был удалён, выберите другой' })
        }
    }, [cities, getValues, setValue, setError])

    useEffect(() => {
        const current = getValues('ringId')
        if (current && !rings.some(r => String(r.id) === current)) {
            setValue('ringId', '')
            setError('ringId', { type: 'lookup', message: 'Выбранное кольцо было удалено, выберите другое' })
        }
    }, [rings, getValues, setValue, setError])

    function showServerError(err: unknown) {
        if (!(err instanceof ApiError)) {
            setBanner('Не удалось сохранить')
            return
        }
        if (id !== null && err.status === 404) {
            setGone(true)
            return
        }

        const unmatched: string[] = []
        let focused = false
        for (const [key, message] of Object.entries(err.fieldErrors)) {
            const field = SERVER_FIELD[key]
            if (!field) {
                unmatched.push(message)
                continue
            }
            setError(field, { type: 'server', message })
            if (!focused) {
                setFocus(field)
                focused = true
            }
        }
        if (unmatched.length > 0) setBanner(unmatched.join('; '))
        else if (!focused) setBanner(err.message)
    }

    const onSubmit = handleSubmit(async values => {
        setBanner(null)
        try {
            await save.mutateAsync({ ...toRequest(values), version: initial?.version ?? null })
            toast(id === null ? 'Существо создано' : 'Существо обновлено', 'success')
            onClose()
        } catch (err) {
            showServerError(err)
        }
    })

    const deleted = external === 'deleted' || gone

    return (
        <form noValidate onSubmit={onSubmit}>
            <div className="dialog-head"><h2>{title}</h2></div>

            <div className="dialog-body">
                {deleted && (
                    <div className="banner error">Это существо уже удалено. Сохранение невозможно.</div>
                )}
                {!deleted && banner && <div className="banner error">{banner}</div>}
                {!deleted && !save.isPending && external === 'changed' && (
                    <div className="banner warn">
                        Данные изменены другим пользователем. Если сохранить форму, их изменения будут перезаписаны.
                    </div>
                )}

                <div className="form-grid">
                    <Field label="Имя *" wide error={errors.name?.message}>
                        <input type="text" maxLength={255} autoComplete="off" {...register('name')} />
                    </Field>

                    <Field label="Координата X * (больше -943)" error={errors.x?.message}>
                        <input type="number" step="any" {...register('x')} onKeyDown={blockKeys(['e', 'E', '+'])} />
                    </Field>
                    <Field label="Координата Y * (больше -522)" error={errors.y?.message}>
                        <input type="number" step="1" {...register('y')} onKeyDown={blockKeys(SIGNED_INT)} />
                    </Field>

                    <Field label="Возраст" error={errors.age?.message}>
                        <input type="number" step="1" {...register('age')} onKeyDown={blockKeys(POSITIVE_INT)} />
                    </Field>
                    <Field label="Тип *" error={errors.creatureType?.message}>
                        <select {...register('creatureType')}>
                            <option value="">— выберите —</option>
                            {CREATURE_TYPES.map(t => (
                                <option key={t} value={t}>{t}</option>
                            ))}
                        </select>
                    </Field>

                    <Field label="Уровень атаки * (больше 0)" error={errors.attackLevel?.message}>
                        <input type="number" step="any" {...register('attackLevel')} onKeyDown={blockKeys(POSITIVE_FLOAT)} />
                    </Field>
                    <Field label="Уровень защиты * (больше 0)" error={errors.defenseLevel?.message}>
                        <input type="number" step="1" {...register('defenseLevel')} onKeyDown={blockKeys(POSITIVE_INT)} />
                    </Field>

                    <Field label="Город" error={errors.creatureLocationId?.message}>
                        <select {...register('creatureLocationId')}>
                            <option value="">— нет —</option>
                            {cities.map(c => (
                                <option key={c.id} value={String(c.id)}>{c.name} (id {c.id})</option>
                            ))}
                        </select>
                    </Field>
                    <Field label="Кольцо" error={errors.ringId?.message}>
                        <select {...register('ringId')}>
                            <option value="">— нет —</option>
                            {rings.map(r => (
                                <option key={r.id} value={String(r.id)}>{r.name}, вес {r.weight} (id {r.id})</option>
                            ))}
                        </select>
                    </Field>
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