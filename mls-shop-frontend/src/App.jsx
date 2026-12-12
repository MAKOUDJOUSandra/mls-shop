import { HashRouter, Link, Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import CartPage from './components/CartPage';
import CreateProductPage from './components/CreateProductPage';
import EditProductPage from './components/EditProductPage';
import LoginPage from './components/LoginPage';
import OrdersPage from './components/OrdersPage';
import ProductList from './components/ProductList';
import ReviewList from './components/ReviewList';
import ShopCatalogPage from './components/ShopCatalogPage';
import ShopProductPage from './components/ShopProductPage';
import ShopProvider from './context/ShopProvider';
import { useShop } from './context/shopContext';

/** The shop screens need a signed-in user. */
function RequireLogin({ children }) {
  const { user } = useShop();
  return user ? <>{children}</> : <Navigate to="/login" replace />;
}

/** The administration screens are for administrators: a customer is sent back to the shop. */
function RequireAdmin({ children }) {
  const { user, isAdmin } = useShop();
  if (!user) return <Navigate to="/login" replace />;
  return isAdmin ? <>{children}</> : <Navigate to="/shop" replace />;
}

function Header() {
  const { user, isAdmin, logout, cartCount } = useShop();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="site-header">
      <span className="brand">MLS Shop</span>
      {user && !isAdmin && (
        <>
          <Link to="/shop">Shop</Link>
          <Link to="/shop/cart">Cart ({cartCount})</Link>
          <Link to="/shop/orders">My orders</Link>
        </>
      )}
      {user && isAdmin && (
        <>
          <Link to="/">Products</Link>
          <Link to="/reviews">Reviews</Link>
        </>
      )}
      <span className="spacer" />
      {user ? (
        <span className="session">
          Hello {user.firstName}{isAdmin ? ' (admin)' : ''}{' '}
          <button className="link-button on-dark" onClick={handleLogout}>Sign out</button>
        </span>
      ) : (
        <Link to="/login">Sign in</Link>
      )}
    </header>
  );
}

export default function App() {
  return (
    <HashRouter>
      <ShopProvider>
        <Header />
        <main>
          <Routes>
            <Route path="/login" element={<LoginPage />} />

            {/* Administration */}
            <Route path="/" element={<RequireAdmin><h1>Products</h1><ProductList /></RequireAdmin>} />
            <Route path="/products/new" element={<RequireAdmin><CreateProductPage /></RequireAdmin>} />
            <Route path="/products/:id/edit" element={<RequireAdmin><EditProductPage /></RequireAdmin>} />
            <Route path="/reviews" element={<RequireAdmin><h1>Reviews</h1><ReviewList /></RequireAdmin>} />

            {/* Shop */}
            <Route path="/shop" element={<RequireLogin><ShopCatalogPage /></RequireLogin>} />
            <Route path="/shop/products/:id" element={<RequireLogin><ShopProductPage /></RequireLogin>} />
            <Route path="/shop/cart" element={<RequireLogin><CartPage /></RequireLogin>} />
            <Route path="/shop/orders" element={<RequireLogin><OrdersPage /></RequireLogin>} />
          </Routes>
        </main>
      </ShopProvider>
    </HashRouter>
  );
}