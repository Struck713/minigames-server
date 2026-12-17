package com.noah.mg.database.postgres;

import com.noah.mg.database.contract.PlayerRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class PostgresPlayerRepositoryTest extends PlayerRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
