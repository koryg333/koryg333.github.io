import { Component, OnInit } from '@angular/core'; 
import { CommonModule } from '@angular/common'; 
import { FormsModule } from "@angular/forms"; 
import { Router } from '@angular/router'; 
import { Authentication } from '../services/authentication'; 
import { User } from '../models/user';

// Component responsible for user login. Collects credentials
// via a form, validates inputs, authenticates through the service,
// and redirects on success
@Component({
  imports: [CommonModule, FormsModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})

export class Login implements OnInit {
  // Injects required Angular and application services
  constructor( 
    private router: Router, 
    private authenticationService: Authentication 
  ) { } 

  // Lifecycle hook
  ngOnInit(): void { 
  }

  public formError: string = ''; 
  submitted = false;
   
  credentials = { 
    name: '', 
    email: '',
    password: '' 
  }

  // Handles login form submission. Clears previous errors, validates
  // required fields are present, and triggers the authentication process
  public onLoginSubmit(): void { 
    this.formError = ''; 
    // Input validation to ensure email and password are provided
    if (!this.credentials.email || !this.credentials.password) { 
      this.formError = 'All fields are required, please try again'; 
      return;
    } 
    // Log in if credentials are correct
    this.doLogin(); 
  }

  // Format input strings to eliminate surrounding white spaces and force lowercase emails, invokes
  // authentication service, and navigates to home once session is confirmed
  private doLogin(): void { 
    // Sanitize inputs by trimming whitespace and normalizing email
    let newUser = { 
      name: this.credentials.name.trim(), 
      email: this.credentials.email.trim().toLowerCase()
    } as User; 

    // Check if session/token was established
    this.authenticationService.login(newUser, 
      this.credentials.password); 

    // Token or session is registered synchronously
    if (this.authenticationService.isLoggedIn()) { 
      // console.log('Router::Direct'); 
      this.router.navigate(['']); 
    } else { 
      var timer = setTimeout(() => { 
        if (this.authenticationService.isLoggedIn()) { 
          // console.log('Router::Pause'); 
          this.router.navigate(['']); 
        } else {
          // Validation failure if session verification fails after the timeout period
          this.formError = 'Invalid email or password. Please try again.';
        } 
      }, 3000);
    }
  }
}