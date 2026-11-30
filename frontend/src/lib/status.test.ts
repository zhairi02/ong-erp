import { describe, expect, it } from 'vitest'
import { estStatutValide } from './status'

describe('statut de l’API', () => {
  it('reconnaît une réponse de statut valide', () => {
    expect(estStatutValide({ application: 'ONG-ERP', status: 'UP', version: '0.2.0' })).toBe(true)
  })

  it('rejette une réponse incorrecte', () => {
    expect(estStatutValide({ status: 'UP' })).toBe(false)
    expect(estStatutValide(null)).toBe(false)
  })
})
