import { z } from 'zod'
import type { City, CityRequest, CreatureType } from '../api/types'
import { fromLocalInput, toLocalInput } from '../lib/format'
import { numeric } from '../lib/numeric'

const INT_MAX = 2147483647

export const citySchema = z.object({
    name: z.string()
        .refine(v => v.trim().length > 0, 'Название города не может быть пустым')
        .refine(v => v.length <= 255, 'Название не длиннее 255 символов'),
    area: numeric({
        required: 'Площадь обязательна',
        integer: 'Площадь должна быть целым числом',
        greaterThan: 0,
        tooSmall: 'Площадь должна быть больше 0',
        max: INT_MAX,
        tooBig: `Площадь не больше ${INT_MAX}`,
    }),
    population: numeric({
        required: 'Население обязательно',
        integer: 'Население должно быть целым числом',
        greaterThan: 0,
        tooSmall: 'Население должно быть больше 0',
        max: INT_MAX,
        tooBig: `Население не больше ${INT_MAX}`,
    }),
    establishmentDate: z.string()
        .refine(v => v === '' || !Number.isNaN(new Date(v).getTime()), 'Некорректная дата'),
    governor: z.string().refine(v => v !== '', 'Правитель обязателен'),
    capital: z.boolean(),
    populationDensity: numeric({
        integer: 'Плотность населения должна быть целым числом',
        greaterThan: 0,
        tooSmall: 'Плотность населения должна быть больше 0',
    }),
})

export type CityFormValues = z.infer<typeof citySchema>

export const CITY_FIELDS = [
    'name', 'area', 'population', 'establishmentDate', 'governor', 'capital', 'populationDensity',
] as const

export function toCityFormValues(c: City | null): CityFormValues {
    return {
        name: c?.name ?? '',
        area: c ? String(c.area) : '',
        population: c ? String(c.population) : '',
        establishmentDate: toLocalInput(c?.establishmentDate),
        governor: c?.governor ?? '',
        capital: c?.capital ?? false,
        populationDensity: c?.populationDensity != null ? String(c.populationDensity) : '',
    }
}

/** Вызывается только после успешной проверки схемы, поэтому Number() здесь безопасен. */
export function toCityRequest(v: CityFormValues): CityRequest {
    return {
        name: v.name.trim(),
        area: Number(v.area),
        population: Number(v.population),
        establishmentDate: fromLocalInput(v.establishmentDate),
        governor: v.governor as CreatureType,
        capital: v.capital,
        populationDensity: v.populationDensity.trim() === '' ? null : Number(v.populationDensity),
    }
}