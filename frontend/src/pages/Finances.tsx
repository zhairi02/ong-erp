import { useState } from 'react';
import { api, download } from '../lib/api';
import { date, euros, nombre, statutLabels, projetStatuts, today } from '../lib/model';
import type { Dashboard, Depense, Don, Donateur, Mission, Projet, Rapport } from '../lib/model';
import { Badge, Button, Etat, Feedback, LinkButton, Modal, PageTitle, Panel, Table, Tabs, options, useActions, useData } from '../components/UI';
import type { Field } from '../components/UI';
import Icon from '../components/Icon';
import type { Navigate } from './Operations';
export function Stat({ label, value, detail, icon, tone = 'blue' }: {
    label: string;
    value: string | number;
    detail?: string;
    icon: string;
    tone?: string;
}) {
    return <div className="stat">
    <div className="stat-top">
    <span>{label}</span>
    <span className={`stat-icon ${tone}`}><Icon name={icon} size={19}/></span>
    </div>
    <strong>{value}</strong>
    {detail && <small>{detail}</small>}
    </div>;
}
const colors = ['#3776ca', '#18a49a', '#e5ad46', '#a6b5c8'];
function Donut({ values }: {
    values: {
        label: string;
        value: number;
    }[];
}) {
    const total = values.reduce((sum, v) => sum + v.value, 0);
    let offset = 0;
    const slices = values.map((v, i) => { const start = offset; offset += total ? v.value / total * 100 : 0; return <circle key={v.label} cx="66" cy="66" r="48" pathLength="100" stroke={colors[i % colors.length]} strokeWidth="15" fill="none" strokeDasharray={`${total ? v.value / total * 100 : 0} 100`} strokeDashoffset={-start} transform="rotate(-90 66 66)"/>; });
    return <div className="donut-wrap">
    <svg viewBox="0 0 132 132" role="img" aria-label={`${total} missions au total`}>
    <circle cx="66" cy="66" r="48" stroke="#e9eef5" strokeWidth="15" fill="none"/>
    {slices}
    <text x="66" y="64" textAnchor="middle" className="donut-number">{total}</text>
    <text x="66" y="80" textAnchor="middle" className="donut-label">Missions</text>
    </svg>
    <div className="legend">{values.map((v, i) => <div key={v.label}>
        <span className="legend-dot" style={{ background: colors[i % colors.length] }}/>
        <span>{v.label}</span>
        <strong>{v.value}</strong>
        </div>)}</div>
    </div>;
}
function BudgetGraph({ rows }: {
    rows: Rapport[];
}) {
    const max = Math.max(1, ...rows.flatMap(r => [r.budgetPrevisionnel, r.totalDons, r.totalDepenses]));
    return <div className="budget-graph">
    <div className="chart-legend">
    <span><i style={{ background: '#c5d6ec' }}/>Budget</span>
    <span><i style={{ background: '#3776ca' }}/>Dons</span>
    <span><i style={{ background: '#18a49a' }}/>Dépenses</span>
    </div>
    {rows.length === 0 && <div className="state">Aucun projet.</div>}
        {rows.slice(0, 8).map(r => <div className="graph-row" key={r.projetId}>
        <span title={r.titre}>{r.titre}</span>
        <div className="graph-bars">{[[r.budgetPrevisionnel, '#c5d6ec', 'Budget'], [r.totalDons, '#3776ca', 'Dons'], [r.totalDepenses, '#18a49a', 'Dépenses']].map(([v, c, l]) => <div key={l} className="bar-track"><div style={{ width: `${Number(v) / max * 100}%`, background: String(c) }} title={`${l} : ${euros(Number(v))}`} aria-label={`${l} : ${euros(Number(v))}`}/></div>)}</div>
        <strong>{euros(r.budgetPrevisionnel)}</strong>
        </div>)}
    </div>;
}
export function TableauBord({ go }: {
    go: Navigate;
}) {
    const a = useActions(), data = useData<Dashboard>('/dashboard', a.revision), rapports = useData<Rapport[]>('/rapports/projets', a.revision), missions = useData<Mission[]>('/missions', a.revision);
    const d = data.data;
    const prochaines = (missions.data || []).filter(m => new Date(m.debut) >= new Date() && m.statut === 'PLANIFIEE').sort((a, b) => a.debut.localeCompare(b.debut)).slice(0, 5);
    return <>
    <PageTitle title="Tableau de bord" subtitle="Vue d’ensemble des activités et des ressources" actions={<Button variant="secondary" icon="refresh" onClick={a.reload}>Actualiser</Button>}/>
    <Etat {...data}>{d && <>
        <div className="stat-grid">
        <Stat label="Projets en cours" value={nombre(d.projetsEnCours)} detail={`${d.projets} projets au total`} icon="projects"/>
        <Stat label="Missions à venir" value={nombre(d.missionsAVenir)} detail={`${d.missions} missions au total`} icon="calendar" tone="teal"/>
        <Stat label="Bénévoles actifs" value={nombre(d.benevolesActifs)} detail={`${d.benevolesDisponibles} disponibles`} icon="users"/>
        <Stat label="Dons reçus" value={euros(d.totalDons)} detail={`${euros(d.solde)} de solde`} icon="finance" tone="teal"/>
        </div>
        <div className="dashboard-grid">
        <Panel title="Suivi financier par projet" action={<LinkButton onClick={() => go('rapports')}>Voir les rapports <Icon name="arrow" size={14}/></LinkButton>}><Etat {...rapports}><BudgetGraph rows={rapports.data || []}/></Etat></Panel>
        <Panel title="Répartition des missions">
        <Donut values={[{ label: 'Planifiées', value: d.missionsPlanifiees }, { label: 'En cours', value: d.missionsEnCours }, { label: 'Terminées', value: d.missionsTerminees }, { label: 'Annulées', value: d.missionsAnnulees }]}/>
        <div className="panel-note">
        <span>Places à pourvoir</span>
        <strong>{d.placesRestantes}</strong>
        </div>
        </Panel>
        </div>
        <div className="dashboard-grid lower">
        <Panel title="Prochaines missions" action={<LinkButton onClick={() => go('missions')}>Toutes les missions <Icon name="arrow" size={14}/></LinkButton>}><Etat {...missions}>{prochaines.length ? <div className="upcoming">{prochaines.map(m => <button key={m.id} onClick={() => go(`missions/${m.id}`)}>
                <span className="calendar-tile">
                <strong>{new Date(m.debut).getDate()}</strong>
                <small>{new Intl.DateTimeFormat('fr-FR', { month: 'short' }).format(new Date(m.debut))}</small>
                </span>
                <span>
                <strong>{m.titre}</strong>
                <small>{m.lieu || 'Lieu non renseigné'} · {date(m.debut, true)}</small>
                </span>
                <Icon name="arrow" size={17}/>
                </button>)}</div> : <div className="state">Aucune mission à venir.</div>}</Etat></Panel>
        <Panel title="Situation financière" action={<LinkButton onClick={() => go('finances')}>Finances <Icon name="arrow" size={14}/></LinkButton>}><div className="finance-summary">{[['Budget prévisionnel', d.budgetPrevisionnel], ['Dons reçus', d.totalDons], ['Dépenses', d.totalDepenses], ['Budget restant', d.budgetRestant], ['Solde des dons', d.solde]].map(([l, v]) => <div key={l}>
            <span>{l}</span>
            <strong>{euros(Number(v))}</strong>
            </div>)}</div></Panel>
        </div>
        </>}</Etat>
    </>;
}
export function Finances({ go }: {
    go: Navigate;
}) {
    const a = useActions(), projets = useData<Projet[]>('/projets', a.revision), donateurs = useData<Donateur[]>('/donateurs', a.revision), dons = useData<Don[]>('/dons', a.revision), depenses = useData<Depense[]>('/depenses', a.revision), [tab, setTab] = useState('dons'), [modal, setModal] = useState(''), [donateur, setDonateur] = useState<Donateur>();
    const projetsList = projets.data || [], donsList = dons.data || [], depensesList = depenses.data || [], donateursList = donateurs.data || [];
    const projetNom = (id: number) => projetsList.find(p => p.id === id)?.titre || `#${id}`, donateurNom = (id: number | null) => id == null ? 'Anonyme' : donateursList.find(d => d.id === id)?.nom || `#${id}`;
    const totalDons = donsList.reduce((s, d) => s + Number(d.montant), 0), totalDepenses = depensesList.reduce((s, d) => s + Number(d.montant), 0);
    const projetField: Field = { name: 'projetId', label: 'Projet', required: true, wide: true, options: projetsList.map(p => ({ value: String(p.id), label: p.titre })) }, montantField: Field = { name: 'montant', label: 'Montant (€)', type: 'number', min: '0.01', step: '0.01', required: true };
    const donateurFields: Field[] = [{ name: 'nom', label: 'Nom du donateur', required: true, wide: true, maxLength: 200 }, { name: 'email', label: 'Adresse e-mail', type: 'email', maxLength: 255 }, { name: 'organisation', label: 'Organisation', maxLength: 200 }];
    return <>
    <PageTitle title="Finances" subtitle="Suivi des dons, dépenses et donateurs" actions={<>
        <Button variant="secondary" icon="reports" onClick={() => go('rapports')}>Rapports</Button>
        <Button icon="plus" disabled={tab !== 'donateurs' && !projetsList.length} onClick={() => { setDonateur(undefined); setModal(tab); }}>{tab === 'dons' ? 'Enregistrer un don' : tab === 'depenses' ? 'Enregistrer une dépense' : 'Nouveau donateur'}</Button>
        </>}/>
    <Feedback {...a}/>
    <Etat loading={dons.loading || depenses.loading || donateurs.loading || projets.loading} error={dons.error || depenses.error || donateurs.error || projets.error}>
    <div className="stat-grid three">
    <Stat label="Total des dons" value={euros(totalDons)} icon="heart"/>
    <Stat label="Total des dépenses" value={euros(totalDepenses)} icon="finance"/>
    <Stat label="Solde des dons" value={euros(totalDons - totalDepenses)} icon="reports" tone="teal"/>
    </div>
    <Panel>
    <Tabs value={tab} onChange={setTab} items={[{ id: 'dons', label: 'Dons' }, { id: 'depenses', label: 'Dépenses' }, { id: 'donateurs', label: 'Donateurs' }]}/>
    {tab === 'dons' && <Table rows={donsList} search={d => `${projetNom(d.projetId)} ${donateurNom(d.donateurId)} ${d.reference || ''}`} columns={[{ label: 'Référence', render: d => d.reference || `DON-${d.id}` }, { label: 'Donateur', render: d => donateurNom(d.donateurId) }, { label: 'Projet', render: d => <LinkButton onClick={() => go(`projets/${d.projetId}`)}>{projetNom(d.projetId)}</LinkButton> }, { label: 'Date de réception', render: d => date(d.recuLe) }, { label: 'Montant', render: d => <strong className="positive">{euros(d.montant)}</strong>, right: true }]}/>}
    {tab === 'depenses' && <Table rows={depensesList} search={d => `${d.libelle} ${projetNom(d.projetId)}`} columns={[{ label: 'Libellé', render: d => d.libelle }, { label: 'Projet', render: d => <LinkButton onClick={() => go(`projets/${d.projetId}`)}>{projetNom(d.projetId)}</LinkButton> }, { label: 'Date', render: d => date(d.depenseeLe) }, { label: 'Montant', render: d => euros(d.montant), right: true }]}/>}
    {tab === 'donateurs' && <Table rows={donateursList} search={d => [d.nom, d.email, d.organisation].join(' ')} columns={[{ label: 'Nom', render: d => d.nom }, { label: 'Organisation', render: d => d.organisation || '—' }, { label: 'Adresse e-mail', render: d => d.email || '—' }, { label: 'Actions', render: d => <LinkButton onClick={() => { setDonateur(d); setModal('donateurs'); }}>Modifier</LinkButton> }]}/>}
    </Panel>
    </Etat>
    {modal === 'dons' && <Modal title="Enregistrer un don" fields={[projetField, { name: 'donateurId', label: 'Donateur (facultatif)', options: donateursList.map(d => ({ value: String(d.id), label: d.nom })), hint: 'Laisser vide pour un don anonyme.' }, montantField, { name: 'recuLe', label: 'Date de réception', type: 'date', required: true }, { name: 'reference', label: 'Référence', maxLength: 120 }]} initial={{ recuLe: today() }} close={() => setModal('')} save={async (v) => { await api('/dons', 'POST', { ...v, projetId: Number(v.projetId), donateurId: v.donateurId ? Number(v.donateurId) : null, montant: Number(v.montant) }); a.success('Don enregistré.'); }}/>}
    {modal === 'depenses' && <Modal title="Enregistrer une dépense" fields={[projetField, { name: 'libelle', label: 'Libellé', required: true, wide: true, maxLength: 200 }, montantField, { name: 'depenseeLe', label: 'Date de dépense', type: 'date', required: true }]} initial={{ depenseeLe: today() }} close={() => setModal('')} save={async (v) => { await api('/depenses', 'POST', { ...v, projetId: Number(v.projetId), montant: Number(v.montant) }); a.success('Dépense enregistrée.'); }}/>}
    {modal === 'donateurs' && <Modal title={donateur ? 'Modifier le donateur' : 'Nouveau donateur'} fields={donateurFields} initial={{ nom: donateur?.nom || '', email: donateur?.email || '', organisation: donateur?.organisation || '' }} close={() => setModal('')} save={async (v) => { await api(`/donateurs${donateur ? `/${donateur.id}` : ''}`, donateur ? 'PUT' : 'POST', v); a.success(); }}/>}
    </>;
}
export function Rapports({ go }: {
    go: Navigate;
}) {
    const a = useActions(), data = useData<Rapport[]>('/rapports/projets', a.revision);
    return <>
    <PageTitle title="Rapports" subtitle="Bilans financiers et opérationnels par projet" actions={<Button icon="download" onClick={() => void download('/rapports/projets/export', 'rapports-projets.csv').catch(e => a.action(() => Promise.reject(e)))}>Exporter en CSV</Button>}/>
    <Feedback {...a}/>
    <Panel><Etat {...data}><Table rows={data.data || []} search={r => r.titre} filters={{ label: 'Tous les statuts', values: options(projetStatuts, statutLabels), get: r => r.statut }} columns={[{ label: 'Projet', render: r => <LinkButton onClick={() => go(`rapports/${r.projetId}`)}>{r.titre}</LinkButton> }, { label: 'Statut', render: r => <Badge value={r.statut}/> }, { label: 'Budget', render: r => euros(r.budgetPrevisionnel), right: true }, { label: 'Dons', render: r => euros(r.totalDons), right: true }, { label: 'Dépenses', render: r => euros(r.totalDepenses), right: true }, { label: 'Solde', render: r => euros(r.solde), right: true }, { label: 'Missions', render: r => r.missions, right: true }, { label: 'Places à pourvoir', render: r => r.placesRestantes, right: true }]}/></Etat></Panel>
    </>;
}
export function RapportDetail({ id, go }: {
    id: number;
    go: Navigate;
}) {
    const data = useData<Rapport>(`/rapports/projets/${id}`), r = data.data;
    return <Etat {...data}>{r && <>
        <PageTitle title={r.titre} subtitle="Rapport de projet" back={() => go('rapports')} actions={<Button variant="secondary" onClick={() => go(`projets/${id}`)}>Voir le projet</Button>}/>
        <div className="stat-grid">
        <Stat label="Budget prévisionnel" value={euros(r.budgetPrevisionnel)} icon="finance"/>
        <Stat label="Dons reçus" value={euros(r.totalDons)} icon="heart" tone="teal"/>
        <Stat label="Dépenses" value={euros(r.totalDepenses)} icon="finance"/>
        <Stat label="Solde des dons" value={euros(r.solde)} icon="reports"/>
        </div>
        <div className="dashboard-grid">
        <Panel title="Budget et financement">
        <BudgetGraph rows={[r]}/>
        <div className="panel-note">
        <span>Budget restant</span>
        <strong>{euros(r.budgetRestant)}</strong>
        </div>
        </Panel>
        <Panel title="Missions"><Donut values={[{ label: 'Planifiées', value: r.missionsPlanifiees }, { label: 'En cours', value: r.missionsEnCours }, { label: 'Terminées', value: r.missionsTerminees }, { label: 'Annulées', value: r.missionsAnnulees }]}/></Panel>
        </div>
        <Panel title="Mobilisation des bénévoles"><div className="detail-summary">
        <div>
        <label>Affectations confirmées</label>
        <strong>{r.affectationsConfirmees}</strong>
        </div>
        <div>
        <label>Places à pourvoir</label>
        <strong>{r.placesRestantes}</strong>
        </div>
        <div>
        <label>Statut</label>
        <Badge value={r.statut}/>
        </div>
        </div></Panel>
        </>}</Etat>;
}
