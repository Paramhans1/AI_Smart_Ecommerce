import { Injectable, ErrorHandler } from '@angular/core';

@Injectable()
export class GlobalErrorHandler implements ErrorHandler {
  handleError(error: any): void {
    console.error('Global error:', error);
    
    // Show user-friendly error message
    if (error?.status === 401) {
      alert('Session expired. Please login again.');
    } else if (error?.status === 403) {
      alert('Access denied. You do not have permission to perform this action.');
    } else if (error?.status >= 500) {
      alert('Server error. Please try again later.');
    } else {
      alert('An error occurred. Please try again.');
    }
  }
}