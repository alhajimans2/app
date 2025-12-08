import { User } from './UserDTO';

export interface ProductDTO {
  id: number;
  name: string;
  description?: string;
  category?: string;
  price: number;
  unit: string;
  quantity: number;
  minimumOrder?: number;
  farmerId?: number;
  farmer?: User;
  imageUrl?: string;
  available: boolean;
  harvestDate?: string | Date;
  createdAt?: string | Date;
  updatedAt?: string | Date;
  rating?: number;
  totalReviews?: number;
}