import { useEffect, useState } from 'react';
import { deleteReview, getReviews } from '../api/reviewsApi';

export default function ReviewList() {
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [info, setInfo] = useState('');
  const [reloadKey, setReloadKey] = useState(0);   // changing it reloads the list

  useEffect(() => {
    let ignore = false;
    getReviews()
      .then((data) => { if (!ignore) setReviews(Array.isArray(data) ? data : []); })
      .catch((e) => { if (!ignore) setError(e.message); })
      .finally(() => { if (!ignore) setLoading(false); });
    return () => { ignore = true; };
  }, [reloadKey]);

  const handleDelete = async (review) => {
    const ok = window.confirm(
      `Delete the review of ${review.authorFirstName} on "${review.productName}"?\n` +
      'The review will be permanently removed from the database. This cannot be undone.');
    if (!ok) return;

    setInfo('');
    setError('');
    try {
      await deleteReview(review.id);
      setInfo(`Review deleted: ${review.authorFirstName} on ${review.productName}`);
    } catch (e) {
      setError(e.status === 404
        ? 'This review does not exist any more (it was already deleted).'
        : e.message);
    }
    setReloadKey((k) => k + 1);   // reload the list in both cases
  };

  return (
    <>
      {info && <p className="message">{info}</p>}
      {error && <p className="error">{error}</p>}
      {loading && <p>Loading...</p>}

      {!loading && (
        <table>
          <thead>
            <tr>
              <th>Product</th>
              <th>Author</th>
              <th>Rating</th>
              <th>Comment</th>
              <th>Date</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {reviews.map((r) => (
              <tr key={r.id}>
                <td>{r.productName}</td>
                <td>{r.authorFirstName}</td>
                <td>{r.rating} / 5</td>
                <td>{r.content ?? '-'}</td>
                <td>{new Date(r.createdAt).toLocaleDateString('en-GB')}</td>
                <td>
                  <button className="link-button" onClick={() => handleDelete(r)}>Delete</button>
                </td>
              </tr>
            ))}
            {reviews.length === 0 && (
              <tr><td colSpan="6">No reviews yet.</td></tr>
            )}
          </tbody>
        </table>
      )}
    </>
  );
}