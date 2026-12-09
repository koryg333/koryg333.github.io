import { Component, OnInit, ChangeDetectorRef } from "@angular/core";
import { CommonModule } from "@angular/common";
import { AnalyticsData, TripAnalytics } from "../services/analytics-data";

@Component({
    selector: 'app-analytics',
    standalone: true,
    imports: [CommonModule],
    templateUrl: './analytics.html',
    styleUrl: './analytics.css'
})
export class Analytics implements OnInit {

    analytics: TripAnalytics | null = null;
    loading = true;
    errorMessage = '';

    constructor(private analyticsData: AnalyticsData, private cdr: ChangeDetectorRef) {}

    ngOnInit(): void {
        this.loadAnalytics();
    }

    loadAnalytics(): void {
        this.loading = true;
        this.errorMessage = '';

        // Explictly mark component for checking after asynchronous HTTP response updates state
        this.analyticsData.getTripAnalytics().subscribe({
            next: (data) => {
                this.analytics = data;
                this.loading = false;
                this.cdr.markForCheck();

            },
            error: (error) => {
                this.errorMessage =
                error.error?.message || 'Unable to load trip analytics';
                this.loading = false;
                this.cdr.markForCheck();
            }
        });
    }

    // JS Date months are zero-based, while API works with months numbered 1 through 12
    getMonthName(month: number): string {
        return new Date(2000, month - 1).toLocaleString('en-US', {
            month: 'long'
        });
    }
}