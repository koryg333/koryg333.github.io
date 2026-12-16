import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Trip } from '../models/trip';

// Defines structure of aggregated trip analytics data returned by backend
export interface TripAnalytics {
    // Statistics of all available trips
    summary: {
        totalTrips: number;
        avgPrice: number;
        minPrice: number;
        maxPrice: number;
    };
  
    // Breakdown of trip counts and average pricing grouped by resort/destination
    destinationDistribution: {
        resort: string;
        tripCount: number;
        avgPrice: number;
    }[];

    // Monthly departure volume by year and month
    departureTrends: {
        year: number;
        month: number;
        departureCount: number;
    }[];
}

// Service responsible for fetching trip analytics from the backend.
// Provided at the root so an instrance is shared
@Injectable({
    providedIn: 'root'
})
export class AnalyticsData{
    private apiUrl = 'http://localhost:3000/api/analytics';

    constructor(private http: HttpClient) {}

    // Sends a GET request to fetch aggregated trip analytics
    getTripAnalytics(): Observable<TripAnalytics> {
        return this.http.get<TripAnalytics>(this.apiUrl);
    }
}