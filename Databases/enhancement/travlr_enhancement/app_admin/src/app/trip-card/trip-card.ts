import { Component, OnInit, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { Trip } from '../models/trip';
import { CurrencyPipe } from '@angular/common';
import { Authentication } from '../services/authentication';

@Component({
  imports: [CurrencyPipe],
  selector: 'app-trip-card',
  styleUrl: './trip-card.css',
  templateUrl: './trip-card.html',
})

export class TripCard {
  @Input('trip') trip: any;

  constructor(private router: Router, private authenticationService: Authentication) {
    console.log('TripCard constructor');
  }

  ngOnInit(): void {
    console.log('TripCard ngOnInit:', this.trip);
  }

  // Remove item using its trip code, set the item using its trip code
  // navigate to edit screen when user presses edit button
  public editTrip(trip: Trip) {
    localStorage.removeItem('tripCode');
    localStorage.setItem('tripCode', trip.code);
    this.router.navigate(['edit-trip']);
  }

  public isLoggedIn() 
  { 
    return this.authenticationService.isLoggedIn(); 
  }
}