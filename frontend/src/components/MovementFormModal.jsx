import { useState } from 'react';
import { api } from '../api/client.js';

export default function MovementFormModal({ productId, movement, onClose, onSaved }) {
  const isEdit = Boolean(movement);
  const [form, setForm] = useState({
    type: movement?.type || 'IN',
    quantity: movement?.quantity ?? '',
    date: movement?.date || new Date().toISOString().slice(0, 10),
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
      type: form.type,
      quantity: form.quantity === '' ? null : Number(form.quantity),
      date: form.date,
      productId,
    };
    try {
      if (isEdit) {
        await api.updateMovement(movement.id, payload);
      } else {
        await api.createMovement(payload);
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
        <h2>{isEdit ? 'Edit Movement' : 'Add Movement'}</h2>
        <form onSubmit={handleSubmit}>
          <label>
            Type
            <select value={form.type} onChange={handleChange('type')}>
              <option value="IN">IN</option>
              <option value="OUT">OUT</option>
            </select>
            {fieldErrors.type && <span className="field-error">{fieldErrors.type}</span>}
          </label>
          <label>
            Quantity
            <input type="number" min="1" value={form.quantity} onChange={handleChange('quantity')} />
            {fieldErrors.quantity && <span className="field-error">{fieldErrors.quantity}</span>}
          </label>
          <label>
            Date
            <input type="date" value={form.date} onChange={handleChange('date')} />
            {fieldErrors.date && <span className="field-error">{fieldErrors.date}</span>}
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
