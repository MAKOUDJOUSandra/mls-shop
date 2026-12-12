import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getCategories } from '../api/categoriesApi';
import { getProducts } from '../api/productsApi';
import { money } from '../format';

export default function ShopCatalogPage() {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [categoryId, setCategoryId] = useState(null);   // null = all the categories
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let ignore = false;
    // getProducts() without a parameter: the public list, only the visible products
    Promise.all([getProducts(), getCategories()])
      .then(([p, c]) => {
        if (ignore) return;
        setProducts(Array.isArray(p) ? p : []);
        setCategories(Array.isArray(c) ? c : []);
      })
      .catch((e) => { if (!ignore) setError(e.message); })
      .finally(() => { if (!ignore) setLoading(false); });
    return () => { ignore = true; };
  }, []);

  if (loading) return <p>Loading...</p>;
  if (error) return <p className="error">Could not load the catalogue: {error}</p>;

  const shown = categoryId === null ? products : products.filter((p) => p.categoryId === categoryId);

  return (
    <>
      <h1>Shop</h1>
      <div className="pills">
        <button className={categoryId === null ? 'pill active' : 'pill'} onClick={() => setCategoryId(null)}>
          All
        </button>
        {categories.map((c) => (
          <button key={c.id} className={categoryId === c.id ? 'pill active' : 'pill'}
                  onClick={() => setCategoryId(c.id)}>
            {c.name}
          </button>
        ))}
      </div>

      {shown.length === 0 && <p>No product in this category.</p>}
      <div className="cards">
        {shown.map((p) => (
          <div className="card" key={p.id}>
            <h3>{p.name}</h3>
            <p className="muted">{p.brand ?? '-'} · {p.categoryName}</p>
            {p.material && <p className="muted">{p.material}</p>}
            <p className="price">{money(p.price)}</p>
            <Link to={`/shop/products/${p.id}`}>See details</Link>
          </div>
        ))}
      </div>
    </>
  );
}