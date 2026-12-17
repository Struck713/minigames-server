package com.noah.mg.database.postgres;

import com.noah.mg.database.contract.LogRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class PostgresLogRepositoryTest extends LogRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
