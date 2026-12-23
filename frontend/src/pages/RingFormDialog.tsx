import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { ApiError } from '../api/client'
import { useRing, useSaveRing } from '../api/rings'
import type { Ring } from '../api/types'
import Field from '../components/Field'
import Modal from '../components/Modal'
import { POSITIVE_FLOAT, blockKeys } from '../lib/inputs'
import { applyServerError } from '../lib/serverErrors'
import { useEditSnapshot, type ExternalState } from '../lib/useEditSnapshot'
import { useToast } from '../toast/context'
import {
    RING_FIELDS,
    ringSchema,
    toRingFormValues,
    toRingRequest,
    type RingFormValues,
} from './ringFormSchema'

interface DialogProps {
    id: number | null // null: создание
    onClose: () => void
}

export default function RingFormDialog({ id, onClose }: DialogProps) {
    const ring = useRing(id)
    const { initial, external } = useEditSnapshot(id !== null, ring.data, ring.error)

    const title = id === null ? 'Новое кольцо' : `Изменение кольца #${id}`
    const ready = id === null || initial !== null

    return (
        <Modal onClose={onClose}>
            {ready ? (
                <RingForm id={id} title={title} initial={initial} external={external} onClose={onClose} />
            ) : (
                <>
                    <div className="dialog-head"><h2>{title}</h2></div>
                    <div className="dialog-body">
                        {ring.error ? (
                            <div className="banner error">{ring.error.message}</div>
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
    initial: Ring | null
    external: ExternalState
    onClose: () => void
}

function RingForm({ id, title, initial, external, onClose }: FormProps) {
    const toast = useToast()
    const save = useSaveRing(id)
    const [banner, setBanner] = useState<string | null>(null)
    const [gone, setGone] = useState(false) // сервер ответил 404 при сохранении

    const { register, handleSubmit, setError, setFocus, formState: { errors } } =
        useForm<RingFormValues>({
            resolver: zodResolver(ringSchema),
            defaultValues: toRingFormValues(initial),
        })

    const onSubmit = handleSubmit(async values => {
        setBanner(null)
        try {
            await save.mutateAsync({ ...toRingRequest(values), version: initial?.version ?? null })
            toast(id === null ? 'Кольцо создано' : 'Кольцо обновлено', 'success')
            onClose()
        } catch (err) {
            if (id !== null && err instanceof ApiError && err.status === 404) {
                setGone(true)
                return
            }
            setBanner(applyServerError(err, RING_FIELDS, setError, setFocus))
        }
    })

    const deleted = external === 'deleted' || gone

    return (
        <form noValidate onSubmit={onSubmit}>
            <div className="dialog-head"><h2>{title}</h2></div>

            <div className="dialog-body">
                {deleted && (
                    <div className="banner error">Это кольцо уже удалено. Сохранение невозможно.</div>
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
                    <Field label="Вес * (больше 0)" error={errors.weight?.message}>
                        <input type="number" step="any" {...register('weight')} onKeyDown={blockKeys(POSITIVE_FLOAT)} />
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