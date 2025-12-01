import React, { useState, useEffect } from 'react';
import { orderService } from '../services/apiService';
import Loader from '../components/Loader';

const Admin = () => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // CONSUME YOUR SPRING BOOT API
  useEffect(() => {
    const fetchOrders = async () => {
      try {
        const response = await orderService.getTodayOrders();
        setOrders(response.data);
        setError('');
      } catch (error) {
        console.error('Error fetching orders:', error);
        setError('Failed to load orders. Make sure the backend is running on port 8080.');
        setOrders([]);
      } finally {
        setLoading(false);
      }
    };

    fetchOrders();
  }, []);

  const handleStatusUpdate = async (orderId, newStatus) => {
    try {
      await orderService.updateOrderStatus(orderId, newStatus);
      // Refresh orders
      const response = await orderService.getTodayOrders();
      setOrders(response.data);
      setError('');
    } catch (error) {
      console.error('Error updating order status:', error);
      setError('Failed to update order status.');
    }
  };

  const getStatusBadge = (status) => {
    const statusColors = {
      PENDING: 'bg-warning',
      CONFIRMED: 'bg-info',
      PREPARING: 'bg-primary',
      READY: 'bg-success',
      COMPLETED: 'bg-secondary',
      CANCELLED: 'bg-danger'
    };
    
    return `badge ${statusColors[status] || 'bg-secondary'}`;
  };

  if (loading) return <Loader />;

  return (
    <div className="container mt-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2>Admin Dashboard</h2>
        <span className="badge bg-danger">{orders.length} orders today</span>
      </div>

      {error && (
        <div className="alert alert-warning" role="alert">
          {error}
        </div>
      )}

      <div className="row">
        {orders.length > 0 ? (
          orders.map(order => (
            <div key={order.id} className="col-12 mb-4">
              <div className="card">
                <div className="card-header d-flex justify-content-between align-items-center">
                  <h5 className="mb-0">Order #{order.id}</h5>
                  <span className={getStatusBadge(order.status)}>
                    {order.status}
                  </span>
                </div>
                <div className="card-body">
                  <div className="row">
                    <div className="col-md-6">
                      <p><strong>Customer:</strong> {order.customer?.name || 'Guest'}</p>
                      <p><strong>Total:</strong> ${order.totalAmount?.toFixed(2)}</p>
                      <p><strong>Date:</strong> {new Date(order.orderDate).toLocaleString()}</p>
                    </div>
                    <div className="col-md-6">
                      <p><strong>Update Status:</strong></p>
                      <div className="btn-group btn-group-sm">
                        {['PENDING', 'CONFIRMED', 'PREPARING', 'READY', 'COMPLETED'].map(status => (
                          <button
                            key={status}
                            className={`btn ${
                              order.status === status ? 'btn-danger' : 'btn-outline-danger'
                            }`}
                            onClick={() => handleStatusUpdate(order.id, status)}
                          >
                            {status}
                          </button>
                        ))}
                      </div>
                    </div>
                  </div>
                  
                  {order.specialInstructions && (
                    <div className="mt-3">
                      <strong>Special Instructions:</strong>
                      <p className="text-muted">{order.specialInstructions}</p>
                    </div>
                  )}

                  {/* Order Items */}
                  {order.items && order.items.length > 0 && (
                    <div className="mt-3">
                      <strong>Items:</strong>
                      <ul className="list-group mt-2">
                        {order.items.map((item, index) => (
                          <li key={index} className="list-group-item d-flex justify-content-between">
                            <span>{item.dessert?.name} x{item.quantity}</span>
                            <span>${item.unitPrice?.toFixed(2)}</span>
                          </li>
                        ))}
                      </ul>
                    </div>
                  )}
                </div>
              </div>
            </div>
          ))
        ) : (
          <div className="col-12 text-center py-5">
            <h4 className="text-muted">No orders today</h4>
            <p>Orders will appear here when customers place them</p>
            {!error && (
              <p className="text-info">
                Make sure your Spring Boot backend is running on http://localhost:8080
              </p>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default Admin;