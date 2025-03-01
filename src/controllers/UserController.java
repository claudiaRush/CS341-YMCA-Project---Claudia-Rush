package src.controllers;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

import src.Database;
import src.models.Class;

public class UserController {
    Database db;

    public UserController() {
        db = Database.getInstance();
    }
}
