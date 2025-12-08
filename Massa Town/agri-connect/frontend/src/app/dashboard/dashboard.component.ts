import { Component, OnInit, OnDestroy, AfterViewInit, ElementRef, ViewChild, HostListener } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { DashboardService, DashboardStats, ChartData } from '../services/dashboard.service';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit, AfterViewInit, OnDestroy {
  currentDate: Date = new Date();
  loading = true;
  forceMock = false; // Toggle to force mock data
  salesDays = 30; // Date range selector for sales chart
  stats: DashboardStats | null = null;
  salesChartData: ChartData | null = null;
  productsChartData: ChartData | null = null;
  ordersChartData: ChartData | null = null;
  recentActivity: any[] = [];
  // Optional: mark when showing mock data
  private usingMock = false;

  // ECharts options
  salesChartOptions: any;
  @ViewChild('salesChartRef') salesChartRef?: ElementRef<HTMLDivElement>;
  private salesChartInstance: any;
  private viewReady = false;
  productsChartOptions: any;
  ordersChartOptions: any;
  @ViewChild('productsChartRef') productsChartRef?: ElementRef<HTMLDivElement>;
  @ViewChild('ordersChartRef') ordersChartRef?: ElementRef<HTMLDivElement>;
  private productsChartInstance: any;
  private ordersChartInstance: any;
  
  private destroy$ = new Subject<void>();

  constructor(
    public router: Router, 
    private authService: AuthService, 
    private dashboardService: DashboardService
  ) { }

  ngOnInit(): void {
    // Load data from backend only
    this.loading = true;
    this.loadDashboardData();
  }

  ngAfterViewInit(): void {
    this.viewReady = true;
    this.renderSalesChart();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    if (this.salesChartInstance) {
      this.salesChartInstance.dispose?.();
      this.salesChartInstance = undefined;
    }
    if (this.productsChartInstance) {
      this.productsChartInstance.dispose?.();
      this.productsChartInstance = undefined;
    }
    if (this.ordersChartInstance) {
      this.ordersChartInstance.dispose?.();
      this.ordersChartInstance = undefined;
    }
  }

  loadDashboardData(): void {
    if (this.forceMock) {
      this.applyChartOptionsFromData();
      return;
    }
    this.loading = true;
    
    // Load stats
    this.dashboardService.getDashboardStats()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (stats) => {
          this.stats = stats;
          this.usingMock = false;
          this.loading = false;
          this.applyChartOptionsFromData();
        },
        error: (error) => {
          console.error('Error loading dashboard stats:', error);
          // Keep mock data visible on error
          this.usingMock = true;
          this.loading = false;
          this.applyChartOptionsFromData();
        }
      });

    // Load charts
    this.dashboardService.getSalesChartData(this.salesDays)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => { this.salesChartData = data; this.applyChartOptionsFromData(); },
        error: () => { this.applyChartOptionsFromData(); /* keep mock */ }
      });

    this.dashboardService.getProductsChartData()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => { this.productsChartData = data; },
        error: () => { /* keep mock */ }
      });

    this.dashboardService.getOrdersChartData()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => { this.ordersChartData = data; },
        error: () => { /* keep mock */ }
      });

    // Load recent activity
    this.dashboardService.getRecentActivity(10)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => { this.recentActivity = data.activities || []; },
        error: () => { /* keep mock */ }
      });
  }

  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('en-SL', { 
      style: 'currency', 
      currency: 'SLL',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(amount);
  }

  getStatusColor(status: string): string {
    const colors: { [key: string]: string } = {
      'PENDING': 'warning',
      'CONFIRMED': 'info',
      'SHIPPED': 'primary',
      'DELIVERED': 'success',
      'CANCELLED': 'danger'
    };
    return colors[status] || 'secondary';
  }

  getMaxValue(values: number[]): number {
    return Math.max(...values, 1);
  }

  // Helpers for safe template calculations
  objectValues(obj: any): number[] {
    if (!obj) return [];
    const vals = Object.values(obj as any).map((v: any) => Number(v) || 0);
    return vals.length ? vals : [0];
  }

  getMaxValueFromObj(obj: any): number {
    return this.getMaxValue(this.objectValues(obj));
  }

  percentOf(value: number, total: number): number {
    const v = Number(value) || 0;
    const t = Number(total) || 0;
    return t > 0 ? (v / t) * 100 : 0;
  }

  getPageTitle(): string {
    const titleMap: { [key: string]: string } = {
      '/dashboard': 'Dashboard Overview',
      '/dashboard/add-product': 'Add New Product',
      '/dashboard/manage-orders': 'Manage Orders',
      '/dashboard/view-messages': 'Messages',
      '/dashboard/user-profile': 'User Profile',
      '/dashboard/product-list': 'Product List',
      '/dashboard/support': 'Support',
    };
    const clean = this.router.url.split('?')[0].replace(/\/+$/,'');
    return titleMap[clean] || 'Dashboard';
  }

  isRootDashboard(): boolean {
    const clean = this.router.url.split('?')[0].replace(/\/+$/,'');
    return clean === '/dashboard';
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  onToggleMock(): void {
    // Mock disabled in production; always fetch from backend
    this.forceMock = false;
    this.loadDashboardData();
  }

  // Manual refresh bypasses mock toggle: always fetch fresh data
  onRefreshData(): void {
    const prevForce = this.forceMock;
    this.forceMock = false;
    this.loadDashboardData();
    this.forceMock = prevForce;
  }

  onSalesDaysChange(days: number | string): void {
    const d = Number(days) || 30;
    this.salesDays = d;
    this.dashboardService.getSalesChartData(this.salesDays)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => { this.salesChartData = data; this.applyChartOptionsFromData(); },
        error: () => { this.applyChartOptionsFromData(); }
      });
  }

  // Mock initialization removed for production backend integration

  private applyChartOptionsFromData(): void {
    if (!this.salesChartData) { return; }
    const labels = this.salesChartData.labels || [];
    const seriesData = (this.salesChartData.data || []).map(v => Math.max(Number(v) || 0, 0));
    this.salesChartOptions = {
      tooltip: { trigger: 'axis' },
      grid: { left: 8, right: 8, bottom: 24, top: 24, containLabel: true },
      xAxis: { type: 'category', data: labels.map(l => (l || '').substring(5)), axisLabel: { color: '#64748b' } },
      yAxis: { type: 'value', axisLabel: { color: '#64748b' }, splitLine: { lineStyle: { color: '#e2e8f0' } } },
      series: [{
        type: 'bar',
        data: seriesData,
        itemStyle: { color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [ { offset: 0, color: '#60a5fa' }, { offset: 1, color: '#06b6d4' } ]
        }},
        barMaxWidth: 28,
      }],
    };
    this.renderSalesChart();

    // Products by category (horizontal bar)
    if (this.productsChartData && this.productsChartData.labels?.length) {
      const pLabels = this.productsChartData.labels;
      const pData = (this.productsChartData.data || []).map(v => Number(v) || 0);
      this.productsChartOptions = {
        tooltip: { trigger: 'axis' },
        grid: { left: 80, right: 16, bottom: 16, top: 16 },
        xAxis: { type: 'value', axisLabel: { color: '#64748b' }, splitLine: { lineStyle: { color: '#e2e8f0' } } },
        yAxis: { type: 'category', data: pLabels, axisLabel: { color: '#475569' } },
        series: [{
          type: 'bar',
          data: pData,
          itemStyle: { color: '#60a5fa' },
          barMaxWidth: 22,
        }]
      };
      this.renderProductsChart();
    }

    // Orders by status (donut)
    if (this.ordersChartData && this.ordersChartData.labels?.length) {
      const oLabels = this.ordersChartData.labels;
      const oData = (this.ordersChartData.data || []).map(v => Number(v) || 0);
      const statusColors: any = {
        'PENDING': '#f59e0b',
        'CONFIRMED': '#06b6d4',
        'SHIPPED': '#3b82f6',
        'DELIVERED': '#22c55e',
        'CANCELLED': '#ef4444'
      };
      const pieData = oLabels.map((name, i) => ({ name, value: oData[i] || 0, itemStyle: { color: statusColors[name] || '#94a3b8' } }));
      this.ordersChartOptions = {
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { bottom: 0, textStyle: { color: '#64748b' } },
        series: [{
          name: 'Orders',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
          label: { show: false },
          labelLine: { show: false },
          data: pieData,
        }]
      };
      this.renderOrdersChart();
    }
  }

  private async renderSalesChart(): Promise<void> {
    if (!this.viewReady || !this.salesChartRef || !this.salesChartOptions) return;
    const host = this.salesChartRef.nativeElement;
    const echarts = await import('echarts');
    if (this.salesChartInstance) {
      this.salesChartInstance.setOption(this.salesChartOptions, true);
    } else {
      this.salesChartInstance = echarts.init(host);
      this.salesChartInstance.setOption(this.salesChartOptions);
    }
    this.salesChartInstance.resize?.();
  }

  private async renderProductsChart(): Promise<void> {
    if (!this.viewReady || !this.productsChartRef || !this.productsChartOptions) return;
    const host = this.productsChartRef.nativeElement;
    const echarts = await import('echarts');
    if (this.productsChartInstance) {
      this.productsChartInstance.setOption(this.productsChartOptions, true);
    } else {
      this.productsChartInstance = echarts.init(host);
      this.productsChartInstance.setOption(this.productsChartOptions);
    }
    this.productsChartInstance.resize?.();
  }

  private async renderOrdersChart(): Promise<void> {
    if (!this.viewReady || !this.ordersChartRef || !this.ordersChartOptions) return;
    const host = this.ordersChartRef.nativeElement;
    const echarts = await import('echarts');
    if (this.ordersChartInstance) {
      this.ordersChartInstance.setOption(this.ordersChartOptions, true);
    } else {
      this.ordersChartInstance = echarts.init(host);
      this.ordersChartInstance.setOption(this.ordersChartOptions);
    }
    this.ordersChartInstance.resize?.();
  }

  @HostListener('window:resize')
  onWindowResize(): void {
    this.salesChartInstance?.resize?.();
    this.productsChartInstance?.resize?.();
    this.ordersChartInstance?.resize?.();
  }

  // --- Role-based actions for header buttons and navigation ---
  private getUserRole(): string {
    try {
      const user = (this.authService as any)?.currentUser || (this.authService as any)?.getCurrentUser?.();
      const role = user?.userType || user?.role || 'BUYER';
      return String(role).toUpperCase();
    } catch {
      return 'BUYER';
    }
  }

  canAccess(feature: 'ADD_PRODUCT' | 'MANAGE_ORDERS' | 'MESSAGES' | 'PROFILE' | 'PRODUCT_LIST' | 'SUPPORT'): boolean {
    const role = this.getUserRole();
    const rules: Record<string, string[]> = {
      ADD_PRODUCT: ['ADMIN','SELLER'],
      MANAGE_ORDERS: ['ADMIN','SELLER'],
      MESSAGES: ['ADMIN','SELLER','BUYER'],
      PROFILE: ['ADMIN','SELLER','BUYER'],
      PRODUCT_LIST: ['ADMIN','SELLER','BUYER'],
      SUPPORT: ['ADMIN','SELLER','BUYER']
    };
    return rules[feature]?.includes(role) ?? false;
  }

  isAdmin(): boolean {
    return this.getUserRole() === 'ADMIN';
  }

  onAddProduct(): void {
    if (!this.canAccess('ADD_PRODUCT')) { this.router.navigate(['/dashboard']); return; }
    this.router.navigate(['/dashboard/add-product']);
  }

  onManageOrders(): void {
    if (!this.canAccess('MANAGE_ORDERS')) { this.router.navigate(['/dashboard']); return; }
    this.router.navigate(['/dashboard/manage-orders']);
  }

  onViewMessages(): void {
    if (!this.canAccess('MESSAGES')) { this.router.navigate(['/dashboard']); return; }
    this.router.navigate(['/dashboard/view-messages']);
  }

  onUserProfile(): void {
    if (!this.canAccess('PROFILE')) { this.router.navigate(['/dashboard']); return; }
    this.router.navigate(['/dashboard/user-profile']);
  }

  onProductList(): void {
    if (!this.canAccess('PRODUCT_LIST')) { this.router.navigate(['/dashboard']); return; }
    this.router.navigate(['/dashboard/product-list']);
  }

  onSupport(): void {
    if (!this.canAccess('SUPPORT')) { this.router.navigate(['/dashboard']); return; }
    this.router.navigate(['/dashboard/support']);
  }

}
