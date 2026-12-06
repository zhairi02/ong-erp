import { useState } from 'react';
import { api } from '../lib/api';
import { date, initials, roleLabels, roles } from '../lib/model';
import type { Benevole, Compte, MissionPersonnelle, Session } from '../lib/model';
import { Badge, Button, Etat, Feedback, LinkButton, Modal, PageTitle, Panel, Table, useActions, useData, yesNo } from '../components/UI';
import type { Field } from '../components/UI';
import { Disponibilites } from './Operations';
export function Comptes({ onAccountChange, session }: {
    onAccountChange: () => void;
    session: Session;
}) {
    const a = useActions(), data = useData<Compte[]>('/utilisateurs', a.revision), benevoles = useData<Benevole[]>('/benevoles', a.revision), [modal, setModal] = useState(''), [selected, setSelected] = useState<Compte>(), [roleSelection, setRoleSelection] = useState<string[]>([]);
    const liaison = useData<{
        benevoleId: number | null;
    }>(modal === 'liaison' && selected ? `/utilisateurs/${selected.id}/benevole` : null);
    function ouvrir(c?: Compte) { setSelected(c); setRoleSelection(c?.roles || ['BENEVOLE']); setModal('edit'); }
    const fields: Field[] = [{ name: 'nom', label: 'Nom complet', required: true, maxLength: 200, wide: true }, { name: 'email', label: 'Adresse e-mail', type: 'email', required: true, maxLength: 255 }, { name: 'actif', label: 'Statut', options: yesNo, required: true }, { name: 'motDePasse', label: selected ? 'Nouveau mot de passe' : 'Mot de passe', type: 'password', required: !selected, hint: selected ? 'Laisser vide pour conserver le mot de passe.' : 'Au moins 12 caractères.', maxLength: 72, wide: true }, ...roles.map(r => ({ name: `role_${r}`, label: roleLabels[r], options: [{ value: 'true', label: 'Autorisé' }, { value: 'false', label: 'Non autorisé' }], required: true }))];
    return <>
    <PageTitle title="Utilisateurs" subtitle="Gestion des comptes et des autorisations" actions={<Button icon="plus" onClick={() => ouvrir()}>Nouvel utilisateur</Button>}/>
    <Feedback {...a}/>
    <Panel><Etat {...data}><Table rows={data.data || []} search={c => [c.nom, c.email, ...c.roles.map(r => roleLabels[r])].join(' ')} filters={{ label: 'Tous les statuts', values: yesNo, get: c => String(c.actif) }} columns={[{ label: 'Nom', render: c => <div className="person">
                <span className="avatar small">{initials(c.nom)}</span>
                <strong>{c.nom}</strong>
                </div> }, { label: 'Adresse e-mail', render: c => c.email }, { label: 'Rôles', render: c => <div className="tags">{c.roles.map(r => <span key={r}>{roleLabels[r] || r}</span>)}</div> }, { label: 'Statut', render: c => <Badge value={c.actif ? 'ACTIF' : 'INACTIF'}/> }, { label: 'Actions', render: c => <div className="row-actions">
                <LinkButton onClick={() => ouvrir(c)}>Modifier</LinkButton>
                {c.roles.includes('BENEVOLE') && <LinkButton onClick={() => { setSelected(c); setModal('liaison'); }}>Profil bénévole</LinkButton>}
                </div> }]}/></Etat></Panel>
    {modal === 'edit' && <Modal title={selected ? 'Modifier le compte' : 'Nouvel utilisateur'} fields={fields} initial={{ nom: selected?.nom || '', email: selected?.email || '', actif: String(selected?.actif ?? true), ...Object.fromEntries(roles.map(r => [`role_${r}`, String(roleSelection.includes(r))])) }} close={() => setModal('')} save={async (v) => { const chosen = roles.filter(r => v[`role_${r}`] === 'true'); if (!chosen.length)
        throw new Error('Sélectionnez au moins un rôle.'); if (v.motDePasse && v.motDePasse.length < 12)
        throw new Error('Le mot de passe doit contenir au moins 12 caractères.'); await api(`/utilisateurs${selected ? `/${selected.id}` : ''}`, selected ? 'PUT' : 'POST', { nom: v.nom, email: v.email, actif: v.actif === 'true', roles: chosen, motDePasse: v.motDePasse || null }); a.success(); if (selected?.id === session.utilisateur.id)
        onAccountChange(); }}/>}
    {modal === 'liaison' && selected && <Etat loading={liaison.loading || benevoles.loading} error={liaison.error || benevoles.error}>{liaison.data && <Modal title={`Profil de ${selected.nom}`} fields={[{ name: 'benevoleId', label: 'Bénévole associé', wide: true, options: [{ value: 'none', label: 'Aucun profil' }, ...(benevoles.data || []).filter(b => b.actif || b.id === liaison.data?.benevoleId).map(b => ({ value: String(b.id), label: b.nom }))], required: true }]} initial={{ benevoleId: liaison.data.benevoleId ? String(liaison.data.benevoleId) : 'none' }} close={() => setModal('')} save={async (v) => { await api(`/utilisateurs/${selected.id}/benevole`, 'PUT', { benevoleId: v.benevoleId === 'none' ? null : Number(v.benevoleId) }); a.success('Profil bénévole associé.'); }}/>}</Etat>}
    </>;
}
export function EspaceBenevole() {
    const profil = useData<Benevole>('/espace-benevole/profil'), missions = useData<MissionPersonnelle[]>('/espace-benevole/missions');
    const b = profil.data;
    return <>
    <PageTitle title="Mon espace" subtitle="Mes missions, compétences et disponibilités"/>
    <Etat {...profil}>{b && <>
        <Panel title="Mon profil"><div className="detail-summary">
        <div>
        <label>Nom</label>
        <strong>{b.nom}</strong>
        </div>
        <div>
        <label>Adresse e-mail</label>
        <strong>{b.email || '—'}</strong>
        </div>
        <div>
        <label>Compétences</label>
        <div className="tags">{b.competences.map(c => <span key={c}>{c}</span>)}</div>
        </div>
        </div></Panel>
        <Panel title="Mes missions"><Etat {...missions}><Table rows={missions.data || []} search={m => `${m.mission} ${m.projet} ${m.lieu}`} columns={[{ label: 'Mission', render: m => m.mission }, { label: 'Projet', render: m => m.projet }, { label: 'Lieu', render: m => m.lieu || '—' }, { label: 'Début', render: m => date(m.debut, true) }, { label: 'Fin', render: m => date(m.fin, true) }, { label: 'Compétence', render: m => m.competence || '—' }, { label: 'Affectation', render: m => <Badge value={m.statut}/> }, { label: 'Mission', render: m => <Badge value={m.statutMission}/> }]}/></Etat></Panel>
        <Disponibilites path="/espace-benevole/disponibilites" edit/>
        </>}</Etat>
    </>;
}
export function Profil({ session }: {
    session: Session;
}) {
    const c = session.utilisateur;
    return <>
    <PageTitle title="Mon compte"/>
    <Panel title="Informations personnelles">
    <div className="profile-intro">
    <span className="avatar large">{initials(c.nom)}</span>
    <div>
    <h2>{c.nom}</h2>
    <p>{c.email}</p>
    </div>
    </div>
    <div className="detail-summary">
    <div>
    <label>Organisation</label>
    <strong>{session.organisation.nom}</strong>
    </div>
    <div>
    <label>Rôles</label>
    <div className="tags">{c.roles.map(r => <span key={r}>{roleLabels[r] || r}</span>)}</div>
    </div>
    <div>
    <label>Statut</label>
    <Badge value={c.actif ? 'ACTIF' : 'INACTIF'}/>
    </div>
    </div>
    </Panel>
    </>;
}
