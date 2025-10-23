import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class ConfirmationService {
  
  confirm(message: string): boolean {
    return confirm(message);
  }

  confirmDelete(itemName: string = 'item'): boolean {
    return confirm(`Are you sure you want to delete this ${itemName}? This action cannot be undone.`);
  }

  confirmAction(action: string): boolean {
    return confirm(`Are you sure you want to ${action}?`);
  }
}