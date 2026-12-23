const SIZES = [5, 10, 20, 50]

interface Props {
    page: number
    totalPages: number
    totalElements: number
    size: number
    onPage: (page: number) => void
    onSize: (size: number) => void
}

export default function Pager({ page, totalPages, totalElements, size, onPage, onSize }: Props) {
    return (
        <div className="pager">
            <button type="button" className="secondary" disabled={page <= 0} onClick={() => onPage(page - 1)}>
                ← Назад
            </button>
            <span>
        Страница {page + 1} из {Math.max(totalPages, 1)} (всего: {totalElements})
      </span>
            <button
                type="button"
                className="secondary"
                disabled={page + 1 >= totalPages}
                onClick={() => onPage(page + 1)}
            >
                Вперёд →
            </button>
            <label className="page-size">
                На странице
                <select value={size} onChange={e => onSize(Number(e.target.value))}>
                    {SIZES.map(s => (
                        <option key={s} value={s}>{s}</option>
                    ))}
                </select>
            </label>
        </div>
    )
}