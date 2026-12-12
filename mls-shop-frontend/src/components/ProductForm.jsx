import { useState } from 'react';

const EMPTY = { name: '', brand: '', sku: '', material: '', price: '', categoryId: '', active: true };

/** One line of the form: label, input, and the error message of the field. */
function Field({ label, name, error, children }) {
  return (
    <div className="field">
      <label htmlFor={name}>{label}</label>
      {children}
      <span className="error">{error}</span>
    </div>
  );
}

export default function ProductForm({ initialValues = EMPTY, categories, submitLabel, onSubmit }) {
  const [values, setValues] = useState(initialValues);
  const [fieldErrors, setFieldErrors] = useState({});
  const [formError, setFormError] = useState('');
  const [saving, setSaving] = useState(false);

  const handleChange = (e) => {
    const { name, type, value, checked } = e.target;
    setValues((v) => ({ ...v, [name]: type === 'checkbox' ? checked : value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();               // keeps the browser from reloading the page
    setFieldErrors({});
    setFormError('');

    // The price is typed as text: we accept a comma, and refuse what is not a number
    const price = values.price.trim().replace(',', '.');
    if (price !== '' && Number.isNaN(Number(price))) {
      setFieldErrors({ price: 'Enter a valid price, for example 19.90' });
      return;
    }

    const product = {
      name: values.name,
      brand: values.brand,
      sku: values.sku,
      material: values.material,
      price: price === '' ? null : Number(price),
      categoryId: values.categoryId === '' ? null : Number(values.categoryId),
      active: values.active,
    };

    setSaving(true);
    try {
      await onSubmit(product);
    } catch (err) {
      if (err.status === 409) {
        setFieldErrors({ sku: err.message });          // reference already used
      } else if (err.fieldErrors && Object.keys(err.fieldErrors).length > 0) {
        setFieldErrors(err.fieldErrors);               // validation errors of the API
      } else {
        setFormError(err.message);                     // any other error
      }
      setSaving(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} noValidate>
      {formError && <p className="error">{formError}</p>}

      <Field label="Name" name="name" error={fieldErrors.name}>
        <input id="name" name="name" type="text" value={values.name} onChange={handleChange} />
      </Field>

      <Field label="Brand" name="brand" error={fieldErrors.brand}>
        <input id="brand" name="brand" type="text" value={values.brand} onChange={handleChange} />
      </Field>

      <Field label="Reference" name="sku" error={fieldErrors.sku}>
        <input id="sku" name="sku" type="text" value={values.sku} onChange={handleChange} />
      </Field>

      <Field label="Material" name="material" error={fieldErrors.material}>
        <input id="material" name="material" type="text" value={values.material} onChange={handleChange} />
      </Field>

      <Field label="Price" name="price" error={fieldErrors.price}>
        <input id="price" name="price" type="text" value={values.price} onChange={handleChange} />
      </Field>

      <Field label="Category" name="categoryId" error={fieldErrors.categoryId}>
        <select id="categoryId" name="categoryId" value={values.categoryId} onChange={handleChange}>
          <option value="">Select a category</option>
          {categories.map((c) => (
            <option key={c.id} value={c.id}>{c.name}</option>
          ))}
        </select>
      </Field>

      <Field label="Visible" name="active">
        <input id="active" name="active" type="checkbox" checked={values.active} onChange={handleChange} />
      </Field>

      <div className="field">
        <span></span>
        <span><button type="submit" disabled={saving}>{submitLabel}</button></span>
        <span></span>
      </div>
    </form>
  );
}