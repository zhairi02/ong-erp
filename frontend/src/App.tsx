import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { api, ApiError, messageErreur } from './lib/api';
import { droit, initials, roleLabels } from './lib/model';
import type { Session } from './lib/model';
import Icon from './components/Icon';
import { Button, PageTitle, Panel } from './components/UI';
import { BenevoleDetail, Benevoles, Documents, MissionDetail, Missions, ProjetDetail, Projets } from './pages/Operations';
import { Finances, RapportDetail, Rapports, TableauBord } from './pages/Finances';
import { Comptes, EspaceBenevole, Profil } from './pages/Comptes';
function Brand() {
    return <div className="brand">
    <span className="brand-symbol"><svg viewBox="0 0 32 32" aria-hidden="true">
    <path d="M16 3 28 10v12L16 29 4 22V10z" fill="none" stroke="currentColor" strokeWidth="1.7"/>
    <path d="M16 23s-8-4.8-8-9.2a4.5 4.5 0 0 1 8-2.8 4.5 4.5 0 0 1 8 2.8C24 18.2 16 23 16 23Z" fill="currentColor"/>
    </svg></span>
    <span>ONG<span className="brand-light"> ERP</span></span>
    </div>;
}
function Login({ onLogin, initialError }: {
    onLogin: (s: Session) => void;
    initialError: string;
}) {
    const [organisation, setOrganisation] = useState('ong-demo'), [email, setEmail] = useState(''), [password, setPassword] = useState(''), [error, setError] = useState(initialError), [busy, setBusy] = useState(false), [show, setShow] = useState(false);
    async function submit(e: FormEvent) { e.preventDefault(); setBusy(true); setError(''); try {
        await api('/auth/login', 'POST', new URLSearchParams({ username: `${organisation.trim()}:${email.trim()}`, password }), false);
        onLogin(await api<Session>('/auth/me', 'GET', undefined, false));
    }
    catch (e) {
        setError(messageErreur(e));
    }
    finally {
        setBusy(false);
    } }
    return <main className="login-page">
    <div className="login-side">
    <Brand />
    <div className="login-art" aria-hidden="true"><svg viewBox="0 0 440 250">
    <rect x="34" y="23" width="372" height="202" rx="8" fill="#fff" opacity=".1"/>
    <rect x="49" y="40" width="342" height="168" rx="6" fill="#f5f8ff"/>
    <rect x="49" y="40" width="75" height="168" rx="6" fill="#203c62"/>
    <path d="M63 59h45M63 81h32M63 98h40M63 115h30M63 132h35" stroke="#91afce" strokeWidth="5" strokeLinecap="round"/>
    <rect x="137" y="53" width="239" height="18" rx="3" fill="#dce6f3"/>
    <rect x="137" y="82" width="71" height="42" rx="4" fill="#fff"/>
    <rect x="220" y="82" width="71" height="42" rx="4" fill="#fff"/>
    <rect x="303" y="82" width="73" height="42" rx="4" fill="#fff"/>
    <path d="M150 110h34M234 110h27M316 110h36" stroke="#3675c9" strokeWidth="7" strokeLinecap="round"/>
    <rect x="137" y="135" width="144" height="59" rx="4" fill="#fff"/>
    <rect x="291" y="135" width="85" height="59" rx="4" fill="#fff"/>
    <path d="M150 181l22-22 20 9 22-18 25 8 26-15" stroke="#3675c9" fill="none" strokeWidth="3"/>
    <circle cx="334" cy="164" r="17" fill="none" stroke="#18a49a" strokeWidth="8"/>
    <path d="M334 147a17 17 0 0 1 17 17" fill="none" stroke="#3675c9" strokeWidth="8"/>
    </svg></div>
    <div className="login-side-copy">
    <h2>Gestion des organisations humanitaires</h2>
    <p>Projets, ressources humaines, finances et documents dans un espace de travail commun.</p>
    </div>
    <small>ONG ERP</small>
    </div>
    <div className="login-main"><div className="login-card">
    <div className="login-mobile-brand"><Brand /></div>
    <h1>Connexion</h1>
    <p>Accédez à votre espace de travail.</p>
    {error && <div className="alert" role="alert">{error}</div>}
    <form onSubmit={submit}>
    <label>Identifiant de l’organisation<input value={organisation} onChange={e => setOrganisation(e.target.value)} required autoComplete="organization"/></label>
    <label>Adresse e-mail<input type="email" value={email} onChange={e => setEmail(e.target.value)} required autoComplete="username" placeholder="nom@organisation.fr"/></label>
    <label>Mot de passe<div className="password-field">
    <input type={show ? 'text' : 'password'} value={password} onChange={e => setPassword(e.target.value)} required autoComplete="current-password"/>
    <button type="button" onClick={() => setShow(!show)}>{show ? 'Masquer' : 'Afficher'}</button>
    </div></label>
    <Button type="submit" disabled={busy}>{busy ? 'Connexion…' : 'Se connecter'}</Button>
    </form>
    <div className="login-help"><Icon name="shield" size={17}/> Accès réservé aux utilisateurs autorisés.</div>
    </div></div>
    </main>;
}
const navItems = [{ id: 'dashboard', label: 'Tableau de bord', icon: 'dashboard', roles: ['ADMIN', 'FINANCIER'] }, { id: 'projets', label: 'Projets', icon: 'projects', roles: ['ADMIN', 'CHEF_PROJET', 'COORDINATEUR', 'FINANCIER'] }, { id: 'missions', label: 'Missions', icon: 'calendar', roles: ['ADMIN', 'CHEF_PROJET', 'COORDINATEUR', 'FINANCIER'] }, { id: 'benevoles', label: 'Bénévoles', icon: 'users', roles: ['ADMIN', 'CHEF_PROJET', 'COORDINATEUR'] }, { id: 'finances', label: 'Finances', icon: 'finance', roles: ['ADMIN', 'FINANCIER'] }, { id: 'rapports', label: 'Rapports', icon: 'reports', roles: ['ADMIN', 'FINANCIER'] }, { id: 'documents', label: 'Documents', icon: 'file', roles: ['ADMIN', 'CHEF_PROJET', 'COORDINATEUR', 'FINANCIER'] }, { id: 'utilisateurs', label: 'Utilisateurs', icon: 'settings', roles: ['ADMIN'] }, { id: 'espace', label: 'Mon espace', icon: 'heart', roles: ['BENEVOLE'] }, { id: 'profil', label: 'Mon compte', icon: 'user', roles: [] }];
function currentPath() { return location.hash.replace(/^#\/?/, '').replace(/\/$/, ''); }
export default function App() {
    const [session, setSession] = useState<Session | null>(null), [checking, setChecking] = useState(true), [error, setError] = useState(''), [route, setRoute] = useState(currentPath), [menu, setMenu] = useState(false), [logoutBusy, setLogoutBusy] = useState(false), [logoutError, setLogoutError] = useState('');
    useEffect(() => { let mounted = true; api<Session>('/auth/me', 'GET', undefined, false).then(s => { if (mounted)
        setSession(s); }).catch(e => { if (mounted && (!(e instanceof ApiError) || e.status !== 401))
        setError(messageErreur(e)); }).finally(() => { if (mounted)
        setChecking(false); }); return () => { mounted = false; }; }, []);
    useEffect(() => { const change = () => { setRoute(currentPath()); setMenu(false); window.scrollTo(0, 0); }; const expired = () => { setSession(null); setError('Votre session a expiré. Veuillez vous reconnecter.'); }; window.addEventListener('hashchange', change); window.addEventListener('session-expired', expired); return () => { window.removeEventListener('hashchange', change); window.removeEventListener('session-expired', expired); }; }, []);
    function go(path: string) { location.hash = `/${path}`; setRoute(path); setMenu(false); window.scrollTo(0, 0); }
    async function logout() { setLogoutBusy(true); setLogoutError(''); try {
        await api('/auth/logout', 'POST');
        setSession(null);
        setError('');
        go('');
    }
    catch (e) {
        setLogoutError(messageErreur(e));
    }
    finally {
        setLogoutBusy(false);
    } }
    function refreshAccount() { void api<Session>('/auth/me').then(setSession).catch(() => { }); }
    if (checking)
        return <div className="boot">
        <Brand />
        <div className="state"><span className="spinner"/> Connexion à votre espace…</div>
        </div>;
    if (!session)
        return <Login initialError={error} onLogin={s => { setSession(s); setError(''); go(''); }}/>;
    const visible = navItems.filter(n => !n.roles.length || droit(session, ...n.roles)), defaultPage = visible[0]?.id || 'profil', path = route || defaultPage, [page, rawId] = path.split('/'), id = Number(rawId), allowed = visible.some(n => n.id === page), validId = Number.isSafeInteger(id) && id > 0;
    let content;
    if (!allowed)
        content = <>
        <PageTitle title="Accès restreint"/>
        <Panel><div className="state">Vous n’avez pas accès à cette page. <Button onClick={() => go(defaultPage)}>Retour à l’accueil</Button></div></Panel>
        </>;
    else
        switch (page) {
            case 'dashboard':
                content = <TableauBord go={go}/>;
                break;
            case 'projets':
                content = validId ? <ProjetDetail id={id} session={session} go={go}/> : <Projets session={session} go={go}/>;
                break;
            case 'missions':
                content = validId ? <MissionDetail id={id} session={session} go={go}/> : <Missions session={session} go={go}/>;
                break;
            case 'benevoles':
                content = validId ? <BenevoleDetail id={id} session={session} go={go}/> : <Benevoles session={session} go={go}/>;
                break;
            case 'finances':
                content = <Finances go={go}/>;
                break;
            case 'rapports':
                content = validId ? <RapportDetail id={id} go={go}/> : <Rapports go={go}/>;
                break;
            case 'documents':
                content = <Documents session={session}/>;
                break;
            case 'utilisateurs':
                content = <Comptes session={session} onAccountChange={refreshAccount}/>;
                break;
            case 'espace':
                content = <EspaceBenevole />;
                break;
            default: content = <Profil session={session}/>;
        }
    return <div className="app-shell">
    {menu && <button className="mobile-overlay" aria-label="Fermer la navigation" onClick={() => setMenu(false)}/>}
    <aside className={`sidebar ${menu ? 'open' : ''}`}>
    <button className="brand-button" onClick={() => go(defaultPage)}><Brand /></button>
    <div className="org-card">
    <span className="org-avatar">{initials(session.organisation.nom)}</span>
    <div>
    <strong>{session.organisation.nom}</strong>
    <small>Organisation</small>
    </div>
    </div>
    <nav aria-label="Navigation principale">{visible.map(n => <button key={n.id} className={page === n.id ? 'active' : ''} onClick={() => go(n.id)} aria-current={page === n.id ? 'page' : undefined}>
        <Icon name={n.icon}/>
        <span>{n.label}</span>
        {page === n.id && <i />}
        </button>)}</nav>
    <div className="sidebar-bottom">
    <span className="secure"><Icon name="shield" size={16}/> Espace sécurisé</span>
    <button onClick={() => void logout()} disabled={logoutBusy}><Icon name="logout"/> Déconnexion</button>
    </div>
    </aside>
    <div className="workspace">
    <header className="topbar">
    <div className="top-left">
    <button className="icon-btn menu-toggle" aria-label="Ouvrir la navigation" onClick={() => setMenu(!menu)}><Icon name="menu"/></button>
    <span className="top-org">{session.organisation.nom}</span>
    <Icon name="arrow" size={14}/>
    <span className="top-current">{visible.find(n => n.id === page)?.label || 'Accueil'}</span>
    </div>
    <button className="account" onClick={() => go('profil')}>
    <span className="avatar">{initials(session.utilisateur.nom)}</span>
    <span className="account-text">
    <strong>{session.utilisateur.nom}</strong>
    <small>{session.utilisateur.roles.map(r => roleLabels[r] || r).join(' · ')}</small>
    </span>
    <Icon name="down" size={15}/>
    </button>
    </header>
    <main className="main-content" key={path}>
    {logoutError && <div className="alert" role="alert">{logoutError}</div>}
    {content}
    </main>
    <footer className="footer">
    <span>ONG ERP</span>
    <span>{session.organisation.nom}</span>
    </footer>
    </div>
    </div>;
}
