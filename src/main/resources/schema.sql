PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
                                     username  TEXT PRIMARY KEY,
                                     password  TEXT NOT NULL,
                                     salt      TEXT NOT NULL,
                                     user_type INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS food_trucks (
                                           name      TEXT PRIMARY KEY,
                                           owner     TEXT NOT NULL,
                                           latitude  REAL NOT NULL,
                                           longitude REAL NOT NULL,
                                           FOREIGN KEY (owner) REFERENCES users(username) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS cuisines (
                                        truck_name   TEXT NOT NULL,
                                        cuisine_type TEXT NOT NULL,
                                        FOREIGN KEY (truck_name) REFERENCES food_trucks(name) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS menu_items (
                                          truck_name  TEXT NOT NULL,
                                          name        TEXT NOT NULL,
                                          description TEXT,
                                          price       INTEGER NOT NULL,
                                          FOREIGN KEY (truck_name) REFERENCES food_trucks(name) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reviews (
                                       id               INTEGER PRIMARY KEY,
                                       in_app_author    TEXT,
                                       out_app_author   TEXT,
                                       text_review      TEXT,
                                       associated_truck TEXT NOT NULL,
                                       outside_review   INTEGER NOT NULL DEFAULT 0,
                                       time_posted      INTEGER NOT NULL,
                                       FOREIGN KEY (in_app_author) REFERENCES users(username) ON DELETE CASCADE,
                                       FOREIGN KEY (associated_truck) REFERENCES food_trucks(name) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS ratings (
                                       review_id INTEGER NOT NULL,
                                       rating    INTEGER NOT NULL,
                                       category  TEXT NOT NULL,
                                       FOREIGN KEY (review_id) REFERENCES reviews(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS replies (
                                       review_id   INTEGER NOT NULL,
                                       response    TEXT NOT NULL,
                                       time_posted INTEGER NOT NULL,
                                       FOREIGN KEY (review_id) REFERENCES reviews(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS photos (
                                      id        INTEGER PRIMARY KEY,
                                      review_id INTEGER NOT NULL,
                                      photo     BLOB NOT NULL,
                                      FOREIGN KEY (review_id) REFERENCES reviews(id) ON DELETE CASCADE
);