import { z } from 'zod'

export interface NumericRules {
    required?: string
    integer?: string
    greaterThan: number
    tooSmall: string
    max?: number
    tooBig?: string
}

export function numeric(r: NumericRules) {
    return z.string().superRefine((value, ctx) => {
        const text = value.trim()
        if (text === '') {
            if (r.required) ctx.addIssue({ code: 'custom', message: r.required })
            return
        }
        const n = Number(text)
        if (!Number.isFinite(n)) {
            ctx.addIssue({ code: 'custom', message: 'Введите число' })
        } else if (r.integer && !Number.isSafeInteger(n)) {
            ctx.addIssue({ code: 'custom', message: r.integer })
        } else if (n <= r.greaterThan) {
            ctx.addIssue({ code: 'custom', message: r.tooSmall })
        } else if (r.max !== undefined && n > r.max) {
            ctx.addIssue({ code: 'custom', message: r.tooBig ?? 'Слишком большое значение' })
        }
    })
}