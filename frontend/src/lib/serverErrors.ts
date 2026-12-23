import type { FieldValues, Path, UseFormSetError, UseFormSetFocus } from 'react-hook-form'
import { ApiError } from '../api/client'

export function applyServerError<T extends FieldValues>(
    err: unknown,
    fields: readonly Path<T>[],
    setError: UseFormSetError<T>,
    setFocus: UseFormSetFocus<T>,
): string | null {
    if (!(err instanceof ApiError)) return 'Не удалось сохранить'

    const unmatched: string[] = []
    let matched = false
    for (const [key, message] of Object.entries(err.fieldErrors)) {
        const field = fields.find(f => f === key)
        if (field) {
            setError(field, { type: 'server', message })
            if (!matched) setFocus(field)
            matched = true
        } else {
            unmatched.push(message)
        }
    }
    if (unmatched.length > 0) return unmatched.join('; ')
    return matched ? null : err.message
}