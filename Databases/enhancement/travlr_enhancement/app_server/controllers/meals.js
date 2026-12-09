/* GET Meals */
const meals = (req, res) => {
    res.render('meals', { title: "Travlr Getaways", currentPage: 'meals'});
};

module.exports = {
    meals
}