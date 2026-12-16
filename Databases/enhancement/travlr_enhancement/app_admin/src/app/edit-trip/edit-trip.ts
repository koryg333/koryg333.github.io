import { Component, OnInit } from '@angular/core'; 
import { CommonModule } from '@angular/common'; 
import { Router } from '@angular/router'; 
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } 
from "@angular/forms"; 
import { TripData } from '../services/trip-data'; 
import { Trip } from '../models/trip';

// Component responsibler for loading existing trip records, pre-populating
// reactive form with details, and submitting updates to the backend
@Component({ 
  selector: 'app-edit-trip', 
  standalone: true, 
  imports: [CommonModule, ReactiveFormsModule], 
  templateUrl: './edit-trip.html', 
  styleUrl: './edit-trip.css' 
}) 
export class EditTrip implements OnInit {
  public editForm!: FormGroup; 
  trip!: Trip; 
  submitted = false; 
  message : string = '';

  constructor( 
    private formBuilder: FormBuilder, 
    private router: Router, 
    private tripDataService: TripData
  ) {} 

  // Lifecycle hook executed when intializing
  // Validates stored trip code, builds reactive form,
  // and fetches existing trip data to populate fields.
  ngOnInit() : void { 
    // Retrieve stashed trip ID from browser localStorage
    let tripCode = localStorage.getItem("tripCode"); 
    // Alert the user and redirect to home page if no tripCode found
    if (!tripCode) { 
      alert("Something wrong, couldn't find where I stashed tripCode!"); 
      this.router.navigate(['']); 
      return; 
    } 

    // Lifecycle hook running upon component initalization, initialize the reactive form
    console.log('EditTrip::ngOnInit'); 
    console.log('tripcode:' + tripCode);
    this.editForm = this.formBuilder.group({ 
      _id: [], 
      code: [tripCode, Validators.required], 
      name: ['', Validators.required], 
      length: ['', Validators.required], 
      start: ['', Validators.required], 
      resort: ['', Validators.required], 
      perPerson: ['', Validators.required], 
      image: ['', Validators.required], 
      description: ['', Validators.required] 
    }) 

    // Fetch the existing trip details from the API using the retrieved tripCode
    this.tripDataService.getTrip(tripCode) 
      .subscribe({ 
        next: (value: any) => { 
          this.trip = value; 
          // Populate record into the form with the first matching trip record 
          this.editForm.patchValue(value[0]); 
          // Set status message based on whether trip data was returned
          if(!value) 
          { 
            this.message = 'No Trip Retrieved!'; 
          } 
          // Trip retreival feedback
          else { 
            this.message = 'Trip: ' + tripCode + ' retrieved'; 
          } 
          console.log(this.message); 
        }, 
        // Handle HTTP exception or server errors
        error: (error: any) => { 
          console.log('Error: ' + error); 
        } 
      }) 
  }

  // Handles form submission. Validates the form and sends the updated trip
  // data to the API, then navigates back to the home view after success
  public onSubmit() 
  { 
    this.submitted = true; 

    if(this.editForm.valid) 
    { 
      // Update all values changed during edits, if all form validators pass
      this.tripDataService.updateTrip(this.editForm.value) 
        .subscribe({
          next: (value: any) => { 
            console.log(value); \
	    // Redirect to the main page after successful update
            this.router.navigate(['']); 
          }, 
          // Handle HTTP exception or server error during update
          error: (error: any) => { 
            console.log('Error: ' + error); 
          } 
        }) 
    } 
  }

  // get the form short name to access the form fields 
  get f() {
    return this.editForm.controls;
  }
}