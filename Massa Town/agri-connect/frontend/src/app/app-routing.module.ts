import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './pages/home.component';
import { LoginComponent } from './pages/login.component';
import { RegisterComponent } from './pages/register.component';
import { ProductsComponent } from './pages/products.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { AddProductComponent } from './dashboard/dashboard-features/add-product/add-product.component';
import { ManageOrdersComponent } from './dashboard/dashboard-features/manage-orders/manage-orders.component';
import { ViewMessagesComponent } from './dashboard/dashboard-features/view-messages/view-messages.component';
import { SupportComponent } from './dashboard/dashboard-features/support/support.component';
import { UserProfileComponent } from './dashboard/dashboard-features/user-profile/user-profile.component';
import { ProductListComponent } from './dashboard/dashboard-features/product-list/product-list.component';
import { AuthRoleGuard } from './guards/auth-role.guard';

// Admin console placeholders
import { AdminUsersComponent } from './dashboard/dashboard-features/admin/users/users.component';
import { AdminRolesComponent } from './dashboard/dashboard-features/admin/roles/roles.component';
import { AdminReportsComponent } from './dashboard/dashboard-features/admin/reports/reports.component';
import { AdminSettingsComponent } from './dashboard/dashboard-features/admin/settings/settings.component';
import { AdminAuditLogsComponent } from './dashboard/dashboard-features/admin/audit-logs/audit-logs.component';

const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'home', component: HomeComponent },
  { path: 'products', component: ProductsComponent },
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [AuthRoleGuard],
    canActivateChild: [AuthRoleGuard],
    children: [
      { path: 'add-product', component: AddProductComponent },
      // Orders/messages routes (plus aliases for existing links)
      { path: 'orders', component: ManageOrdersComponent },
      { path: 'manage-orders', component: ManageOrdersComponent },
      { path: 'messages', component: ViewMessagesComponent },
      { path: 'view-messages', component: ViewMessagesComponent },
      { path: 'support', component: SupportComponent },
      { path: 'user-profile', component: UserProfileComponent },
      // Product list in dashboard context
      { path: 'products', component: ProductsComponent },
      { path: 'product-list', component: ProductListComponent },
      { path: 'edit-product/:id', component: AddProductComponent }
      ,
      // Admin console (ADMIN only)
      { path: 'admin/users', component: AdminUsersComponent, canActivate: [AuthRoleGuard], data: { roles: ['ADMIN'] } },
      { path: 'admin/roles', component: AdminRolesComponent, canActivate: [AuthRoleGuard], data: { roles: ['ADMIN'] } },
      { path: 'admin/reports', component: AdminReportsComponent, canActivate: [AuthRoleGuard], data: { roles: ['ADMIN'] } },
      { path: 'admin/settings', component: AdminSettingsComponent, canActivate: [AuthRoleGuard], data: { roles: ['ADMIN'] } },
      { path: 'admin/audit-logs', component: AdminAuditLogsComponent, canActivate: [AuthRoleGuard], data: { roles: ['ADMIN'] } }
    ]
  }
  // Add other routes here as needed
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }