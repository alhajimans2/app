import { Component, OnInit } from '@angular/core';
import { ProductDTO } from '../dto/ProductDTO';
import { ProductService } from '../services/product.service';

@Component({
  selector: 'app-products',
  templateUrl: './products.component.html',
  styleUrls: ['./products.component.scss']
})
export class ProductsComponent implements OnInit {
  products: ProductDTO[] = [];
  filteredProducts: ProductDTO[] = [];
  categories: string[] = ['All'];
  searchKeyword = '';
  selectedCategory = 'All';
  sortBy: 'newest' | 'priceLow' | 'priceHigh' | 'rating' = 'newest';
  priceRange = { min: 0, max: 0 };
  priceBounds = { min: 0, max: 0 };
  availableOnly = false;
  selectedLocation = '';
  loading = false;
  errorMessage = '';

  constructor(private productService: ProductService) {}

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.loading = true;
    this.errorMessage = '';
    this.productService.getAllProducts().subscribe({
      next: (products) => {
        this.products = products ?? [];
        this.filteredProducts = [...this.products];
        this.extractCategories();
        this.setPriceBounds();
        this.applyFilters();
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to load products.';
        this.loading = false;
      }
    });
  }

  extractCategories(): void {
    const allCategories = this.products
      .map(p => p.category)
      .filter((category): category is string => !!category);
    this.categories = ['All', ...Array.from(new Set(allCategories))];
  }

  setPriceBounds(): void {
    if (!this.products.length) {
      this.priceBounds = { min: 0, max: 0 };
      this.priceRange = { min: 0, max: 0 };
      return;
    }
    const prices = this.products.map(p => p.price ?? 0);
    const min = Math.min(...prices);
    const max = Math.max(...prices);
    this.priceBounds = { min, max };
    this.priceRange = { min, max };
  }

  applyFilters(): void {
    let tempProducts = [...this.products];

    if (this.selectedCategory !== 'All') {
      tempProducts = tempProducts.filter(
        product => (product.category || '').toLowerCase() === this.selectedCategory.toLowerCase()
      );
    }

    if (this.searchKeyword) {
      const keyword = this.searchKeyword.toLowerCase();
      tempProducts = tempProducts.filter(product =>
        (product.name || '').toLowerCase().includes(keyword) ||
        (product.description || '').toLowerCase().includes(keyword)
      );
    }

    tempProducts = tempProducts.filter(product => {
      const price = product.price ?? 0;
      const max = this.priceRange.max || this.priceBounds.max || Number.MAX_SAFE_INTEGER;
      return price >= this.priceRange.min && price <= max;
    });

    if (this.availableOnly) {
      tempProducts = tempProducts.filter(product => product.available);
    }

    if (this.selectedLocation) {
      const location = this.selectedLocation.toLowerCase();
      tempProducts = tempProducts.filter(product =>
        (product.farmer?.location || '').toLowerCase().includes(location)
      );
    }

    this.filteredProducts = tempProducts;
    this.sortProducts();
  }

  filterByCategory(): void {
    this.applyFilters();
  }

  onSearch(): void {
    this.applyFilters();
  }

  sortProducts(): void {
    this.filteredProducts.sort((a, b) => {
      switch (this.sortBy) {
        case 'priceLow':
          return (a.price ?? 0) - (b.price ?? 0);
        case 'priceHigh':
          return (b.price ?? 0) - (a.price ?? 0);
        case 'rating':
          return (b.rating ?? 0) - (a.rating ?? 0);
        default:
          const dateA = new Date(a.createdAt ?? '').getTime();
          const dateB = new Date(b.createdAt ?? '').getTime();
          return dateB - dateA;
      }
    });
  }

  clearFilters(): void {
    this.searchKeyword = '';
    this.selectedCategory = 'All';
    this.sortBy = 'newest';
    this.priceRange = { ...this.priceBounds };
    this.availableOnly = false;
    this.selectedLocation = '';
    this.applyFilters();
  }

  viewProductDetails(id: number): void {
    // TODO: Implement navigation to product details page
  }

  addToCart(product: ProductDTO): void {
    // TODO: Implement add to cart functionality
  }

  contactFarmer(farmerId?: number): void {
    // TODO: Implement contact farmer functionality
  }
}
