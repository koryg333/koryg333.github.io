const jwt = require('jsonwebtoken'); // Enable JSON Web Tokens 
const express = require("express");
const router = express.Router();
const multer = require('multer');

const storage = multer.memoryStorage();
const upload = multer({ 
    storage: storage,
    limits: { fileSize: 10 * 1024 * 1024 }
});

// Import controllers that we will route
const ctrlAnalytics = require('../controllers/analytics');
const tripsController = require("../controllers/trips");
const authController = require("../controllers/authentication")

// Method to authenticate our JWT 
function authenticateJWT(req, res, next) { 
    // console.log('In Middleware'); 

    const secret = process.env.JWT_SECRET;
    if (!secret) {
        console.error('Error: JWT_SECRET not set');
        return res.status(500).json({ message: 'Server config error'});
    }

    const authHeader = req.headers['authorization']; 
    // console.log('Auth Header: ' + authHeader); 
 
    if(!authHeader) 
    { 
        console.log('Auth Header Required but NOT PRESENT!'); 
        return res.sendStatus(401); 
    } 
   
    // Validate exact bearer token format
    const parts = authHeader.trim().split(/\s+/);
    if (parts.length !== 2 || parts[0].toLowerCase() !== 'bearer' || !parts[1]){
        console.log('Malformed auth header format');
        return res.status(401).json({ message: 'Authorization header format must be a bearer token'})
    }

    const token = parts[1];

    // Verify token and call next() within the success path
    jwt.verify(token, secret, (err, decoded) => {
        if (err) {
            const isExpired = err.name === 'TokenExpiredError';
            return res.status(401).json({
                message: isExpired ? 'Token has expired.' : 'Token validation error'
            });
        }
        
        req.auth = decoded;
        return next();
    });
}

router.route("/register").post(authController.register);
router.route("/login").post(authController.login);

// Define route for trips endpoint
router.route("/trips").get(tripsController.tripsList).post(authenticateJWT, upload.single('image'), tripsController.tripsAddTrips); // GET method returns trip list, and POST adds a trip

// GET Method tripsFindByCode - requires parameter
router.route('/trips/:tripCode').get(tripsController.tripsFindByCode).put(authenticateJWT, upload.single('image'), tripsController.tripsUpdateTrip);

// GET Method getTripAnalytics for trip analytics endpoint
router.get('/analytics', authenticateJWT, ctrlAnalytics.getTripAnalytics);

module.exports = router;