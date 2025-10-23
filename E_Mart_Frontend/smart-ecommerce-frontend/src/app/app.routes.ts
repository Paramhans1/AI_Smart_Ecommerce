import { Routes } from '@angular/router';
import { LoginComponent } from './components/auth/login/login.component';
import { RegisterComponent } from './components/auth/register/register.component';
import { AuthGuard } from './guards/auth.guard';
import { RoleGuard } from './guards/role.guard';

export const routes: Routes = [
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: 'home', loadComponent: () => import('./components/landing/landing.component').then(m => m.LandingComponent) },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  
  // Admin routes
  { 
    path: 'admin', 
    loadComponent: () => import('./components/admin/dashboard/dashboard.component').then(m => m.DashboardComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'ADMIN' }
  },
  { 
    path: 'admin/products', 
    loadComponent: () => import('./components/admin/products/products.component').then(m => m.AdminProductsComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'ADMIN' }
  },
  { 
    path: 'admin/support-agents', 
    loadComponent: () => import('./components/admin/support-agents/support-agents.component').then(m => m.SupportAgentsComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'ADMIN' }
  },
  { 
    path: 'admin/analytics', 
    loadComponent: () => import('./components/admin/analytics/analytics.component').then(m => m.AdminAnalyticsComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'ADMIN' }
  },
  { 
    path: 'admin/chatbot', 
    loadComponent: () => import('./components/admin/chatbot/chatbot.component').then(m => m.ChatbotComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'ADMIN' }
  },
  { 
    path: 'admin/bot-manager', 
    loadComponent: () => import('./components/admin/bot-manager/bot-manager.component').then(m => m.BotManagerComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'ADMIN' }
  },
  
  // Customer routes
  { 
    path: 'customer', 
    loadComponent: () => import('./components/customer/dashboard/dashboard.component').then(m => m.CustomerDashboardComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'CUSTOMER' }
  },
  { 
    path: 'customer/products', 
    loadComponent: () => import('./components/customer/products/products.component').then(m => m.CustomerProductsComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'CUSTOMER' }
  },
  { 
    path: 'customer/cart', 
    loadComponent: () => import('./components/customer/cart/cart.component').then(m => m.CartComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'CUSTOMER' }
  },
  { 
    path: 'customer/orders', 
    loadComponent: () => import('./components/customer/orders/orders.component').then(m => m.OrdersComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'CUSTOMER' }
  },
  { 
    path: 'customer/tickets', 
    loadComponent: () => import('./components/customer/tickets/tickets.component').then(m => m.TicketsComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'CUSTOMER' }
  },
  { 
    path: 'customer/chatbot', 
    loadComponent: () => import('./components/customer/chatbot/chatbot.component').then(m => m.CustomerChatbotComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'CUSTOMER' }
  },
  
  // Support routes
  { 
    path: 'support', 
    loadComponent: () => import('./components/support/dashboard/dashboard.component').then(m => m.SupportDashboardComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'SUPPORT_AGENT' }
  },
  { 
    path: 'support/tickets', 
    loadComponent: () => import('./components/support/tickets/tickets.component').then(m => m.SupportTicketsComponent),
    canActivate: [AuthGuard, RoleGuard],
    data: { expectedRole: 'SUPPORT_AGENT' }
  },
  
  { path: '**', redirectTo: '/login' }
];
