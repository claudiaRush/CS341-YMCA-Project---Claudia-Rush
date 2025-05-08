-- class. stores the first(start) class and other info --
CREATE TABLE class (
    ClassId INTEGER PRIMARY KEY AUTOINCREMENT,
    ClassName TEXT NOT NULL,
    ClassDescription TEXT,
    Category TEXT,
    Time TEXT NOT NULL,
    Date TEXT NOT NULL, -- Stored as 'YYYY-MM-DD'
    Location TEXT NOT NULL,
    MemberFee INTEGER NOT NULL,
    NonMemberFee INTEGER NOT NULL,
    Prerequisite TEXT,
    Capacity INTEGER NOT NULL
);

-- individual dates for recurring classes --
CREATE TABLE classDate (
    ClassId INTEGER NOT NULL,
    ClassDateId INTEGER PRIMARY KEY AUTOINCREMENT,
    Time TEXT NOT NULL, 
    Date TEXT NOT NULL,   
    FOREIGN KEY (ClassId) REFERENCES class(ClassId) ON DELETE CASCADE
);

-- staff --
CREATE TABLE staff (
    StaffId INTEGER PRIMARY KEY AUTOINCREMENT,
    StaffEmail TEXT NOT NULL UNIQUE,
    StaffUsername TEXT NOT NULL UNIQUE,
    StaffPassword TEXT NOT NULL,
    FirstName TEXT NOT NULL,
    LastName TEXT NOT NULL,
    Role TEXT CHECK(Role IN ('Admin', 'Desk', 'Instructor')),
    Birthdate TEXT NOT NULL -- Stored as 'YYYY-MM-DD'
);

-- user --
CREATE TABLE user (
    UserId INTEGER PRIMARY KEY AUTOINCREMENT,
    Username TEXT NOT NULL UNIQUE,
    Password TEXT NOT NULL,
    Birthdate TEXT NOT NULL, -- Stored as 'YYYY-MM-DD'
    Membership INTEGER NOT NULL CHECK(Membership IN (0, 1)), -- SQLite does not have TINYINT, using INTEGER with CHECK constraint
    FirstName TEXT NOT NULL,
    LastName TEXT NOT NULL,
    UserEmail TEXT NOT NULL UNIQUE
);

-- dependents --
CREATE TABLE dependent (
    UserId INTEGER NOT NULL,
    DependentId INTEGER PRIMARY KEY AUTOINCREMENT,
    FirstName TEXT NOT NULL,
    LastName TEXT NOT NULL,
    Birthdate TEXT NOT NULL, -- Stored as 'YYYY-MM-DD'
    FOREIGN KEY (DependentId) REFERENCES user(UserId) ON DELETE CASCADE
);

-- dependents max 10 check --
CREATE TRIGGER enforce_dependent_limit
BEFORE INSERT ON dependent
FOR EACH ROW
WHEN (SELECT COUNT(*) FROM dependent WHERE DependentId = NEW.DependentId) >= 10
BEGIN
    SELECT RAISE(ABORT, 'User cannot have more than 10 children');
END;


-- enrollment --
PRAGMA foreign_keys = ON;
CREATE TABLE enrollment (
    ClassId INTEGER NOT NULL,
    UserId INTEGER NOT NULL,
    PRIMARY KEY (ClassId, UserId),
    FOREIGN KEY (ClassId) REFERENCES class(ClassId) ON DELETE CASCADE,
    FOREIGN KEY (UserId) REFERENCES user(UserId) ON DELETE CASCADE
);

-- TEST DATA --
-- all password are "password"
INSERT INTO user (UserId, Username, Password, Birthdate, Membership, FirstName,
                  LastName, UserEmail, AccountStatus)
VALUES (0, 'jdoe', '$2a$10$QdzjV79SZTgiR1iurHLgvOy5749qH.1pzvlkjCq/KKmVjey.QF3tu', 1, 'Jane', 'Doe', 'jdoe@yahoo.com');

INSERT INTO user (Username, Password, Birthdate, Membership, FirstName,
                  LastName, UserEmail)
VALUES ('luke', '$2a$10$QdzjV79SZTgiR1iurHLgvOy5749qH.1pzvlkjCq/KKmVjey.QF3tu', 0, 'Luke', 'Anderson', 'bigbossluke@gmail.com');

INSERT INTO staff (StaffEmail, StaffUsername, StaffPassword, FirstName, 
                    LastName, Role, Birthdate)
VALUES ('admin01@ymca.org', 'admin01', '$2a$10$QdzjV79SZTgiR1iurHLgvOy5749qH.1pzvlkjCq/KKmVjey.QF3tu', 'Cindy', 'Smith', 'Admin', '1914-04-12');
 
 insert into enrollment(
-- CHECKING QUERIES --
SELECT * FROM class;
SELECT * FROM user;
SELECT * FROM staff;
SELECT * FROM dependent;
SELECT * FROM enrollment;





