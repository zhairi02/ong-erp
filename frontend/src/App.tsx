import { useEffect, useState } from 'react'
import { estStatutValide } from './lib/status'

type ModuleId = 'accueil' | 'projets' | 'finances' | 'benevoles' | 'documents'
type Module = {
  id: Exclude<ModuleId, 'accueil'>
  numero: string
  titre: string
  responsable: string
  description: string
  parcours: string
  etiquette: string
}

const modules: Module[] = [
  {
    id: 'projets', numero: '01', titre: 'Projets & missions', responsable: 'Fatoumata Dembélé',
    description: 'Créer des projets, planifier les missions et définir les compétences et effectifs nécessaires.',
    parcours: 'Projet « Distribution alimentaire » : 2 missions, 20 000 € de budget prévisionnel.',
    etiquette: 'Gestion opérationnelle',
  },
  {
    id: 'finances', numero: '02', titre: 'Dons & budgets', responsable: 'Alexis Lacombe',
    description: 'Enregistrer les donateurs, les dons et les dépenses ; calculer un solde traçable par projet.',
    parcours: 'Don de 2 000 €, dépense de 350 € : consulter les mouvements et le solde calculé.',
    etiquette: 'Suivi financier',
  },
  {
    id: 'benevoles', numero: '03', titre: 'Bénévoles & affectations', responsable: 'Mohammed Zhairi',
    description: 'Gérer les profils, les compétences, les disponibilités et les affectations aux missions.',
    parcours: 'Une mission indique ses besoins ; le coordinateur affecte des bénévoles disponibles.',
    etiquette: 'Coordination terrain',
  },
  {
    id: 'documents', numero: '04', titre: 'Documents & exports', responsable: 'Équipe entière',
    description: 'Joindre des documents aux projets, consulter des comptes rendus et préparer des exports CSV.',
    parcours: 'Associer un compte rendu à un projet et exporter la liste de ses dépenses.',
    etiquette: 'Fonctionnalité transversale',
  },
]

function App() {
  const [page, setPage] = useState<ModuleId>('accueil')
  const [apiConnectee, setApiConnectee] = useState<boolean | null>(null)
  const [version, setVersion] = useState<string | null>(null)

  useEffect(() => {
    const controleur = new AbortController()
    fetch('/api/v1/status', { signal: controleur.signal })
      .then((reponse) => {
        if (!reponse.ok) throw new Error('API indisponible')
        return reponse.json() as Promise<unknown>
      })
      .then((reponse) => {
        if (!estStatutValide(reponse)) throw new Error('Réponse invalide')
        setVersion(reponse.version)
        setApiConnectee(true)
      })
      .catch(() => {
        if (!controleur.signal.aborted) setApiConnectee(false)
      })
    return () => controleur.abort()
  }, [])

  const moduleActuel = modules.find((module) => module.id === page)

  return (
    <div className="shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-symbol">O<span className="brand-dot">•</span></span>
          <div><strong>ONG-ERP</strong><small>Gestion humanitaire</small></div>
        </div>
        <div className="sidebar-section">ESPACE DE TRAVAIL</div>
        <nav aria-label="Navigation principale" className="nav">
          <button className={page === 'accueil' ? 'nav-item active' : 'nav-item'} onClick={() => setPage('accueil')}>
            <span className="nav-icon">⌂</span> Vue d'ensemble
          </button>
          {modules.map((module) => (
            <button key={module.id} className={page === module.id ? 'nav-item active' : 'nav-item'} onClick={() => setPage(module.id)}>
              <span className="nav-icon">{module.numero}</span> {module.titre}
            </button>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="university-tag">Projet universitaire</div>
          <strong>M1 MIAGE</strong>
          <span>Université Paris Nanterre</span>
          <span>Version 0.2.0 · Novembre 2026</span>
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <div className="breadcrumb">ONG-ERP <span>/</span> {moduleActuel?.titre ?? 'Vue d’ensemble'}</div>
          <div className="topbar-right"><span className="environment">ENVIRONNEMENT LOCAL</span><span className="avatar">É</span></div>
        </header>
        <div className="content">
          <div className="eyebrow">PREUVE DE CONCEPT · RENDU 3</div>
          <h1>{moduleActuel?.titre ?? 'Un seul espace pour agir ensemble.'}</h1>
          <p className="lead">{moduleActuel?.description ?? 'Centraliser les projets, les financements et les bénévoles des organisations humanitaires dans un outil commun.'}</p>

          <div className="notice" role="status">
            <span className="notice-mark">i</span>
            <div><strong>Version backend 0.2.0</strong><p>Les API projets, finances, bénévoles et reporting sont disponibles en mode local demo. Cette interface reste une maquette ; les formulaires et les documents sont à développer.</p></div>
          </div>

          {moduleActuel ? (
            <section className="module-detail" aria-label="Détails du module">
              <div className="detail-header"><span className="module-number">MODULE {moduleActuel.numero}</span><span className="pill">{moduleActuel.id === 'documents' ? 'À développer' : 'API disponible'}</span></div>
              <h2>{moduleActuel.etiquette}</h2>
              <p>{moduleActuel.description}</p>
              <div className="detail-grid">
                <div><span className="info-label">RESPONSABLE</span><strong>{moduleActuel.responsable}</strong></div>
                <div><span className="info-label">SCÉNARIO CIBLE</span><span>{moduleActuel.parcours}</span></div>
              </div>
              <button className="return-button" onClick={() => setPage('accueil')}>← Retour à la vue d'ensemble</button>
            </section>
          ) : (
            <>
              <div className="section-heading"><h2>Les espaces de gestion</h2><span>3 modules métier + 1 espace partagé</span></div>
              <div className="module-grid">
                {modules.map((module) => (
                  <button key={module.id} className="module-card" onClick={() => setPage(module.id)}>
                    <div className="module-card-top"><span className="module-number">{module.numero}</span><span className="arrow">↗</span></div>
                    <h3>{module.titre}</h3>
                    <p>{module.description}</p>
                    <div className="module-card-bottom"><span>{module.responsable}</span><span className="tiny-pill">{module.id === 'documents' ? 'À développer' : 'API disponible'}</span></div>
                  </button>
                ))}
              </div>
              <div className="status-grid">
                <section className="status-card"><span className="info-label">STATUT DU BACKEND</span>
                  <strong>{apiConnectee === null ? 'Vérification…' : apiConnectee ? 'API connectée' : 'API indisponible'}</strong>
                  <p>{apiConnectee ? `Spring Boot v${version} répond correctement.` : 'Lancer le backend et vérifier /api/v1/status.'}</p>
                </section>
                <section className="status-card"><span className="info-label">PROCHAINE ÉTAPE</span><strong>Interface métier</strong><p>Connexion définitive, formulaires et documents.</p></section>
              </div>
            </>
          )}
          <footer>ONG-ERP · Projet pédagogique · Données de démonstration fictives uniquement</footer>
        </div>
      </main>
    </div>
  )
}

export default App
