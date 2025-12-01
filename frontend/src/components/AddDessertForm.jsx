import React, { useState } from 'react';
import { dessertService } from '../services/apiService';

const AddDessertForm = ({ onDessertAdded, onCancel }) => {
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    price: '',
    category: 'CAKE',
    stockQuantity: '',
    preparationTime: '',
    calories: '',
    ingredients: '',
    imageUrl: ''
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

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
    setError('');

    try {
      // Prepare data for API
      const dessertData = {
        ...formData,
        price: parseFloat(formData.price),
        stockQuantity: parseInt(formData.stockQuantity),
        preparationTime: formData.preparationTime ? parseInt(formData.preparationTime) : null,
        calories: formData.calories ? parseInt(formData.calories) : null,
        ingredients: formData.ingredients ? formData.ingredients.split(',').map(i => i.trim()) : [],
        available: formData.stockQuantity > 0
      };

      const response = await dessertService.createDessert(dessertData);
      
      if (onDessertAdded) {
        onDessertAdded(response.data);
      }
      
      // Reset form
      setFormData({
        name: '',
        description: '',
        price: '',
        category: 'CAKE',
        stockQuantity: '',
        preparationTime: '',
        calories: '',
        ingredients: '',
        imageUrl: ''
      });
      
      alert('Dessert added successfully!');
      
    } catch (error) {
      console.error('Error adding dessert:', error);
      setError('Failed to add dessert. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card">
      <div className="card-header bg-success text-white">
        <h5 className="mb-0">➕ Add New Dessert</h5>
      </div>
      <div className="card-body">
        {error && (
          <div className="alert alert-danger" role="alert">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="row">
            <div className="col-md-6">
              <div className="mb-3">
                <label htmlFor="name" className="form-label">Dessert Name *</label>
                <input
                  type="text"
                  className="form-control"
                  id="name"
                  name="name"
                  value={formData.name}
                  onChange={handleChange}
                  required
                />
              </div>
            </div>
            
            <div className="col-md-6">
              <div className="mb-3">
                <label htmlFor="category" className="form-label">Category *</label>
                <select
                  className="form-select"
                  id="category"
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
            <label htmlFor="description" className="form-label">Description</label>
            <textarea
              className="form-control"
              id="description"
              name="description"
              rows="3"
              value={formData.description}
              onChange={handleChange}
            />
          </div>

          <div className="row">
            <div className="col-md-4">
              <div className="mb-3">
                <label htmlFor="price" className="form-label">Price ($) *</label>
                <input
                  type="number"
                  step="0.01"
                  className="form-control"
                  id="price"
                  name="price"
                  value={formData.price}
                  onChange={handleChange}
                  required
                />
              </div>
            </div>
            
            <div className="col-md-4">
              <div className="mb-3">
                <label htmlFor="stockQuantity" className="form-label">Stock Quantity *</label>
                <input
                  type="number"
                  className="form-control"
                  id="stockQuantity"
                  name="stockQuantity"
                  value={formData.stockQuantity}
                  onChange={handleChange}
                  required
                />
              </div>
            </div>
            
            <div className="col-md-4">
              <div className="mb-3">
                <label htmlFor="preparationTime" className="form-label">Prep Time (min)</label>
                <input
                  type="number"
                  className="form-control"
                  id="preparationTime"
                  name="preparationTime"
                  value={formData.preparationTime}
                  onChange={handleChange}
                />
              </div>
            </div>
          </div>

          <div className="row">
            <div className="col-md-6">
              <div className="mb-3">
                <label htmlFor="calories" className="form-label">Calories</label>
                <input
                  type="number"
                  className="form-control"
                  id="calories"
                  name="calories"
                  value={formData.calories}
                  onChange={handleChange}
                />
              </div>
            </div>
            
            <div className="col-md-6">
              <div className="mb-3">
                <label htmlFor="imageUrl" className="form-label">Image URL</label>
                <input
                  type="url"
                  className="form-control"
                  id="imageUrl"
                  name="imageUrl"
                  value={formData.imageUrl}
                  onChange={handleChange}
                  placeholder="https://example.com/image.jpg"
                />
              </div>
            </div>
          </div>

          <div className="mb-3">
            <label htmlFor="ingredients" className="form-label">
              Ingredients (comma-separated)
            </label>
            <input
              type="text"
              className="form-control"
              id="ingredients"
              name="ingredients"
              value={formData.ingredients}
              onChange={handleChange}
              placeholder="flour, sugar, eggs, butter"
            />
          </div>

          <div className="d-flex justify-content-end gap-2">
            {onCancel && (
              <button
                type="button"
                className="btn btn-secondary"
                onClick={onCancel}
                disabled={loading}
              >
                Cancel
              </button>
            )}
            <button
              type="submit"
              className="btn btn-success"
              disabled={loading}
            >
              {loading ? (
                <>
                  <span className="spinner-border spinner-border-sm me-2" role="status"></span>
                  Adding...
                </>
              ) : (
                'Add Dessert'
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default AddDessertForm;