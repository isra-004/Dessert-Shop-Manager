import React from 'react';
import { Link } from 'react-router-dom';

const Navbar = () => {
  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-danger">
      <div className="container">
        <Link className="navbar-brand fw-bold" to="/">
          🍰 Sweet Delights
        </Link>
        
        <button 
          className="navbar-toggler" 
          type="button" 
          data-bs-toggle="collapse" 
          data-bs-target="#navbarNav"
        >
          <span className="navbar-toggler-icon"></span>
        </button>
        
        <div className="collapse navbar-collapse" id="navbarNav">
          <div className="navbar-nav ms-auto">
            <Link className="nav-link" to="/">Home</Link>
            <Link className="nav-link" to="/menu">Menu</Link>
            <Link className="nav-link" to="/cart">Cart</Link>
            <Link className="nav-link" to="/manage-desserts">Manage Desserts</Link>
            <Link className="nav-link" to="/admin">Admin</Link>
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;