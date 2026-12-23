import { useState } from 'react'
import { useDestroyElfCities } from '../../api/special'
import Modal from '../../components/Modal'
import { useToast } from '../../toast/context'

export default function DestroyCard() {
    const toast = useToast()
    const destroy = useDestroyElfCities()
    const [open, setOpen] = useState(false)

    function confirm() {
        destroy.mutate(undefined, {
            onSuccess: r => {
                if (r.citiesDeleted > 0) toast('Города эльфов уничтожены', 'success')
            },
            onSettled: () => setOpen(false),
        })
    }

    return (
        <article className="card">
            <h2>Уничтожить города эльфов</h2>
            <p className="hint">
                Удаляются все города, где правитель ELF. Существа из них остаются, но теряют город.
            </p>

            <div className="op-form">
                <button type="button" className="danger" onClick={() => setOpen(true)}>Уничтожить…</button>
            </div>

            <div className="op-result">
                {destroy.error && <div className="banner error">{destroy.error.message}</div>}
                {destroy.data && destroy.data.citiesDeleted === 0 && (
                    <div className="banner warn">Городов с правителем ELF нет, ничего не удалено</div>
                )}
                {destroy.data && destroy.data.citiesDeleted > 0 && (
                    <div className="banner success">
                        Удалено городов: {destroy.data.citiesDeleted}.
                        Существ осталось без города: {destroy.data.creaturesAffected}.
                    </div>
                )}
            </div>

            {open && (
                <Modal onClose={() => setOpen(false)} busy={destroy.isPending}>
                    <div className="dialog-head"><h2>Уничтожить города эльфов</h2></div>
                    <div className="dialog-body">
                        <p>
                            Все города с правителем ELF будут удалены безвозвратно. Существа, которые в них
                            жили, останутся без города. Продолжить?
                        </p>
                    </div>
                    <div className="dialog-foot">
                        <button type="button" className="secondary" onClick={() => setOpen(false)}>Отмена</button>
                        <button type="button" className="danger" disabled={destroy.isPending} onClick={confirm}>
                            Уничтожить
                        </button>
                    </div>
                </Modal>
            )}
        </article>
    )
}