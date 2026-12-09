const mongoose = require('mongoose');
// Register trip schema prior to retrieving Mongoose model
require('../models/travlr');
const Trip = mongoose.model('trips');

/**
 *  Runs a MongoDB aggregation pipeline to generate summary statistics, 
 *  destination breakdowns, and monthly departure trends without changing data
 */
const generateTripStatistics = async () => {
    const pipeline = [
        // Stage 1: Filter incomplete or null trip records
        {
            $match: {
                code : { $exists: true, $nin: [null, ''] },
                length : { $exists: true, $nin: [null, ''] },
                perPerson : { $exists: true, $nin: [null, ''] },
                resort : { $exists: true, $nin: [null, ''] },
                name : { $exists: true, $nin: [null, ''] },
                start : { $exists: true, $nin: [null, ''] }
            }
        },


        // Stage 2: Convert price strings into decimals and obtain date components
        {
            $addFields: {
                numericPrice: {
                    $convert: {
                        input: {
                            // Remove currency symbols and commas so price strings convert to decimals
                            $replaceAll: {
                                input: {
                                    $replaceAll: {
                                        input: { $toString: '$perPerson' },
                                        find: { $literal: '$'}, // Treat dollar sign as literal character, not field reference
                                        replacement: ''
                                    }
                                },
                                find: ',',
                                replacement: ''
                            }
                        },
                        to: 'decimal',
                        // Prevent invalid price value from causing aggregation to fail
                        onError: null,
                        onNull: null
                    }
                },
                parsedStartDate: {
                    $convert: {
                        input: '$start',
                        to: 'date',
                        onError: null,
                        onNull: null
                    }
                }
            }
        },

        // Stage 3: Extract departure year and month
        {
            $addFields: {
                departureYear: {
                    $cond: [
                        { $ne: ['$parsedStartDate', null] },
                        { $year: '$parsedStartDate' },
                        null
                    ]
                },
                departureMonth: {
                    $cond: [
                        { $ne: ['$parsedStartDate', null] },
                        { $month: '$parsedStartDate' },
                        null
                    ]
                }
            }
        },

        // Stage 4: Execute parallel aggregations using $facet
        {
            // Calculate summary, destination distribution, and departure trends from the dataset
            $facet: {
                overallSummary: [
                    {
                        $group: {
                            _id: null,
                            totalTrips: { $sum: 1},
                            avgPrice: { $avg: '$numericPrice'},
                            minPrice: { $min: '$numericPrice'},
                            maxPrice: { $max: '$numericPrice'}
                        }
                    }
                ], destinationDistribution: [
                    {
                        $group: {
                            _id: '$resort',
                            tripCount: { $sum: 1},
                            avgPrice: { $avg: '$numericPrice'}
                        }
                    },
                    { $sort: { tripCount: -1, _id: 1} }
                ],
                departureTrends: [
                    {
                        // Exclude records with dates that cannot be converted before grouping by year and month
                        $match: {
                            departureYear: { $ne: null},
                            departureMonth: { $ne: null}
                        }
                    },
                    {
                        $group: {
                            _id: {
                                year: '$departureYear',
                                month: '$departureMonth'
                            },
                            departureCount: { $sum: 1}
                        }
                    },
                    { $sort: { '_id.year': 1, '_id.month': 1}}
                ]
            }
        },

        // Stage 5: Format output, round currency average, and remove _id metadata
        {
            $project: {
                _id: 0,
                summary: {
                    // Extract overall summary from facet result and format for API response
                    $let: {
                        vars: { stats: { $arrayElemAt: ['$overallSummary', 0] } },
                        in: {
                            totalTrips: { $ifNull: ['$$stats.totalTrips', 0] },
                            avgPrice: { $round: [{ $toDouble: { $ifNull: ['$$stats.avgPrice', 0] } }, 2] },
                            minPrice: { $round: [{ $toDouble: { $ifNull: ['$$stats.minPrice', 0] } }, 2] },
                            maxPrice: { $round: [{ $toDouble: { $ifNull: ['$$stats.maxPrice', 0] } }, 2] }
                        }
                    }
                },
                destinationDistribution: {
                    $map: {
                        input: '$destinationDistribution',
                        as: 'dest',
                        in: {
                            resort: '$$dest._id',
                            tripCount: '$$dest.tripCount',
                            avgPrice: { $round: [{ $toDouble: { $ifNull: ['$$dest.avgPrice', 0] } }, 2] }
                        }
                    }
                },
                departureTrends: {
                    $map: {
                        input: '$departureTrends',
                        as: 'trend',
                        in: {
                            year: '$$trend._id.year',
                            month: '$$trend._id.month',
                            departureCount: '$$trend.departureCount'
                        }
                    }
                }
            }
        }
    ];

    // Execute the aggregation as a read-only, non-mutating reporting operation    
    const results = await Trip.aggregate(pipeline).exec();
    const analytics = results[0];

    // Return null if no valid trip documents matched Stage 1
    if (!analytics || analytics.summary.totalTrips === 0) {
        return null;
    } 

    return analytics;
};

module.exports = {
    generateTripStatistics
};