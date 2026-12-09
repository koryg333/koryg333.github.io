import { Injectable, Provider } from '@angular/core'; 
import { HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http'; 
import { HttpInterceptor, HTTP_INTERCEPTORS } from '@angular/common/http'; 
import { Observable } from 'rxjs'; 
import { Authentication } from '../services/authentication';

@Injectable() 
export class JwtInterceptor implements HttpInterceptor {
  constructor( 
    private authenticationService: Authentication 
  ) {}
  
  // Intercepts outgoing HTTP requests made using HttpClient
  intercept(request: HttpRequest<any>, next: HttpHandler):  
  Observable<HttpEvent<any>> { 
    var isAuthAPI: boolean; 

    // Gets the path of the url and cleans it up
    const urlPath = request.url.split('?')[0];

    // Check if the request is targeting the public auth endpoints
    if (request.url.endsWith('/login') ||  
      request.url.endsWith('/register') || 
      urlPath == 'login' || urlPath === 'register') { 
      isAuthAPI = true; 
    } 
    else { 
      isAuthAPI = false; 
    } 

    // If user is logged in but the request is not an auth API call
    if (this.authenticationService.isLoggedIn() && !isAuthAPI) { 
      let token = this.authenticationService.getToken(); 
      // console.log(token); 

      // If token exists, clone the request and add the Authorization header
      if (token) {
        const authReq = request.clone({
          setHeaders: {
            Authorization: `Bearer ${token}`
          }
        }); 
        // Pass this modified request to the next handler
        return next.handle(authReq); 
      }
    } 

    // Send the original request unmodified if not logged in or using auth API
    return next.handle(request); 
  } 
}

export const authInterceptProvider: Provider = { 
  provide: HTTP_INTERCEPTORS,  
  useClass: JwtInterceptor, 
  multi: true 
};