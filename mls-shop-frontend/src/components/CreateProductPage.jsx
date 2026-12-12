import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { getCategories } from '../api/categoriesApi';
import { createProduct } from '../api/productsApi';
import ProductForm from './ProductForm';

export default function CreateProductPage() {
  const [categories, setCategories] = useState([]);
  const [loadError, setLoadError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    let ignore = false;
    getCategories()
      .then((data) => { if (!ignore) setCategories(Array.isArray(data) ? data : []); })
      .catch((e) => { if (!ignore) setLoadError(e.message); });
    return () => { ignore = true; };
  }, []);

  const handleSubmit = async (product) => {
    const created = await createProduct(product);
    // back to the list, with a confirmation message
    navigate('/', { state: { message: `Product created: ${created.name}` } });
  };

  if (loadError) return <p className="error">Could not load the categories: {loadError}</p>;

  return (
    <>
      <h1>Create</h1>
      <h3>Product</h3>
      <ProductForm categories={categories} submitLabel="Create" onSubmit={handleSubmit} />
      <p><Link to="/">Back to List</Link></p>
    </>
  );
}