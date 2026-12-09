/* GET Rooms */
const rooms = (req, res) => {
    res.render('rooms', { title: "Travlr Getaways", currentPage: 'rooms'});
};

module.exports = {
    rooms
}