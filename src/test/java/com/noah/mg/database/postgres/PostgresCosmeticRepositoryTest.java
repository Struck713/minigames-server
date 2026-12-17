package com.noah.mg.database.postgres;

import com.noah.mg.database.contract.CosmeticRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class PostgresCosmeticRepositoryTest extends CosmeticRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
