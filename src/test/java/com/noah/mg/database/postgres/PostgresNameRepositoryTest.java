package com.noah.mg.database.postgres;

import com.noah.mg.database.contract.NameRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class PostgresNameRepositoryTest extends NameRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
