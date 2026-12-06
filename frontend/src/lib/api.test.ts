import { afterEach, describe, expect, it, vi } from 'vitest'
import { api, ApiError } from './api'

afterEach(() => vi.unstubAllGlobals())

describe('client HTTP', () => {
  it('utilise la session et un jeton CSRF pour écrire', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'test-token', headerName: 'X-CSRF-TOKEN' })))
      .mockResolvedValueOnce(new Response(JSON.stringify({ id: 1 }), { status: 201 }))
    vi.stubGlobal('fetch', fetchMock)
    await expect(api('/projets', 'POST', { titre: 'Projet' })).resolves.toEqual({ id: 1 })
    expect(fetchMock).toHaveBeenNthCalledWith(1, '/api/v1/auth/csrf', expect.objectContaining({ credentials: 'same-origin' }))
    expect(fetchMock).toHaveBeenNthCalledWith(2, '/api/v1/projets', expect.objectContaining({
      method: 'POST', credentials: 'same-origin', headers: expect.objectContaining({ 'X-CSRF-TOKEN': 'test-token', 'Content-Type': 'application/json' }), body: '{"titre":"Projet"}',
    }))
  })
  it('accepte une réponse sans contenu après connexion', async () => {
    vi.stubGlobal('fetch', vi.fn()
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 't', headerName: 'X-CSRF-TOKEN' })))
      .mockResolvedValueOnce(new Response(null, { status: 204 })))
    await expect(api('/auth/login', 'POST', new URLSearchParams({ username: 'ong:admin@test.invalid', password: 'mot-de-passe-test' }), false)).resolves.toBeUndefined()
  })
  it('remonte une erreur métier du serveur', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(JSON.stringify({ erreur: 'Opération impossible' }), { status: 409 })))
    await expect(api('/projets')).rejects.toMatchObject({ status: 409, message: 'Opération impossible' } satisfies Partial<ApiError>)
  })
})
