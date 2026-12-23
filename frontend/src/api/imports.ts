import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { scheduleInvalidate } from '../realtime/invalidation'
import { api } from './client'
import type { ImportOperation, ImportResult, PageResponse } from './types'

export function useImportHistory(page: number, size: number) {
    return useQuery({
        queryKey: ['import', 'history', { page, size }],
        queryFn: () =>
            api.get<PageResponse<ImportOperation>>(`/api/import/history?page=${page}&size=${size}`),
        placeholderData: keepPreviousData,
    })
}

export async function downloadImportFile(op: ImportOperation): Promise<void> {
    const blob = await api.getBlob(`/api/import/${op.id}/file`)
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = op.fileName ?? `import-${op.id}.json`
    document.body.appendChild(link)
    link.click()
    link.remove()
    URL.revokeObjectURL(url)
}

export function useImportFile() {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: (file: File) => {
            const data = new FormData()
            data.append('file', file)
            return api.postFormData<ImportResult>('/api/import', data)
        },
        onSettled: () =>
            scheduleInvalidate(queryClient, ['import', 'creature', 'city', 'ring', 'special']),
    })
}