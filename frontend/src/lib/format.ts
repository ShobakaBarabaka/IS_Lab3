export function formatDate(iso: string | null | undefined): string {
    return iso ? new Date(iso).toLocaleString('ru-RU') : ''
}

export function toLocalInput(iso: string | null | undefined): string {
    if (!iso) return ''
    const d = new Date(iso)
    if (Number.isNaN(d.getTime())) return ''
    const p = (n: number) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}T${p(d.getHours())}:${p(d.getMinutes())}`
}

export function fromLocalInput(text: string): string | null {
    if (!text) return null
    const d = new Date(text)
    return Number.isNaN(d.getTime()) ? null : d.toISOString()
}