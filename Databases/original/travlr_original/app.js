require('dotenv').config();

var createError = require('http-errors');
var express = require('express');
var path = require('path');
var cookieParser = require('cookie-parser');
var logger = require('morgan');
var handlebars = require('hbs');

// Serve favicon for use in Travlr Getaways customer-facing site
const favicon = require('serve-favicon');

handlebars.registerHelper('eq', function (a, b) {
    return a === b;
});

// Wire in our authentication module 
var passport = require('passport'); 
require('./app_api/config/passport'); 

// Routers for each path
var indexRouter = require('./app_server/routes/index');
var usersRouter = require('./app_server/routes/users');
var travelRouter = require('./app_server/routes/travel');
var roomsRouter = require('./app_server/routes/rooms');
var mealsRouter = require('./app_server/routes/meals');
var newsRouter = require('./app_server/routes/news');
var aboutRouter = require('./app_server/routes/about');
var contactRouter = require('./app_server/routes/contact');
var apiRouter = require('./app_api/routes/index');

// Instantiate database
require('./app_api/models/db');

// Start express app
var app = express();

// Favicon
app.use(favicon(path.join(__dirname, 'public', 'favicon.ico')));

// View engine setup
app.set('views', path.join(__dirname, 'app_server', 'views'));
app.set('view engine', 'hbs');

// Partial paths
const partialsPath = path.join(
    __dirname,
    'app_server',
    'views',
    'partials'
);

// Register partials for handlebars
handlebars.registerPartials(partialsPath, function (err) {
    if (err) {
        console.error('Partial registration failed:', err);
        return;
    }
});

app.use(logger('dev'));
app.use(express.json());
app.use(express.urlencoded({ extended: false }));
app.use(cookieParser());
app.use(express.static(path.join(__dirname, 'public')));
app.use('/images', express.static(path.join(__dirname, 'images')));
app.use(passport.initialize()); 

// Enable CORS
app.use('/api', (req, res, next) => {
    res.header('Access-Control-Allow-Origin', 'http://localhost:4200');
    res.header('Access-Control-Allow-Headers', 'Origin, X-Requested-With, Content-Type, Accept, Authorization');
    res.header('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE');
    next();
});

// Routers for different paths
app.use('/', indexRouter);
app.use('/users', usersRouter);
app.use('/travel', travelRouter);
app.use('/rooms', roomsRouter);
app.use('/meals', mealsRouter);
app.use('/news', newsRouter);
app.use('/about', aboutRouter);
app.use('/contact', contactRouter);
app.use('/api', apiRouter);


// catch 404 and forward to error handler
app.use(function(req, res, next) {
    next(createError(404));
});

// Catch unauthorized error and create 401 
app.use((err, req, res, next) => { 
    if (err.name === 'UnauthorizedError') { 
        return res 
            .status(401) 
            .json({"message": err.name + ": " + err.message}); 
    } 
    next(err);
}); 

// Error handler where JSON for /api request and HTML for pages
app.use(function (err, req, res, next) {
    const status = err.status || 500;
    const isDevelopment = req.app.get('env') === 'development';

    // Return JSON if request targets the /api path
    if (req.originalUrl.startsWith('/api')) {
        return res.status(status).json({
            message: err.message || 'Internal Server Error',
            ...(isDevelopment && { stack: err.stack })
        });
    }

    // Set locals and render the HTML error view for website routes
    res.locals.message = err.message;
    res.locals.error = isDevelopment ? err : {};

    res.status(status);
    res.render('error');
});

module.exports = app;