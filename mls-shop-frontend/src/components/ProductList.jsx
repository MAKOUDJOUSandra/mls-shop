import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { deleteProduct, getProducts } from '../api/productsApi';

export default function ProductList() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const location = useLocation();
  const navigate = useNavigate();
  const [info, setInfo] = useState(location.state?.message ?? '');   // message sent by another page
  const [reloadKey, setReloadKey] = useState(0);   // changing it reloads the list

  useEffect(() => {
    let ignore = false;
    getProducts(true)
      .then((data) => { if (!ignore) setProducts(Array.isArray(data) ? data : []); })
      .catch((e) => { if (!ignore) setError(e.message); })
      .finally(() => { if (!ignore) setLoading(false); });
    return () => { ignore = true; };
  }, [reloadKey]);

    // The message sent by another page is shown once: we remove it from the history,
  // so that reloading the page does not show it again
  useEffect(() => {
    if (location.state?.message) {
      navigate(location.pathname, { replace: true, state: null });
    }
  }, []);

  const handleDelete = async (product) => {
    const ok = window.confirm(
      `Hide the product "${product.name}"?\nIt stays in the database, but it is not visible any more.`);
    if (!ok) return;
    setInfo('');
    setError('');
    try {
      await deleteProduct(product.id);
      setInfo(`Product hidden: ${product.name}`);
      setReloadKey((k) => k + 1);
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <>
      {info && <p className="message">{info}</p>}
      <p><Link to="/products/new">Create New</Link></p>

      {loading && <p>Loading...</p>}
      {error && <p className="error">{error}</p>}

      {!loading && (
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>Brand</th>
              <th>Reference</th>
              <th>Price</th>
              <th>Category</th>
              <th>Visible</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {products.map((p) => (
              <tr key={p.id} className={p.active ? '' : 'inactive'}>
                <td>{p.name}</td>
                <td>{p.brand ?? '-'}</td>
                <td>{p.sku ?? '-'}</td>
                <td>{Number(p.price).toFixed(2)}</td>
                <td>{p.categoryName}</td>
                <td>{p.active ? 'Yes' : 'No'}</td>
                <td>
                  <Link to={`/products/${p.id}/edit`}>Edit</Link>
                  {p.active && (
                    <> | <button className="link-button" onClick={() => handleDelete(p)}>Delete</button></>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  );
}