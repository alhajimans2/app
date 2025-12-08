import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface DashboardStats {
  totalSales: number;
  totalOrders: number;
  pendingOrders: number;
  confirmedOrders: number;
  shippedOrders: number;
  deliveredOrders: number;
  cancelledOrders: number;
  totalProducts?: number;
  availableProducts?: number;
  totalCustomers?: number;
  newCustomers?: number;
  averageOrderValue: number;
  recentOrders: any[];
  topProducts: any[];
  ordersByStatus: { [key: string]: number };
  productsByCategory: { [key: string]: number };
}

export interface ChartData {
  labels: string[];
  data: number[];
  total?: number;
}

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private apiUrl = '/api/dashboard';

  constructor(private http: HttpClient) { }

  getDashboardStats(): Observable<DashboardStats> {
    return this.http.get<DashboardStats>(`${this.apiUrl}/stats`);
  }

  getSalesChartData(days: number = 30): Observable<ChartData> {
    return this.http.get<ChartData>(`${this.apiUrl}/sales-chart?days=${days}`);
  }

  getProductsChartData(): Observable<ChartData> {
    return this.http.get<ChartData>(`${this.apiUrl}/products-chart`);
  }

  getOrdersChartData(): Observable<ChartData> {
    return this.http.get<ChartData>(`${this.apiUrl}/orders-chart`);
  }

  getRecentActivity(limit: number = 10): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/recent-activity?limit=${limit}`);
  }
}
