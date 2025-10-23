export interface Order {
  id?: number;
  user?: any;
  totalAmount: number;
  status: 'PENDING' | 'CONFIRMED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';
  createdAt?: string;
  orderItems?: OrderItem[];
}

export interface OrderItem {
  id?: number;
  product: any;
  quantity: number;
  price: number;
}