import { Component } from '@angular/core';

interface AdminUserRow {
  id: number;
  name: string;
  email: string;
  role: 'ADMIN' | 'SELLER' | 'BUYER' | 'FARMER';
  active: boolean;
}

@Component({
  selector: 'app-admin-users',
  templateUrl: './users.component.html',
  styleUrls: ['./users.component.scss']
})
export class AdminUsersComponent {
  query = '';
  users: AdminUserRow[] = [
    { id: 1, name: 'Admin User', email: 'admin.user@example.com', role: 'ADMIN', active: true },
    { id: 2, name: 'Seller One', email: 'seller.one@example.com', role: 'SELLER', active: true },
    { id: 3, name: 'Buyer Two', email: 'buyer.two@example.com', role: 'BUYER', active: true },
    { id: 4, name: 'Farmer Three', email: 'farmer.three@example.com', role: 'FARMER', active: false },
  ];

  get filtered(): AdminUserRow[] {
    const q = this.query.trim().toLowerCase();
    if (!q) return this.users;
    return this.users.filter(u =>
      u.name.toLowerCase().includes(q) ||
      u.email.toLowerCase().includes(q) ||
      u.role.toLowerCase().includes(q)
    );
  }

  invite(): void {
    // Placeholder: open invite dialog
    alert('Invite user: placeholder action');
  }

  toggleActive(user: AdminUserRow): void {
    user.active = !user.active;
  }

  resetPassword(user: AdminUserRow): void {
    alert(`Reset password for ${user.email}: placeholder action`);
  }

  setRole(user: AdminUserRow, role: AdminUserRow['role']): void {
    user.role = role;
  }
}
