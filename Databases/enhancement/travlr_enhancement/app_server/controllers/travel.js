const tripsEndpoint = 'http://localhost:3000/api/trips'; 
const options = {
    method: 'GET', 
    headers: { 
        'Accept': 'application/json' 
    }
}; 

/* GET travel view */
const travel = async function (req, res, next) {
    try {
	// Make an API request, convert the raw response into usable JavaScript data, and pause
	// the function until everything finishes
        // const trips = JSON.parse(fs.readFileSync(jsonPath, 'utf8'));
        await fetch(tripsEndpoint, options).then((response) => response.json()).then((json) => {
        let message = null;
        if (!(json instanceof Array)) {
            message = "API lookup error";
            json = [];
        } else {
            if (!json.length) {
                message = "No trips exist in the database.";
            }
        }
        res.render('travel', { title: 'Travlr Getaways', trips : json, currentPage: 'travel' });
    });

        
    } catch (error) {
        console.error("Error reading or parsing JSON:", error);
        res.status(500).send("Data file layout error");
    }
};



module.exports = {
    travel
};