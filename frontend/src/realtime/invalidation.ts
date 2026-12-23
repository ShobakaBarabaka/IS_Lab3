import type { QueryClient } from '@tanstack/react-query'

const WINDOW_MS = 100

const pending = new Set<string>()
let timer: ReturnType<typeof setTimeout> | undefined

export function scheduleInvalidate(queryClient: QueryClient, keys: string[]) {
    for (const key of keys) pending.add(key)
    if (timer !== undefined) return

    timer = setTimeout(() => {
        const batch = [...pending]
        pending.clear()
        timer = undefined
        for (const key of batch) {
            void queryClient.invalidateQueries({ queryKey: [key] })
        }
    }, WINDOW_MS)
}