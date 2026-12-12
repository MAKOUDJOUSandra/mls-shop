import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import { useShop } from '../context/shopContext';

export default function LoginPage() {
  const { user, isAdmin, login } = useShop();
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  // Already signed in: the administrator goes to the products, a customer to the shop
  if (user) return <Navigate to={isAdmin ? '/' : '/shop'} replace />;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (email.trim() === '') { setError('Please enter your e-mail'); return; }
    setBusy(true);
    try {
      await login(email.trim());        // the page then redirects, because user is set
    } catch (err) {
      setError(err.fieldErrors?.email || err.message);
      setBusy(false);
    }
  };

  return (
    <div className="login-box">
      <h1>Sign in</h1>
      <form onSubmit={handleSubmit} noValidate>
        <label htmlFor="email">E-mail</label>
        <input id="email" type="text" autoComplete="username" value={email}
               onChange={(e) => setEmail(e.target.value)} />
        {error && <p className="error">{error}</p>}
        <button type="submit" className="primary" disabled={busy}>Sign in</button>
      </form>
    </div>
  );
}