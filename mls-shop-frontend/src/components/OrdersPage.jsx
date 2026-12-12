import { useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { getOrders } from '../api/shopApi';
import { useShop } from '../context/shopContext';
import { money } from '../format';

export default function OrdersPage() {
  const { userId } = useShop();
  const location = useLocation();
  const navigate = useNavigate();
  const [info] = useState(location.state?.message ?? '');   // confirmation sent by the cart page
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // The confirmation is shown once: it is removed from the history, so a reload does not show it again
  useEffect(() => {
    if (location.state?.message) navigate(location.pathname, { replace: true, state: null });
  }, []);

  useEffect(() => {
    if (userId === null) return;
    let ignore = false;
    getOrders(userId)
      .then((data) => { if (!ignore) setOrders(Array.isArray(data) ? data : []); })
      .catch((e) => { if (!ignore) setError(e.message); })
      .finally(() => { if (!ignore) setLoading(false); });
    return () => { ignore = true; };
  }, [userId]);

  if (loading) return <p>Loading...</p>;

  return (
    <>
      <h1>My orders</h1>
      {info && <p className="message">{info}</p>}
      {error && <p className="error">{error}</p>}
      {orders.length === 0 && !error && <p>No order yet.</p>}

      {orders.map((o) => (
        <section className="order" key={o.orderId}>
          <h3>Order n° {o.orderId} · {new Date(o.orderDate).toLocaleString('en-GB')} · {o.status}</h3>
          <table>
            <thead>
              <tr><th>Product</th><th>Size</th><th>Color</th><th>Price</th><th>Quantity</th><th className="right">Total</th></tr>
            </thead>
            <tbody>
              {o.lines.map((l) => (
                <tr key={l.variantId}>
                  <td>{l.productName}</td><td>{l.size}</td><td>{l.color}</td>
                  <td>{money(l.unitPrice)}</td><td>{l.quantity}</td><td className="right">{money(l.lineTotal)}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="summary">
            <div><span>Subtotal</span><span>{money(o.subtotal)}</span></div>
            {o.discountName && (
              <div className="discount">
                <span>Discount: {o.discountName}{o.discountCode ? ` (code ${o.discountCode})` : ' (automatic)'}</span>
                <span>- {money(o.discountAmount)}</span>
              </div>
            )}
            <div className="total"><span>Total</span><span>{money(o.total)}</span></div>
          </div>
        </section>
      ))}
    </>
  );
}