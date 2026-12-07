package data_access;

import entities.User;
import use_case.owner_truck_status.OwnerTruckStatusDataAccessInterface;

import java.sql.SQLException;

/** Looks up only the owner's truck assignment in SQLite. */
public class DatabaseOwnerTruckStatusDataAccessObject implements OwnerTruckStatusDataAccessInterface {
    private final DataBase database;

    /**
     * Creates the assignment lookup adapter.
     *
     * @param database the shared application database
     */
    public DatabaseOwnerTruckStatusDataAccessObject(DataBase database) {
        this.database = database;
    }

    @Override
    public boolean hasTruck(User owner) {
        try {
            return database.getTruckNameByOwner(owner) != null;
        } catch (SQLException error) {
            throw new IllegalStateException("Could not look up the truck assignment.", error);
        }
    }
}
