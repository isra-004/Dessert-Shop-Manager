import React from 'react';
import { Link } from 'react-router-dom';

const Home = () => {
  return (
    <div className="container mt-4">
      {/* Hero Section */}
      <div className="jumbotron bg-light p-5 rounded text-center">
        <h1 className="display-4 text-danger">Welcome to Sweet Delights! 🍰</h1>
        <p className="lead">Indulge in our heavenly dessert creations made with love and the finest ingredients</p>
        <div className="mt-4">
          <Link to="/menu" className="btn btn-danger btn-lg me-3">
            View Our Menu
          </Link>
          <Link to="/cart" className="btn btn-outline-danger btn-lg">
            View Cart
          </Link>
        </div>
      </div>

      {/* Features */}
      <div className="row mt-5">
        <div className="col-md-4 text-center">
          <div className="h1">🎂</div>
          <h4>Fresh Daily</h4>
          <p>All our desserts are made fresh daily with premium ingredients</p>
        </div>
        <div className="col-md-4 text-center">
          <div className="h1">🚚</div>
          <h4>Fast Delivery</h4>
          <p>Quick delivery to satisfy your sweet cravings</p>
        </div>
        <div className="col-md-4 text-center">
          <div className="h1">⭐</div>
          <h4>5-Star Rated</h4>
          <p>Loved by customers for quality and taste</p>
        </div>
      </div>
    </div>
  );
};

export default Home;