import React, { useState } from 'react';

const DessertCard = ({ dessert, onAddToCart }) => {
  const [quantity, setQuantity] = useState(1);
  const [imageError, setImageError] = useState(false);

  const handleAddToCart = () => {
    onAddToCart(dessert, quantity);
    setQuantity(1);
  };

  // Default image if no image URL provided or image fails to load
  const getImageUrl = () => {
    if (dessert.imageUrl && !imageError) {
      return dessert.imageUrl;
    }
    // Return a placeholder image based on category
    const placeholderImages = {
      CAKE: 'https://via.placeholder.com/300x200/FF6B6B/FFFFFF?text=CAKE',
      COOKIE: 'https://via.placeholder.com/300x200/4ECDC4/FFFFFF?text=COOKIE',
      ICE_CREAM: 'https://via.placeholder.com/300x200/45B7D1/FFFFFF?text=ICE+CREAM',
      PASTRY: 'https://via.placeholder.com/300x200/F7DC6F/FFFFFF?text=PASTRY',
      BEVERAGE: 'https://via.placeholder.com/300x200/BB8FCE/FFFFFF?text=BEVERAGE'
    };
    return placeholderImages[dessert.category] || 'https://via.placeholder.com/300x200/95A5A6/FFFFFF?text=DESSERT';
  };

  const handleImageError = () => {
    setImageError(true);
  };

  return (
    <div className="card h-100 shadow-sm">
      {/* Image Section */}
      <div className="position-relative">
        <img 
          src={getImageUrl()} 
          className="card-img-top" 
          alt={dessert.name}
          style={{ 
            height: '200px', 
            objectFit: 'cover',
            width: '100%'
          }}
          onError={handleImageError}
        />
        <div className="position-absolute top-0 end-0 m-2">
          <span className="badge bg-danger">{dessert.category}</span>
        </div>
        {dessert.calories && (
          <div className="position-absolute top-0 start-0 m-2">
            <span className="badge bg-warning text-dark">🔥 {dessert.calories} cal</span>
          </div>
        )}
      </div>

      <div className="card-body d-flex flex-column">
        <h5 className="card-title text-danger">{dessert.name}</h5>
        <p className="card-text flex-grow-1">{dessert.description}</p>
        
        {dessert.ingredients && dessert.ingredients.length > 0 && (
          <p className="text-muted small">
            <strong>Ingredients:</strong> {dessert.ingredients.join(', ')}
          </p>
        )}
        
        <div className="mt-auto">
          <p className="h5 text-success mb-2">${dessert.price?.toFixed(2)}</p>
          
          {dessert.preparationTime && (
            <p className="text-info small mb-2">
              ⏱️ Ready in {dessert.preparationTime} min
            </p>
          )}
          
          <div className="d-flex justify-content-between align-items-center">
            <div className="input-group input-group-sm" style={{width: '120px'}}>
              <input 
                type="number" 
                className="form-control"
                value={quantity}
                onChange={(e) => setQuantity(parseInt(e.target.value) || 1)}
                min="1"
                max={dessert.stockQuantity}
              />
            </div>
            
            <button 
              className="btn btn-danger btn-sm"
              onClick={handleAddToCart}
              disabled={!dessert.available}
            >
              {dessert.available ? 'Add to Cart' : 'Out of Stock'}
            </button>
          </div>
          
          <div className="mt-2">
            {dessert.available ? (
              <span className="badge bg-success">
                In Stock: {dessert.stockQuantity}
              </span>
            ) : (
              <span className="badge bg-secondary">Out of Stock</span>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default DessertCard;