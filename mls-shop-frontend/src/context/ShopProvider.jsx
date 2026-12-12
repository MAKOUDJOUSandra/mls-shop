import { useCallback, useEffect, useMemo, useState } from 'react';
import { getCart, login as loginRequest } from '../api/shopApi';
import { ShopContext } from './shopContext';

const STORAGE_KEY = 'mlsShopUser';

/** The user remembered by the browser (a demo: this is not a secure session). */
function loadStoredUser() {
  try {
    const stored = JSON.parse(localStorage.getItem(STORAGE_KEY));
    return stored && stored.id ? stored : null;
  } catch {
    return null;
  }
}

export default function ShopProvider({ children }) {
  const [user, setUser] = useState(loadStoredUser);
  const [cartCount, setCartCount] = useState(0);

  // The number of items shown in the menu follows the signed-in customer
  useEffect(() => {
    if (!user) return;
    let ignore = false;
    getCart(user.id)
      .then((cart) => { if (!ignore) setCartCount(cart.itemCount); })
      .catch(() => { if (!ignore) setCartCount(0); });
    return () => { ignore = true; };
  }, [user]);

  const login = useCallback(async (email) => {
    const account = await loginRequest(email);     // 404 if there is no account with this e-mail
    setUser(account);
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(account)); } catch { /* ignore */ }
    return account;
  }, []);

  const logout = useCallback(() => {
    setUser(null);
    setCartCount(0);
    try { localStorage.removeItem(STORAGE_KEY); } catch { /* ignore */ }
  }, []);

  const value = useMemo(() => ({
    user,
    userId: user ? user.id : null,
    isAdmin: user ? String(user.role).toUpperCase() === 'ADMIN' : false,
    login,
    logout,
    cartCount,
    setCartCount,
  }), [user, login, logout, cartCount]);

  return <ShopContext.Provider value={value}>{children}</ShopContext.Provider>;
}