import { request } from './client';

/** GET /api/products : the visible products (all of them with includeInactive = true, for the administrator) */
export const getProducts = (includeInactive = false) =>
  request(`/products${includeInactive ? '?includeInactive=true' : ''}`);

/** GET /api/products/{id} */
export const getProduct = (id, includeInactive = false) =>
  request(`/products/${id}${includeInactive ? '?includeInactive=true' : ''}`);

/** POST /api/products */
export const createProduct = (product) =>
  request('/products', { method: 'POST', body: JSON.stringify(product) });

/** PUT /api/products/{id} : replaces the product */
export const updateProduct = (id, product) =>
  request(`/products/${id}`, { method: 'PUT', body: JSON.stringify(product) });

/** DELETE /api/products/{id} : logical delete (the product becomes invisible) */
export const deleteProduct = (id) => request(`/products/${id}`, { method: 'DELETE' });