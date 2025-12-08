import { Component, OnInit } from '@angular/core';
import { ProductService } from '../../../services/product.service';
import { ProductDTO } from '../../../dto/ProductDTO';
import { Router } from '@angular/router';

@Component({
  selector: 'app-product-list',
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.scss']
})
export class ProductListComponent implements OnInit {
  products: ProductDTO[] = [];
  filteredProducts: ProductDTO[] = [];
  searchTerm: string = '';
  loading = false;
  errorMessage: string = '';
  successMessage: string = '';

  constructor(
    private productService: ProductService,
    public router: Router
  ) { }

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.loading = true;
    this.clearMessages();
    this.productService.getAllProducts().subscribe(
      products => {
        this.products = products;
        this.filteredProducts = [...this.products]; // Initialize filtered products
        this.loading = false;
      },
      error => {
        this.loading = false;
        this.errorMessage = error.error?.message || 'Failed to load products.';
      }
    );
  }

  filterProducts(): void {
    if (!this.searchTerm) {
      this.filteredProducts = [...this.products];
    } else {
      const keyword = this.searchTerm.toLowerCase();
      this.filteredProducts = this.products.filter(product => {
        const name = (product.name || '').toLowerCase();
        const category = (product.category || '').toLowerCase();
        return name.includes(keyword) || category.includes(keyword);
      });
    }
  }

  editProduct(productId: number): void {
    // Navigate to edit product page
    this.router.navigate(['/dashboard/edit-product', productId]);
  }

  deleteProduct(productId: number): void {
    if (confirm('Are you sure you want to delete this product?')) {
      this.loading = true;
      this.clearMessages();
      this.productService.deleteProduct(productId).subscribe(
        () => {
          this.loading = false;
          this.successMessage = 'Product deleted successfully.';
          this.loadProducts(); // Reload products after deletion
        },
        error => {
          this.loading = false;
          this.errorMessage = error.error?.message || 'Failed to delete product.';
        }
      );
    }
  }

  clearMessages(): void {
    this.successMessage = '';
    this.errorMessage = '';
  }
}
