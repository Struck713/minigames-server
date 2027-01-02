package com.noah.mg.database.postgres;

import com.noah.mg.database.contract.ParkourRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class PostgresParkourRepositoryTest extends ParkourRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
