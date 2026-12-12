import { request } from './client';

/** POST /api/auth/login (demo: e-mail only, no password) */
export const login = (email) => request('/auth/login', { method: 'POST', body: JSON.stringify({ email }) });

/** GET /api/products/{id}/reviews */
export const getProductReviews = (productId) => request(`/products/${productId}/reviews`);

/** GET /api/products/{id}/variants */
export const getVariants = (productId) => request(`/products/${productId}/variants`);

/** GET /api/users/{id}/cart (the promo code is optional) */
export const getCart = (userId, promoCode) =>
  request(`/users/${userId}/cart${promoCode ? `?promoCode=${encodeURIComponent(promoCode)}` : ''}`);

/** POST /api/users/{id}/cart/items */
export const addToCart = (userId, variantId, quantity) =>
  request(`/users/${userId}/cart/items`, { method: 'POST', body: JSON.stringify({ variantId, quantity }) });

/** PUT /api/users/{id}/cart/items/{variantId} */
export const updateCartQuantity = (userId, variantId, quantity) =>
  request(`/users/${userId}/cart/items/${variantId}`, { method: 'PUT', body: JSON.stringify({ quantity }) });

/** DELETE /api/users/{id}/cart/items/{variantId} */
export const removeFromCart = (userId, variantId) =>
  request(`/users/${userId}/cart/items/${variantId}`, { method: 'DELETE' });

/** DELETE /api/users/{id}/cart (204: no answer body) */
export const clearCart = (userId) => request(`/users/${userId}/cart`, { method: 'DELETE' });

/** POST /api/users/{id}/orders */
export const placeOrder = (userId, promoCode) =>
  request(`/users/${userId}/orders`, { method: 'POST', body: JSON.stringify({ promoCode: promoCode || null }) });

/** GET /api/users/{id}/orders */
export const getOrders = (userId) => request(`/users/${userId}/orders`);