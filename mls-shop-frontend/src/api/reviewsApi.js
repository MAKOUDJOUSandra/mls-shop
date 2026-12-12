import { request } from './client';

/** GET /api/reviews */
export const getReviews = () => request('/reviews');

/** DELETE /api/reviews/{id} : physical delete (the review is removed from the database) */
export const deleteReview = (id) => request(`/reviews/${id}`, { method: 'DELETE' });