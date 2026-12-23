import { useState } from 'react'
import { useAttackGroups } from '../../api/special'

export default function GroupCard() {
    const [shown, setShown] = useState(false)
    const groups = useAttackGroups(shown)

    const data = groups.data
    const total = data?.reduce((sum, g) => sum + g.count, 0) ?? 0

    function run() {
        if (shown) void groups.refetch()
        else setShown(true)
    }

    return (
        <article className="card">
            <h2>Группировка по уровню атаки</h2>
            <p className="hint">Сколько существ имеет каждое значение уровня атаки.</p>

            <div className="op-form">
                <button type="button" className="primary" disabled={groups.isFetching} onClick={run}>
                    Сгруппировать
                </button>
            </div>

            <div className="op-result">
                {groups.error && <div className="banner error">{groups.error.message}</div>}
                {data && data.length === 0 && <p className="muted">Существ пока нет</p>}
                {data && data.length > 0 && (
                    <>
                        <div className="table-wrap">
                            <table>
                                <thead>
                                <tr><th>Уровень атаки</th><th>Количество</th></tr>
                                </thead>
                                <tbody>
                                {data.map(g => (
                                    <tr key={g.attackLevel}>
                                        <td>{g.attackLevel}</td>
                                        <td>{g.count}</td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>
                        <p className="total">Групп: {data.length}, существ всего: {total}</p>
                    </>
                )}
            </div>
        </article>
    )
}