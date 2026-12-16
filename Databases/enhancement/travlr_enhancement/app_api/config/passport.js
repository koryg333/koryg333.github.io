const passport = require("passport");
const LocalStrategy = require("passport-local").Strategy;
const mongoose = require("mongoose");
require("../models/user");
const User = mongoose.model("users");

passport.use(
  new LocalStrategy(
    {
      usernameField: "email",
    },

    async (username, password, done) => {
      try {
        // Trim email and find their email in the database
        const normalizedEmail = username.trim().toLowerCase();
        const q = await User.findOne({ email: normalizedEmail }).exec();

        // Input validation for incorrect username/password
        if (!q) {
          return done(null, false, {
            message: "Incorrect username.",
          });
        }
        if (!q.validPassword(password)) {
          return done(null, false, {
            message: "Incorrect password."
          });
        }

        // For successful authentication 
        return done(null, q);
      } catch (err) {
        return done(err);
      }
    }
  )
);