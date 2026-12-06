import { useState } from 'react';
import { api, download, messageErreur } from '../lib/api';
import { date, dateInput, droit, euros, initials, missionStatuts, projetStatuts, statutLabels, taille, today } from '../lib/model';
import type { Affectation, Benevole, Besoin, Depense, DocumentProjet, Disponibilite, Don, Donateur, Mission, Projet, Rapport, Session } from '../lib/model';
import { Badge, Button, Etat, Feedback, LinkButton, Modal, PageTitle, Panel, Table, Tabs, options, textVal, useActions, useData, yesNo } from '../components/UI';
import type { Field, Values } from '../components/UI';
import Icon from '../components/Icon';
export type Navigate = (path: string) => void;
const projetFields: Field[] = [{ name: 'titre', label: 'Nom du projet', required: true, wide: true, maxLength: 200 }, { name: 'description', label: 'Description', type: 'textarea' }, { name: 'budgetPrevisionnel', label: 'Budget prévisionnel (€)', type: 'number', required: true, min: '0', step: '0.01' }, { name: 'objectifFamilles', label: 'Familles ciblées', type: 'number', min: '0', step: '1' }, { name: 'dateDebut', label: 'Date de début', type: 'date' }, { name: 'dateFin', label: 'Date de fin', type: 'date' }, { name: 'statut', label: 'Statut', required: true, options: options(projetStatuts, statutLabels) }];
const projetInitial = (p?: Projet): Values => ({ titre: p?.titre || '', description: p?.description || '', budgetPrevisionnel: textVal(p?.budgetPrevisionnel ?? 0), objectifFamilles: textVal(p?.objectifFamilles), dateDebut: p?.dateDebut || today(), dateFin: p?.dateFin || '', statut: p?.statut || 'BROUILLON' });
function projetBody(v: Values) { return { ...v, budgetPrevisionnel: Number(v.budgetPrevisionnel), objectifFamilles: v.objectifFamilles ? Number(v.objectifFamilles) : null, dateDebut: v.dateDebut || null, dateFin: v.dateFin || null }; }
const missionFields: Field[] = [{ name: 'titre', label: 'Nom de la mission', required: true, wide: true, maxLength: 200 }, { name: 'description', label: 'Description', type: 'textarea' }, { name: 'lieu', label: 'Lieu', maxLength: 200, wide: true }, { name: 'debut', label: 'Début', type: 'datetime-local', required: true }, { name: 'fin', label: 'Fin', type: 'datetime-local', required: true }, { name: 'statut', label: 'Statut', options: options(missionStatuts, statutLabels), required: true }];
const missionInitial = (m?: Mission): Values => ({ titre: m?.titre || '', description: m?.description || '', lieu: m?.lieu || '', debut: dateInput(m?.debut), fin: dateInput(m?.fin), statut: m?.statut || 'PLANIFIEE' });
function dateBody(v: Values) { return { ...v, debut: new Date(v.debut).toISOString(), fin: new Date(v.fin).toISOString() }; }
const statusFilter = (values: string[]) => ({ label: 'Tous les statuts', values: options(values, statutLabels), get: (r: {
        statut: string;
    }) => r.statut });
