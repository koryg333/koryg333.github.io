import { Component, OnInit } from '@angular/core'; 
import { CommonModule } from '@angular/common'; 
import { RouterLink, RouterLinkActive } from '@angular/router'; 
import { Authentication } from '../services/authentication'; 
import { RouterModule } from '@angular/router';

// Navigation bar component displayed across the application
// Manages authentication UI state by delegating session checks
// and logout to the authentication service
@Component({ 
  selector: 'app-navbar', 
  standalone: true, 
  imports: [CommonModule, RouterModule], 
  templateUrl: './navbar.html', 
  styleUrl: './navbar.css', 
}) 
export class NavbarComponent implements OnInit { 
  // Injects Authentication service to track user session state
  constructor( 
    private authenticationService: Authentication 
  ) { } 

  // Lifecycle hook executed when the component initializes
  ngOnInit() { } 
    
  // Checks whether a user is currently authenticated.
  public isLoggedIn(): boolean { 
    return this.authenticationService.isLoggedIn(); 
  } 

  // Logs out the current user by clearing their session/token
  public onLogout(): void { 
    return this.authenticationService.logout(); 
  } 
}