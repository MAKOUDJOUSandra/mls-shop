import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getProduct } from '../api/productsApi';
import { addToCart, getProductReviews, getVariants } from '../api/shopApi';
import { useShop } from '../context/shopContext';
import { money } from '../format';

const stars = (n) => '★'.repeat(n) + '☆'.repeat(5 - n);

export default function ShopProductPage() {
  const { id } = useParams();
  const { userId, setCartCount } = useShop();
  const [product, setProduct] = useState(null);
  const [variants, setVariants] = useState([]);
  const [reviews, setReviews] = useState(null);
  const [reviewsError, setReviewsError] = useState('');
  const [variantId, setVariantId] = useState('');
  const [quantity, setQuantity] = useState('1');
  const [loadError, setLoadError] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [adding, setAdding] = useState(false);

  useEffect(() => {
    let ignore = false;
    // A hidden product gives a 404: it cannot be bought
    Promise.all([getProduct(id), getVariants(id)])
      .then(([p, v]) => {
        if (ignore) return;
        setProduct(p);
        setVariants(Array.isArray(v) ? v : []);
      })
      .catch((e) => {
        if (!ignore) setLoadError(e.status === 404 ? 'Product not found' : e.message);
      });
    return () => { ignore = true; };
  }, [id]);

  // The reviews are loaded apart: a problem with them does not block the purchase
  useEffect(() => {
    let ignore = false;
    getProductReviews(id)
      .then((r) => { if (!ignore) setReviews(r); })
      .catch((e) => { if (!ignore) setReviewsError(e.message); });
    return () => { ignore = true; };
  }, [id]);

  const handleAdd = async (e) => {
    e.preventDefault();
    setMessage('');
    setError('');
    if (variantId === '') { setError('Please choose a size and a color'); return; }
    const qty = Number(quantity);
    if (!Number.isInteger(qty) || qty < 1) { setError('The quantity must be a whole number, at least 1'); return; }

    setAdding(true);
    try {
      const cart = await addToCart(userId, Number(variantId), qty);
      setCartCount(cart.itemCount);
      const v = variants.find((x) => x.id === Number(variantId));
      setMessage(`Added to the cart: ${qty} x ${product.name} (${v.size}, ${v.color})`);
    } catch (err) {
      setError(err.fieldErrors?.quantity || err.message);   // for example: not enough stock
    } finally {
      setAdding(false);
    }
  };

  if (loadError) {
    return (
      <>
        <p className="error">{loadError}</p>
        <p><Link to="/shop">Back to the shop</Link></p>
      </>
    );
  }
  if (!product) return <p>Loading...</p>;

  return (
    <div className="product-page">
      <h1>{product.name}</h1>
      <p className="muted">{product.brand ?? '-'} · {product.categoryName}{product.material ? ` · ${product.material}` : ''}</p>
      <p className="price">{money(product.price)}</p>

      <form onSubmit={handleAdd} noValidate>
        <div className="buy-row">
          <select value={variantId} onChange={(e) => setVariantId(e.target.value)}>
            <option value="">Choose a size and a color</option>
            {variants.map((v) => (
              <option key={v.id} value={v.id} disabled={!v.inStock}>
                {v.size} - {v.color}{v.inStock ? '' : ' (out of stock)'}
              </option>
            ))}
          </select>
          <input type="text" inputMode="numeric" value={quantity}
                 onChange={(e) => setQuantity(e.target.value)} aria-label="Quantity" />
          <button type="submit" className="primary" disabled={adding}>Add to cart</button>
        </div>
      </form>

      {message && (
        <p className="message">{message} · <Link to="/shop/cart">Go to the cart</Link></p>
      )}
      {error && <p className="error">{error}</p>}

      <section className="reviews">
        <h2>Reviews</h2>
        {reviewsError && <p className="error">Could not load the reviews: {reviewsError}</p>}
        {reviews && reviews.reviewCount === 0 && <p>No review yet for this product.</p>}
        {reviews && reviews.reviewCount > 0 && (
          <>
            <p className="muted">
              <span className="stars">{stars(Math.round(reviews.averageRating))}</span>{' '}
              {reviews.averageRating.toFixed(1)} / 5 · {reviews.reviewCount} review{reviews.reviewCount > 1 ? 's' : ''}
            </p>
            {reviews.reviews.map((r) => (
              <div className="review" key={r.id}>
                <div>
                  <span className="stars">{stars(r.rating)}</span> <strong>{r.authorFirstName}</strong>{' '}
                  <span className="muted">· {new Date(r.createdAt).toLocaleDateString('en-GB')}</span>
                </div>
                {r.content && <p>{r.content}</p>}
              </div>
            ))}
          </>
        )}
      </section>

      <p><Link to="/shop">Back to the shop</Link></p>
    </div>
  );
}