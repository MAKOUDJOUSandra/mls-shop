import { request } from './client';

/** GET /api/categories */
export const getCategories = () => request('/categories');