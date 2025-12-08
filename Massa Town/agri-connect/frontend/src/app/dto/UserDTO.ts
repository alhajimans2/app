export interface User {
  id: number;
  phoneNumber: string;
  email: string;
  firstName: string;
  lastName: string;
  userType: 'FARMER' | 'BUYER' | 'ADMIN';
  location?: string;
  bio?: string;
  active: boolean;
  verified: boolean;
  createdAt: Date;
  updatedAt: Date;
  profileImageUrl?: string;
}