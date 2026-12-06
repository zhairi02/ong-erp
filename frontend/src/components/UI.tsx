import { useEffect, useRef, useState } from 'react';
import type { FormEvent, ReactNode } from 'react';
import { api, messageErreur } from '../lib/api';
import { statutLabels } from '../lib/model';
import Icon from './Icon';
export function useData<T>(path: string | null, revision = 0) {
    const [data, setData] = useState<T>();
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(true);
    useEffect(() => {
        let actif = true;
        setData(undefined);
        setError('');
        setLoading(!!path);
        if (path)
            api<T>(path).then(value => { if (actif)
                setData(value); }).catch(e => { if (actif)
                setError(messageErreur(e)); }).finally(() => { if (actif)
                setLoading(false); });
        return () => { actif = false; };
    }, [path, revision]);
    return { data, error, loading };
}
export function Etat({ loading, error, children }: {
    loading: boolean;
    error: string;
    children: ReactNode;
}) {
    if (loading)
        return <div className="state"><span className="spinner"/> Chargement…</div>;
    if (error)
        return <div className="alert" role="alert">
        <Icon name="info"/>
        {error}
        </div>;
    return <>{children}</>;
}
export function Badge({ value }: {
    value: string;
}) {
    return <span className={`badge ${['ACTIF', 'CONFIRMEE', 'TERMINE', 'TERMINEE'].includes(value) ? 'green' : ['ANNULE', 'ANNULEE', 'INACTIF'].includes(value) ? 'gray' : value === 'BROUILLON' ? 'amber' : 'blue'}`}>
    <span />
    {statutLabels[value] || value}
    </span>;
}
export function PageTitle({ title, subtitle, actions, back }: {
    title: string;
    subtitle?: string;
    actions?: ReactNode;
    back?: () => void;
}) {
    return <div className="page-title">
    <div>
    {back && <button className="back" onClick={back}><Icon name="back" size={16}/> Retour</button>}
    <h1>{title}</h1>
    {subtitle && <p>{subtitle}</p>}
    </div>
    <div className="actions">{actions}</div>
    </div>;
}
export function Panel({ title, action, children }: {
    title?: string;
    action?: ReactNode;
    children: ReactNode;
}) {
    return <section className="panel">
        {(title || action) && <div className="panel-head">
        <h2>{title}</h2>
        {action}
        </div>}
    {children}
    </section>;
}
export function Button({ children, onClick, icon, variant = 'primary', disabled = false, type = 'button' }: {
    children: ReactNode;
    onClick?: () => void;
    icon?: string;
    variant?: 'primary' | 'secondary' | 'danger' | 'plain';
    disabled?: boolean;
    type?: 'button' | 'submit';
}) {
    return <button type={type} className={`btn ${variant}`} onClick={onClick} disabled={disabled}>
    {icon && <Icon name={icon} size={16}/>}
    {children}
    </button>;
}
export function Tabs({ items, value, onChange }: {
    items: {
        id: string;
        label: string;
    }[];
    value: string;
    onChange: (id: string) => void;
}) { return <div className="tabs" role="tablist">{items.map(i => <button key={i.id} type="button" role="tab" aria-selected={value === i.id} className={value === i.id ? 'selected' : ''} onClick={() => onChange(i.id)}>{i.label}</button>)}</div>; }
export type Column<T> = {
    label: string;
    render: (row: T) => ReactNode;
    right?: boolean;
};
export function Table<T>({ rows, columns, search, filters, empty = 'Aucun résultat.', onRow }: {
    rows: T[];
    columns: Column<T>[];
    search?: (row: T) => string;
    filters?: {
        label: string;
        values: {
            value: string;
            label: string;
        }[];
        get: (row: T) => string;
    };
    empty?: string;
    onRow?: (row: T) => void;
}) {
    const [query, setQuery] = useState(''), [filter, setFilter] = useState(''), [page, setPage] = useState(1);
    const normal = (s: string) => s.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
    const filtered = rows.filter(r => (!search || normal(search(r)).includes(normal(query))) && (!filter || !filters || filters.get(r) === filter));
    const max = Math.max(1, Math.ceil(filtered.length / 10)), current = Math.min(page, max);
    return <div className="table-area">
        {(search || filters) && <div className="table-toolbar">
            {search && <label className="search">
            <Icon name="search" size={17}/>
            <input aria-label="Rechercher dans le tableau" placeholder="Rechercher…" value={query} onChange={e => { setQuery(e.target.value); setPage(1); }}/>
            </label>}
            {filters && <select aria-label={filters.label} value={filter} onChange={e => { setFilter(e.target.value); setPage(1); }}>
            <option value="">{filters.label}</option>
            {filters.values.map(f => <option key={f.value} value={f.value}>{f.label}</option>)}
            </select>}
        <span className="muted count">{filtered.length} résultat{filtered.length > 1 ? 's' : ''}</span>
        </div>}
    <div className="table-scroll"><table>
    <thead><tr>{columns.map((c, i) => <th key={i} className={c.right ? 'right' : ''}>{c.label}</th>)}</tr></thead>
    <tbody>
    {filtered.slice((current - 1) * 10, current * 10).map((r, i) => <tr key={i} className={onRow ? 'clickable' : ''} onClick={onRow ? () => onRow(r) : undefined}>{columns.map((c, j) => <td key={j} className={c.right ? 'right' : ''}>{c.render(r)}</td>)}</tr>)}
    {!filtered.length && <tr><td className="empty" colSpan={columns.length}>{empty}</td></tr>}
    </tbody>
    </table></div>
    <div className="pagination">
    <span>{filtered.length ? (current - 1) * 10 + 1 : 0}–{Math.min(current * 10, filtered.length)} sur {filtered.length}</span>
    <div>
    <button aria-label="Page précédente" disabled={current === 1} onClick={() => setPage(current - 1)}><Icon name="back" size={15}/></button>
    <span>{current} / {max}</span>
    <button aria-label="Page suivante" disabled={current === max} onClick={() => setPage(current + 1)}><Icon name="arrow" size={15}/></button>
    </div>
    </div>
    </div>;
}
export function LinkButton({ children, onClick }: {
    children: ReactNode;
    onClick: () => void;
}) { return <button className="text-link" onClick={e => { e.stopPropagation(); onClick(); }}>{children}</button>; }
export type Values = Record<string, string>;
export type Field = {
    name: string;
    label: string;
    type?: string;
    required?: boolean;
    options?: {
        value: string;
        label: string;
    }[];
    hint?: string;
    min?: string;
    step?: string;
    maxLength?: number;
    wide?: boolean;
};
export function Modal({ title, fields, initial = {}, save, close, submit = 'Enregistrer' }: {
    title: string;
    fields: Field[];
    initial?: Values;
    save: (values: Values) => Promise<void>;
    close: () => void;
    submit?: string;
}) {
    const [values, setValues] = useState<Values>(initial), [busy, setBusy] = useState(false), [error, setError] = useState('');
    const ref = useRef<HTMLDialogElement>(null);
    useEffect(() => { const dialog = ref.current; dialog?.showModal(); return () => dialog?.close(); }, []);
    async function envoyer(e: FormEvent) { e.preventDefault(); setBusy(true); setError(''); try {
        await save(values);
        close();
    }
    catch (e) {
        setError(messageErreur(e));
    }
    finally {
        setBusy(false);
    } }
    return <dialog ref={ref} className="modal" onCancel={e => { e.preventDefault(); if (!busy)
        close(); }}><form onSubmit={envoyer}>
    <div className="modal-head">
    <h2>{title}</h2>
    <button type="button" className="icon-btn" aria-label="Fermer" onClick={close} disabled={busy}><Icon name="close"/></button>
    </div>
    <div className="modal-body">
    {error && <div className="alert" role="alert">{error}</div>}
    <div className="form-grid">{fields.map(f => <label key={f.name} className={f.wide || f.type === 'textarea' ? 'wide' : ''}>
        <span>
        {f.label}
        {f.required && <span className="required"> *</span>}
        </span>
            {f.options ? <select required={f.required} value={values[f.name] ?? ''} onChange={e => setValues({ ...values, [f.name]: e.target.value })}>
            <option value="">Sélectionner</option>
            {f.options.map(o => <option key={o.value} value={o.value}>{o.label}</option>)}
            </select> : f.type === 'textarea' ? <textarea rows={3} required={f.required} value={values[f.name] ?? ''} onChange={e => setValues({ ...values, [f.name]: e.target.value })}/> : <input type={f.type || 'text'} required={f.required} min={f.min} step={f.step} maxLength={f.maxLength} value={values[f.name] ?? ''} onChange={e => setValues({ ...values, [f.name]: e.target.value })}/>}
        {f.hint && <small>{f.hint}</small>}
        </label>)}</div>
    </div>
    <div className="modal-foot">
    <Button variant="secondary" onClick={close} disabled={busy}>Annuler</Button>
    <Button type="submit" disabled={busy}>{busy ? 'Enregistrement…' : submit}</Button>
    </div>
    </form></dialog>;
}
export function useActions() {
    const [revision, setRevision] = useState(0), [notice, setNotice] = useState(''), [error, setError] = useState('');
    const reload = () => setRevision(v => v + 1);
    const success = (text = 'Modifications enregistrées.') => { setNotice(text); setError(''); reload(); };
    async function action(run: () => Promise<unknown>, text = 'Modifications enregistrées.') { try {
        await run();
        success(text);
    }
    catch (e) {
        setError(messageErreur(e));
        setNotice('');
    } }
    return { revision, reload, notice, error, success, action };
}
export function Feedback({ notice, error }: {
    notice: string;
    error: string;
}) {
    return <>
    {error && <div className="alert" role="alert">{error}</div>}
        {notice && <div className="notice" role="status">
        <Icon name="check" size={17}/>
        {notice}
        </div>}
    </>;
}
export const options = (values: string[], labels: Record<string, string> = {}) => values.map(value => ({ value, label: labels[value] || value }));
export const yesNo = [{ value: 'true', label: 'Actif' }, { value: 'false', label: 'Inactif' }];
export const textVal = (v: string | number | null | undefined) => v == null ? '' : String(v);
