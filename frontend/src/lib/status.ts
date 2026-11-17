export type ApiStatus = {
  application: string
  status: string
  version: string
}

export function estStatutValide(valeur: unknown): valeur is ApiStatus {
  if (typeof valeur !== 'object' || valeur === null) return false
  const resultat = valeur as Record<string, unknown>
  return (
    resultat.application === 'ONG-ERP' &&
    resultat.status === 'UP' &&
    typeof resultat.version === 'string'
  )
}
