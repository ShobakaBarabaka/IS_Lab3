import { z } from 'zod'
import type { Creature, CreatureRequest, CreatureType } from '../api/types'
import { numeric } from '../lib/numeric'


export const creatureSchema = z.object({
    name: z.string()
        .refine(v => v.trim().length > 0, 'Имя не может быть пустым')
        .refine(v => v.length <= 255, 'Имя не длиннее 255 символов'),
    x: numeric({
        required: 'x обязателен',
        greaterThan: -943,
        tooSmall: 'x должен быть больше -943',
    }),
    y: numeric({
        required: 'y обязателен',
        integer: 'y должен быть целым числом',
        greaterThan: -522,
        tooSmall: 'y должен быть больше -522',
    }),
    age: numeric({
        integer: 'Возраст должен быть целым числом',
        greaterThan: 0,
        tooSmall: 'Возраст должен быть больше 0',
        max: 2147483647,
        tooBig: 'Слишком большой возраст',
    }),
    creatureType: z.string().refine(v => v !== '', 'Тип существа обязателен'),
    attackLevel: numeric({
        required: 'Уровень атаки обязателен',
        greaterThan: 0,
        tooSmall: 'Уровень атаки должен быть больше 0',
    }),
    defenseLevel: numeric({
        required: 'Уровень защиты обязателен',
        integer: 'Уровень защиты должен быть целым числом',
        greaterThan: 0,
        tooSmall: 'Уровень защиты должен быть больше 0',
    }),
    creatureLocationId: z.string(),
    ringId: z.string(),
})

export type CreatureFormValues = z.infer<typeof creatureSchema>

/** Ключи ошибок сервера (fieldErrors) -> поля формы. Остальные ключи пойдут в общий баннер. */
export const SERVER_FIELD: Record<string, keyof CreatureFormValues> = {
    name: 'name',
    'coordinates.x': 'x',
    'coordinates.y': 'y',
    age: 'age',
    creatureType: 'creatureType',
    attackLevel: 'attackLevel',
    defenseLevel: 'defenseLevel',
    creatureLocationId: 'creatureLocationId',
    ringId: 'ringId',
}

export function toFormValues(c: Creature | null): CreatureFormValues {
    return {
        name: c?.name ?? '',
        x: c ? String(c.coordinates.x) : '',
        y: c ? String(c.coordinates.y) : '',
        age: c?.age != null ? String(c.age) : '',
        creatureType: c?.creatureType ?? '',
        creatureLocationId: c?.creatureLocation ? String(c.creatureLocation.id) : '',
        attackLevel: c ? String(c.attackLevel) : '',
        defenseLevel: c ? String(c.defenseLevel) : '',
        ringId: c?.ring ? String(c.ring.id) : '',
    }
}

/** Вызывается только после успешной проверки схемы, поэтому Number() здесь безопасен. */
export function toRequest(v: CreatureFormValues): CreatureRequest {
    return {
        name: v.name.trim(),
        coordinates: { x: Number(v.x), y: Number(v.y) },
        age: v.age.trim() === '' ? null : Number(v.age),
        creatureType: v.creatureType as CreatureType,
        creatureLocationId: v.creatureLocationId ? Number(v.creatureLocationId) : null,
        attackLevel: Number(v.attackLevel),
        defenseLevel: Number(v.defenseLevel),
        ringId: v.ringId ? Number(v.ringId) : null,
    }
}