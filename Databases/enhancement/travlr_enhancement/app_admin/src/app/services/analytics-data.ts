import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Trip } from '../models/trip';

export interface TripAnalytics {
    summary: {
        totalTrips: number;
        avgPrice: number;
        minPrice: number;
        maxPrice: number;
    };

    destinationDistribution: {
        resort: string;
        tripCount: number;
        avgPrice: number;
    }[];

    departureTrends: {
        year: number;
        month: number;
        departureCount: number;
    }[];
}

@Injectable({
    providedIn: 'root'
})
export class AnalyticsData{
    private apiUrl = 'http://localhost:3000/api/analytics';

    constructor(private http: HttpClient) {}

    getTripAnalytics(): Observable<TripAnalytics> {
        return this.http.get<TripAnalytics>(this.apiUrl);
    }
}