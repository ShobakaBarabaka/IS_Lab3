import type { ImportError } from './types'

export class ApiError extends Error {
    status: number
    fieldErrors: Record<string, string>
    errors: ImportError[]
    operationId: number | null

    constructor(
        status: number,
        message: string,
        fieldErrors: Record<string, string> = {},
        errors: ImportError[] = [],
        operationId: number | null = null,
    ) {
        super(message)
        this.status = status
        this.fieldErrors = fieldErrors
        this.errors = errors
        this.operationId = operationId
    }
}

function toRelative(url: string): string {
    return url.startsWith('/') ? url.slice(1) : url
}

interface ErrorBody {
    message?: string
    fieldErrors?: Record<string, string>
    errors?: ImportError[]
    operationId?: number | null
}

async function request<T>(method: string, url: string, body?: unknown): Promise<T> {
    const raw = body instanceof URLSearchParams || body instanceof FormData
    let res: Response
    try {
        res = await fetch(toRelative(url), {
            method,
            headers: body !== undefined && !raw ? { 'Content-Type': 'application/json' } : undefined,
            body: body === undefined ? undefined : raw ? (body as BodyInit) : JSON.stringify(body),
        })
    } catch {
        throw new ApiError(0, 'Сервер недоступен')
    }

    if (res.status === 204) return undefined as T

    let data: ErrorBody | null = null
    try {
        data = await res.json()
    } catch {}

    if (!res.ok) {
        throw new ApiError(
            res.status,
            data?.message ?? res.statusText,
            data?.fieldErrors ?? {},
            data?.errors ?? [],
            data?.operationId ?? null,
        )
    }
    return data as T
}

async function requestBlob(url: string): Promise<Blob> {
    let res: Response
    try {
        res = await fetch(toRelative(url))
    } catch {
        throw new ApiError(0, 'Сервер недоступен')
    }
    if (!res.ok) {
        let data: ErrorBody | null = null
        try {
            data = await res.json()
        } catch {}
        throw new ApiError(res.status, data?.message ?? res.statusText)
    }
    return res.blob()
}

export const api = {
    getBlob: (url: string) => requestBlob(url),
    get: <T>(url: string) => request<T>('GET', url),
    post: <T>(url: string, body?: unknown) => request<T>('POST', url, body ?? {}),
    postForm: (url: string, fields: Record<string, string>) =>
        request<void>('POST', url, new URLSearchParams(fields)),
    postFormData: <T>(url: string, data: FormData) => request<T>('POST', url, data),
    put: <T>(url: string, body: unknown) => request<T>('PUT', url, body),
    del: (url: string) => request<void>('DELETE', url),
}

export function isNotFound(error: unknown): boolean {
    return error instanceof ApiError && error.status === 404
}