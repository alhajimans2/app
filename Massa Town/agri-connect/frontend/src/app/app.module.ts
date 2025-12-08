import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms'; // Import FormsModule
import { CommonModule } from '@angular/common'; // Import CommonModule for pipes

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { LoginComponent } from './pages/login.component';
import { RegisterComponent } from './pages/register.component';
import { HomeComponent } from './pages/home.component';
import { ProductsComponent } from './pages/products.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { AddProductComponent } from './dashboard/dashboard-features/add-product/add-product.component';
import { ManageOrdersComponent } from './dashboard/dashboard-features/manage-orders/manage-orders.component';
import { ViewMessagesComponent } from './dashboard/dashboard-features/view-messages/view-messages.component';
import { SupportComponent } from './dashboard/dashboard-features/support/support.component';
import { UserProfileComponent } from './dashboard/dashboard-features/user-profile/user-profile.component';
import { ProductListComponent } from './dashboard/dashboard-features/product-list/product-list.component';
import { AuthRoleGuard } from './guards/auth-role.guard';
import { AdminUsersComponent } from './dashboard/dashboard-features/admin/users/users.component';
import { AdminRolesComponent } from './dashboard/dashboard-features/admin/roles/roles.component';
import { AdminReportsComponent } from './dashboard/dashboard-features/admin/reports/reports.component';
import { AdminSettingsComponent } from './dashboard/dashboard-features/admin/settings/settings.component';
import { AdminAuditLogsComponent } from './dashboard/dashboard-features/admin/audit-logs/audit-logs.component';
import { JwtInterceptor } from './interceptors/jwt.interceptor';

@NgModule({
  declarations: [
    AppComponent,
    LoginComponent,
    RegisterComponent,
    HomeComponent,
    ProductsComponent,
    DashboardComponent,
    AddProductComponent,
    ManageOrdersComponent,
    ViewMessagesComponent,
    SupportComponent,
    UserProfileComponent,
    ProductListComponent,
    AdminUsersComponent,
    AdminRolesComponent,
    AdminReportsComponent,
    AdminSettingsComponent,
    AdminAuditLogsComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    HttpClientModule,
    FormsModule, // Add FormsModule here
    ReactiveFormsModule,
    CommonModule, // Add CommonModule here
// RouterModule is handled by AppRoutingModule
  ],
  providers: [
    AuthRoleGuard,
    { provide: HTTP_INTERCEPTORS, useClass: JwtInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
