import { useState } from 'react'
import { isNotFound } from '../api/client'

export type ExternalState = 'none' | 'changed' | 'deleted'

export function useEditSnapshot<T>(editing: boolean, data: T | undefined, error: unknown) {
    const [initial, setInitial] = useState<T | null>(null)
    if (editing && initial === null && data) setInitial(data)

    let external: ExternalState = 'none'
    if (editing && initial !== null) {
        if (isNotFound(error)) external = 'deleted'
        else if (data && JSON.stringify(data) !== JSON.stringify(initial)) external = 'changed'
    }
    return { initial, external }
}