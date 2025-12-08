import { Component, OnInit } from '@angular/core';
import { ProductDTO } from '../dto/ProductDTO';
import { ProductService } from '../services/product.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss']
})
export class HomeComponent implements OnInit {
  featuredProducts: ProductDTO[] = [];
  loading = false;
  errorMessage = '';

  constructor(private productService: ProductService) { }

  ngOnInit(): void {
    this.loadFeaturedProducts();
  }

  loadFeaturedProducts(): void {
    this.loading = true;
    this.errorMessage = '';
    this.productService.getAvailableProducts().subscribe({
      next: (products) => {
        this.featuredProducts = products.slice(0, 4);
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Unable to load featured products.';
        this.loading = false;
      }
    });
  }

  viewProductDetails(id: number): void {
    // TODO: Implement navigation to product details page
  }
}
