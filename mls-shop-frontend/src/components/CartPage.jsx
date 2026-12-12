import { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { clearCart, getCart, placeOrder, removeFromCart, updateCartQuantity } from '../api/shopApi';
import { useShop } from '../context/shopContext';
import { money } from '../format';

export default function CartPage() {
  const { userId, setCartCount } = useShop();
  const navigate = useNavigate();
  const [cart, setCart] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [promoInput, setPromoInput] = useState('');
  const [promo, setPromo] = useState('');            // the promo code that is applied
  const [promoError, setPromoError] = useState('');
  const [busy, setBusy] = useState(false);

  const show = useCallback((c) => {
    setCart(c);
    setCartCount(c.itemCount);
  }, [setCartCount]);

  // Loads the cart when the page opens or when the customer changes
  useEffect(() => {
    if (userId === null) return;
    let ignore = false;
    getCart(userId)
      .then((c) => { if (!ignore) { show(c); setPromo(''); setPromoInput(''); setPromoError(''); } })
      .catch((e) => { if (!ignore) setError(e.message); })
      .finally(() => { if (!ignore) setLoading(false); });
    return () => { ignore = true; };
  }, [userId, show]);

  /** Reloads the cart with a promo code; a code that cannot be used any more is dropped. */
  const reload = async (code) => {
    try {
      show(await getCart(userId, code || undefined));
    } catch (e) {
      if (e.status === 400 && code) {
        setPromo('');
        setPromoError(e.message);
        show(await getCart(userId));
      } else {
        throw e;
      }
    }
  };

  /** Runs an action: blocks the buttons meanwhile, shows the error if any. */
  const run = async (action) => {
    setBusy(true);
    setError('');
    try {
      await action();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };

  const changeQuantity = (line, quantity) => run(async () => {
    await updateCartQuantity(userId, line.variantId, quantity);
    await reload(promo);
  });

  const remove = (line) => run(async () => {
    await removeFromCart(userId, line.variantId);
    await reload(promo);
  });

  const emptyCart = () => {
    if (!window.confirm('Remove all the items of the cart?')) return;
    run(async () => {
      await clearCart(userId);
      setPromo('');
      setPromoInput('');
      setPromoError('');
      await reload('');
    });
  };

  const applyPromo = (e) => {
    e.preventDefault();
    const code = promoInput.trim();
    if (!code) return;
    run(async () => {
      try {
        show(await getCart(userId, code));
        setPromo(code);
        setPromoError('');
      } catch (err) {
        if (err.status === 400) setPromoError(err.message);   // unknown, expired, already used...
        else throw err;
      }
    });
  };

  const removePromo = () => {
    setPromo('');
    setPromoInput('');
    setPromoError('');
    run(() => reload(''));
  };

  const order = () => run(async () => {
    try {
      const placed = await placeOrder(userId, promo || null);
      setCartCount(0);
      navigate('/shop/orders', { state: { message: `Order n° ${placed.orderId} confirmed: total ${money(placed.total)}` } });
    } catch (e) {
      if (e.status === 400) {              // the promo code cannot be used any more
        setPromo('');
        setPromoError(e.message);
        await reload('');
      } else {                             // for example: not enough stock
        setError(e.message);
        await reload(promo);
      }
    }
  });

  if (loading) return <p>Loading...</p>;
  if (!cart) return <p className="error">{error || 'Could not load the cart'}</p>;

  return (
    <>
      <h1>Cart</h1>
      {error && <p className="error">{error}</p>}

      {cart.lines.length === 0 ? (
        <p>Your cart is empty. <Link to="/shop">Continue shopping</Link></p>
      ) : (
        <>
          <table>
            <thead>
              <tr>
                <th>Product</th><th>Size</th><th>Color</th><th>Price</th>
                <th>Quantity</th><th className="right">Total</th><th></th>
              </tr>
            </thead>
            <tbody>
              {cart.lines.map((l) => (
                <tr key={l.variantId}>
                  <td><Link to={`/shop/products/${l.productId}`}>{l.productName}</Link></td>
                  <td>{l.size}</td>
                  <td>{l.color}</td>
                  <td>{money(l.unitPrice)}</td>
                  <td>
                    <span className="qty">
                      <button disabled={busy || l.quantity <= 1} onClick={() => changeQuantity(l, l.quantity - 1)}>-</button>
                      {l.quantity}
                      <button disabled={busy} onClick={() => changeQuantity(l, l.quantity + 1)}>+</button>
                    </span>
                  </td>
                  <td className="right">{money(l.lineTotal)}</td>
                  <td><button className="link-button" disabled={busy} onClick={() => remove(l)}>Remove</button></td>
                </tr>
              ))}
            </tbody>
          </table>

          <form className="promo" onSubmit={applyPromo}>
            <label htmlFor="promo">Promo code</label>
            <input id="promo" type="text" value={promoInput} onChange={(e) => setPromoInput(e.target.value)} />
            <button type="submit" disabled={busy}>Apply</button>
            {promo && <span className="message">Code {promo} applied <button type="button" className="link-button" onClick={removePromo}>remove</button></span>}
            {promoError && <span className="error">{promoError}</span>}
          </form>

          <div className="summary">
            <div><span>Subtotal ({cart.itemCount} items)</span><span>{money(cart.subtotal)}</span></div>
            {cart.discountName && (
              <div className="discount">
                <span>Discount: {cart.discountName}{cart.discountCode ? ` (code ${cart.discountCode})` : ' (automatic)'}</span>
                <span>- {money(cart.discountAmount)}</span>
              </div>
            )}
            <div className="total"><span>Total</span><span>{money(cart.total)}</span></div>
          </div>

          <div className="actions">
            <button className="link-button" disabled={busy} onClick={emptyCart}>Empty the cart</button>
            <button className="primary" disabled={busy} onClick={order}>Place order</button>
          </div>
        </>
      )}
    </>
  );
}