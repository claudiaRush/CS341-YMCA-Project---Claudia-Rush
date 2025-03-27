-- class --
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

-- CHECK --
SELECT * From class;


