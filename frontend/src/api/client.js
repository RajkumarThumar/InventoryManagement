const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8083/api';
const API_KEY = import.meta.env.VITE_API_KEY || '';

async function request(path, options = {}) {
  const res = await fetch(`${BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(API_KEY ? { 'X-API-KEY': API_KEY } : {}),
    },
    ...options,
  });

  if (res.status === 204) return null;

  const isJson = res.headers.get('content-type')?.includes('application/json');
  const body = isJson ? await res.json() : null;

  if (!res.ok) {
    const error = new Error(body?.message || `Request failed with status ${res.status}`);
    error.status = res.status;
    error.fieldErrors = body?.fieldErrors || null;
    throw error;
  }
  return body;
}

export const api = {
  // Products
  listProducts: (params = {}) => {
    const query = new URLSearchParams(
      Object.fromEntries(Object.entries(params).filter(([, v]) => v !== '' && v !== undefined && v !== null))
    ).toString();
    return request(`/products?${query}`);
  },
  getProduct: (id) => request(`/products/${id}`),
  createProduct: (data) => request('/products', { method: 'POST', body: JSON.stringify(data) }),
  updateProduct: (id, data) => request(`/products/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  deleteProduct: (id) => request(`/products/${id}`, { method: 'DELETE' }),

  // Stock movements
  listMovements: (productId, params = {}) => {
    const query = new URLSearchParams(
      Object.fromEntries(Object.entries(params).filter(([, v]) => v !== '' && v !== undefined && v !== null))
    ).toString();
    return request(`/products/${productId}/movements?${query}`);
  },
  createMovement: (data) => request('/movements', { method: 'POST', body: JSON.stringify(data) }),
  updateMovement: (id, data) => request(`/movements/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  deleteMovement: (id) => request(`/movements/${id}`, { method: 'DELETE' }),
};
