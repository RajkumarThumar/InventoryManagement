import { useState } from 'react';
import ProductList from './components/ProductList.jsx';
import ProductDetail from './components/ProductDetail.jsx';

export default function App() {
  const [selectedProductId, setSelectedProductId] = useState(null);

  return (
    <div className="app-shell">
      <header className="app-header">
        <h1>Inventory / Stock Manager</h1>
      </header>
      <main>
        {selectedProductId ? (
          <ProductDetail
            productId={selectedProductId}
            onBack={() => setSelectedProductId(null)}
          />
        ) : (
          <ProductList onViewMovements={(id) => setSelectedProductId(id)} />
        )}
      </main>
    </div>
  );
}
