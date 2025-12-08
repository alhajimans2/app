import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs'; // Import 'of' for static data
import { delay } from 'rxjs/operators';

interface Order {
  id: number;
  productId: number;
  productName: string;
  buyerId: number;
  buyerName: string;
  sellerId: number;
  sellerName: string;
  quantity: number;
  totalPrice: number;
  orderDate: Date;
  status: string; // e.g., PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
}

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private apiUrl = 'http://localhost:8080/api/orders';

  // --- TEMPORARY STATIC DATA FOR ORDERS ---
  private staticOrders: Order[] = [
    {
      id: 1,
      productId: 101,
      productName: 'Organic Apples',
      buyerId: 1,
      buyerName: 'Test Buyer',
      sellerId: 101,
      sellerName: 'Test Farmer',
      quantity: 5,
      totalPrice: 12.50,
      orderDate: new Date('2025-11-20T10:00:00Z'),
      status: 'DELIVERED'
    },
    {
      id: 2,
      productId: 102,
      productName: 'Farm Fresh Eggs',
      buyerId: 2,
      buyerName: 'Another Buyer',
      sellerId: 101,
      sellerName: 'Test Farmer',
      quantity: 2,
      totalPrice: 8.00,
      orderDate: new Date('2025-11-25T14:30:00Z'),
      status: 'PENDING'
    },
    {
      id: 3,
      productId: 101,
      productName: 'Organic Apples',
      buyerId: 1,
      buyerName: 'Test Buyer',
      sellerId: 102,
      sellerName: 'Another Farmer',
      quantity: 3,
      totalPrice: 7.50,
      orderDate: new Date('2025-11-28T09:15:00Z'),
      status: 'CONFIRMED'
    }
  ];

  constructor(private http: HttpClient) { }

  // For creating new orders (static data implementation)
  createOrder(orderData: any): Observable<any> {
    const newId = this.staticOrders.length > 0 ? Math.max(...this.staticOrders.map(o => o.id)) + 1 : 1;
    const newOrder: Order = {
      id: newId,
      productName: orderData.productName || 'Unknown Product',
      buyerName: orderData.buyerName || 'Unknown Buyer',
      sellerName: orderData.sellerName || 'Unknown Seller',
      orderDate: new Date(),
      status: 'PENDING',
      ...orderData
    };
    this.staticOrders.push(newOrder);
    return of(newOrder).pipe(delay(500));
  }

  getOrder(id: number): Observable<any> {
    const order = this.staticOrders.find(o => o.id === id);
    return of(order).pipe(delay(500));
  }

  getMyOrders(): Observable<any[]> {
    // Assuming current user is buyerId 1 for static data testing
    const buyerId = 1; // This would come from auth service in a real app
    return of(this.staticOrders.filter(o => o.buyerId === buyerId)).pipe(delay(500));
  }

  getSellerOrders(): Observable<any[]> {
    // Assuming current user is sellerId 101 for static data testing
    const sellerId = 101; // This would come from auth service in a real app
    return of(this.staticOrders.filter(o => o.sellerId === sellerId)).pipe(delay(500));
  }

  updateOrderStatus(id: number, status: string): Observable<any> {
    const order = this.staticOrders.find(o => o.id === id);
    if (order) {
      order.status = status;
      return of(order).pipe(delay(500));
    }
    return new Observable(observer => observer.error({ message: 'Order not found for status update.' }));
  }

  cancelOrder(id: number): Observable<any> {
    const order = this.staticOrders.find(o => o.id === id);
    if (order) {
      order.status = 'CANCELLED';
      return of(order).pipe(delay(500));
    }
    return new Observable(observer => observer.error({ message: 'Order not found for cancellation.' }));
  }

  getOrderHistory(): Observable<any[]> {
    // For static data, just return all orders for now
    return of(this.staticOrders).pipe(delay(500));
  }
}
