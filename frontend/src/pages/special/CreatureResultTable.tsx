import type { Creature, Ring } from '../../api/types'

const ringText = (r: Ring | null) => (r ? `${r.name} (id ${r.id})` : '—')

export default function CreatureResultTable({ items }: { items: Creature[] }) {
    return (
        <div className="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>ID</th><th>Имя</th><th>Тип</th><th>Город</th>
                    <th>Атака</th><th>Защита</th><th>Кольцо</th>
                </tr>
                </thead>
                <tbody>
                {items.map(c => (
                    <tr key={c.id}>
                        <td>{c.id}</td>
                        <td>{c.name}</td>
                        <td>{c.creatureType}</td>
                        <td>{c.creatureLocation?.name ?? '—'}</td>
                        <td>{c.attackLevel}</td>
                        <td>{c.defenseLevel}</td>
                        <td>{ringText(c.ring)}</td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    )
}