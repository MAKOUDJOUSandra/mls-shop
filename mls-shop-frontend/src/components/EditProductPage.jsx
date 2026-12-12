import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { getCategories } from '../api/categoriesApi';
import { getProduct, updateProduct } from '../api/productsApi';
import ProductForm from './ProductForm';

export default function EditProductPage() {
  const { id } = useParams();                 // the {id} of the address
  const [product, setProduct] = useState(null);
  const [categories, setCategories] = useState([]);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    let ignore = false;
    Promise.all([getProduct(id,true), getCategories()])
      .then(([p, c]) => {
        if (ignore) return;
        setProduct(p);
        setCategories(Array.isArray(c) ? c : []);
      })
      .catch((e) => {
        if (!ignore) setError(e.status === 404 ? 'Product not found' : e.message);
      });
    return () => { ignore = true; };
  }, [id]);

  const handleSubmit = async (values) => {
    const updated = await updateProduct(id, values);
    navigate('/', { state: { message: `Product updated: ${updated.name}` } });
  };

  if (error) {
    return (
      <>
        <p className="error">{error}</p>
        <p><Link to="/">Back to List</Link></p>
      </>
    );
  }
  if (!product) return <p>Loading...</p>;

  // The API sends null for the empty fields: the form needs texts
  const initialValues = {
    name: product.name ?? '',
    brand: product.brand ?? '',
    sku: product.sku ?? '',
    material: product.material ?? '',
    price: String(product.price),
    categoryId: String(product.categoryId),
    active: product.active,
  };

  return (
    <>
      <h1>Edit</h1>
      <h3>Product</h3>
      <ProductForm
        initialValues={initialValues}
        categories={categories}
        submitLabel="Save"
        onSubmit={handleSubmit}
      />
      <p><Link to="/">Back to List</Link></p>
    </>
  );
}