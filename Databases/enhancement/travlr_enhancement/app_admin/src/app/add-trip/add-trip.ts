import { Component, OnInit } from '@angular/core'; 
import { CommonModule } from '@angular/common'; 
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from "@angular/forms";

import { Router } from "@angular/router"; 
import { TripData } from '../services/trip-data'; 

@Component({ 
  selector: 'app-add-trip', 
  standalone: true, 
  imports: [CommonModule, ReactiveFormsModule], 
  templateUrl: './add-trip.html', 
  styleUrl: './add-trip.css' 
}) 

export class AddTrip implements OnInit {
  // Instance properties to manage form state and validation feedback
  addForm!: FormGroup; 
  submitted = false; 

  // Dependencies (form building, routing, trip data API) via the constructor
  constructor( 
    private formBuilder: FormBuilder, 
    private router: Router, 
    private tripService: TripData
  ) { } 

  // Lifecycle hook running upon component initalization. id_ is left optional because MongoDB auto-generates it
  ngOnInit() { 
    this.addForm = this.formBuilder.group({ 
      _id: [], 
      code: ['', Validators.required], 
      name: ['', Validators.required], 
      length: ['', Validators.required], 
      start: ['', Validators.required], 
      resort: ['', Validators.required], 
      perPerson: ['', Validators.required], 
      image: ['', Validators.required], 
      description: ['', Validators.required], 
    }) 
  } 

  // Validates the form upon submission and sends the payload to the backend API
  public onSubmit() { 
    this.submitted = true; 
    if(this.addForm.valid){ 
      this.tripService.addTrip(this.addForm.value) 
        .subscribe({ 
          // Navigate back to main trip listing on a successful HTTP POST response
          next: (data: any) => { 
            console.log(data); 
            this.router.navigate(['']); 
          }, 
          // Log HTTP exception or server failure
          error: (error: any) => {
            console.log('Error: ' + error); 
          }
        }); 
    } 
  } 

  // Get the form short name to access the form fields 
  get f() {
    return this.addForm.controls; 
  } 
}