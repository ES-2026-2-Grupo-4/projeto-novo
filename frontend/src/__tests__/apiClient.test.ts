import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';

// vi.hoisted roda ANTES dos imports estáticos, então o BASE_URL (lido no topo
// do apiClient) já enxerga a env. Import estático => o v8 rastreia a cobertura.
vi.hoisted(() => {
  vi.stubEnv('VITE_API_URL', 'http://api.test');
});

import { apiClient, HttpError } from '../infrastructure/http/apiClient';

const fetchMock = vi.fn();

function jsonResponse(
  body: unknown,
  { ok = true, status = 200, contentType = 'application/json' as string | null } = {},
) {
  return {
    ok,
    status,
    headers: {
      get: (key: string) =>
        key.toLowerCase() === 'content-type' ? contentType : null,
    },
    json: async () => body,
  };
}

describe('apiClient', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', fetchMock);
    fetchMock.mockReset();
    localStorage.clear();
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('GET monta a URL com BASE_URL e retorna o JSON', async () => {
    fetchMock.mockResolvedValue(jsonResponse({ id: '1' }));
    const data = await apiClient.get<{ id: string }>('/teams/me');
    expect(data).toEqual({ id: '1' });
    const [url, config] = fetchMock.mock.calls[0];
    expect(url).toBe('http://api.test/teams/me');
    expect(config.method).toBe('GET');
  });

  it('POST serializa o body e seta Content-Type application/json', async () => {
    fetchMock.mockResolvedValue(jsonResponse({ ok: true }));
    await apiClient.post('/x', { nome: 'Time A' });
    const [, config] = fetchMock.mock.calls[0];
    expect(config.method).toBe('POST');
    expect(config.body).toBe(JSON.stringify({ nome: 'Time A' }));
    expect(config.headers.get('Content-Type')).toBe('application/json');
  });

  it('não seta Content-Type quando não há body (GET)', async () => {
    fetchMock.mockResolvedValue(jsonResponse({}));
    await apiClient.get('/x');
    const [, config] = fetchMock.mock.calls[0];
    expect(config.headers.get('Content-Type')).toBeNull();
  });

  it('adiciona Authorization Bearer quando requiresAuth e há token', async () => {
    localStorage.setItem('@arena:token', 'abc123');
    fetchMock.mockResolvedValue(jsonResponse({}));
    await apiClient.get('/me', { requiresAuth: true });
    const [, config] = fetchMock.mock.calls[0];
    expect(config.headers.get('Authorization')).toBe('Bearer abc123');
  });

  it('não adiciona Authorization quando requiresAuth mas sem token', async () => {
    fetchMock.mockResolvedValue(jsonResponse({}));
    await apiClient.get('/me', { requiresAuth: true });
    const [, config] = fetchMock.mock.calls[0];
    expect(config.headers.get('Authorization')).toBeNull();
  });

  it('retorna null quando a resposta não é JSON', async () => {
    fetchMock.mockResolvedValue(jsonResponse(null, { contentType: null }));
    const data = await apiClient.get('/x');
    expect(data).toBeNull();
  });

  it('lança HttpError com mensagem e código do backend em erro', async () => {
    fetchMock.mockResolvedValue(
      jsonResponse(
        { mensagem: 'Credenciais inválidas', codigo: 'AUTH_INVALIDA' },
        { ok: false, status: 401 },
      ),
    );
    await expect(apiClient.post('/v1/auth/login', {})).rejects.toSatisfy(
      (e: unknown) => {
        expect(e).toBeInstanceOf(HttpError);
        const err = e as HttpError;
        expect(err.status).toBe(401);
        expect(err.message).toBe('Credenciais inválidas');
        expect(err.code).toBe('AUTH_INVALIDA');
        return true;
      },
    );
  });

  it('usa "message" quando o backend não manda "mensagem"', async () => {
    fetchMock.mockResolvedValue(
      jsonResponse({ message: 'Not found' }, { ok: false, status: 404 }),
    );
    await expect(apiClient.get('/x')).rejects.toThrowError('Not found');
  });

  it('usa fallback "Erro HTTP <status>" quando não há corpo de erro', async () => {
    fetchMock.mockResolvedValue(
      jsonResponse(null, { ok: false, status: 500, contentType: null }),
    );
    await expect(apiClient.get('/x')).rejects.toThrowError('Erro HTTP 500');
  });

  it('expõe os métodos PUT, PATCH e DELETE', async () => {
    fetchMock.mockResolvedValue(jsonResponse({}));
    await apiClient.put('/a', { v: 1 });
    await apiClient.patch('/b', { v: 2 });
    await apiClient.delete('/c');
    expect(fetchMock.mock.calls[0][1].method).toBe('PUT');
    expect(fetchMock.mock.calls[1][1].method).toBe('PATCH');
    expect(fetchMock.mock.calls[2][1].method).toBe('DELETE');
  });
});
