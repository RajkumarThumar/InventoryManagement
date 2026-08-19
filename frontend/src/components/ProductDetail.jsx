import { useEffect, useState, useCallback } from 'react';
import { api } from '../api/client.js';
import MovementFormModal from './MovementFormModal.jsx';

export default function ProductDetail({ productId, onBack }) {
  const [product, setProduct] = useState(null);
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0 });
  const [typeFilter, setTypeFilter] = useState('');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [editingMovement, setEditingMovement] = useState(null);
  const [showForm, setShowForm] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [p, movements] = await Promise.all([
        api.getProduct(productId),
        api.listMovements(productId, { type: typeFilter, page, size: 8 }),
      ]);
      setProduct(p);
      setData(movements);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [productId, typeFilter, page]);

  useEffect(() => {
    load();
  }, [load]);

  const handleDelete = async (movement) => {
    if (!window.confirm(`Delete this ${movement.type} movement of ${movement.quantity} units?`)) return;
    try {
      await api.deleteMovement(movement.id);
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleSaved = () => {
    setShowForm(false);
    setEditingMovement(null);
    load();
  };

  return (
    <div>
      <button onClick={onBack} className="back-link">&larr; Back to products</button>

      {product && (
        <div className="product-summary">
          <h2>{product.name} <span className="muted">({product.sku})</span></h2>
          <div className="summary-stats">
            <div><span className="label">Category</span><span>{product.category}</span></div>
            <div><span className="label">Current Stock</span><span>{product.currentStock}</span></div>
            <div><span className="label">Reorder Level</span><span>{product.reorderLevel}</span></div>
            <div>
              {product.belowReorderLevel ? (
                <span className="badge badge-warning">Below reorder level</span>
              ) : (
                <span className="badge badge-ok">Stock OK</span>
              )}
            </div>
          </div>
        </div>
      )}

      <div className="toolbar">
        <select value={typeFilter} onChange={(e) => { setPage(0); setTypeFilter(e.target.value); }}>
          <option value="">All types</option>
          <option value="IN">IN</option>
          <option value="OUT">OUT</option>
        </select>
        <button className="primary" onClick={() => { setEditingMovement(null); setShowForm(true); }}>
          + Add Movement
        </button>
      </div>

      {error && <div className="error-banner">{error}</div>}
      {loading && <p>Loading...</p>}

      <table>
        <thead>
          <tr>
            <th>Date</th>
            <th>Type</th>
            <th>Quantity</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {data.content.map((m) => (
            <tr key={m.id}>
              <td>{m.date}</td>
              <td><span className={`badge ${m.type === 'IN' ? 'badge-ok' : 'badge-out'}`}>{m.type}</span></td>
              <td>{m.quantity}</td>
              <td className="actions">
                <button onClick={() => { setEditingMovement(m); setShowForm(true); }}>Edit</button>
                <button className="danger" onClick={() => handleDelete(m)}>Delete</button>
              </td>
            </tr>
          ))}
          {!loading && data.content.length === 0 && (
            <tr><td colSpan={4} className="empty-state">No movements recorded yet.</td></tr>
          )}
        </tbody>
      </table>

      <div className="pagination">
        <button disabled={page === 0} onClick={() => setPage((p) => p - 1)}>Previous</button>
        <span>Page {data.totalPages === 0 ? 0 : page + 1} of {data.totalPages}</span>
        <button disabled={page + 1 >= data.totalPages} onClick={() => setPage((p) => p + 1)}>Next</button>
      </div>

      {showForm && (
        <MovementFormModal
          productId={productId}
          movement={editingMovement}
          onClose={() => { setShowForm(false); setEditingMovement(null); }}
          onSaved={handleSaved}
        />
      )}
    </div>
  );
}
