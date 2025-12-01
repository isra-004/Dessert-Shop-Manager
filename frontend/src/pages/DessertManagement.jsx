import React, { useState, useEffect } from 'react';
import { dessertService } from '../services/apiService';
import AddDessertForm from '../components/AddDessertForm';
import Loader from '../components/Loader';

const DessertManagement = () => {
  const [desserts, setDesserts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showAddForm, setShowAddForm] = useState(false);
  const [editingDessert, setEditingDessert] = useState(null);

  useEffect(() => {
    fetchDesserts();
  }, []);

  const fetchDesserts = async () => {
    try {
      const response = await dessertService.getAllDesserts();
      setDesserts(response.data);
    } catch (error) {
      console.error('Error fetching desserts:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleDessertAdded = (newDessert) => {
    setDesserts(prev => [newDessert, ...prev]);
    setShowAddForm(false);
    fetchDesserts(); // Refresh the list
  };

  const handleDeleteDessert = async (dessertId) => {
    if (window.confirm('Are you sure you want to delete this dessert?')) {
      try {
        await dessertService.deleteDessert(dessertId);
        setDesserts(prev => prev.filter(d => d.id !== dessertId));
        alert('Dessert deleted successfully!');
      } catch (error) {
        console.error('Error deleting dessert:', error);
        alert('Failed to delete dessert.');
      }
    }
  };

  const getStatusBadge = (dessert) => {
    if (!dessert.available) {
      return <span className="badge bg-secondary">Out of Stock</span>;
    }
    if (dessert.stockQuantity < 10) {
      return <span className="badge bg-warning">Low Stock</span>;
    }
    return <span className="badge bg-success">In Stock</span>;
  };

  if (loading) return <Loader />;

  return (
    <div className="container mt-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2>🍰 Dessert Management</h2>
        <button
          className="btn btn-success"
          onClick={() => setShowAddForm(true)}
        >
          ➕ Add New Dessert
        </button>
      </div>

      {showAddForm && (
        <div className="mb-4">
          <AddDessertForm 
            onDessertAdded={handleDessertAdded}
            onCancel={() => setShowAddForm(false)}
          />
        </div>
      )}

      <div className="card">
        <div className="card-header">
          <h5 className="mb-0">All Desserts ({desserts.length})</h5>
        </div>
        <div className="card-body">
          {desserts.length > 0 ? (
            <div className="table-responsive">
              <table className="table table-striped">
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Category</th>
                    <th>Price</th>
                    <th>Stock</th>
                    <th>Status</th>
                    <th>Prep Time</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {desserts.map(dessert => (
                    <tr key={dessert.id}>
                      <td>
                        <strong>{dessert.name}</strong>
                        {dessert.description && (
                          <small className="d-block text-muted">
                            {dessert.description.substring(0, 50)}...
                          </small>
                        )}
                      </td>
                      <td>
                        <span className="badge bg-info">{dessert.category}</span>
                      </td>
                      <td>${dessert.price?.toFixed(2)}</td>
                      <td>{dessert.stockQuantity}</td>
                      <td>{getStatusBadge(dessert)}</td>
                      <td>{dessert.preparationTime || '-'} min</td>
                      <td>
                        <div className="btn-group btn-group-sm">
                          <button
                            className="btn btn-outline-primary"
                            onClick={() => setEditingDessert(dessert)}
                          >
                            Edit
                          </button>
                          <button
                            className="btn btn-outline-danger"
                            onClick={() => handleDeleteDessert(dessert.id)}
                          >
                            Delete
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <div className="text-center py-4">
              <h5 className="text-muted">No desserts found</h5>
              <p>Add your first dessert to get started!</p>
              <button
                className="btn btn-success"
                onClick={() => setShowAddForm(true)}
              >
                Add First Dessert
              </button>
            </div>
          )}
        </div>
      </div>

      {/* Edit Form Modal */}
      {editingDessert && (
        <div className="modal show d-block" style={{backgroundColor: 'rgba(0,0,0,0.5)'}}>
          <div className="modal-dialog modal-lg">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">Edit Dessert: {editingDessert.name}</h5>
                <button
                  type="button"
                  className="btn-close"
                  onClick={() => setEditingDessert(null)}
                ></button>
              </div>
              <div className="modal-body">
                <EditDessertForm 
                  dessert={editingDessert}
                  onDessertUpdated={(updatedDessert) => {
                    setDesserts(prev => prev.map(d => 
                      d.id === updatedDessert.id ? updatedDessert : d
                    ));
                    setEditingDessert(null);
                  }}
                  onCancel={() => setEditingDessert(null)}
                />
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

// Edit Dessert Form Component
const EditDessertForm = ({ dessert, onDessertUpdated, onCancel }) => {
  const [formData, setFormData] = useState({
    ...dessert,
    ingredients: dessert.ingredients ? dessert.ingredients.join(', ') : ''
  });
  const [loading, setLoading] = useState(false);

  const categories = ['CAKE', 'COOKIE', 'ICE_CREAM', 'PASTRY', 'BEVERAGE'];

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      const dessertData = {
        ...formData,
        price: parseFloat(formData.price),
        stockQuantity: parseInt(formData.stockQuantity),
        preparationTime: formData.preparationTime ? parseInt(formData.preparationTime) : null,
        calories: formData.calories ? parseInt(formData.calories) : null,
        ingredients: formData.ingredients ? formData.ingredients.split(',').map(i => i.trim()) : [],
        available: formData.stockQuantity > 0
      };

      const response = await dessertService.updateDessert(dessert.id, dessertData);
      onDessertUpdated(response.data);
      alert('Dessert updated successfully!');
    } catch (error) {
      console.error('Error updating dessert:', error);
      alert('Failed to update dessert.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      {/* Same form fields as AddDessertForm but with current values */}
      <div className="row">
        <div className="col-md-6">
          <div className="mb-3">
            <label className="form-label">Dessert Name</label>
            <input
              type="text"
              className="form-control"
              name="name"
              value={formData.name}
              onChange={handleChange}
              required
            />
          </div>
        </div>
        <div className="col-md-6">
          <div className="mb-3">
            <label className="form-label">Category</label>
            <select
              className="form-select"
              name="category"
              value={formData.category}
              onChange={handleChange}
              required
            >
              {categories.map(category => (
                <option key={category} value={category}>{category}</option>
              ))}
            </select>
          </div>
        </div>
      </div>

      <div className="mb-3">
        <label className="form-label">Price ($)</label>
        <input
          type="number"
          step="0.01"
          className="form-control"
          name="price"
          value={formData.price}
          onChange={handleChange}
          required
        />
      </div>

      <div className="mb-3">
        <label className="form-label">Stock Quantity</label>
        <input
          type="number"
          className="form-control"
          name="stockQuantity"
          value={formData.stockQuantity}
          onChange={handleChange}
          required
        />
      </div>

      <div className="d-flex justify-content-end gap-2">
        <button
          type="button"
          className="btn btn-secondary"
          onClick={onCancel}
          disabled={loading}
        >
          Cancel
        </button>
        <button
          type="submit"
          className="btn btn-primary"
          disabled={loading}
        >
          {loading ? 'Updating...' : 'Update Dessert'}
        </button>
      </div>
    </form>
  );
};

export default DessertManagement;