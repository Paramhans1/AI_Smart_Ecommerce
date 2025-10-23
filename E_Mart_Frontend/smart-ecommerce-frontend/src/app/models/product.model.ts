export interface Product {
  id?: number;
  name: string;
  description: string;
  price: number;
  stock: number;
  category: string;
  createdAt?: string;
}

export interface CartItem {
  id?: number;
  product: Product;
  quantity: number;
}

export interface AddToCartRequest {
  productId: number;
  quantity: number;
}