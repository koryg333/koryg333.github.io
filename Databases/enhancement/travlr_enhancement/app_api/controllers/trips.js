const mongoose = require('mongoose');
const Trip = require('../models/travlr'); // Register model
const Model = mongoose.model('trips');
const sharp = require('sharp');
const path = require('path');
const fs = require('fs');

// Ensure that necessary images stay within the resolution
const processTripImage = async (imagePath) => {
    const absolutePath = path.resolve(imagePath);

    await sharp(absolutePath)
        .resize(398, 287, { fit: 'fill' })
        .toFile(absolutePath + '.processed');

    await fs.promises.rename(
        absolutePath + '.processed',
        absolutePath
    );
};

// POST: /trips - Add a new trip
// Regardless of outcome, response must have HTML status code
// and JSON message to requesting client
const tripsAddTrips = async(req, res) => {
    try {
        if (req.body.image) {
            await processTripImage(
                path.join(__dirname, '../../public/images', req.body.image)
            );
        }

        const newTrip = new Model({
            code: req.body.code,
            name: req.body.name,
            length: req.body.length,
            start: req.body.start,
            resort: req.body.resort,
            perPerson: req.body.perPerson,
            image: req.body.image,
            description: req.body.description
        });

        const q = await newTrip.save();

        return res.status(201).json(q);
    } catch (err) {
        return res.status(400).json(err);
    }
};

// PUT: /trips/:tripCode - Adds a new Trip 
// Regardless of outcome, response must include HTML status code
// and JSON message to the requesting client 
const tripsUpdateTrip = async(req, res) => { 
    console.log(req.params); 
    console.log(req.body); 
    try {
        if (req.body.image) {
            await processTripImage(
                path.join(__dirname, '../../public/images', req.body.image)
            );
        }

        const q = await Model 
            .findOneAndUpdate( 
                { 'code' : req.params.tripCode }, 
                { 
                    code: req.body.code, 
                    name: req.body.name, 
                    length: req.body.length, 
                    start: req.body.start, 
                    resort: req.body.resort, 
                    perPerson: req.body.perPerson, 
                    image: req.body.image, 
                    description: req.body.description 
                }, 
                { new: true } 
            ) 
            .exec(); 
         
        if (!q) 
        { // Database returned no data 
            return res 
                .status(404) 
                .json({message: "Trip not found with code " + req.params.tripCode});
        } else { // Return resulting updated trip 
            return res 
                .status(200) 
                .json(q); 
        }     
                
        // Uncomment the following line to show results of 
        //operation on the console
        // console.log(q); 
    } catch (err) {
        return res
            .status(500)
            .json(err);
    }
};

// GET: /trips - list all the trips
// Response must include HTML status regardless of outcome
// and JSON message to requesting client
const tripsList = async (req, res) => {
    try {
        const q = await Model.find({}).exec();
        
        if (!q || q.length === 0) {
            return res.status(404).json({ "message": "No trips found in the database" });
        }
        return res.status(200).json(q);
    } catch (err) {
        return res.status(500).json({ "message": "Internal Server Error", "error": err.message })
    }
};

// GET: /trips/:tripCode - list single the trips
// Response must include HTML status regardless of outcome
// and JSON message to requesting client
const tripsFindByCode = async (req, res) => {
    try {
        const q = await Model.find({'code' : req.params.tripCode}).exec();
        
        if (!q) {
            return res.status(404).json({ "message": `Trip code ${req.params.tripCode} not found` })
        }

        return res.status(200).json(q);
    } catch (err) {
        return res.status(500).json({ "message": "Internal Server Error", "error": err.message })
    }
};

module.exports = {
    tripsList,
    tripsFindByCode,
    tripsAddTrips,
    tripsUpdateTrip
};