import { Component, OnInit } from '@angular/core'; 
import { CommonModule } from '@angular/common'; 
import { FormsModule } from "@angular/forms"; 
import { Router } from '@angular/router'; 
import { Authentication } from '../services/authentication'; 
import { User } from '../models/user';

@Component({
  imports: [CommonModule, FormsModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})

export class Login implements OnInit {
  constructor( 
    private router: Router, 
    private authenticationService: Authentication 
  ) { } 

  ngOnInit(): void { 
  }

  public formError: string = ''; 
  submitted = false;
   
  credentials = { 
    name: '', 
    email: '',
    password: '' 
  }

  public onLoginSubmit(): void { 
    this.formError = ''; 
    // Input validation
    if (!this.credentials.email || !this.credentials.password) { 
      this.formError = 'All fields are required, please try again'; 
      return;
    } 
    // Log in if credentials are correct
    this.doLogin(); 
  }

  // Format input strings to eliminate surrounding white spaces and force lowercase emails
  private doLogin(): void { 
    let newUser = { 
      name: this.credentials.name.trim(), 
      email: this.credentials.email.trim().toLowerCase()
    } as User; 

    // console.log('LoginComponent::doLogin'); 
    // console.log(this.credentials);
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