import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { ProductService } from '../../../services/product.service';
import { ConfirmationService } from '../../../services/confirmation.service';
import { AuthService } from '../../../services/auth.service';
import { Product } from '../../../models/product.model';

@Component({
  selector: 'app-admin-products',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './products.component.html',
  styleUrl: './products.component.css'
})
export class AdminProductsComponent implements OnInit {
  products: Product[] = [];
  loading = false;
  saving = false;
  showForm = false;
  editingProduct: Product | null = null;
  productForm: Product = { name: '', description: '', price: 0, stock: 0, category: '' };

  constructor(
    private productService: ProductService,
    private confirmationService: ConfirmationService,
    private authService: AuthService,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    // Debug: Check current user
    console.log('Current user:', this.authService.currentUserValue);
    console.log('JWT token:', this.authService.getToken());
    
    // Test simple admin endpoint first
    this.productService.testAdminEndpoint().subscribe({
      next: (response) => console.log('Admin test endpoint:', response),
      error: (error) => console.error('Admin test error:', error)
    });
    
    // Debug: Check backend user role
    this.productService.debugCurrentUser().subscribe({
      next: (user) => console.log('Backend current user:', user),
      error: (error) => console.error('Debug current user error:', error)
    });
    
    // Debug: Check all users
    this.productService.debugAllUsers().subscribe({
      next: (users) => console.log('All users:', users),
      error: (error) => console.error('Debug all users error:', error)
    });
    
    this.loadProducts();
  }

  loadProducts(): void {
    this.loading = true;
    this.productService.getAdminProducts().subscribe({
      next: (products) => {
        this.products = products;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading products:', error);
        this.loading = false;
      }
    });
  }

  showAddForm(): void {
    this.productForm = { name: '', description: '', price: 0, stock: 0, category: '' };
    this.editingProduct = null;
    this.showForm = true;
  }

  editProduct(product: Product): void {
    this.productForm = { ...product };
    this.editingProduct = product;
    this.showForm = true;
  }

  saveProduct(): void {
    console.log('Saving product:', this.productForm);
    
    // Validate form
    if (!this.productForm.name || !this.productForm.price || this.productForm.stock < 0) {
      alert('Please fill in all required fields (Name, Price, Stock)');
      return;
    }
    
    this.saving = true;
    
    if (this.editingProduct) {
      this.productService.updateProduct(this.editingProduct.id!, this.productForm).subscribe({
        next: (response) => {
          console.log('Product updated successfully:', response);
          this.loadProducts();
          this.showForm = false;
          this.saving = false;
        },
        error: (error) => {
          console.error('Error updating product:', error);
          alert('Error updating product: ' + (error.error?.message || error.message));
          this.saving = false;
        }
      });
    } else {
      this.productService.createProduct(this.productForm).subscribe({
        next: (response) => {
          console.log('Product created successfully:', response);
          this.loadProducts();
          this.showForm = false;
          this.saving = false;
        },
        error: (error) => {
          console.error('Error creating product:', error);
          alert('Error creating product: ' + (error.error?.message || error.message));
          this.saving = false;
        }
      });
    }
  }

  deleteProduct(id: number): void {
    if (this.confirmationService.confirmDelete('product')) {
      this.productService.deleteProduct(id).subscribe({
        next: () => this.loadProducts(),
        error: (error) => console.error('Error deleting product:', error)
      });
    }
  }
}