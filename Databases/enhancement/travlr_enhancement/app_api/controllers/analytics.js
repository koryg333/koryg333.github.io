const { generateTripStatistics } = require('../services/trip_analytics');

// Returns aggregated trip statistics for admin dashboard
const getTripAnalytics = async (req, res) => {
    try {
        const analytics = await generateTripStatistics();

        // Return 404 when no usable trip records available for reporting
        if (!analytics) {
            return res.status(404).json({
                    message: 'No valid trip data available for analytics'
                });
            }
        
        return res.status(200).json(analytics);
    } catch (error) {
        console.error('Error generating trip analytics:', error);

        // Log underlying error server-side while returning a not descriptive message to client.
        // Avoids Improper Error Handling (CWE-209) vulnerability, which occurs when an application
	// leaks sensitive internal details in an error message
        return res.status(500).json({
            message: 'Unable to generate trip analytics'
        });
    }
};

module.exports = {
    getTripAnalytics
};