export function Projets({ session, go }: {
    session: Session;
    go: Navigate;
}) {
    const a = useActions(), list = useData<Projet[]>('/projets', a.revision), [open, setOpen] = useState(false);
    const edit = droit(session, 'ADMIN', 'CHEF_PROJET');
    return <>
    <PageTitle title="Projets" subtitle="Suivi des programmes et projets humanitaires" actions={edit && <Button icon="plus" onClick={() => setOpen(true)}>Nouveau projet</Button>}/>
    <Feedback {...a}/>
    <Panel><Etat {...list}><Table rows={list.data || []} search={p => `${p.titre} ${p.description || ''}`} filters={statusFilter(projetStatuts)} columns={[{ label: 'Projet', render: p => <LinkButton onClick={() => go(`projets/${p.id}`)}>{p.titre}</LinkButton> }, { label: 'Statut', render: p => <Badge value={p.statut}/> }, { label: 'Début', render: p => date(p.dateDebut) }, { label: 'Fin', render: p => date(p.dateFin) }, { label: 'Familles', render: p => p.objectifFamilles ?? '—', right: true }, { label: 'Budget', render: p => euros(p.budgetPrevisionnel), right: true }, { label: 'Actions', render: p => <LinkButton onClick={() => go(`projets/${p.id}`)}>Consulter</LinkButton> }]}/></Etat></Panel>
    {open && <Modal title="Nouveau projet" fields={projetFields} initial={projetInitial()} close={() => setOpen(false)} save={async (v) => { const p = await api<Projet>('/projets', 'POST', projetBody(v)); go(`projets/${p.id}`); }}/>}
    </>;
}
export function MissionTable({ rows, projets, go }: {
    rows: Mission[];
    projets?: Projet[];
    go: Navigate;
}) {
    return <Table rows={rows} search={m => `${m.titre} ${m.lieu || ''} ${projets?.find(p => p.id === m.projetId)?.titre || ''}`} filters={statusFilter(missionStatuts)} columns={[{ label: 'Mission', render: m => <LinkButton onClick={() => go(`missions/${m.id}`)}>{m.titre}</LinkButton> }, ...(projets ? [{ label: 'Projet', render: (m: Mission) => projets.find(p => p.id === m.projetId)?.titre || `#${m.projetId}` }] : []), { label: 'Lieu', render: m => m.lieu || '—' }, { label: 'Début', render: m => date(m.debut, true) }, { label: 'Fin', render: m => date(m.fin, true) }, { label: 'Statut', render: m => <Badge value={m.statut}/> }]}/>;
}
export function Missions({ session, go }: {
    session: Session;
    go: Navigate;
}) {
    const a = useActions(), list = useData<Mission[]>('/missions', a.revision), projets = useData<Projet[]>('/projets'), [open, setOpen] = useState(false);
    return <>
    <PageTitle title="Missions" subtitle="Planification des interventions et opérations de terrain" actions={droit(session, 'ADMIN', 'CHEF_PROJET') && <Button icon="plus" onClick={() => setOpen(true)} disabled={!projets.data?.length}>Nouvelle mission</Button>}/>
    <Panel><Etat loading={list.loading || projets.loading} error={list.error || projets.error}><MissionTable rows={list.data || []} projets={projets.data || []} go={go}/></Etat></Panel>
    {open && <Modal title="Nouvelle mission" fields={[{ name: 'projetId', label: 'Projet', required: true, wide: true, options: (projets.data || []).map(p => ({ value: String(p.id), label: p.titre })) }, ...missionFields]} initial={missionInitial()} close={() => setOpen(false)} save={async (v) => { const m = await api<Mission>(`/projets/${v.projetId}/missions`, 'POST', dateBody({ titre: v.titre, description: v.description || '', lieu: v.lieu || '', debut: v.debut, fin: v.fin, statut: v.statut })); go(`missions/${m.id}`); }}/>}
    </>;
}
export function ProjetDetail({ id, session, go }: {
    id: number;
    session: Session;
    go: Navigate;
}) {
    const a = useActions(), projet = useData<Projet>(`/projets/${id}`, a.revision), [tab, setTab] = useState('missions'), [modal, setModal] = useState('');
    const edit = droit(session, 'ADMIN', 'CHEF_PROJET'), finances = droit(session, 'ADMIN', 'FINANCIER');
    const missions = useData<Mission[]>(tab === 'missions' ? `/projets/${id}/missions` : null, a.revision), rapport = useData<Rapport>(tab === 'finances' && finances ? `/rapports/projets/${id}` : null, a.revision);
    const p = projet.data;
    const dons = useData<Don[]>(tab === 'finances' && finances ? `/projets/${id}/dons` : null, a.revision), depenses = useData<Depense[]>(tab === 'finances' && finances ? `/projets/${id}/depenses` : null, a.revision), donateurs = useData<Donateur[]>(tab === 'finances' && finances ? '/donateurs' : null, a.revision);
    return <Etat {...projet}>{p && <>
        <PageTitle title={p.titre} subtitle={`Projet n° ${p.id}`} back={() => go('projets')} actions={edit && <Button icon="edit" variant="secondary" onClick={() => setModal('edit')}>Modifier</Button>}/>
        <Feedback {...a}/>
        <Panel>
        <div className="detail-summary">
        <div>
        <label>Statut</label>
        <Badge value={p.statut}/>
        </div>
        <div>
        <label>Budget prévisionnel</label>
        <strong>{euros(p.budgetPrevisionnel)}</strong>
        </div>
        <div>
        <label>Familles ciblées</label>
        <strong>{p.objectifFamilles ?? '—'}</strong>
        </div>
        <div>
        <label>Période</label>
        <strong>{date(p.dateDebut)} – {date(p.dateFin)}</strong>
        </div>
        </div>
        {p.description && <p className="description">{p.description}</p>}
        </Panel>
        <Panel>
        <Tabs value={tab} onChange={setTab} items={[{ id: 'missions', label: 'Missions' }, { id: 'documents', label: 'Documents' }, ...(finances ? [{ id: 'finances', label: 'Bilan financier' }] : [])]}/>
            {tab === 'missions' && <>
            <div className="sub-toolbar">
            <h3>Missions du projet</h3>
            {edit && <Button icon="plus" onClick={() => setModal('mission')}>Ajouter une mission</Button>}
            </div>
            <Etat {...missions}><MissionTable rows={missions.data || []} go={go}/></Etat>
            </>}
        {tab === 'documents' && <DocumentsList projetId={id} edit={edit}/>}
            {tab === 'finances' && <Etat {...rapport}>
                {rapport.data && <div className="detail-summary">{[['Dons reçus', rapport.data.totalDons], ['Dépenses', rapport.data.totalDepenses], ['Solde', rapport.data.solde], ['Budget restant', rapport.data.budgetRestant]].map(([label, val]) => <div key={label}>
                    <label>{label}</label>
                    <strong>{euros(Number(val))}</strong>
                    </div>)}</div>}
            <div className="sub-toolbar"><h3>Dons du projet</h3></div>
            <Etat loading={dons.loading || donateurs.loading} error={dons.error || donateurs.error}><Table rows={dons.data || []} columns={[{ label: 'Référence', render: d => d.reference || `DON-${d.id}` }, { label: 'Donateur', render: d => d.donateurId === null ? 'Anonyme' : donateurs.data?.find(x => x.id === d.donateurId)?.nom || `#${d.donateurId}` }, { label: 'Date', render: d => date(d.recuLe) }, { label: 'Montant', render: d => euros(d.montant), right: true }]}/></Etat>
            <div className="sub-toolbar"><h3>Dépenses du projet</h3></div>
            <Etat {...depenses}><Table rows={depenses.data || []} columns={[{ label: 'Libellé', render: d => d.libelle }, { label: 'Date', render: d => date(d.depenseeLe) }, { label: 'Montant', render: d => euros(d.montant), right: true }]}/></Etat>
            <div className="sub-toolbar"><Button variant="secondary" onClick={() => go(`rapports/${id}`)}>Voir le rapport complet</Button></div>
            </Etat>}
        </Panel>
        {modal === 'edit' && <Modal title="Modifier le projet" fields={projetFields} initial={projetInitial(p)} close={() => setModal('')} save={async (v) => { await api(`/projets/${id}`, 'PUT', projetBody(v)); a.success(); }}/>}
        {modal === 'mission' && <Modal title="Ajouter une mission" fields={missionFields} initial={missionInitial()} close={() => setModal('')} save={async (v) => { await api(`/projets/${id}/missions`, 'POST', dateBody(v)); a.success('Mission ajoutée.'); }}/>}
        </>}</Etat>;
}
export function MissionDetail({ id, session, go }: {
    id: number;
    session: Session;
    go: Navigate;
}) {
    const a = useActions(), mission = useData<Mission>(`/missions/${id}`, a.revision), besoins = useData<Besoin[]>(`/missions/${id}/besoins`, a.revision);
    const edit = droit(session, 'ADMIN', 'CHEF_PROJET'), assign = droit(session, 'ADMIN', 'COORDINATEUR'), readAssign = assign || edit;
    const affectations = useData<Affectation[]>(readAssign ? `/missions/${id}/affectations` : null, a.revision), benevoles = useData<Benevole[]>(assign ? '/benevoles' : null, a.revision);
    const [modal, setModal] = useState(''), [besoin, setBesoin] = useState<Besoin>();
    const m = mission.data;
    return <Etat {...mission}>{m && <>
        <PageTitle title={m.titre} subtitle={`Mission n° ${m.id}`} back={() => go('missions')} actions={<>
            {edit && <Button variant="secondary" icon="edit" onClick={() => setModal('edit')}>Modifier</Button>}
            <Button variant="secondary" onClick={() => go(`projets/${m.projetId}`)}>Voir le projet</Button>
            </>}/>
        <Feedback {...a}/>
        <Panel>
        <div className="detail-summary">
        <div>
        <label>Statut</label>
        <Badge value={m.statut}/>
        </div>
        <div>
        <label>Lieu</label>
        <strong>{m.lieu || '—'}</strong>
        </div>
        <div>
        <label>Début</label>
        <strong>{date(m.debut, true)}</strong>
        </div>
        <div>
        <label>Fin</label>
        <strong>{date(m.fin, true)}</strong>
        </div>
        </div>
        {m.description && <p className="description">{m.description}</p>}
        </Panel>
        <Panel title="Besoins en bénévoles" action={edit && <Button icon="plus" onClick={() => { setBesoin(undefined); setModal('besoin'); }}>Ajouter un besoin</Button>}><Etat {...besoins}><Table rows={besoins.data || []} columns={[{ label: 'Compétence', render: b => b.competence }, { label: 'Effectif requis', render: b => b.effectifRequis }, ...(readAssign ? [{ label: 'Affectés', render: (b: Besoin) => { if (affectations.loading || affectations.error)
                            return '—'; const n = (affectations.data || []).filter(x => x.competence === b.competence && x.statut === 'CONFIRMEE').length; return <span>{n} / {b.effectifRequis}</span>; } }] : []), ...(edit ? [{ label: 'Actions', render: (b: Besoin) => <div className="row-actions">
                        <LinkButton onClick={() => { setBesoin(b); setModal('besoin'); }}>Modifier</LinkButton>
                        <LinkButton onClick={() => { if (confirm('Supprimer ce besoin ?'))
                            void a.action(() => api(`/missions/${id}/besoins/${b.id}`, 'DELETE')); }}>Supprimer</LinkButton>
                        </div> }] : [])]}/></Etat></Panel>
        {readAssign && <Panel title="Affectations" action={assign && <Button icon="plus" onClick={() => setModal('affecter')} disabled={!benevoles.data?.some(b => b.actif) || !besoins.data?.length}>Affecter un bénévole</Button>}><Etat {...affectations}><Table rows={affectations.data || []} columns={[{ label: 'Bénévole', render: x => <LinkButton onClick={() => go(`benevoles/${x.benevoleId}`)}>{x.nomBenevole}</LinkButton> }, { label: 'Compétence', render: x => x.competence || '—' }, { label: 'Statut', render: x => <Badge value={x.statut}/> }, ...(assign ? [{ label: 'Actions', render: (x: Affectation) => x.statut === 'CONFIRMEE' && <LinkButton onClick={() => { if (confirm('Annuler cette affectation ?'))
                        void a.action(() => api(`/missions/${id}/affectations/${x.benevoleId}`, 'DELETE')); }}>Annuler</LinkButton> }] : [])]}/></Etat></Panel>}
        {modal === 'edit' && <Modal title="Modifier la mission" fields={missionFields} initial={missionInitial(m)} close={() => setModal('')} save={async (v) => { await api(`/missions/${id}`, 'PUT', dateBody(v)); a.success(); }}/>}
        {modal === 'besoin' && <Modal title={besoin ? 'Modifier le besoin' : 'Ajouter un besoin'} fields={[...(!besoin ? [{ name: 'competence', label: 'Compétence', required: true, maxLength: 120 }] : []), { name: 'effectifRequis', label: 'Effectif requis', type: 'number', min: '1', step: '1', required: true }]} initial={{ competence: besoin?.competence || '', effectifRequis: textVal(besoin?.effectifRequis ?? 1) }} close={() => setModal('')} save={async (v) => { await api(`/missions/${id}/besoins${besoin ? `/${besoin.id}` : ''}`, besoin ? 'PUT' : 'POST', { ...(!besoin ? { competence: v.competence } : {}), effectifRequis: Number(v.effectifRequis) }); a.success(); }}/>}
        {modal === 'affecter' && <Modal title="Affecter un bénévole" fields={[{ name: 'benevoleId', label: 'Bénévole', required: true, wide: true, options: (benevoles.data || []).filter(b => b.actif).map(b => ({ value: String(b.id), label: `${b.nom} — ${b.competences.join(', ')}` })) }, { name: 'competence', label: 'Compétence recherchée', required: true, options: (besoins.data || []).map(b => ({ value: b.competence, label: b.competence })) }]} close={() => setModal('')} save={async (v) => { await api(`/missions/${id}/affectations`, 'POST', { benevoleId: Number(v.benevoleId), competence: v.competence }); a.success('Bénévole affecté à la mission.'); }}/>}
        </>}</Etat>;
}
const benevoleFields: Field[] = [{ name: 'nom', label: 'Nom complet', required: true, maxLength: 200, wide: true }, { name: 'email', label: 'Adresse e-mail', type: 'email', maxLength: 255 }, { name: 'actif', label: 'Statut', options: yesNo, required: true }, { name: 'competences', label: 'Compétences', type: 'textarea', hint: 'Séparer les compétences par une virgule.' }];
const benevoleInitial = (b?: Benevole): Values => ({ nom: b?.nom || '', email: b?.email || '', actif: String(b?.actif ?? true), competences: b?.competences.join(', ') || '' });
function benevoleBody(v: Values) { return { nom: v.nom, email: v.email || null, actif: v.actif === 'true', competences: v.competences.split(',').map(s => s.trim()).filter(Boolean) }; }
export function Benevoles({ session, go }: {
    session: Session;
    go: Navigate;
}) {
    const a = useActions(), list = useData<Benevole[]>('/benevoles', a.revision), [open, setOpen] = useState(false);
    return <>
    <PageTitle title="Bénévoles" subtitle="Répertoire, compétences et disponibilités" actions={droit(session, 'ADMIN', 'COORDINATEUR') && <Button icon="plus" onClick={() => setOpen(true)}>Nouveau bénévole</Button>}/>
    <Panel><Etat {...list}><Table rows={list.data || []} search={b => [b.nom, b.email, ...b.competences].join(' ')} filters={{ label: 'Tous les statuts', values: yesNo, get: b => String(b.actif) }} columns={[{ label: 'Nom', render: b => <div className="person">
                <span className="avatar small">{initials(b.nom)}</span>
                <LinkButton onClick={() => go(`benevoles/${b.id}`)}>{b.nom}</LinkButton>
                </div> }, { label: 'Adresse e-mail', render: b => b.email || '—' }, { label: 'Compétences', render: b => <div className="tags">{b.competences.map(c => <span key={c}>{c}</span>)}</div> }, { label: 'Statut', render: b => <Badge value={b.actif ? 'ACTIF' : 'INACTIF'}/> }]}/></Etat></Panel>
    {open && <Modal title="Nouveau bénévole" fields={benevoleFields} initial={benevoleInitial()} close={() => setOpen(false)} save={async (v) => { const b = await api<Benevole>('/benevoles', 'POST', benevoleBody(v)); go(`benevoles/${b.id}`); }}/>}
    </>;
}
export function Disponibilites({ path, edit }: {
    path: string;
    edit: boolean;
}) {
    const a = useActions(), list = useData<Disponibilite[]>(path, a.revision), [open, setOpen] = useState(false);
    return <Panel title="Disponibilités" action={edit && <Button icon="plus" onClick={() => setOpen(true)}>Ajouter un créneau</Button>}>
    <Feedback {...a}/>
    <Etat {...list}><Table rows={list.data || []} columns={[{ label: 'Début', render: d => date(d.debut, true) }, { label: 'Fin', render: d => date(d.fin, true) }, ...(edit ? [{ label: 'Actions', render: (d: Disponibilite) => <LinkButton onClick={() => { if (confirm('Supprimer ce créneau ?'))
                    void a.action(() => api(`${path}/${d.id}`, 'DELETE')); }}>Supprimer</LinkButton> }] : [])]}/></Etat>
    {open && <Modal title="Nouvelle disponibilité" fields={[{ name: 'debut', label: 'Début', type: 'datetime-local', required: true }, { name: 'fin', label: 'Fin', type: 'datetime-local', required: true }]} close={() => setOpen(false)} save={async (v) => { await api(path, 'POST', dateBody(v)); a.success(); }}/>}
    </Panel>;
}
export function BenevoleDetail({ id, session, go }: {
    id: number;
    session: Session;
    go: Navigate;
}) {
    const a = useActions(), data = useData<Benevole>(`/benevoles/${id}`, a.revision), [open, setOpen] = useState(false), edit = droit(session, 'ADMIN', 'COORDINATEUR'), b = data.data;
    return <Etat {...data}>{b && <>
        <PageTitle title={b.nom} subtitle={`Bénévole n° ${b.id}`} back={() => go('benevoles')} actions={edit && <>
            <Button variant="secondary" icon="edit" onClick={() => setOpen(true)}>Modifier</Button>
            {b.actif && <Button variant="danger" onClick={() => { if (confirm('Désactiver ce bénévole ?'))
                void a.action(() => api(`/benevoles/${id}`, 'DELETE')); }}>Désactiver</Button>}
            </>}/>
        <Feedback {...a}/>
        <Panel><div className="detail-summary">
        <div>
        <label>Adresse e-mail</label>
        <strong>{b.email || '—'}</strong>
        </div>
        <div>
        <label>Statut</label>
        <Badge value={b.actif ? 'ACTIF' : 'INACTIF'}/>
        </div>
        <div>
        <label>Compétences</label>
        <div className="tags">{b.competences.map(c => <span key={c}>{c}</span>)}</div>
        </div>
        </div></Panel>
        <Disponibilites path={`/benevoles/${id}/disponibilites`} edit={edit}/>
        {open && <Modal title="Modifier le bénévole" fields={benevoleFields} initial={benevoleInitial(b)} close={() => setOpen(false)} save={async (v) => { await api(`/benevoles/${id}`, 'PUT', benevoleBody(v)); a.success(); }}/>}
        </>}</Etat>;
}
export function DocumentsList({ projetId, edit }: {
    projetId: number;
    edit: boolean;
}) {
    const a = useActions(), path = `/projets/${projetId}/documents`, list = useData<DocumentProjet[]>(path, a.revision), [busy, setBusy] = useState(false);
    async function upload(f: File) { setBusy(true); try {
        if (f.size > 8 * 1024 * 1024)
            throw new Error('Le fichier dépasse 8 Mo.');
        const body = new FormData();
        body.append('fichier', f);
        await api(path, 'POST', body);
        a.success('Document ajouté.');
    }
    catch (e) {
        await a.action(() => Promise.reject(new Error(messageErreur(e))));
    }
    finally {
        setBusy(false);
    } }
    return <>
    <div className="sub-toolbar">
    <div>
    <h3>Documents du projet</h3>
    <span className="muted">PDF, DOCX, XLSX, CSV, TXT, PNG et JPEG · 8 Mo maximum</span>
    </div>
        {edit && <label className={`btn primary file-button ${busy ? 'disabled' : ''}`}>
        <Icon name="upload" size={16}/>
        {busy ? 'Envoi…' : 'Ajouter un document'}
        <input type="file" disabled={busy} accept=".pdf,.docx,.xlsx,.csv,.txt,.png,.jpg,.jpeg" onChange={e => { const f = e.target.files?.[0]; e.target.value = ''; if (f)
            void upload(f); }}/>
        </label>}
    </div>
    <Feedback {...a}/>
    <Etat {...list}><Table rows={list.data || []} search={d => d.nom} columns={[{ label: 'Document', render: d => <div className="person">
                <Icon name="file"/>
                {d.nom}
                </div> }, { label: 'Taille', render: d => taille(d.tailleOctets) }, { label: 'Ajouté le', render: d => date(d.dateAjout, true) }, { label: 'Actions', render: d => <div className="row-actions">
                <LinkButton onClick={() => void download(`/documents/${d.id}/telecharger`, d.nom).catch(e => a.action(() => Promise.reject(e)))}>Télécharger</LinkButton>
                {edit && <LinkButton onClick={() => { if (confirm('Supprimer ce document ?'))
                    void a.action(() => api(`/documents/${d.id}`, 'DELETE')); }}>Supprimer</LinkButton>}
                </div> }]}/></Etat>
    </>;
}
export function Documents({ session }: {
    session: Session;
}) {
    const projets = useData<Projet[]>('/projets'), [selected, setSelected] = useState('');
    const id = selected || String(projets.data?.[0]?.id || '');
    return <>
    <PageTitle title="Documents" subtitle="Classement et partage des documents par projet"/>
    <Panel><Etat {...projets}>
    <div className="sub-toolbar"><label className="inline-label">Projet <select value={id} onChange={e => setSelected(e.target.value)}>{(projets.data || []).map(p => <option key={p.id} value={p.id}>{p.titre}</option>)}</select></label></div>
    {id ? <DocumentsList key={id} projetId={Number(id)} edit={droit(session, 'ADMIN', 'CHEF_PROJET')}/> : <div className="state">Aucun projet disponible.</div>}
    </Etat></Panel>
    </>;
}
