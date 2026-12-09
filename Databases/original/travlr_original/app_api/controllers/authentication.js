const mongoose = require('mongoose');
const User = require('../models/user');
const passport = require('passport'); 
const jwt = require('jsonwebtoken');

const register = async(req, res) => {
    // Validate message to insure that all parameters are present
    if (!req.body.name || !req.body.email || !req.body.password) {
        return res
            .status(400)
            .json({"message": "All fields required"});
    }  
    try {
        const user = new User(
            {
                // Normalize input data and initialize the user document
                name: req.body.name.trim(),        
                email: req.body.email.trim().toLowerCase(),      
                password: ''               
            });
            
        user.setPassword(req.body.password) 
        await user.save();

        // Generate and issue authentication token
        const token = user.generateJWT();
        return res
            .status(201)
            .json({ token });
    } catch (err) {
        // Handle MongoDB duplicate key error
        if (err && err.code == 11000) {
            return res
                .status(409)
                .json({"message" : "Email address already registered"});
        }
        console.error("Registration error", err);
        return res
            .status(500)
            .json({"message": "Internal server error during registration"})
    }
};


const login = (req, res, next) => { 
    // Validate message to ensure that email and password are present. 
    if (!req.body.email || !req.body.password) { 
        return res 
            .status(400) 
            .json({"message": "All fields required"}); 
    } 
 
    // Delegate authentication to passport module 
    passport.authenticate('local', (err, user, info) => { 
        if (err) { 
            // Error in authentication process 
            console.error("Login error", err)
            return res 
                .status(500) 
                .json({"message": "Internal server error during authentication"}); 
        } 
        
        if (user) { 
            // Auth succeeded - generate JWT and return to caller 
            const token = user.generateJWT(); 
            return res 
                .status(200) 
                .json({token}); 
        } else { 
            // Auth failed return error 
            return res 
                .status(401) 
                .json({ message: (info && info.message) || "Invalid credentials" });     
        } 
    })(req, res, next); 
};

module.exports = {
    register,
    login
};