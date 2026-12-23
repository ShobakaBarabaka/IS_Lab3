import { z } from 'zod'
import type { Ring, RingRequest } from '../api/types'
import { numeric } from '../lib/numeric'

export const ringSchema = z.object({
    name: z.string()
        .refine(v => v.trim().length > 0, 'Название кольца не может быть пустым')
        .refine(v => v.length <= 255, 'Название не длиннее 255 символов'),
    weight: numeric({
        required: 'Вес обязателен',
        greaterThan: 0,
        tooSmall: 'Вес должен быть больше 0',
    }),
})

export type RingFormValues = z.infer<typeof ringSchema>

/** Ключи ошибок сервера совпадают с именами полей формы. */
export const RING_FIELDS = ['name', 'weight'] as const

export function toRingFormValues(r: Ring | null): RingFormValues {
    return {
        name: r?.name ?? '',
        weight: r ? String(r.weight) : '',
    }
}

export function toRingRequest(v: RingFormValues): RingRequest {
    return { name: v.name.trim(), weight: Number(v.weight) }
}