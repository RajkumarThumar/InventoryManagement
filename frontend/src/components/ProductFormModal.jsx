import { useState } from 'react';
import { api } from '../api/client.js';

export default function ProductFormModal({ product, onClose, onSaved }) {
  const isEdit = Boolean(product);
  const [form, setForm] = useState({
    name: product?.name || '',
    sku: product?.sku || '',
    category: product?.category || '',
    reorderLevel: product?.reorderLevel ?? '',
  });
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const handleChange = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setFieldErrors({});
    setSaving(true);
    const payload = {
      name: form.name.trim(),
      sku: form.sku.trim(),
      category: form.category.trim(),
      reorderLevel: form.reorderLevel === '' ? null : Number(form.reorderLevel),
    };
    try {
      if (isEdit) {
        await api.updateProduct(product.id, payload);
      } else {
        await api.createProduct(payload);
      }
      onSaved();
    } catch (err) {
      setError(err.message);
      if (err.fieldErrors) setFieldErrors(err.fieldErrors);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <h2>{isEdit ? 'Edit Product' : 'Add Product'}</h2>
        <form onSubmit={handleSubmit}>
          <label>
            Name
            <input value={form.name} onChange={handleChange('name')} />
            {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
          </label>
          <label>
            SKU
            <input value={form.sku} onChange={handleChange('sku')} />
            {fieldErrors.sku && <span className="field-error">{fieldErrors.sku}</span>}
          </label>
          <label>
            Category
            <input value={form.category} onChange={handleChange('category')} />
            {fieldErrors.category && <span className="field-error">{fieldErrors.category}</span>}
          </label>
          <label>
            Reorder Level
            <input type="number" min="0" value={form.reorderLevel} onChange={handleChange('reorderLevel')} />
            {fieldErrors.reorderLevel && <span className="field-error">{fieldErrors.reorderLevel}</span>}
          </label>

          {error && <div className="error-banner">{error}</div>}

          <div className="modal-actions">
            <button type="button" onClick={onClose}>Cancel</button>
            <button type="submit" className="primary" disabled={saving}>
              {saving ? 'Saving...' : 'Save'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
