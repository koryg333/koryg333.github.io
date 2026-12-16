import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TripCard } from '../trip-card/trip-card';
import { TripData } from '../services/trip-data'; 
import { Trip } from '../models/trip'; 
import { Router } from '@angular/router';
import { Authentication } from '../services/authentication'; 

@Component({
  imports: [CommonModule, TripCard],
  selector: 'app-trip-listing',
  styleUrl: './trip-listing.css',
  templateUrl: './trip-listing.html',
  providers: [TripData] 
})

export class TripListing implements OnInit {
  trips!: Trip[]; 
  message: string = '';

  constructor(
    private tripData: TripData, 
    private authenticationService: Authentication,
    private router: Router, 
    private cd: ChangeDetectorRef 
  ) {
    console.log('trip-listing constructor'); 
  } 

  // Navigate to add trip screen
  public addTrip(): void {
    this.router.navigate(['add-trip']);
  }

  // Get all of the trips, show count of trips, and log any errors
  private getStuff(): void { 
    this.tripData.getTrips() 
      .subscribe({
        next: (value: any) => { 
          this.trips = value;
          this.cd.markForCheck(); 

          // Check if the returned array contains any records
          if (value.length > 0) 
          { 
            this.message = 'There are ' + value.length + ' trips available.';
          } 
          else { 
            this.message = 'There were no trips retrieved from the database';
          } 
          console.log(this.message); 
        }, 
        error: (error: any) => { 
          console.log('Error: ' + error); 
        } 
      }) 
  }  
  
  ngOnInit(): void { 
    console.log('ngOnInit'); 
    this.getStuff(); 
  } 

  public isLoggedIn() 
  { 
    return this.authenticationService.isLoggedIn(); 
  }
}