import React, { useState, useEffect } from 'react';
import { orderService } from '../services/apiService';
import { useNavigate } from 'react-router-dom';

const Cart = () => {
  const [cart, setCart] = useState([]);
  const [customer, setCustomer] = useState({
    name: '',
    email: '',
    phone: '',
    address: ''
  });
  const [specialInstructions, setSpecialInstructions] = useState('');
  const [loading, setLoading] = useState(false);
  const [showCustomerForm, setShowCustomerForm] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  // Load cart from localStorage on component mount
  useEffect(() => {
    const savedCart = localStorage.getItem('cart');
    if (savedCart) {
      setCart(JSON.parse(savedCart));
    }
  }, []);

  const updateCartInStorage = (updatedCart) => {
    setCart(updatedCart);
    localStorage.setItem('cart', JSON.stringify(updatedCart));
  };

  const updateQuantity = (dessertId, newQuantity) => {
    if (newQuantity < 1) {
      removeFromCart(dessertId);
      return;
    }
    
    const updatedCart = cart.map(item =>
      item.id === dessertId 
        ? { ...item, quantity: newQuantity, total: item.price * newQuantity }
        : item
    );
    updateCartInStorage(updatedCart);
  };

  const removeFromCart = (dessertId) => {
    const updatedCart = cart.filter(item => item.id !== dessertId);
    updateCartInStorage(updatedCart);
  };

  const clearCart = () => {
    if (window.confirm('Are you sure you want to clear your cart?')) {
      updateCartInStorage([]);
    }
  };

  const getCartTotal = () => {
    return cart.reduce((total, item) => total + item.total, 0);
  };

  const getCartItemCount = () => {
    return cart.reduce((total, item) => total + item.quantity, 0);
  };

  const handleCustomerChange = (e) => {
    const { name, value } = e.target;
    setCustomer(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleCheckout = async () => {
    if (cart.length === 0) {
      alert('Your cart is empty!');
      return;
    }

    if (!customer.name || !customer.email) {
      setError('Please fill in at least your name and email to proceed.');
      setShowCustomerForm(true);
      return;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(customer.email)) {
      setError('Please enter a valid email address.');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const orderData = {
        customer: {
          name: customer.name,
          email: customer.email,
          phone: customer.phone || '',
          address: customer.address || ''
        },
        items: cart.map(item => ({
          dessert: { id: item.id },
          quantity: item.quantity,
          unitPrice: item.price
        })),
        specialInstructions: specialInstructions || ''
      };

      console.log('Sending order data:', orderData);

      const response = await orderService.createOrder(orderData);
      
      console.log('Order response:', response.data);
      
      // Handle both response formats
      const orderId = response.data.id || response.data.orderNumber;
      
      if (!orderId) {
        throw new Error('No order ID received from server');
      }
      
      updateCartInStorage([]);
      setCustomer({ name: '', email: '', phone: '', address: '' });
      setSpecialInstructions('');
      setError('');
      
      alert(`✅ Order placed successfully! Order ID: ${orderId}`);
      navigate('/menu');
      
    } catch (error) {
      console.error('Full error details:', error);
      
      let errorMessage = 'Failed to place order. ';
      
      if (error.response?.data?.message) {
        errorMessage += error.response.data.message;
      } else if (error.message) {
        errorMessage += error.message;
      } else {
        errorMessage += 'Please try again.';
      }
      
      setError(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  if (cart.length === 0) {
    return (
      <div className="container mt-4">
        <div className="row">
          <div className="col-12">
            <div className="card">
              <div className="card-body text-center py-5">
                <h4 className="text-muted">Your cart is empty</h4>
                <p>Add some delicious desserts from our menu!</p>
                <button 
                  className="btn btn-danger"
                  onClick={() => navigate('/menu')}
                >
                  Browse Menu
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="container mt-4">
      <div className="row">
        <div className="col-lg-8">
          <div className="d-flex justify-content-between align-items-center mb-4">
            <h2>🛒 Shopping Cart</h2>
            <div>
              <span className="badge bg-danger me-2">{getCartItemCount()} items</span>
              <button 
                className="btn btn-outline-danger btn-sm"
                onClick={clearCart}
              >
                Clear Cart
              </button>
            </div>
          </div>

          {error && (
            <div className="alert alert-danger alert-dismissible fade show" role="alert">
              {error}
              <button type="button" className="btn-close" onClick={() => setError('')}></button>
            </div>
          )}

          <div className="card mb-4">
            <div className="card-header">
              <h5 className="mb-0">Cart Items ({cart.length})</h5>
            </div>
            <div className="card-body">
              {cart.map(item => (
                <div key={item.id} className="row align-items-center mb-3 pb-3 border-bottom">
                  <div className="col-md-2">
                    <img 
                      src={item.imageUrl || `https://via.placeholder.com/80x80/95A5A6/FFFFFF?text=${item.category?.charAt(0) || 'D'}`}
                      alt={item.name}
                      className="img-fluid rounded"
                      style={{ width: '80px', height: '80px', objectFit: 'cover' }}
                    />
                  </div>
                  <div className="col-md-4">
                    <h6 className="mb-1">{item.name}</h6>
                    <p className="text-muted small mb-0">${item.price.toFixed(2)} each</p>
                    <p className="text-info small mb-0">{item.category}</p>
                  </div>
                  <div className="col-md-3">
                    <div className="input-group input-group-sm">
                      <button 
                        className="btn btn-outline-secondary"
                        onClick={() => updateQuantity(item.id, item.quantity - 1)}
                        disabled={item.quantity <= 1}
                      >
                        -
                      </button>
                      <input 
                        type="number" 
                        className="form-control text-center"
                        value={item.quantity}
                        onChange={(e) => updateQuantity(item.id, parseInt(e.target.value) || 1)}
                        min="1"
                      />
                      <button 
                        className="btn btn-outline-secondary"
                        onClick={() => updateQuantity(item.id, item.quantity + 1)}
                      >
                        +
                      </button>
                    </div>
                  </div>
                  <div className="col-md-2">
                    <strong>${item.total.toFixed(2)}</strong>
                  </div>
                  <div className="col-md-1">
                    <button 
                      className="btn btn-outline-danger btn-sm"
                      onClick={() => removeFromCart(item.id)}
                      title="Remove item"
                    >
                      🗑️
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Customer Information */}
          <div className="card mb-4">
            <div className="card-header d-flex justify-content-between align-items-center">
              <h5 className="mb-0">👤 Customer Information</h5>
              <button 
                className="btn btn-sm btn-outline-primary"
                onClick={() => setShowCustomerForm(!showCustomerForm)}
              >
                {showCustomerForm ? 'Hide Form' : 'Show Form'}
              </button>
            </div>
            <div className="card-body">
              {/* Always show the form if customer info is incomplete */}
              {(!customer.name || !customer.email || showCustomerForm) ? (
                <div className="row">
                  <div className="col-md-6 mb-3">
                    <label htmlFor="name" className="form-label">Full Name *</label>
                    <input
                      type="text"
                      className="form-control"
                      id="name"
                      name="name"
                      value={customer.name}
                      onChange={handleCustomerChange}
                      required
                      placeholder="Enter your full name"
                    />
                  </div>
                  <div className="col-md-6 mb-3">
                    <label htmlFor="email" className="form-label">Email *</label>
                    <input
                      type="email"
                      className="form-control"
                      id="email"
                      name="email"
                      value={customer.email}
                      onChange={handleCustomerChange}
                      required
                      placeholder="Enter your email"
                    />
                  </div>
                  <div className="col-md-6 mb-3">
                    <label htmlFor="phone" className="form-label">Phone</label>
                    <input
                      type="tel"
                      className="form-control"
                      id="phone"
                      name="phone"
                      value={customer.phone}
                      onChange={handleCustomerChange}
                      placeholder="Enter your phone number"
                    />
                  </div>
                  <div className="col-md-6 mb-3">
                    <label htmlFor="address" className="form-label">Address</label>
                    <input
                      type="text"
                      className="form-control"
                      id="address"
                      name="address"
                      value={customer.address}
                      onChange={handleCustomerChange}
                      placeholder="Enter your delivery address"
                    />
                  </div>
                  
                  {/* Save button when form is shown */}
                  {(customer.name && customer.email) && (
                    <div className="col-12">
                      <button 
                        className="btn btn-success btn-sm"
                        onClick={() => setShowCustomerForm(false)}
                      >
                        Save Information
                      </button>
                    </div>
                  )}
                </div>
              ) : (
                /* Only show summary when form is complete AND user has chosen to hide the form */
                <div>
                  <p><strong>Name:</strong> {customer.name}</p>
                  <p><strong>Email:</strong> {customer.email}</p>
                  {customer.phone && <p><strong>Phone:</strong> {customer.phone}</p>}
                  {customer.address && <p><strong>Address:</strong> {customer.address}</p>}
                  <button 
                    className="btn btn-outline-primary btn-sm mt-2"
                    onClick={() => setShowCustomerForm(true)}
                  >
                    Edit Information
                  </button>
                </div>
              )}
            </div>
          </div>

          <div className="card mb-4">
            <div className="card-header">
              <h5 className="mb-0">📝 Special Instructions</h5>
            </div>
            <div className="card-body">
              <textarea
                className="form-control"
                rows="3"
                placeholder="Any special requests, dietary restrictions, or delivery instructions..."
                value={specialInstructions}
                onChange={(e) => setSpecialInstructions(e.target.value)}
              />
              <div className="form-text">
                Let us know if you have any allergies, special requests, or delivery instructions.
              </div>
            </div>
          </div>
        </div>

        <div className="col-lg-4">
          <div className="card sticky-top" style={{ top: '100px' }}>
            <div className="card-header bg-danger text-white">
              <h5 className="mb-0">💰 Order Summary</h5>
            </div>
            <div className="card-body">
              <div className="d-flex justify-content-between mb-2">
                <span>Items ({getCartItemCount()}):</span>
                <span>${getCartTotal().toFixed(2)}</span>
              </div>
              <div className="d-flex justify-content-between mb-2">
                <span>Tax (10%):</span>
                <span>${(getCartTotal() * 0.1).toFixed(2)}</span>
              </div>
              <div className="d-flex justify-content-between mb-2 text-muted small">
                <span>Delivery Fee:</span>
                <span>$2.99</span>
              </div>
              <hr />
              <div className="d-flex justify-content-between fw-bold fs-5">
                <span>Total:</span>
                <span className="text-danger">${(getCartTotal() * 1.1 + 2.99).toFixed(2)}</span>
              </div>
              
              <button 
                className="btn btn-danger w-100 mt-3"
                onClick={handleCheckout}
                disabled={loading || !customer.name || !customer.email}
              >
                {loading ? (
                  <>
                    <span className="spinner-border spinner-border-sm me-2" role="status"></span>
                    Processing...
                  </>
                ) : (
                  'Place Order'
                )}
              </button>
              
              <button 
                className="btn btn-outline-secondary w-100 mt-2"
                onClick={() => navigate('/menu')}
                disabled={loading}
              >
                Continue Shopping
              </button>

              {(!customer.name || !customer.email) && (
                <div className="alert alert-warning mt-3 small" role="alert">
                  ⚠️ Please fill in your name and email to place the order.
                </div>
              )}

              <div className="mt-3 small text-muted">
                <p className="mb-1">📞 Need help? Contact us at support@sweetdelights.com</p>
                <p className="mb-0">⏰ Delivery time: 30-45 minutes</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Cart;