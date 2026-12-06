export class ApiError extends Error {
    constructor(public status: number, message: string) { super(message); }
}
const base = '/api/v1';
async function verifier(response: Response, signaler = true) {
    if (response.ok)
        return response;
    if (response.status === 401 && signaler)
        window.dispatchEvent(new Event('session-expired'));
    const data = await response.json().catch(() => null);
    const message = data?.erreur || data?.message || data?.detail;
    const messages: Record<number, string> = { 400: 'Vérifiez les informations saisies.', 401: 'Identifiants invalides ou session expirée.', 403: 'Vous ne disposez pas des droits nécessaires.', 404: 'Cette ressource est introuvable.', 409: 'Cette opération entre en conflit avec les données existantes.', 413: 'Le fichier est trop volumineux.' };
    throw new ApiError(response.status, message || messages[response.status] || `Erreur du serveur (${response.status}).`);
}
export async function api<T>(path: string, method = 'GET', body?: unknown, signaler = true): Promise<T> {
    const headers: Record<string, string> = { Accept: 'application/json' };
    if (method !== 'GET') {
        const response = await verifier(await fetch(base + '/auth/csrf', { credentials: 'same-origin', cache: 'no-store' }), signaler);
        const csrf = await response.json() as {
            headerName: string;
            token: string;
        };
        headers[csrf.headerName] = csrf.token;
    }
    let contenu: BodyInit | undefined;
    if (body instanceof FormData || body instanceof URLSearchParams)
        contenu = body;
    else if (body !== undefined) {
        headers['Content-Type'] = 'application/json';
        contenu = JSON.stringify(body);
    }
    const response = await verifier(await fetch(base + path, { method, headers, body: contenu, credentials: 'same-origin', cache: 'no-store' }), signaler);
    return response.status === 204 ? undefined as T : response.json() as Promise<T>;
}
export async function download(path: string, filename: string) {
    const response = await verifier(await fetch(base + path, { credentials: 'same-origin' }));
    const url = URL.createObjectURL(await response.blob());
    const lien = document.createElement('a');
    lien.href = url;
    lien.download = filename;
    lien.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
}
export function messageErreur(error: unknown) {
    return error instanceof Error ? error.message : 'Une erreur est survenue.';
}
