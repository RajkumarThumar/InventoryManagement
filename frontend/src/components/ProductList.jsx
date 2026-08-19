import { useEffect, useState, useCallback } from 'react';
import { api } from '../api/client.js';
import ProductFormModal from './ProductFormModal.jsx';

export default function ProductList({ onViewMovements }) {
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [editingProduct, setEditingProduct] = useState(null);
  const [showForm, setShowForm] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const result = await api.listProducts({ search, category, page, size: 8 });
      setData(result);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [search, category, page]);

  useEffect(() => {
    load();
  }, [load]);

  const handleDelete = async (product) => {
    if (!window.confirm(`Delete "${product.name}"? This also removes its stock movements.`)) return;
    try {
      await api.deleteProduct(product.id);
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleSaved = () => {
    setShowForm(false);
    setEditingProduct(null);
    load();
  };

  return (
    <div>
      <div className="toolbar">
        <input
          placeholder="Search by name or SKU..."
          value={search}
          onChange={(e) => { setPage(0); setSearch(e.target.value); }}
        />
        <input
          placeholder="Filter by category..."
          value={category}
          onChange={(e) => { setPage(0); setCategory(e.target.value); }}
        />
        <button className="primary" onClick={() => { setEditingProduct(null); setShowForm(true); }}>
          + Add Product
        </button>
      </div>

      {error && <div className="error-banner">{error}</div>}
      {loading && <p>Loading...</p>}

      <table>
        <thead>
          <tr>
            <th>Name</th>
            <th>SKU</th>
            <th>Category</th>
            <th>Reorder Level</th>
            <th>Current Stock</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {data.content.map((p) => (
            <tr key={p.id} className={p.belowReorderLevel ? 'row-low-stock' : ''}>
              <td>{p.name}</td>
              <td>{p.sku}</td>
              <td>{p.category}</td>
              <td>{p.reorderLevel}</td>
              <td>{p.currentStock}</td>
              <td>
                {p.belowReorderLevel ? (
                  <span className="badge badge-warning">Below reorder level</span>
                ) : (
                  <span className="badge badge-ok">OK</span>
                )}
              </td>
              <td className="actions">
                <button onClick={() => onViewMovements(p.id)}>Movements</button>
                <button onClick={() => { setEditingProduct(p); setShowForm(true); }}>Edit</button>
                <button className="danger" onClick={() => handleDelete(p)}>Delete</button>
              </td>
            </tr>
          ))}
          {!loading && data.content.length === 0 && (
            <tr><td colSpan={7} className="empty-state">No products found.</td></tr>
          )}
        </tbody>
      </table>

      <div className="pagination">
        <button disabled={page === 0} onClick={() => setPage((p) => p - 1)}>Previous</button>
        <span>Page {data.totalPages === 0 ? 0 : page + 1} of {data.totalPages}</span>
        <button disabled={page + 1 >= data.totalPages} onClick={() => setPage((p) => p + 1)}>Next</button>
      </div>

      {showForm && (
        <ProductFormModal
          product={editingProduct}
          onClose={() => { setShowForm(false); setEditingProduct(null); }}
          onSaved={handleSaved}
        />
      )}
    </div>
  );
}
