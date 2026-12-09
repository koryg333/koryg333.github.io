import { InjectionToken } from '@angular/core'; 

// Injection token used to access the browser's local storage object
export const BROWSER_STORAGE = new 
    InjectionToken<Storage>('Browser Storage', { 
    providedIn: 'root', 
    factory: () => localStorage 
}); 

export class Storage { 
} 