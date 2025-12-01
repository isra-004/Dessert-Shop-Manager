import React, { useState, useEffect } from 'react';
import { dessertService } from '../services/apiService';
import DessertCard from '../components/DessertCard';
import Loader from '../components/Loader';
import { useNavigate } from 'react-router-dom';

const Menu = () => {
  const [desserts, setDesserts] = useState([]);
  const [filteredDesserts, setFilteredDesserts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('ALL');
  const [cart, setCart] = useState([]);
  const navigate = useNavigate();

  const categories = ['ALL', 'CAKE', 'COOKIE', 'ICE_CREAM', 'PASTRY', 'BEVERAGE'];

  // Load cart from localStorage on component mount
  useEffect(() => {
    const savedCart = localStorage.getItem('cart');
    if (savedCart) {
      setCart(JSON.parse(savedCart));
    }
  }, []);

  // Save cart to localStorage whenever cart changes
  useEffect(() => {
    localStorage.setItem('cart', JSON.stringify(cart));
  }, [cart]);

  // CONSUME YOUR SPRING BOOT API
  useEffect(() => {
    const fetchDesserts = async () => {
      try {
        const response = await dessertService.getAllDesserts();
        setDesserts(response.data);
        setFilteredDesserts(response.data);
      } catch (error) {
        console.error('Error fetching desserts:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchDesserts();
  }, []);

  // Filter desserts based on search and category
  useEffect(() => {
    let filtered = desserts;
    
    if (selectedCategory !== 'ALL') {
      filtered = filtered.filter(dessert => 
        dessert.category === selectedCategory
      );
    }
    
    if (searchTerm) {
      filtered = filtered.filter(dessert =>
        dessert.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        dessert.description.toLowerCase().includes(searchTerm.toLowerCase())
      );
    }
    
    setFilteredDesserts(filtered);
  }, [searchTerm, selectedCategory, desserts]);

  const handleAddToCart = (dessert, quantity) => {
    // Check if dessert is available
    if (!dessert.available) {
      alert(`Sorry, ${dessert.name} is out of stock!`);
      return;
    }

    // Check if quantity exceeds available stock
    if (quantity > dessert.stockQuantity) {
      alert(`Sorry, we only have ${dessert.stockQuantity} ${dessert.name}(s) in stock!`);
      return;
    }

    const cartItem = {
      id: dessert.id,
      name: dessert.name,
      price: dessert.price,
      quantity: quantity,
      total: dessert.price * quantity,
      category: dessert.category,
      imageUrl: dessert.imageUrl,
      maxStock: dessert.stockQuantity // Add max stock for validation
    };
    
    const currentCart = JSON.parse(localStorage.getItem('cart')) || [];
    
    const existingItemIndex = currentCart.findIndex(item => item.id === dessert.id);
    
    if (existingItemIndex >= 0) {
      // Check if total quantity would exceed stock
      const newTotalQuantity = currentCart[existingItemIndex].quantity + quantity;
      if (newTotalQuantity > dessert.stockQuantity) {
        alert(`Sorry, you can only add ${dessert.stockQuantity} ${dessert.name}(s) total to your cart!`);
        return;
      }
      
      // Update existing item
      currentCart[existingItemIndex].quantity += quantity;
      currentCart[existingItemIndex].total = currentCart[existingItemIndex].price * currentCart[existingItemIndex].quantity;
    } else {
      // Add new item
      currentCart.push(cartItem);
    }
    
    // Update both state and localStorage
    setCart(currentCart);
    localStorage.setItem('cart', JSON.stringify(currentCart));
    
    alert(`✅ Added ${quantity} ${dessert.name} to cart!`);
  };

  const updateCartQuantity = (dessertId, newQuantity) => {
    if (newQuantity < 1) {
      removeFromCart(dessertId);
      return;
    }

    // Find the dessert in the menu to check current stock
    const dessert = desserts.find(d => d.id === dessertId);
    if (dessert && newQuantity > dessert.stockQuantity) {
      alert(`Sorry, we only have ${dessert.stockQuantity} ${dessert.name}(s) in stock!`);
      return;
    }
    
    setCart(prevCart => 
      prevCart.map(item =>
        item.id === dessertId
          ? { ...item, quantity: newQuantity, total: item.price * newQuantity }
          : item
      )
    );
    localStorage.setItem('cart', JSON.stringify(cart));
  };

  const removeFromCart = (dessertId) => {
    setCart(prevCart => prevCart.filter(item => item.id !== dessertId));
  };

  const getCartTotal = () => {
    return cart.reduce((total, item) => total + item.total, 0);
  };

  const getCartItemCount = () => {
    return cart.reduce((total, item) => total + item.quantity, 0);
  };

  const handleCheckout = () => {
    if (cart.length === 0) {
      alert('Your cart is empty!');
      return;
    }
    
    // Navigate to cart page for checkout
    navigate('/cart');
  };

  const clearCart = () => {
    if (window.confirm('Are you sure you want to clear your cart?')) {
      setCart([]);
    }
  };

  if (loading) return <Loader />;

  return (
    <div className="container mt-4">
      <div className="row">
        <div className="col-md-9">
          <div className="d-flex justify-content-between align-items-center mb-4">
            <h2>Our Delicious Desserts</h2>
            <span className="badge bg-danger">{filteredDesserts.length} items</span>
          </div>

          {/* Search and Filter */}
          <div className="row mb-4">
            <div className="col-md-6">
              <input
                type="text"
                className="form-control"
                placeholder="Search desserts..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />
            </div>
            <div className="col-md-6">
              <select
                className="form-select"
                value={selectedCategory}
                onChange={(e) => setSelectedCategory(e.target.value)}
              >
                {categories.map(category => (
                  <option key={category} value={category}>
                    {category === 'ALL' ? 'All Categories' : category}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* Desserts Grid */}
          <div className="row">
            {filteredDesserts.length > 0 ? (
              filteredDesserts.map(dessert => (
                <div key={dessert.id} className="col-lg-4 col-md-6 mb-4">
                  <DessertCard 
                    dessert={dessert} 
                    onAddToCart={handleAddToCart}
                  />
                </div>
              ))
            ) : (
              <div className="col-12 text-center py-5">
                <h4 className="text-muted">No desserts found</h4>
                <p>Try adjusting your search or filter</p>
              </div>
            )}
          </div>
        </div>

        {/* Cart Sidebar */}
        <div className="col-md-3">
          <div className="card sticky-top" style={{top: '100px'}}>
            <div className="card-header bg-danger text-white">
              <h5 className="mb-0">
                🛒 Your Cart 
                {getCartItemCount() > 0 && (
                  <span className="badge bg-warning text-dark ms-2">
                    {getCartItemCount()}
                  </span>
                )}
              </h5>
            </div>
            <div className="card-body">
              {cart.length === 0 ? (
                <div className="text-center py-3">
                  <p className="text-muted mb-3">Your cart is empty</p>
                  <button 
                    className="btn btn-outline-danger btn-sm"
                    onClick={() => document.querySelector('input[placeholder="Search desserts..."]').focus()}
                  >
                    Browse Desserts
                  </button>
                </div>
              ) : (
                <>
                  {/* Cart Items List */}
                  <div className="mb-3" style={{ maxHeight: '300px', overflowY: 'auto' }}>
                    {cart.map(item => (
                      <div key={item.id} className="border-bottom pb-2 mb-2">
                        <div className="d-flex justify-content-between align-items-start">
                          <div className="flex-grow-1">
                            <h6 className="mb-1 small">{item.name}</h6>
                            <div className="d-flex align-items-center mt-1">
                              <button 
                                className="btn btn-sm btn-outline-secondary p-1"
                                onClick={() => updateCartQuantity(item.id, item.quantity - 1)}
                                style={{ width: '25px', height: '25px' }}
                              >
                                -
                              </button>
                              <span className="mx-2 small">{item.quantity}</span>
                              <button 
                                className="btn btn-sm btn-outline-secondary p-1"
                                onClick={() => updateCartQuantity(item.id, item.quantity + 1)}
                                style={{ width: '25px', height: '25px' }}
                              >
                                +
                              </button>
                            </div>
                          </div>
                          <div className="text-end">
                            <div className="fw-bold small">${item.total.toFixed(2)}</div>
                            <button 
                              className="btn btn-sm btn-outline-danger p-0 mt-1"
                              onClick={() => removeFromCart(item.id)}
                              style={{ width: '20px', height: '20px', fontSize: '10px' }}
                              title="Remove item"
                            >
                              ×
                            </button>
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>

                  {/* Cart Summary */}
                  <div className="border-top pt-2">
                    <div className="d-flex justify-content-between mb-2">
                      <span>Subtotal:</span>
                      <span>${getCartTotal().toFixed(2)}</span>
                    </div>
                    <div className="d-flex justify-content-between mb-2 small text-muted">
                      <span>Tax (10%):</span>
                      <span>${(getCartTotal() * 0.1).toFixed(2)}</span>
                    </div>
                    <hr />
                    <div className="d-flex justify-content-between fw-bold">
                      <span>Total:</span>
                      <span className="text-danger">${(getCartTotal() * 1.1).toFixed(2)}</span>
                    </div>
                    
                    {/* CHECKOUT BUTTON */}
                    <button 
                      className="btn btn-danger w-100 mt-3"
                      onClick={handleCheckout}
                    >
                      Proceed to Checkout
                    </button>
                    
                    <button 
                      className="btn btn-outline-secondary w-100 mt-2"
                      onClick={clearCart}
                    >
                      Clear Cart
                    </button>

                    <div className="text-center mt-2">
                      <small className="text-muted">
                        {getCartItemCount()} item{getCartItemCount() !== 1 ? 's' : ''} in cart
                      </small>
                    </div>
                  </div>
                </>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Menu;