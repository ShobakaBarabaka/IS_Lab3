import { useCurrentUser } from '../../api/auth'
import { useCacheStats, useToggleCacheStats } from '../../api/cacheStats'

export default function CacheStatsCard() {
    const me = useCurrentUser()
    const isAdmin = me.data?.role === 'ADMIN'
    const stats = useCacheStats(isAdmin)
    const toggle = useToggleCacheStats()

    if (!isAdmin) return null

    const data = stats.data
    const error = toggle.error ?? stats.error

    return (
        <article className="card wide">
            <h2>Статистика L2-кэша</h2>
            <div className="op-form">
                <button
                    type="button"
                    className={data?.enabled ? 'danger' : 'primary'}
                    disabled={!data || toggle.isPending}
                    onClick={() => data && toggle.mutate(!data.enabled)}
                >
                    {data?.enabled ? 'Выключить логирование' : 'Включить логирование'}
                </button>
                <span>Состояние: {data ? (data.enabled ? 'включено' : 'выключено') : '…'}</span>
            </div>

            <div className="op-result">
                {error && <div className="banner error">{error.message}</div>}
                {data && (
                    <div className="table-wrap">
                        <table>
                            <thead>
                            <tr><th>Регион</th><th>Hits</th><th>Misses</th><th>Puts</th></tr>
                            </thead>
                            <tbody>
                            {Object.entries(data.regions).map(([name, r]) => (
                                <tr key={name}>
                                    <td>{name}</td>
                                    <td>{r.hits}</td>
                                    <td>{r.misses}</td>
                                    <td>{r.puts}</td>
                                </tr>
                            ))}
                            <tr>
                                <td><b>Всего</b></td>
                                <td><b>{data.hits}</b></td>
                                <td><b>{data.misses}</b></td>
                                <td><b>{data.puts}</b></td>
                            </tr>
                            </tbody>
                        </table>
                    </div>
                )}
                {data && (
                    <p className="total">Доля попаданий: {(data.hitRatio * 100).toFixed(1)}%</p>
                )}
            </div>
        </article>
    )
}