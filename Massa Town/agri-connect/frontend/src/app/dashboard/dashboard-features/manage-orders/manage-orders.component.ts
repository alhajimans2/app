import { Component, OnInit } from '@angular/core';
import { OrderService } from '../../../services/order.service';
import { Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';
import { User } from '../../../dto/UserDTO';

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

@Component({
  selector: 'app-manage-orders',
  templateUrl: './manage-orders.component.html',
  styleUrls: ['./manage-orders.component.scss']
})
export class ManageOrdersComponent implements OnInit {
  orders: Order[] = [];
  loading = false;
  errorMessage: string = '';
  successMessage: string = '';
  currentUser: User | null = null;

  constructor(
    private orderService: OrderService,
    private authService: AuthService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.authService.currentUser$.subscribe(user => {
      this.currentUser = user;
      if (this.currentUser) {
        this.loadOrders();
      } else {
        this.router.navigate(['/login']);
      }
    });
  }

  loadOrders(): void {
    this.loading = true;
    this.clearMessages();

    // Depending on user type, fetch buyer or seller orders
    if (this.currentUser?.userType === 'BUYER') {
      this.orderService.getMyOrders().subscribe(
        (orders: any[]) => {
          this.orders = orders.map(order => ({
            id: order.id,
            productId: order.product.id,
            productName: order.product.name,
            buyerId: order.buyer.id,
            buyerName: `${order.buyer.firstName} ${order.buyer.lastName}`,
            sellerId: order.seller.id,
            sellerName: `${order.seller.firstName} ${order.seller.lastName}`,
            quantity: order.quantity,
            totalPrice: order.totalPrice,
            orderDate: new Date(order.orderDate),
            status: order.status
          }));
          this.loading = false;
        },
        error => {
          this.loading = false;
          this.errorMessage = error.error?.message || 'Failed to load your orders.';
        }
      );
    } else if (this.currentUser?.userType === 'FARMER' || this.currentUser?.userType === 'ADMIN') {
      this.orderService.getSellerOrders().subscribe(
        (orders: any[]) => {
          this.orders = orders.map(order => ({
            id: order.id,
            productId: order.product.id,
            productName: order.product.name,
            buyerId: order.buyer.id,
            buyerName: `${order.buyer.firstName} ${order.buyer.lastName}`,
            sellerId: order.seller.id,
            sellerName: `${order.seller.firstName} ${order.seller.lastName}`,
            quantity: order.quantity,
            totalPrice: order.totalPrice,
            orderDate: new Date(order.orderDate),
            status: order.status
          }));
          this.loading = false;
        },
        error => {
          this.loading = false;
          this.errorMessage = error.error?.message || 'Failed to load seller orders.';
        }
      );
    } else {
      this.errorMessage = 'Unauthorized to view orders.';
      this.loading = false;
    }
  }

  updateStatus(orderId: number, status: string): void {
    this.loading = true;
    this.clearMessages();
    this.orderService.updateOrderStatus(orderId, status).subscribe(
      response => {
        this.loading = false;
        this.successMessage = 'Order status updated successfully.';
        this.loadOrders(); // Reload orders to reflect changes
      },
      error => {
        this.loading = false;
        this.errorMessage = error.error?.message || 'Failed to update order status.';
      }
    );
  }

  cancelOrder(orderId: number): void {
    this.loading = true;
    this.clearMessages();
    this.orderService.cancelOrder(orderId).subscribe(
      response => {
        this.loading = false;
        this.successMessage = 'Order cancelled successfully.';
        this.loadOrders(); // Reload orders
      },
      error => {
        this.loading = false;
        this.errorMessage = error.error?.message || 'Failed to cancel order.';
      }
    );
  }

  clearMessages(): void {
    this.successMessage = '';
    this.errorMessage = '';
  }
}