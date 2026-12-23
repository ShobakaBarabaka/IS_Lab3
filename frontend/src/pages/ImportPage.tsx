import { useRef, useState, type ChangeEvent, type FormEvent } from 'react'
import { useCurrentUser } from '../api/auth'
import { ApiError } from '../api/client'
import { downloadImportFile, useImportFile, useImportHistory } from '../api/imports'
import type { ImportOperation, ImportStatus } from '../api/types'
import Field from '../components/Field'
import Pager from '../components/Pager'
import { formatDate } from '../lib/format'
import { useToast } from '../toast/context'


const MAX_BYTES = 5 * 1024 * 1024

const STATUS_TEXT: Record<ImportStatus, string> = {
    IN_PROGRESS: 'Выполняется',
    SUCCESS: 'Успешно',
    FAILED: 'Ошибка',
}

const SAMPLE = `[
  {
    "name": "Frodo",
    "coordinates": { "x": 10.5, "y": 20 },
    "age": 50,
    "creatureType": "HOBBIT",
    "attackLevel": 3.5,
    "defenseLevel": 4,
    "creatureLocation": {
      "name": "Shire", "area": 100, "population": 5000,
      "establishmentDate": "2020-01-01T00:00:00Z",
      "governor": "HOBBIT", "capital": false, "populationDensity": 50
    },
    "ring": { "name": "The One Ring", "weight": 1.5 }
  }
]`

export default function ImportPage() {
    const toast = useToast()
    const me = useCurrentUser()
    const upload = useImportFile()

    const [file, setFile] = useState<File | null>(null)
    const [fileError, setFileError] = useState<string>()
    const [page, setPage] = useState(0)
    const [size, setSize] = useState(10)
    const inputRef = useRef<HTMLInputElement>(null)

    const history = useImportHistory(page, size)
    const isAdmin = me.data?.role === 'ADMIN'

    async function download(op: ImportOperation) {
        try {
            await downloadImportFile(op)
        } catch (e) {
            toast(e instanceof Error ? e.message : 'Не удалось скачать файл', 'error')
        }
    }

    function pick(e: ChangeEvent<HTMLInputElement>) {
        upload.reset()
        setFileError(undefined)
        setFile(e.target.files?.[0] ?? null)
    }

    function submit(e: FormEvent) {
        e.preventDefault()
        if (!file) {
            setFileError('Выберите файл')
            return
        }
        if (file.size > MAX_BYTES) {
            setFileError('Файл больше 5 МБ')
            return
        }
        upload.mutate(file, {
            onSuccess: result => {
                toast(`Импортировано существ: ${result.importedCount}`, 'success')
                setFile(null)
                if (inputRef.current) inputRef.current.value = ''
            },
        })
    }

    const error = upload.error instanceof ApiError ? upload.error : null

    return (
        <section>
            <div className="card">
                <h2>Импорт существ из JSON</h2>
                <p className="hint">
                    Файл содержит массив существ. Город и кольцо задаются прямо в записи. Если хотя бы одна
                    запись неверна, не будет создано ничего.
                </p>

                <form className="op-form" noValidate onSubmit={submit}>
                    <Field label="Файл (.json, до 5 МБ)" error={fileError}>
                        <input ref={inputRef} type="file" accept=".json,application/json" onChange={pick} />
                    </Field>
                    <button type="submit" className="primary" disabled={upload.isPending}>
                        {upload.isPending ? 'Загрузка…' : 'Импортировать'}
                    </button>
                </form>

                <details className="sample">
                    <summary>Пример файла</summary>
                    <pre>{SAMPLE}</pre>
                </details>

                {upload.data && (
                    <div className="banner success">
                        Операция #{upload.data.operationId}: создано существ {upload.data.importedCount}
                    </div>
                )}

                {error && (
                    <>
                        <div className="banner error">
                            {error.message}
                            {error.operationId !== null && ` (операция #${error.operationId})`}
                        </div>
                        {error.errors.length > 0 && (
                            <div className="table-wrap import-errors">
                                <table>
                                    <thead>
                                    <tr><th>Запись</th><th>Поле</th><th>Ошибка</th></tr>
                                    </thead>
                                    <tbody>
                                    {error.errors.map((e, i) => (
                                        <tr key={i}>
                                            <td>{e.row === 0 ? 'файл' : e.row}</td>
                                            <td>{e.field}</td>
                                            <td>{e.message}</td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </>
                )}
            </div>

            <h2 className="section-title">История импорта</h2>
            <p className="muted">
                {isAdmin ? 'Вы администратор: показаны операции всех пользователей.' : 'Показаны только ваши операции.'}
            </p>

            {history.error && <div className="banner error">{history.error.message}</div>}

            <div className={`table-wrap${history.isFetching ? ' loading' : ''}`}>
                <table>
                    <thead>
                    <tr>
                        <th>ID</th><th>Статус</th><th>Пользователь</th><th>Добавлено объектов</th>
                        <th>Файл</th><th>Скачать</th><th>Начало</th><th>Сообщение</th>
                    </tr>
                    </thead>
                    <tbody>
                    {!history.data && !history.error && (
                        <tr><td className="empty" colSpan={8}>Загрузка…</td></tr>
                    )}
                    {history.data?.content.length === 0 && (
                        <tr><td className="empty" colSpan={8}>Операций пока нет</td></tr>
                    )}
                    {history.data?.content.map(o => (
                        <tr key={o.id}>
                            <td>{o.id}</td>
                            <td>{STATUS_TEXT[o.status]}</td>
                            <td>{o.username}</td>
                            <td>{o.status === 'SUCCESS' ? o.importedCount : '—'}</td>
                            <td>{o.fileName ?? ''}</td>
                            <td>
                                {o.fileState === 'STORED' && (
                                    <button type="button" onClick={() => void download(o)}>Скачать</button>
                                )}
                                {o.fileState === 'PENDING' && <span className="muted">сохраняется…</span>}
                                {o.fileState === 'NONE' && <span className="muted">—</span>}
                            </td>
                            <td>{formatDate(o.startedAt)}</td>
                            <td className="wrap">{o.errorMessage ?? ''}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>

            <Pager
                page={page}
                totalPages={history.data?.totalPages ?? 0}
                totalElements={history.data?.totalElements ?? 0}
                size={size}
                onPage={setPage}
                onSize={s => { setSize(s); setPage(0) }}
            />
        </section>
    )
}